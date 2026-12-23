// V1 · 2026-12-23 15:17 CST
import atlas.GradientDescent;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Referee for B-gradient-descent. The second models: hand slopes, the distance law
 * d_k = |1 - eta c|^k d_0 of a parabola worked by repeated multiplication, and a bound on how
 * much a small step can go wrong. Every bound was derived before the first run.
 *  1. step is x - eta g, exactly, for dyadic values;
 *  2. on c (x - m)^2 / 2 with dyadic c and eta, k <= 6 steps leave the distance |1 - eta c|^k d_0
 *     (h = 2^-4: the central difference of a parabola has no formula error), within a rounding
 *     bound carried along the walk: each value of f within 6u of itself, so the slope is off by at
 *     most 6u (f(x+h) + f(x-h)) / 2h + u |s|, the update adds 2u (|x| + eta |s|), and earlier errors
 *     are multiplied by |1 - eta c|; and exact for the first step from 3;
 *  3. a small step goes down: on sin(x0) exp(x1/2) + x2^2 with |x| <= 2 every second derivative
 *     table has row sums at most 4.1, so a step of 0.01 lowers f by at least
 *     0.01 |g|^2 (1 - 0.0205) > 0 wherever |g| >= 0.1;
 *  4. breaks: on a parabola f rises every step when eta > 2/c and falls every step when eta < 2/c;
 *     too large a step, taken with the hand slope 8 (x - 3), runs to infinity or NaN with no
 *     exception (overflow raises nothing); with a measured slope and a fixed nudge h the walk instead
 *     stalls far out, once x + h rounds to x and the measured slope reads 0;
 *  5. a flat spot need not be lowest: started on the top of -x^2 or the saddle x0^2 - x1^2 the walk
 *     stays put, though lower points sit next to it;
 *  6. goodStep is 1 / c and one such step lands on the bottom; c <= 0 is refused;
 *  7. cost: each step is one gradient, exactly 2n calls of f;
 *  8. the worked numbers on 4 (x - 3)^2 from 0: slope -24, 2.4 after one step of 0.1, distance
 *     about 0.0000003 after ten (within 1e-12 of 3 * 0.2^10), about 87 after ten steps of 0.3
 *     (within 1e-9 of 3 * 1.4^10); the bounds cover one rounding per step, amplified at most 1.4^10.
 */
public class BkGradientDescent {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-gradient-descent " + why);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. one step
        for (int trial = 0; trial < 5000; trial++) {
            int n = 1 + r.nextInt(5);
            double[] x = new double[n], g = new double[n];
            for (int i = 0; i < n; i++) {
                x[i] = (r.nextInt(201) - 100) / 8.0;
                g[i] = (r.nextInt(201) - 100) / 16.0;
            }
            double eta = (1 + r.nextInt(64)) / 64.0;
            double[] next = GradientDescent.step(x, g, eta);
            for (int i = 0; i < n; i++) need(next[i] == x[i] - eta * g[i], "step is not x - eta g");
            need(next != x, "step changed x in place");
        }

        // 2 and 4 (parabola). the distance law, rising and falling
        for (int ci = 1; ci <= 32; ci++) {
            double c = ci / 4.0;
            ToDoubleFunction<double[]> bowl = v -> c * (v[0] - 1) * (v[0] - 1) / 2;
            for (int ei = 1; ei <= 32; ei++) {
                double eta = ei / 16.0, factor = Math.abs(1 - eta * c);
                double expected = 2, slack = 0, h = 0x1p-4;   // start at x0 = 3, two from the bottom at 1
                for (int k = 1; k <= 6; k++) {
                    double d = expected + slack, sl = c * d;
                    double fUp = c * (d + h) * (d + h) / 2, slopeErr = 6 * U * 2 * fUp / (2 * h) + U * sl;
                    slack = factor * slack + eta * slopeErr + 2 * U * (1 + d + eta * sl);
                    expected *= factor;
                    double[] x = GradientDescent.gradientDescent(bowl, new double[] {3}, eta, k, h);
                    double tol = (slack + k * U * expected) * (1 + 1e-9);
                    need(Math.abs(Math.abs(x[0] - 1) - expected) <= tol,
                            "the distance after k steps is not |1 - eta c|^k d0");
                    if (k == 1) need(Math.abs(x[0] - 1) == expected, "the first step is not exact");
                }
                double[] x = {3};
                double f = bowl.applyAsDouble(x);
                for (int k = 0; k < 6; k++) {
                    x = GradientDescent.gradientDescent(bowl, x, eta, 1, 0x1p-4);
                    double f2 = bowl.applyAsDouble(x);
                    if (eta > 2 / c) need(f2 > f, "a step over 2/c did not raise f");
                    if (eta < 2 / c) need(f2 < f || f2 == 0, "a step under 2/c did not lower f");
                    f = f2;
                }
            }
        }

        // 3. a small step goes down
        ToDoubleFunction<double[]> wave = v -> Math.sin(v[0]) * Math.exp(v[1] / 2) + v[2] * v[2];
        int lowered = 0;
        for (int trial = 0; trial < 3000; trial++) {
            double[] x = new double[3];
            for (int i = 0; i < 3; i++) x[i] = (r.nextDouble() - 0.5) * 3.9;
            double gx = Math.cos(x[0]) * Math.exp(x[1] / 2), gy = Math.sin(x[0]) * Math.exp(x[1] / 2) / 2;
            double gg = gx * gx + gy * gy + 4 * x[2] * x[2];
            if (gg < 0.01) continue;
            double[] next = GradientDescent.gradientDescent(wave, x, 0.01, 1, 0x1p-17);
            need(wave.applyAsDouble(x) - wave.applyAsDouble(next) >= 0.01 * gg * (1 - 0.0205) * (1 - 1e-6),
                    "a small step did not go down by the derived amount");
            lowered++;
        }
        need(lowered > 2000, "too few points tried");

        // 4. too large a step runs away without a word
        ToDoubleFunction<double[]> four = v -> 4 * (v[0] - 3) * (v[0] - 3);
        need(Double.MAX_VALUE * 2 == Double.POSITIVE_INFINITY, "overflow gives infinity");
        boolean thrown = false;
        double[] away = {0};
        try {
            for (int k = 0; k < 3000; k++) away = GradientDescent.step(away, new double[] {8 * (away[0] - 3)}, 0.3);
        } catch (RuntimeException e) {
            thrown = true;
        }
        need(!thrown && !Double.isFinite(away[0]), "a runaway walk did not end in infinity or NaN quietly");
        double[] stalled = GradientDescent.gradientDescent(four, new double[] {0}, 0.3, 3000, 0x1p-4);
        need(Double.isFinite(stalled[0]) && stalled[0] + 0x1p-4 == stalled[0]
                && Math.abs(stalled[0]) >= 0x1p48, "with a fixed nudge the runaway should stall where x + h == x");

        // 5. flat spots
        ToDoubleFunction<double[]> top = v -> -v[0] * v[0];
        ToDoubleFunction<double[]> saddle = v -> v[0] * v[0] - v[1] * v[1];
        need(GradientDescent.gradientDescent(top, new double[] {0}, 0.1, 50, 0x1p-4)[0] == 0
                && top.applyAsDouble(new double[] {0.5}) < 0, "the top of -x^2 is not a trap");
        double[] s = GradientDescent.gradientDescent(saddle, new double[] {0, 0}, 0.1, 50, 0x1p-4);
        need(s[0] == 0 && s[1] == 0 && saddle.applyAsDouble(new double[] {0, 1}) < 0, "the saddle is not a trap");

        // 6. the good step
        for (int ci = 1; ci <= 64; ci++) {
            double c = ci / 8.0;
            ToDoubleFunction<double[]> bowl = v -> c * (v[0] + 2) * (v[0] + 2) / 2;
            double eta = GradientDescent.goodStep(bowl, 1, 0x1p-4);
            need(eta == 1 / c, "goodStep is not 1 / c");
            if (Integer.bitCount(ci) == 1) {
                need(GradientDescent.gradientDescent(bowl, new double[] {1}, eta, 1, 0x1p-4)[0] == -2,
                        "one good step did not land on the bottom");
            }
        }
        int refused = 0;
        for (ToDoubleFunction<double[]> f : java.util.List.<ToDoubleFunction<double[]>>of(top, v -> 3 * v[0])) {
            try {
                GradientDescent.goodStep(f, 1, 0x1p-4);
            } catch (IllegalArgumentException e) {
                refused++;
            }
        }
        need(refused == 2, "a top or a straight line got a good step");

        // 7. cost
        for (int n = 1; n <= 6; n++) {
            long[] calls = {0};
            ToDoubleFunction<double[]> counted = v -> {
                calls[0]++;
                return v[0];
            };
            GradientDescent.gradientDescent(counted, new double[n], 0.1, 7, 0x1p-4);
            need(calls[0] == 2L * n * 7, "a step is not one gradient of 2n calls");
        }

        // 8. the worked numbers
        need(GradientDescent.gradientDescent(four, new double[] {0}, 0.1, 0, 0x1p-4)[0] == 0, "zero steps move");
        double slope0 = -24;
        need(4 * ((0x1p-4) - 3) * ((0x1p-4) - 3) - 4 * (-(0x1p-4) - 3) * (-(0x1p-4) - 3) == slope0 * 2 * 0x1p-4,
                "the slope at 0 is -24");
        double one = GradientDescent.gradientDescent(four, new double[] {0}, 0.1, 1, 0x1p-4)[0];
        need(Math.abs(one - 2.4) <= 8 * U * 2.4, "one step of 0.1 lands at 2.4");
        double d10 = Math.abs(GradientDescent.gradientDescent(four, new double[] {0}, 0.1, 10, 0x1p-4)[0] - 3);
        need(Math.abs(d10 - 3 * Math.pow(0.2, 10)) <= 1e-12 && Math.abs(d10 - 0.0000003) < 0.00000005,
                "ten steps of 0.1 leave about 0.0000003");
        double d30 = Math.abs(GradientDescent.gradientDescent(four, new double[] {0}, 0.3, 10, 0x1p-4)[0] - 3);
        need(Math.abs(d30 - 3 * Math.pow(1.4, 10)) <= 1e-9 && Math.round(d30) == 87, "ten steps of 0.3 leave about 87");

        System.out.println("OK B-gradient-descent checks=" + checks);
        if (args.length > 0) System.out.println("one step " + one + ", ten of 0.1: " + d10 + ", ten of 0.3: " + d30);
    }
}
