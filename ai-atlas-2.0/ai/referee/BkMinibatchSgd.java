// V1 · 2026-12-23 15:42 CST
import atlas.MinibatchSgd;
import atlas.SeededRandomness;
import java.util.Random;

/**
 * Referee for B-minibatch-sgd. The second models: every possible batch written out (all N^B
 * ordered draws with putting back, all ordered draws without), exact in rationals for the four
 * points of the page; seeded draws counted; a replay of the class's walk by hand; and full-batch
 * descent. Every bound was derived before the first run.
 *  1. draws: every row number is in 0..N-1, and over 120000 draws of 6 rows each count is
 *     20000 +- 6 sd (sd = sqrt(120000 (1/6)(5/6)) = 129, so 775);
 *  2. the Rule, exhaustively: over all 4^B batches (B = 1, 2, 3) the mean batch slope is exactly
 *     the full slope -23.5 and the variance exactly 288.75 / B; without putting back (B = 2, 3, 4)
 *     the variance is exactly 288.75 / B times (4 - B) / 3, so 0 at B = N;
 *  3. noise() gives that mean and that standard error (within 4 u);
 *  4. the walk: the class's path equals a hand replay of the same seeded draws and steps, exactly;
 *  5. the Breaks-when: with a fixed step of 0.01 the walk keeps moving at the bottom (the spread
 *     of w over its last 2000 steps is above 0.001), while full-batch descent with the same step
 *     settles on w = 1.4 within 1e-9; at the best line the single-point slopes are not all 0 but
 *     average to 0 (within 64 u); a variance read back through a square root is compared within 4 u,
 *     not exactly (a slip in the first draft, not in the class);
 *  6. the numbers: -4 and -48 from one point; -23.5 in all; variance 288.75; standard errors that
 *     round to 12.0, 9.8 and 1.7; slope 1.2 from the second point at the best line;
 *  7. predict equals w x + b exactly for whole numbers.
 */
public class BkMinibatchSgd {
    static final double U = 0x1p-53;
    static long checks = 0;
    static final double[][] X = {{1}, {2}, {3}, {4}};
    static final double[] Y = {2, 3, 5, 6};

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-minibatch-sgd " + why);
            System.exit(1);
        }
    }

    /** The average slope {in w, in b} of the squared miss over the rows given. */
    static double[] slope(double[] k, double[][] x, double[] y) {
        double gw = 0, gb = 0;
        for (int i = 0; i < y.length; i++) {
            double miss = k[0] * x[i][0] + k[1] - y[i];
            gw += 2 * miss * x[i][0];
            gb += 2 * miss;
        }
        return new double[] {gw / y.length, gb / y.length};
    }

    /** Exact {sum, sum of squares, count} of batch-mean slopes in w at knobs 0, over every batch. */
    static long[] allBatches(int b, boolean putBack, int depth, int[] chosen, long[] acc) {
        if (depth == b) {
            long s = 0;
            for (int i = 0; i < b; i++) s += (long) (-2 * Y[chosen[i]] * X[chosen[i]][0]);
            acc[0] += s;          // sum of B times the batch mean
            acc[1] += s * s;      // sum of B^2 times its square
            acc[2]++;
            return acc;
        }
        for (int row = 0; row < 4; row++) {
            boolean used = false;
            for (int i = 0; i < depth && !putBack; i++) used |= chosen[i] == row;
            if (used) continue;
            chosen[depth] = row;
            allBatches(b, putBack, depth + 1, chosen, acc);
        }
        return acc;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. draws
        SeededRandomness sr = new SeededRandomness(2024L);
        int[] count = new int[6];
        int total = 120000;
        int[] rows = MinibatchSgd.draw(sr, 6, total);
        for (int row : rows) {
            need(row >= 0 && row < 6, "a row number is out of range");
            count[row]++;
        }
        double sd = Math.sqrt(total * (1.0 / 6) * (5.0 / 6));
        for (int c : count) need(Math.abs(c - total / 6.0) <= 6 * sd, "the draws are not uniform");

        // 2. every batch, exactly: mean B*(-23.5) / B, variance (sum s^2 / count - (sum s / count)^2) / B^2
        for (int b = 1; b <= 4; b++) {
            for (boolean putBack : new boolean[] {true, false}) {
                if (putBack && b == 4) continue;
                if (!putBack && b == 1) continue;
                long[] acc = allBatches(b, putBack, 0, new int[b], new long[3]);
                // mean of the batch mean = acc0 / (b acc2); must equal -47/2
                need(2 * acc[0] == -47L * b * acc[2], "the batch slope is biased");
                // variance times b^2 acc2^2 = acc1 acc2 - acc0^2 ; Rule: 288.75 / b * factor
                long lhs = acc[1] * acc[2] - acc[0] * acc[0];
                // 288.75 = 1155 / 4; with putting back var = 1155 / (4 b); without, times (4 - b) / 3
                long num = putBack ? 1155L : 1155L * (4 - b);
                long den = putBack ? 4L * b : 12L * b;
                need(lhs * den == num * (long) b * b * acc[2] * acc[2], "the batch variance is not the Rule's");
            }
        }

        // 3. noise()
        double[] slopes = {-4, -12, -30, -48};
        for (int b : new int[] {1, 2, 3, 100}) {
            double[] nz = MinibatchSgd.noise(slopes, b);
            need(nz[0] == -23.5, "noise() does not give the full slope");
            double want = Math.sqrt(1155.0 / 4 / b);
            need(Math.abs(nz[1] - want) <= 4 * U * want, "noise() does not give sqrt(288.75 / B)");
        }

        // 4. the walk replayed by hand
        for (int trial = 0; trial < 200; trial++) {
            long seed = r.nextLong();
            int b = 1 + r.nextInt(4), steps = 1 + r.nextInt(50);
            double eta = 0.001 + 0.02 * r.nextDouble();
            double[] got = MinibatchSgd.minibatchSgd(BkMinibatchSgd::slope, X, Y, new double[] {0, 0}, eta, b, steps, seed);
            SeededRandomness hr = new SeededRandomness(seed);
            double[] k = {0, 0};
            for (int t = 0; t < steps; t++) {
                double[][] xs = new double[b][];
                double[] ys = new double[b];
                for (int i = 0; i < b; i++) {
                    int row = (int) (hr.nextDouble() * 4);
                    xs[i] = X[row];
                    ys[i] = Y[row];
                }
                double[] g = slope(k, xs, ys);
                k = new double[] {k[0] - eta * g[0], k[1] - eta * g[1]};
            }
            need(got[0] == k[0] && got[1] == k[1], "the walk is not one random batch and one step at a time");
        }

        // 5. noise at the bottom
        double[] k = {0, 0};
        double sum = 0, sq = 0;
        int tail = 2000;
        for (int t = 0; t < 22000; t++) {
            k = MinibatchSgd.minibatchSgd(BkMinibatchSgd::slope, X, Y, k, 0.01, 1, 1, 1000L + t);
            if (t >= 22000 - tail) {
                sum += k[0];
                sq += k[0] * k[0];
            }
        }
        double spread = Math.sqrt(sq / tail - (sum / tail) * (sum / tail));
        need(spread > 0.001, "a fixed step lets the noise stop");
        double[] full = {0, 0};
        for (int t = 0; t < 20000; t++) {
            double[] g = slope(full, X, Y);
            full = new double[] {full[0] - 0.01 * g[0], full[1] - 0.01 * g[1]};
        }
        need(Math.abs(full[0] - 1.4) <= 1e-9 && Math.abs(full[1] - 0.5) <= 1e-9, "full-batch descent does not settle");
        double avg = 0;
        boolean allZero = true;
        for (int i = 0; i < 4; i++) {
            double g = 2 * (1.4 * X[i][0] + 0.5 - Y[i]) * X[i][0];
            avg += g / 4;
            allZero &= g == 0;
        }
        need(!allZero && Math.abs(avg) <= 64 * U * 48, "at the bottom the single slopes do not average to 0");

        // 6. the numbers
        need(slope(new double[] {0, 0}, new double[][] {X[0]}, new double[] {Y[0]})[0] == -4, "the first point does not say -4");
        need(slope(new double[] {0, 0}, new double[][] {X[3]}, new double[] {Y[3]})[0] == -48, "the fourth point does not say -48");
        need(slope(new double[] {0, 0}, X, Y)[0] == -23.5, "the full slope is not -23.5");
        double se1 = MinibatchSgd.noise(slopes, 1)[1];
        need(Math.abs(se1 * se1 - 288.75) <= 4 * U * 288.75, "the variance is not 288.75");
        double se2 = MinibatchSgd.noise(slopes, 2)[1], se100 = MinibatchSgd.noise(slopes, 100)[1];
        double noBack = Math.sqrt(1155.0 * 2 / (12 * 2));
        need(Math.round(se2 * 10) == 120 && Math.round(noBack * 10) == 98 && Math.round(se100 * 10) == 17,
                "the standard errors are not 12.0, 9.8 and 1.7");
        double pull = slope(new double[] {1.4, 0.5}, new double[][] {X[1]}, new double[] {Y[1]})[0];
        need(Math.abs(pull - 1.2) <= 64 * U, "the second point does not pull with 1.2 at the best line");

        // 7. predict
        for (int trial = 0; trial < 2000; trial++) {
            int n = 1 + r.nextInt(5), bsz = 1 + r.nextInt(6);
            double[] w = new double[n];
            double bb = r.nextInt(21) - 10;
            for (int j = 0; j < n; j++) w[j] = r.nextInt(21) - 10;
            double[][] xs = new double[bsz][n];
            for (double[] row : xs) for (int j = 0; j < n; j++) row[j] = r.nextInt(21) - 10;
            double[] p = MinibatchSgd.predict(w, bb, xs);
            for (int i = 0; i < bsz; i++) {
                long s = (long) bb;
                for (int j = 0; j < n; j++) s += (long) (w[j] * xs[i][j]);
                need(p[i] == s, "predict is not w x + b");
            }
        }

        System.out.println("OK B-minibatch-sgd checks=" + checks);
        if (args.length > 0) System.out.println("spread at the bottom " + spread + "; se2 " + se2 + " no-back " + noBack + " se100 " + se100 + " pull " + pull);
    }
}
