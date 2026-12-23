// V1 · 2026-12-23 15:19 CST
import atlas.Gradient;
import atlas.MeanSquaredError;
import atlas.SquaredErrorGradient;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Referee for B-squared-error-gradient. Two other models: the same slopes as exact whole-number
 * sums in long, and slopes measured by nudging the score itself (A-gradient on MeanSquaredError).
 * Every bound was derived before the first run.
 *  1. whole-number knobs and data: each slope equals (2/m) sum e_i x_ij from long sums, exactly when
 *     m is a power of two, else within (m + 3) 2^-53 (2/m) sum |e_i x_ij|;
 *  2. the score is a parabola in the knobs, so central differences with h = 2^-4 have no formula
 *     error: for m a power of two the measured slopes equal the formula exactly; a variant that
 *     drops the factor 2 (a broken variant) disagrees wherever a slope is not 0;
 *  3. where the slope for b is 0 the misses average to 0: moving b by minus the mean miss makes it 0;
 *  4. breaks: a miss of 1e200 on an input of 1e200 overflows to infinity, with no exception;
 *  5. the worked numbers: -23.5 and -8 at w = 0, b = 0; -3.5 and -1 at w = 1, b = 1;
 *  6. no examples, or mismatched counts, are refused.
 * Left out: the count of multiply-adds, which cannot be seen from outside the class.
 */
public class BkSquaredErrorGradient {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-squared-error-gradient " + why);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int broken = 0, nonzero = 0;
        for (int trial = 0; trial < 5000; trial++) {
            int m = 1 + r.nextInt(32), n = 1 + r.nextInt(4);
            if (trial % 2 == 0) m = 1 << r.nextInt(6);
            final int mm = m, nn = n;
            double[] w = new double[n];
            long[] wl = new long[n];
            for (int j = 0; j < n; j++) w[j] = wl[j] = r.nextInt(11) - 5;
            long bl = r.nextInt(11) - 5;
            double[][] x = new double[m][n];
            double[] y = new double[m];
            long[] e = new long[m];
            for (int i = 0; i < m; i++) {
                long guess = bl;
                for (int j = 0; j < n; j++) {
                    long v = r.nextInt(21) - 10;
                    x[i][j] = v;
                    guess += wl[j] * v;
                }
                long t = r.nextInt(101) - 50;
                y[i] = t;
                e[i] = guess - t;
            }
            double[] g = SquaredErrorGradient.squaredErrorGradient(w, bl, x, y);
            need(g.length == n + 1, "one slope per weight, then the shift");
            boolean pow2 = Integer.bitCount(m) == 1;
            for (int j = 0; j <= n; j++) {
                long s = 0, abs = 0;
                for (int i = 0; i < m; i++) {
                    long term = e[i] * (j < n ? (long) x[i][j] : 1);
                    s += term;
                    abs += Math.abs(term);
                }
                double exact = 2.0 * s / m;
                need(Math.abs(g[j] - exact) <= (m + 3) * U * 2.0 * abs / m, "a slope is not (2/m) sum e x");
                if (pow2) need(g[j] == exact, "a slope is not exact for m a power of two");
            }
            if (pow2) {
                ToDoubleFunction<double[]> score = k -> MeanSquaredError.meanSquaredError(
                        java.util.Arrays.copyOf(k, nn), k[nn], x, y);
                double[] knobs = java.util.Arrays.copyOf(w, n + 1);
                knobs[n] = bl;
                double[] measured = Gradient.gradient(score, knobs, 0x1p-4);
                for (int j = 0; j <= n; j++) {
                    need(measured[j] == g[j], "the measured slope of the score differs");
                    if (g[j] != 0) {
                        nonzero++;
                        if (g[j] / 2 != measured[j]) broken++;
                    }
                }
                // 3. b slope 0 when the misses average 0
                long s = 0;
                for (long v : e) s += v;
                double meanMiss = (double) s / m;
                double[] g0 = SquaredErrorGradient.squaredErrorGradient(w, bl - meanMiss, x, y);
                need(g0[n] == 0, "with the mean miss removed the slope of b is not 0");
            }
        }
        need(nonzero > 1000 && broken == nonzero, "the variant without the factor 2 passed");

        // 4. overflow
        double[] big = SquaredErrorGradient.squaredErrorGradient(new double[] {1e200}, 0,
                new double[][] {{1e200}}, new double[] {0});
        need(Double.isInfinite(big[0]) || Double.isNaN(big[0]), "a huge miss times a huge input did not overflow");

        // 5. the worked numbers
        double[][] four = {{1}, {2}, {3}, {4}};
        double[] y4 = {2, 3, 5, 6};
        double[] g00 = SquaredErrorGradient.squaredErrorGradient(new double[] {0}, 0, four, y4);
        double[] g11 = SquaredErrorGradient.squaredErrorGradient(new double[] {1}, 1, four, y4);
        need(g00[0] == -23.5 && g00[1] == -8, "slopes -23.5 and -8 at w = 0, b = 0");
        need(g11[0] == -3.5 && g11[1] == -1, "slopes -3.5 and -1 at w = 1, b = 1");

        // 6. refusals
        int refused = 0;
        try {
            SquaredErrorGradient.squaredErrorGradient(new double[] {1}, 0, new double[0][1], new double[0]);
        } catch (IllegalArgumentException ex) {
            refused++;
        }
        try {
            SquaredErrorGradient.squaredErrorGradient(new double[] {1}, 0, four, new double[] {1});
        } catch (IllegalArgumentException ex) {
            refused++;
        }
        need(refused == 2, "no examples, or mismatched counts, were accepted");

        System.out.println("OK B-squared-error-gradient checks=" + checks);
    }
}
