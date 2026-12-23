// V1 · 2026-12-23 15:13 CST
import atlas.FiniteDifferences;
import atlas.FloatPrecision;
import atlas.Gradient;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Referee for B-finite-differences. The second models: cubics whose central difference is known
 * exactly (f' + h^2 f'''/6), hand-derived slopes, and Math.nextUp for the gap at 1.
 * Every bound was derived before the first run.
 *  1. the gap u at 1 is nextUp(1) - 1 = 2^-52, and the nudge is its cube root, about 0.000006;
 *  2. on a x^3 + b x^2 + c x + d (whole numbers, whole-number x, h = 2^-k for k = 1..10) the
 *     measured slope is exactly f' + a h^2: the error is the h^2 f'''/6 of the Logic; a one-sided
 *     difference (a broken variant) misses it by b h + ..., so it fails the same test;
 *  3. on sin(x) at |cos x| >= 0.1, the slope at the cube-root nudge is within h^2/6 + 4u/h of cos x,
 *     and better than at a nudge 100 times larger, whose formula error alone is 10^4 h^2 |cos x|/6
 *     minus its rounding 4u/(100 h);
 *  4. the worked numbers for x^3 at 1: nudges 0.001, 1e-13 and 1e-17 give 3.000001, 2.99927 and 0;
 *  5. the check itself: right slopes of a wavy function give a gap within the derived bound
 *     (1.1e-9: (2 nudge)^2 M3/6 + 16 u F/(2 nudge), M3 = 3, F = 7), a slope off by 1e-6 is caught
 *     (gap at least 1e-6 / 4 minus that bound); x of size 10^6 on x0^2 still passes within 1e-10;
 *  6. cost: exactly 2n calls of f for n = 1..8; wrong lengths are refused;
 *  7. breaks: x + h == x reads 0; a kink within h reads 1/2 for a slope of 1; a constant 10^16
 *     swamps the change (at x = 0, 1e16 +- h rounds to 1e16, whose gap is 2) and the gap reads 1.
 */
public class BkFiniteDifferences {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-finite-differences " + why);
            System.exit(1);
        }
    }

    static double slope(ToDoubleFunction<double[]> f, double x, double h) {
        return Gradient.gradient(f, new double[] {x}, h)[0];
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;

        // 1. the gap and the nudge
        double gap = Math.nextUp(1.0) - 1.0;
        need(gap == 0x1p-52 && FloatPrecision.floatPrecision(1.0) == gap, "the gap at 1 is 2^-52");
        double nudge = FiniteDifferences.nudge();
        need(Math.abs(nudge * nudge * nudge - gap) <= 4 * U * gap, "the nudge is the cube root of the gap");
        need(Math.abs(nudge - 0.000006) < 0.0000005 && Math.abs(nudge - 6.055454452393348e-06) <= 1e-9,
                "the nudge is about 0.000006");

        // 2. exact error of the central difference on cubics; the one-sided variant fails
        int oneSidedMissed = 0, tried = 0;
        for (int a = -2; a <= 2; a++) {
            for (int b = -2; b <= 2; b++) {
                for (int c = -2; c <= 2; c++) {
                    final int fa = a, fb = b, fc = c;
                    ToDoubleFunction<double[]> f = v -> fa * v[0] * v[0] * v[0] + fb * v[0] * v[0] + fc * v[0] + 1;
                    for (int x = -3; x <= 3; x++) {
                        for (int k = 1; k <= 10; k++) {
                            double h = Math.scalb(1.0, -k), want = 3.0 * a * x * x + 2.0 * b * x + c + a * h * h;
                            need(slope(f, x, h) == want, "central difference is not f' + h^2 f'''/6");
                            double[] at = {x}, up = {x + h};
                            double forward = (f.applyAsDouble(up) - f.applyAsDouble(at)) / h;
                            if (3 * a * x + b != 0) {
                                tried++;
                                if (forward != want) oneSidedMissed++;
                            }
                        }
                    }
                }
            }
        }
        need(tried > 1000 && oneSidedMissed == tried, "the one-sided variant passed the exact test");

        // 3. the cube-root nudge against a nudge 100 times larger, on sin
        ToDoubleFunction<double[]> sin = v -> Math.sin(v[0]);
        Random r = new Random(12345L);
        int compared = 0;
        for (int trial = 0; trial < 2000; trial++) {
            double x = (r.nextDouble() - 0.5) * 2;   // |x| <= 1, so size 1 and the nudge is unscaled
            if (Math.abs(Math.cos(x)) < 0.1) continue;
            double e1 = Math.abs(slope(sin, x, nudge) - Math.cos(x));
            double e100 = Math.abs(slope(sin, x, 100 * nudge) - Math.cos(x));
            need(e1 <= nudge * nudge / 6 + 4 * U / nudge, "the slope at the nudge passed its bound");
            double floor = 1e4 * nudge * nudge * Math.abs(Math.cos(x)) / 6 * (1 - 1e4 * nudge * nudge)
                    - 4 * U / (100 * nudge);
            need(e100 >= floor && e1 < e100, "a nudge 100 times larger was as good");
            compared++;
        }
        need(compared > 1500, "too few points compared");

        // 4. the worked numbers
        ToDoubleFunction<double[]> cube = v -> v[0] * v[0] * v[0];
        double s3 = slope(cube, 1, 0.001), s13 = slope(cube, 1, 1e-13), s17 = slope(cube, 1, 1e-17);
        need(Math.abs(s3 - 3.000001) <= 1e-11, "nudge 0.001 gives 3.000001");
        need(Math.abs(s13 - 2.99927) < 0.000005 && Math.abs(s13 - 2.9992675010248604) <= 1e-12,
                "nudge 1e-13 gives 2.99927");
        need(1 + 1e-17 == 1 && s17 == 0, "nudge 1e-17 gives 0");
        need(Math.abs(s13 - 3) > 1e3 * 1e-26, "at 1e-13 the miss is not the formula's");

        // 5. the check itself
        ToDoubleFunction<double[]> wave = v -> Math.sin(v[0]) * Math.exp(v[1] / 2) + v[2] * v[2];
        double bound = 4 * nudge * nudge * 3 / 6 + 16 * U * 7 / (2 * nudge);
        need(bound < 2.2e-9, "the derived bound");
        int caught = 0;
        for (int trial = 0; trial < 500; trial++) {
            double[] x = new double[3];
            for (int i = 0; i < 3; i++) x[i] = (r.nextInt(33) - 16) / 8.0;
            x[2] = trial % 2 == 0 ? 2 : -2;   // the size is then exactly 2, so h = 2 nudge
            double[] hand = {Math.cos(x[0]) * Math.exp(x[1] / 2), Math.sin(x[0]) * Math.exp(x[1] / 2) / 2, 2 * x[2]};
            need(FiniteDifferences.finiteDifferences(wave, x, hand) <= bound, "right slopes reported a gap");
            double[] wrong = hand.clone();
            wrong[trial % 3] += 1e-6;
            if (FiniteDifferences.finiteDifferences(wave, x, wrong) >= 1e-6 / 4 - bound) caught++;
        }
        need(caught == 500, "a slope off by 1e-6 slipped through");
        ToDoubleFunction<double[]> square = v -> v[0] * v[0];
        for (double big : new double[] {1e6, -3.7e6, 123456.789}) {
            need(FiniteDifferences.finiteDifferences(square, new double[] {big}, new double[] {2 * big}) <= 1e-10,
                    "a large x failed with a scaled nudge");
        }

        // 6. cost and lengths
        for (int n = 1; n <= 8; n++) {
            long[] calls = {0};
            ToDoubleFunction<double[]> counted = v -> {
                calls[0]++;
                return v[0];
            };
            FiniteDifferences.finiteDifferences(counted, new double[n], new double[n]);
            need(calls[0] == 2L * n, "calls of f are not 2n");
        }
        boolean refused = false;
        try {
            FiniteDifferences.finiteDifferences(square, new double[] {1, 2}, new double[] {1});
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "slopes of the wrong length were accepted");

        // 7. where it breaks
        ToDoubleFunction<double[]> kink = v -> Math.abs(v[0]);
        need(slope(kink, 0x1p-21, 0x1p-20) == 0.5, "a kink within h should read 1/2");
        ToDoubleFunction<double[]> swamped = v -> 1e16 + v[0];
        need(FiniteDifferences.finiteDifferences(swamped, new double[] {0}, new double[] {1}) == 1,
                "a constant of 1e16 should swamp the change");

        System.out.println("OK B-finite-differences checks=" + checks);
        if (show) {
            System.out.println("nudge = " + nudge + "; x^3 at 1: " + s3 + ", " + s13 + ", " + s17);
            System.out.println("bound for the wave = " + bound);
        }
    }
}
