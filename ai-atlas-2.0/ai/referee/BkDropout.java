// V1 · 2026-12-23 16:10 CST
import atlas.Dropout;
import atlas.Mlp;
import atlas.SeededRandomness;
import java.util.Random;

/**
 * Referee for B-dropout. Second models: the mask replayed from a second generator with the same
 * seed; every one of the 2^n masks of a small layer, weighted by its chance, summed exactly (with
 * p = 1/2 or 3/4 and whole numbers every term is a binary fraction, since 1 - p is 1/2 or 1/4,
 * so the sums are exact); and
 * seeded counts against p, to six standard deviations. Every bound was derived before the first
 * run.
 *  1. at test time, or with p = 0, the outputs are the inputs, exactly;
 *  2. while training each output is 0 or h / (1 - p), and it is 0 exactly when the replayed draw is
 *     below p;
 *  3. over N draws the dropped share is p within 6 sqrt(p (1 - p) / N), and a unit's mean is h within
 *     6 |h| sqrt(p / (1 - p) / N);
 *  4. meanOverMasks gives h within 4 u |h| (exactly for p = 1/2);
 *  5. the mean of the next layer's sum over all 2^n masks equals the sum without dropout, exactly;
 *     a version that drops without scaling up gives (1 - p) times it, so the check can fail;
 *  6. forward with training off equals atTest and Mlp.mlp exactly; with training on it equals the
 *     network run here with the replayed masks, and the last layer is never dropped;
 *  7. one seed gives the same run twice;
 *  8. the worked numbers: 3 with p = 0.5 gives 0 or 6 and has mean 3; 100 units have
 *     2^100 = 1.2676506002282294e+30 masks.
 */
public class BkDropout {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-dropout " + why);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. test time and the replayed mask
        for (int trial = 0; trial < 20000; trial++) {
            int n = 1 + r.nextInt(30);
            double p = r.nextDouble() * 0.95;
            double[] h = new double[n];
            for (int i = 0; i < n; i++) h[i] = r.nextGaussian();
            long seed = r.nextLong();
            double[] test = Dropout.dropout(h, p, new SeededRandomness(seed), false);
            double[] none = Dropout.dropout(h, 0, new SeededRandomness(seed), true);
            double[] train = Dropout.dropout(h, p, new SeededRandomness(seed), true);
            SeededRandomness replay = new SeededRandomness(seed);
            for (int i = 0; i < n; i++) {
                need(test[i] == h[i] && none[i] == h[i], "test time or p = 0 changed a unit");
                boolean drop = replay.nextDouble() < p;
                need(train[i] == (drop ? 0 : h[i] / (1 - p)), "a unit is not 0 or h / (1 - p) as its draw says");
            }
        }

        // 3. counts against p
        for (double p : new double[] {0.1, 0.25, 0.5, 0.8}) {
            int units = 1000, rounds = 200;
            long dropped = 0;
            double h = 3, total = 0;
            SeededRandomness s = new SeededRandomness(777L);
            double[] layer = new double[units];
            java.util.Arrays.fill(layer, h);
            for (int k = 0; k < rounds; k++) {
                double[] out = Dropout.dropout(layer, p, s, true);
                for (double v : out) {
                    if (v == 0) dropped++;
                    total += v;
                }
            }
            long nn = (long) units * rounds;
            need(Math.abs(dropped / (double) nn - p) <= 6 * Math.sqrt(p * (1 - p) / nn), "the dropped share is not p");
            need(Math.abs(total / nn - h) <= 6 * h * Math.sqrt(p / (1 - p) / nn), "a unit's mean is not h");
        }

        // 4. meanOverMasks
        for (int trial = 0; trial < 20000; trial++) {
            double p = r.nextDouble() * 0.99;
            double[] h = {r.nextGaussian() * 10, r.nextGaussian()};
            double[] m = Dropout.meanOverMasks(h, p);
            for (int i = 0; i < 2; i++) need(Math.abs(m[i] - h[i]) <= 4 * U * Math.abs(h[i]), "meanOverMasks is not h");
            double[] half = Dropout.meanOverMasks(h, 0.5);
            for (int i = 0; i < 2; i++) need(half[i] == h[i], "meanOverMasks is not exactly h for p = 1/2");
        }

        // 5. every mask of a small layer
        for (int trial = 0; trial < 2000; trial++) {
            int n = 1 + r.nextInt(8);
            double p = r.nextBoolean() ? 0.5 : 0.75;
            long[] w = new long[n], h = new long[n];
            for (int j = 0; j < n; j++) {
                w[j] = r.nextInt(11) - 5;
                h[j] = r.nextInt(11) - 5;
            }
            double mean = 0, unscaled = 0, chances = 0;
            int masks = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                double chance = 1, sum = 0, raw = 0;
                for (int j = 0; j < n; j++) {
                    boolean kept = (mask >> j & 1) == 1;
                    chance *= kept ? 1 - p : p;
                    if (kept) {
                        sum += w[j] * (h[j] / (1 - p));
                        raw += w[j] * h[j];
                    }
                }
                mean += chance * sum;
                unscaled += chance * raw;
                chances += chance;
                masks++;
            }
            long full = 0;
            for (int j = 0; j < n; j++) full += w[j] * h[j];
            need(masks == 1 << n && chances == 1, "the masks do not number 2^n or their chances do not add to 1");
            need(mean == full, "the mean over every mask is not the sum without dropout");
            need(unscaled == (1 - p) * full, "dropping without scaling does not give (1 - p) times the sum");
            if (full != 0) need(unscaled != full, "the scaling check cannot fail");
        }

        // 6 and 7. the network
        for (int trial = 0; trial < 5000; trial++) {
            int layers = 1 + r.nextInt(4);
            int[] widths = new int[layers + 1];
            for (int k = 0; k <= layers; k++) widths[k] = 1 + r.nextInt(5);
            double[][][] w = new double[layers][][];
            double[][] b = new double[layers][];
            for (int k = 0; k < layers; k++) {
                w[k] = new double[widths[k + 1]][widths[k]];
                b[k] = new double[widths[k + 1]];
                for (int i = 0; i < widths[k + 1]; i++) {
                    b[k][i] = r.nextInt(7) - 3;
                    for (int j = 0; j < widths[k]; j++) w[k][i][j] = r.nextInt(7) - 3;
                }
            }
            double[] x = new double[widths[0]];
            for (int j = 0; j < x.length; j++) x[j] = r.nextInt(7) - 3;
            long seed = r.nextLong();
            double p = 0.5;
            double[] off = Dropout.forward("relu", w, b, x, p, new SeededRandomness(seed), false);
            double[] full = Mlp.mlp("relu", w, b, x), test = Dropout.atTest("relu", w, b, x);
            for (int i = 0; i < full.length; i++)
                need(off[i] == full[i] && test[i] == full[i], "training off is not the full network");
            double[] on = Dropout.forward("relu", w, b, x, p, new SeededRandomness(seed), true);
            double[] again = Dropout.forward("relu", w, b, x, p, new SeededRandomness(seed), true);
            // the network run here, with the masks replayed
            SeededRandomness replay = new SeededRandomness(seed);
            double[] h = x;
            double[] mine = null;
            for (int k = 0; k < layers; k++) {
                double[] z = new double[widths[k + 1]];
                for (int i = 0; i < z.length; i++) {
                    long s = (long) b[k][i];
                    for (int j = 0; j < h.length; j++) s += (long) (w[k][i][j] * h[j]);
                    z[i] = s;
                }
                if (k == layers - 1) {
                    mine = z;
                    break;
                }
                for (int i = 0; i < z.length; i++) {
                    double v = Math.max(0, z[i]);
                    z[i] = replay.nextDouble() < p ? 0 : v / (1 - p);
                }
                h = z;
            }
            for (int i = 0; i < mine.length; i++) {
                need(on[i] == mine[i], "training on is not the network with the replayed masks");
                need(on[i] == again[i], "one seed gave two different runs");
            }
        }

        // 8. the worked numbers
        double[] three = {3};
        double kept = Dropout.dropout(three, 0.5, new SeededRandomness(1L), true)[0];
        boolean sawZero = false, sawSix = false;
        SeededRandomness s = new SeededRandomness(5L);
        for (int i = 0; i < 100; i++) {
            double v = Dropout.dropout(three, 0.5, s, true)[0];
            need(v == 0 || v == 6, "3 with p = 0.5 gave something other than 0 or 6");
            if (v == 0) sawZero = true;
            if (v == 6) sawSix = true;
        }
        need(sawZero && sawSix && (kept == 0 || kept == 6), "both outcomes 0 and 6 did not show in 100 draws");
        need(Dropout.meanOverMasks(three, 0.5)[0] == 3, "the mean of 3 over the two outcomes is not 3");
        need(Math.pow(2, 100) == 1.2676506002282294e+30, "2^100 is not 1.2676506002282294e+30");

        System.out.println("OK B-dropout checks=" + checks);
    }
}
