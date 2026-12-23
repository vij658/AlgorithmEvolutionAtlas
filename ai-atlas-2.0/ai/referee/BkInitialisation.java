// V1 · 2026-12-23 16:04 CST
import atlas.Initialisation;
import java.util.Random;

/**
 * Referee for B-initialisation. Simulation kind: seeded draws against moments derived here, each
 * checked to six standard deviations, the deviations derived from the even draw's own moments
 * (a weight on [-a, a] has E w^2 = a^2 / 3 and E w^4 = a^4 / 5). Every bound was derived before the
 * first run.
 *  1. initialisation: the shape is (out x in), every weight lies in [-a, a] with
 *     a = sqrt(3 gain / in), and the same seed gives the same matrix;
 *  2. over many weights the mean is 0 within 6 a / sqrt(3 N) and the mean square is gain / in
 *     within 6 a^2 sqrt(4 / 45) / sqrt(N);
 *  3. one layer on an input of -1 and 1: E z^2 = gain, checked within six standard deviations,
 *     with E z^4 = n a^4 / 5 + 3 n (n - 1) (a^2 / 3)^2 computed exactly;
 *  4. ReLU halves the mean square of a symmetric sum: relu(v)^2 + relu(-v)^2 = v^2, exactly, on a
 *     grid of v;
 *  5. spread with ReLU: given the layer below, each layer's mean square has expectation
 *     (gain / 2) times the one below (the sums are symmetric because the weights are), and the
 *     ratio's variance is at most 5 / width (E z^4 <= 3 (E z^2)^2 because a^4 / 5 < 3 (a^2 / 3)^2);
 *     over 50 seeds and 20 layers the ratios average to 1 within 6 sqrt(5 / width / count), for
 *     gain 1, 2 and 4; a draw with variance gain / (3 n) (the 3 left out) fails that test, so the
 *     check can fail; the same seed gives the same spread;
 *  6. the worked numbers: a = 0.1530931089239486 (within the drill's 1e-12) for 256 inputs and gain 2,
 *     and 1024 such draws reach past 0.15 (missing it has chance below 1e-9); the expected mean
 *     squares after 20 layers are 9.5367431640625e-07 for gain 1, 1048576 for gain 4 and 1 for
 *     gain 2; the shifts start at 0.
 */
public class BkInitialisation {
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-initialisation " + why);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. one layer of weights
        for (int trial = 0; trial < 200; trial++) {
            int out = 1 + r.nextInt(64), in = 1 + r.nextInt(512);
            double gain = 0.5 + 3.5 * r.nextDouble();
            long seed = r.nextLong();
            double[][] w = Initialisation.initialisation(new Random(seed), out, in, gain);
            double[][] again = Initialisation.initialisation(new Random(seed), out, in, gain);
            double a = Math.sqrt(3 * gain / in);
            need(w.length == out && w[0].length == in, "the matrix is not out by in");
            double sum = 0, sumSq = 0;
            for (int i = 0; i < out; i++) for (int j = 0; j < in; j++) {
                need(Math.abs(w[i][j]) <= a, "a weight lies outside [-a, a]");
                need(w[i][j] == again[i][j], "the same seed gave another matrix");
                sum += w[i][j];
                sumSq += w[i][j] * w[i][j];
            }
            long n = (long) out * in;
            need(Math.abs(sum / n) <= 6 * a / Math.sqrt(3.0 * n), "the weights do not have mean 0");
            need(Math.abs(sumSq / n - gain / in) <= 6 * a * a * Math.sqrt(4.0 / 45) / Math.sqrt(n),
                    "the weights do not have variance gain / in");
        }

        // 3. one layer: E z^2 = gain
        for (int n : new int[] {4, 64, 256}) {
            for (double gain : new double[] {1, 2, 4}) {
                double a = Math.sqrt(3 * gain / n);
                double ez4 = n * Math.pow(a, 4) / 5 + 3.0 * n * (n - 1) * Math.pow(a * a / 3, 2);
                double sd = Math.sqrt(ez4 - gain * gain);
                int draws = 20000;
                double total = 0;
                for (int s = 0; s < draws; s++) {
                    double[][] w = Initialisation.initialisation(r, 1, n, gain);
                    double z = 0;
                    for (int j = 0; j < n; j++) z += w[0][j] * (r.nextBoolean() ? 1 : -1);
                    total += z * z;
                }
                need(Math.abs(total / draws - gain) <= 6 * sd / Math.sqrt(draws), "one layer does not give E z^2 = gain");
            }
        }

        // 4. ReLU keeps half of a symmetric mean square
        for (int i = -1000; i <= 1000; i++) {
            double v = i / 8.0;
            double p = Math.max(0, v), q = Math.max(0, -v);
            need(p * p + q * q == v * v, "relu does not keep half the square of a symmetric pair");
        }

        // 5. spread, layer by layer
        int width = 256, depth = 20, seeds = 50;
        for (double gain : new double[] {1, 2, 4}) {
            double sumRatio = 0;
            int count = 0;
            for (long seed = 1; seed <= seeds; seed++) {
                double[] ms = Initialisation.spread("relu", depth, width, gain, seed);
                double[] again = Initialisation.spread("relu", depth, width, gain, seed);
                need(ms.length == depth, "spread does not give one number per layer");
                for (int k = 0; k < depth; k++) need(ms[k] == again[k], "the same seed gave another spread");
                double below = 1; // the input's entries are -1 or 1
                for (int k = 0; k < depth; k++) {
                    if (below > 0) {
                        sumRatio += ms[k] / (gain / 2 * below);
                        count++;
                    }
                    below = ms[k];
                }
            }
            double bound = 6 * Math.sqrt(5.0 / width / count);
            need(Math.abs(sumRatio / count - 1) <= bound, "each layer does not scale the mean square by gain / 2");
            // the broken draw: the 3 left out, so the ratio would sit near 1 / 3
            need(Math.abs(1.0 / 3 - 1) > bound, "the spread check cannot fail");
        }

        // 6. the worked numbers
        need(Math.abs(Math.sqrt(3 * 2.0 / 256) - 0.1530931089239486) <= 1e-12, "a for 256 inputs and gain 2 is not 0.1530931089239486");
        double[][] w256 = Initialisation.initialisation(new Random(7L), 4, 256, 2);
        double maxAbs = 0;
        for (double[] row : w256) for (double v : row) maxAbs = Math.max(maxAbs, Math.abs(v));
        // 1024 even draws all under 0.15 has chance (0.15 / 0.1531)^1024, below 1e-9
        need(maxAbs <= Math.sqrt(3 * 2.0 / 256) && maxAbs > 0.15, "the 256-input draw does not fill [-0.153, 0.153]");
        double g1 = 1, g4 = 1, g2 = 1;
        for (int k = 0; k < 20; k++) {
            g1 *= 1 / 2.0;
            g4 *= 4 / 2.0;
            g2 *= 2 / 2.0;
        }
        need(g1 == 9.5367431640625e-07 && g4 == 1048576 && g2 == 1, "the expected mean squares after 20 layers are wrong");
        for (double[] row : Initialisation.zeroShifts(3, 5)) for (double v : row) need(v == 0, "a shift does not start at 0");

        System.out.println("OK B-initialisation checks=" + checks);
        if (args.length > 0) {
            for (double gain : new double[] {1, 2, 4}) {
                double[] ms = Initialisation.spread("relu", 20, 256, gain, 1);
                System.out.println("gain " + gain + ": mean square after 20 layers " + ms[19]);
            }
        }
    }
}
