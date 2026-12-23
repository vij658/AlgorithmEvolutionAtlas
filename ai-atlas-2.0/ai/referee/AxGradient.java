// V1 · 2026-12-23 14:23 CST
import atlas.Gradient;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Referee for A-gradient. Every bound was derived before the first run.
 * P(x) = x0^3 + 2 x0 x1 + x1^2 x2 - x2^4 / 4, gradient (3x0^2 + 2x1, 2x0 + 2x1x2, x1^2 - x2^3),
 * whole-number points in [-3, 3]; all these sums are exact in doubles.
 *  1. the measured slopes with h = 2^-8 are exactly the true ones plus (h^2, 0, -x2 h^2), as
 *     expanding (x + h)^3 and (x + h)^4 says they must be;
 *  2. the error of the guess is exactly the second, third and fourth order terms of P;
 *  3. it is at most 28 |d|^2 (half the largest row sum of P's second derivatives for |x| <= 4),
 *     so error / |d| goes to 0; a gradient off by 1 in one place keeps error / |d| above 1/2;
 *  4. steepest: g·u = |g| (1 - |u - v|^2 / 2) for unit u and v = g / |g|, within 64 * 2^-53 |g|;
 *     and with t = 2^-20 the function itself gains most along v (falls most along -v) over every
 *     random u whose slope g·u is at least 100 t short (the other terms are at most 28 t^2);
 *  5. on sin(x0) exp(x1/2) + x2^2 the measured slopes are within h^2 M3 / 6 + 16 * 2^-53 F / h of
 *     the hand-derived ones (M3 = 3 bounds the third derivatives, F = 7 the values, h = 2^-17);
 *  6. at the kink of |x| every slope g leaves an error at least as large as the step;
 *  7. the worked example: x1^2 + 3 x2^2 at (1,1);  8. wrong lengths are refused.
 */
public class AxGradient {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-gradient " + why);
            System.exit(1);
        }
    }

    static double p(double[] x) {
        return x[0] * x[0] * x[0] + 2 * x[0] * x[1] + x[1] * x[1] * x[2] - x[2] * x[2] * x[2] * x[2] / 4;
    }

    static double[] slopesOfP(double[] x) {
        return new double[] {3 * x[0] * x[0] + 2 * x[1], 2 * x[0] + 2 * x[1] * x[2],
                x[1] * x[1] - x[2] * x[2] * x[2]};
    }

    /** P(x+d) - P(x) - g·d expanded by hand: the second, third and fourth order terms. */
    static double restOfP(double[] x, double[] d) {
        double two = 3 * x[0] * d[0] * d[0] + 2 * d[0] * d[1] + x[2] * d[1] * d[1]
                + 2 * x[1] * d[1] * d[2] - 1.5 * x[2] * x[2] * d[2] * d[2];
        double three = d[0] * d[0] * d[0] + d[1] * d[1] * d[2] - x[2] * d[2] * d[2] * d[2];
        return two + three - d[2] * d[2] * d[2] * d[2] / 4;
    }

    static double length(double[] v) {
        double s = 0;
        for (double a : v) s += a * a;
        return Math.sqrt(s);
    }

    static double dot(double[] a, double[] b) {
        double s = 0;
        for (int i = 0; i < a.length; i++) s += a[i] * b[i];
        return s;
    }

    public static void main(String[] args) {
        ToDoubleFunction<double[]> f = AxGradient::p;
        double h = 0x1p-8;
        for (int a = -3; a <= 3; a++) {
            for (int b = -3; b <= 3; b++) {
                for (int c = -3; c <= 3; c++) {
                    double[] x = {a, b, c}, g = slopesOfP(x);
                    double[] measured = Gradient.gradient(f, x, h);
                    need(measured[0] == g[0] + h * h, "slope 0 is not true + h^2");
                    need(measured[1] == g[1], "slope 1 is not exact");
                    need(measured[2] == g[2] - x[2] * h * h, "slope 2 is not true - x2 h^2");
                    for (int k = 1; k <= 9; k++) {
                        double t = Math.scalb(1.0, -k);
                        double[] d = {t * 2, -t, t};
                        double error = Gradient.linearError(f, x, g, d);
                        need(error == restOfP(x, d), "the error is not the higher order terms");
                        need(Math.abs(error) <= 28 * dot(d, d), "the error passes 28 |d|^2");
                        if (k >= 6) {
                            double[] bad = {g[0] + 1, g[1], g[2]}, along = {t, 0, 0};
                            need(Math.abs(Gradient.linearError(f, x, bad, along)) >= 0.5 * t,
                                    "a gradient off by one still looks good");
                        }
                    }
                }
            }
        }

        Random r = new Random(2026L);
        double[][] points = {{1, 2, -1}, {-2, 1, 3}, {0, -3, 2}, {3, 0, 1}, {1, 1, 0}};
        double t = 0x1p-20;
        for (double[] x : points) {
            double[] g = slopesOfP(x), v = new double[3];
            double size = length(g);
            need(size > 0, "no slope at a chosen point");
            for (int i = 0; i < 3; i++) v[i] = g[i] / size;
            double[] up = new double[3], down = new double[3];
            for (int i = 0; i < 3; i++) {
                up[i] = x[i] + t * v[i];
                down[i] = x[i] - t * v[i];
            }
            double best = p(up) - p(x), worst = p(down) - p(x);
            int tried = 0;
            for (int trial = 0; trial < 4000; trial++) {
                double[] u = {r.nextGaussian(), r.nextGaussian(), r.nextGaussian()};
                double n = length(u);
                for (int i = 0; i < 3; i++) u[i] /= n;
                double gap = 0;
                for (int i = 0; i < 3; i++) gap += (u[i] - v[i]) * (u[i] - v[i]);
                need(Math.abs(dot(g, u) - size * (1 - gap / 2)) <= 64 * U * size, "the identity for g·u");
                double[] w = new double[3];
                for (int i = 0; i < 3; i++) w[i] = x[i] + t * u[i];
                double gain = p(w) - p(x);
                if (size - dot(g, u) > 100 * t) {
                    need(best > gain, "another direction rises faster than the gradient");
                    tried++;
                }
                if (size + dot(g, u) > 100 * t) need(worst < gain, "another direction falls faster");
            }
            need(tried > 3900, "too few directions were tested");
        }

        ToDoubleFunction<double[]> wave = x -> Math.sin(x[0]) * Math.exp(x[1] / 2) + x[2] * x[2];
        double small = 0x1p-17, tolerance = small * small * 3 / 6 + 16 * U * 7 / small;
        for (int trial = 0; trial < 500; trial++) {
            double[] x = new double[3];
            for (int i = 0; i < 3; i++) x[i] = (r.nextInt(33) - 16) / 8.0;
            double[] measured = Gradient.gradient(wave, x, small);
            double[] true_ = {Math.cos(x[0]) * Math.exp(x[1] / 2), Math.sin(x[0]) * Math.exp(x[1] / 2) / 2,
                    2 * x[2]};
            for (int i = 0; i < 3; i++) {
                need(Math.abs(measured[i] - true_[i]) <= tolerance, "slope of the wave past its bound");
            }
        }

        ToDoubleFunction<double[]> kink = x -> Math.abs(x[0]);
        double[] zero = {0};
        for (double g : new double[] {-1, -0.5, 0, 0.5, 1}) {
            for (int k = 1; k <= 30; k++) {
                double step = Math.scalb(1.0, -k);
                double right = Math.abs(Gradient.linearError(kink, zero, new double[] {g}, new double[] {step}));
                double left = Math.abs(Gradient.linearError(kink, zero, new double[] {g}, new double[] {-step}));
                need(Math.max(right, left) >= step, "a slope fits both sides of the kink");
            }
        }

        ToDoubleFunction<double[]> bowl = x -> x[0] * x[0] + 3 * x[1] * x[1];
        double[] at = {1, 1}, slope = {2, 6}, d = {0.01, 0.01};
        need(Gradient.gradient(bowl, at, 0x1p-10)[0] == 2 && Gradient.gradient(bowl, at, 0x1p-10)[1] == 6,
                "slopes of x1^2 + 3 x2^2 at (1,1)");
        need(bowl.applyAsDouble(at) == 4 && Math.abs(slope[0] * d[0] + slope[1] * d[1] - 0.08) <= 1e-15,
                "the promised rise is 0.08");
        need(Math.abs(bowl.applyAsDouble(new double[] {1.01, 1.01}) - 4.0804) <= 1e-12, "the true value");
        need(Math.abs(Gradient.linearError(bowl, at, slope, d) - 0.0004) <= 1e-12, "the error is 0.0004");
        double whole = Gradient.linearError(bowl, at, slope, new double[] {0x1p-7, 0x1p-7});
        double half = Gradient.linearError(bowl, at, slope, new double[] {0x1p-8, 0x1p-8});
        need(half == whole / 4 && whole > 0, "halving the step does not quarter the error");

        boolean refused = false;
        try {
            Gradient.linearError(bowl, at, slope, new double[] {1});
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "a step of the wrong length was accepted");

        System.out.println("OK A-gradient checks=" + checks);
    }
}
