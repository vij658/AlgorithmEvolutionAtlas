// V1 · 2026-12-23 15:12 CST
import atlas.Curvature;
import atlas.Gradient;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Referee for B-curvature. The second model is the bowl itself: Hessians derived by hand, and
 * steps actually taken on parabolas and bowls. Every bound was derived before the first run.
 *  1. quadratics x·Ax/2 + b·x with whole-number A, b at whole-number points, h = 2^-4: central
 *     differences of a linear slope are exact, so the measured table equals A exactly (exact sums);
 *  2. the cubic P = x0^3 + 2 x0 x1 + x1^2 x2 - x2^4 / 4, h = 2^-6: the measured slope is the true one
 *     plus (h^2, 0, -x2 h^2), so the table must be the hand Hessian plus -2h^2 in the last corner,
 *     exactly; a one-sided difference (a broken variant) misses it;
 *  3. shrink(c, eta) is |1 - eta c|, and one step x - eta f'(x) on c (x - m)^2 / 2 multiplies the
 *     distance by it, exactly for dyadic c, eta, m, x;
 *  4. the three cases: eta = 1/c lands on m; eta < 2/c comes closer every step; eta > 2/c goes
 *     farther every step; eta = 2/c neither;
 *  5. in n inputs the sharpest bend sets the limit: A = [[5,3],[3,5]] bends 8 and 2, so 60 steps of
 *     0.24 shrink by 0.92^60 or less, while 0.26 grows the sharp direction by 1.08 per step;
 *  6. cost: exactly 4 n^2 calls of f for n = 1..6, and an n by n table;
 *  7. breaks: c <= 0 never comes closer; a nudge that rounds away (1 + 2^-60 == 1) reads curvature 0;
 *  8. the worked numbers: 4 (x - 3)^2 bends 8, limit 0.25, shrink 0.2 at 0.1 and 1.4 at 0.3, within
 *     4 * 2^-53 (0.1 and 0.3 are not doubles: one rounding each, one in the product).
 */
public class BkCurvature {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-curvature " + why);
            System.exit(1);
        }
    }

    static double p(double[] x) {
        return x[0] * x[0] * x[0] + 2 * x[0] * x[1] + x[1] * x[1] * x[2] - x[2] * x[2] * x[2] * x[2] / 4;
    }

    static double[][] hessianOfP(double[] x) {
        return new double[][] {{6 * x[0], 2, 0}, {2, 2 * x[2], 2 * x[1]}, {0, 2 * x[1], -3 * x[2] * x[2]}};
    }

    /** A broken variant: forward differences of forward differences. */
    static double[][] oneSided(ToDoubleFunction<double[]> f, double[] x, double h) {
        int n = x.length;
        double[][] t = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double[] a = x.clone(), b = x.clone(), c = x.clone();
                a[i] += h; a[j] += h; b[i] += h; c[j] += h;
                t[i][j] = (f.applyAsDouble(a) - f.applyAsDouble(b) - f.applyAsDouble(c) + f.applyAsDouble(x)) / (h * h);
            }
        }
        return t;
    }

    static double norm(double[] v) {
        return Math.sqrt(v[0] * v[0] + v[1] * v[1]);
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1. quadratics
        for (int trial = 0; trial < 300; trial++) {
            int n = 1 + r.nextInt(4);
            double[][] a = new double[n][n];
            double[] b = new double[n];
            for (int i = 0; i < n; i++) {
                b[i] = r.nextInt(9) - 4;
                for (int j = 0; j <= i; j++) a[i][j] = a[j][i] = r.nextInt(11) - 5;
            }
            ToDoubleFunction<double[]> q = x -> {
                double s = 0;
                for (int i = 0; i < n; i++) {
                    s += b[i] * x[i];
                    for (int j = 0; j < n; j++) s += x[i] * a[i][j] * x[j] / 2;
                }
                return s;
            };
            double[] x = new double[n];
            for (int i = 0; i < n; i++) x[i] = r.nextInt(7) - 3;
            double[][] h = Curvature.curvature(q, x, 0x1p-4);
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) need(h[i][j] == a[i][j], "a quadratic's table is not A");
            }
        }

        // 2. the cubic, and the broken variant
        double hc = 0x1p-6;
        int missed = 0;
        for (int a = -3; a <= 3; a++) {
            for (int b = -3; b <= 3; b++) {
                for (int c = -3; c <= 3; c++) {
                    double[] x = {a, b, c};
                    double[][] want = hessianOfP(x), got = Curvature.curvature(BkCurvature::p, x, hc);
                    want[2][2] -= 2 * hc * hc;
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 3; j++) need(got[i][j] == want[i][j], "the cubic's table");
                    }
                    double[][] bad = oneSided(BkCurvature::p, x, hc);
                    if (bad[0][0] != want[0][0]) missed++;
                }
            }
        }
        need(missed == 343, "the one-sided variant passed the exact test");

        // 3 and 4. shrink, against steps actually taken
        for (int ci = 1; ci <= 64; ci++) {
            double c = ci / 8.0;
            ToDoubleFunction<double[]> bowl = x -> c * (x[0] - 3) * (x[0] - 3) / 2;
            need(Curvature.curvature(bowl, new double[] {5}, 0x1p-4)[0][0] == c, "the parabola bends c");
            for (int ei = 1; ei <= 256; ei++) {
                double eta = ei / 256.0, s = Curvature.shrink(c, eta);
                need(s == Math.abs(1 - eta * c), "shrink is |1 - eta c|");
                double x = 3 + 1, start = 1;
                double next = x - eta * Gradient.gradient(bowl, new double[] {x}, 0x1p-4)[0];
                need(Math.abs(next - 3) == s * start, "one step does not multiply the distance by shrink");
                if (eta * c == 1) need(next == 3, "eta = 1/c misses the bottom");
                double d = start;
                boolean closer = true, farther = true;
                double y = x;
                for (int k = 0; k < 6; k++) {
                    double y2 = y - eta * c * (y - 3);
                    double d2 = Math.abs(y2 - 3);
                    closer &= d2 < d || d2 == 0;
                    farther &= d2 > d;
                    y = y2;
                    d = d2;
                }
                if (eta < 2 / c) need(closer && s < 1, "a step under 2/c did not come closer");
                if (eta > 2 / c) need(farther && s > 1, "a step over 2/c did not go farther");
                if (eta == 2 / c) need(s == 1 && !closer && !farther, "a step of 2/c should bounce");
            }
        }

        // 5. the sharpest bend sets the limit
        ToDoubleFunction<double[]> tilted = x -> (5 * x[0] * x[0] + 6 * x[0] * x[1] + 5 * x[1] * x[1]) / 2;
        double[][] t = Curvature.curvature(tilted, new double[] {1, -2}, 0x1p-4);
        need(t[0][0] == 5 && t[0][1] == 3 && t[1][0] == 3 && t[1][1] == 5, "the tilted bowl's table");
        double[] ok = {1, 0}, bad = {1, 0};
        for (int k = 0; k < 60; k++) {
            double[] g = Gradient.gradient(tilted, ok, 0x1p-4), gb = Gradient.gradient(tilted, bad, 0x1p-4);
            ok = new double[] {ok[0] - 0.24 * g[0], ok[1] - 0.24 * g[1]};
            bad = new double[] {bad[0] - 0.26 * gb[0], bad[1] - 0.26 * gb[1]};
        }
        need(norm(ok) <= Math.pow(0.92, 60) * (1 + 1e-9), "0.24 < 2/8 did not shrink");
        // start (1,0) has 1/sqrt2 along the sharp direction (1,1)/sqrt2: 1.08^60 / sqrt2 of it remains
        need(norm(bad) >= Math.pow(1.08, 60) / Math.sqrt(2) * (1 - 1e-9), "0.26 > 2/8 did not grow");

        // 6. cost
        for (int n = 1; n <= 6; n++) {
            long[] calls = {0};
            ToDoubleFunction<double[]> counted = x -> {
                calls[0]++;
                return x[0];
            };
            double[][] h = Curvature.curvature(counted, new double[n], 0x1p-4);
            need(calls[0] == 4L * n * n, "calls of f are not 4 n^2");
            need(h.length == n && h[0].length == n, "the table is not n by n");
        }

        // 7. where it breaks
        for (int ci = -16; ci <= 0; ci++) {
            double c = ci / 4.0;
            for (int ei = 1; ei <= 64; ei++) need(Curvature.shrink(c, ei / 16.0) >= 1, "c <= 0 came closer");
        }
        ToDoubleFunction<double[]> sq = x -> x[0] * x[0];
        need(Curvature.curvature(sq, new double[] {1}, 0x1p-60)[0][0] == 0, "a vanished nudge saw a bend");
        need(Curvature.curvature(sq, new double[] {1}, 0x1p-4)[0][0] == 2, "x^2 bends 2");

        // 8. the worked numbers
        ToDoubleFunction<double[]> four = x -> 4 * (x[0] - 3) * (x[0] - 3);
        double c8 = Curvature.curvature(four, new double[] {5}, 0x1p-4)[0][0];
        need(c8 == 8 && 2 / c8 == 0.25, "4 (x - 3)^2 bends 8, limit 0.25");
        double s1 = Curvature.shrink(c8, 0.1), s3 = Curvature.shrink(c8, 0.3);
        need(Math.abs(s1 - 0.2) <= 4 * U, "step 0.1 shrinks to 0.2");
        need(Math.abs(s3 - 1.4) <= 4 * U * 2, "step 0.3 grows to 1.4");
        double x5 = 5 - 0.1 * 8 * (5 - 3);
        need(Math.abs(Math.abs(x5 - 3) - s1 * 2) <= 8 * U, "one step from 5 lands 0.4 from 3");

        System.out.println("OK B-curvature checks=" + checks);
        if (show) {
            System.out.println("shrink(8, 0.1) = " + s1 + ", shrink(8, 0.3) = " + s3);
            System.out.println("after 60 steps: 0.24 -> " + norm(ok) + ", 0.26 -> " + norm(bad));
        }
    }
}
