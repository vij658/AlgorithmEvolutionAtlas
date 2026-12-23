// V1 · 2026-12-23 15:16 CST
import atlas.MeanSquaredError;
import java.util.Random;

/**
 * Referee for B-mean-squared-error. The second model is the same score in exact whole numbers:
 * S = the sum of squared misses in long, so L = S / m with no rounding.
 * Every bound was derived before the first run.
 *  1. whole-number knobs and data: L is S / m within (m + 3) 2^-53 L (one rounding in 1/m, one in
 *     each product, m in the sum of positive terms), and exactly S / m when m is a power of two;
 *  2. L = 0 for points on the line; one point off by k gives exactly k^2 / m when m is a power of
 *     two, so a miss twice as big costs four times as much;
 *  3. misses above and below do not cancel: misses +1 and -1 score 1, while plain signed misses
 *     average to 0;
 *  4. the worked numbers: 0.5 for y = x + 1; 30.5 with the last target typed as 16; that point
 *     makes 121 / 122 of it, about 99%;
 *  5. no examples, or a target count that differs from the inputs, are refused.
 * Left out: the count of multiply-adds, which cannot be seen from outside the class.
 */
public class BkMeanSquaredError {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-mean-squared-error " + why);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. against exact whole-number sums
        for (int trial = 0; trial < 20000; trial++) {
            int m = 1 + r.nextInt(40), n = 1 + r.nextInt(4);
            double[] w = new double[n];
            long[] wl = new long[n];
            for (int j = 0; j < n; j++) w[j] = wl[j] = r.nextInt(21) - 10;
            long bl = r.nextInt(21) - 10;
            double[][] x = new double[m][n];
            double[] y = new double[m];
            long s = 0;
            for (int i = 0; i < m; i++) {
                long guess = bl;
                for (int j = 0; j < n; j++) {
                    long xi = r.nextInt(21) - 10;
                    x[i][j] = xi;
                    guess += wl[j] * xi;
                }
                long yi = r.nextInt(201) - 100;
                y[i] = yi;
                s += (guess - yi) * (guess - yi);
            }
            double loss = MeanSquaredError.meanSquaredError(w, bl, x, y), exact = (double) s / m;
            need(Math.abs(loss - exact) <= (m + 3) * U * exact, "L is not the average squared miss");
            if (Integer.bitCount(m) == 1) need(loss == exact, "L is not exact for m a power of two");
        }

        // 2. on the line, and one point off by k
        for (int m : new int[] {1, 2, 4, 8, 16}) {
            double[][] x = new double[m][1];
            double[] y = new double[m];
            for (int i = 0; i < m; i++) {
                x[i][0] = i - 3;
                y[i] = 2 * (i - 3) - 1;
            }
            need(MeanSquaredError.meanSquaredError(new double[] {2}, -1, x, y) == 0, "points on the line score 0");
            for (int k = 1; k <= 20; k++) {
                double[] off = y.clone();
                off[m - 1] += k;
                double loss = MeanSquaredError.meanSquaredError(new double[] {2}, -1, x, off);
                need(loss == (double) k * k / m, "one miss of k does not cost k^2 / m");
                off[m - 1] = y[m - 1] + 2 * k;
                need(MeanSquaredError.meanSquaredError(new double[] {2}, -1, x, off) == 4 * loss,
                        "a miss twice as big does not cost four times as much");
            }
        }

        // 3. no cancelling
        double[][] two = {{0}, {0}};
        need(MeanSquaredError.meanSquaredError(new double[] {0}, 0, two, new double[] {1, -1}) == 1,
                "misses of +1 and -1 cancelled");
        need((1 + -1) / 2.0 == 0, "signed misses do cancel");

        // 4. the worked numbers
        double[][] four = {{1}, {2}, {3}, {4}};
        double good = MeanSquaredError.meanSquaredError(new double[] {1}, 1, four, new double[] {2, 3, 5, 6});
        double typo = MeanSquaredError.meanSquaredError(new double[] {1}, 1, four, new double[] {2, 3, 5, 16});
        need(good == 0.5, "y = x + 1 scores 0.5");
        need(typo == 30.5, "with 16 it scores 30.5");
        double share = (11.0 * 11 / 4) / typo;
        need(share == 121.0 / 122 && Math.round(share * 100) == 99, "the bad point makes about 99%");

        // 5. refusals
        boolean empty = false, mismatch = false;
        try {
            MeanSquaredError.meanSquaredError(new double[] {1}, 0, new double[0][1], new double[0]);
        } catch (IllegalArgumentException e) {
            empty = true;
        }
        try {
            MeanSquaredError.meanSquaredError(new double[] {1}, 0, four, new double[] {1, 2});
        } catch (IllegalArgumentException e) {
            mismatch = true;
        }
        need(empty && mismatch, "no examples, or mismatched counts, were accepted");

        System.out.println("OK B-mean-squared-error checks=" + checks);
        if (args.length > 0) System.out.println("L = " + good + ", with 16: " + typo + ", share " + share);
    }
}
