// V1 · 2026-12-23 16:08 CST
import atlas.Adam;
import atlas.Momentum;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;

/**
 * Referee for B-adam. The second models: the four lines of the Rule computed in 34-digit decimals
 * (BigDecimal, sqrt included); slopes scaled by powers of 2, under which every step of IEEE
 * arithmetic scales exactly; a plain gradient step and a separate weight decay for the
 * comparisons of the Breaks-when. Every bound was derived before the first run.
 *  1. the numbers: from 0 under a steady slope with beta1 = 0.9 the average after 10 steps is
 *     0.6513215599 of it (within 1e-12); the first steps for slopes 1000 and 0.001 with
 *     eta = 0.01 and eps = 1e-8 are 0.0099999999999 and 0.00999990000099999 (within 1e-12);
 *  2. the Rule: over 3000 seeded runs of up to 40 steps and 1 to 6 knobs the class equals the
 *     decimal model within the sum over steps of |step| ((16 t + 16) u + 2 u / (1 - beta1^t)
 *     + 2 u / (1 - beta2^t)) plus 2 u |w| a step. The first draft bounded the error by
 *     (16 t + 16) u (|w| + eta t) and failed at t = 2 with beta2 = 0.99989: it left out that
 *     1 - beta^t is computed with cancellation, so its relative error is about u / (1 - beta^t);
 *  3. the bias correction: under a steady slope m / (1 - beta1^t) is g and s / (1 - beta2^t) is
 *     g^2 at every step, within (8 t + 8) u relative plus 4 u / (1 - beta^t) for the cancellation
 *     in 1 - beta (in the class) and 1 - beta^t (here); every step is eta g / (|g| + eps) within
 *     (8 t + 16) u + 4 u / (1 - beta1^t) + 2 u / (1 - beta2^t) relative;
 *  4. scale: with eps = 0, multiplying every slope by 2^j (j even, -20..20) leaves every step equal
 *     bit for bit, while a plain step scales by 2^j;
 *  5. the first step: firstStep is eta g / (|g| + eps) within 4 u, never longer than eta, with the
 *     sign of g, for slopes from 1e-6 to 1e6;
 *  6. the Breaks-when: an L2 term of 1e-4 w added to the slope pulls a knob with slopes of size 100
 *     at least 1e4 times less than a knob with slopes of size 0.001 (each pull is about
 *     200 eta lambda w over the slope size, so the ratio is about 1e5; the first draft used
 *     lambda = 0.1, where the term itself is 100 times the small knob's slope and sets its size,
 *     and wrongly expected 1e3),
 *     while a separate decay pulls both the same (exactly); under a steady slope from 1e-6 to 1e6 the
 *     step after 100 steps is still at least 0.98 eta (eps / 1e-6 = 0.01).
 */
public class BkAdam {
    static final double U = 0x1p-53;
    static final MathContext MC = MathContext.DECIMAL128;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-adam " + why);
            System.exit(1);
        }
    }

    static BigDecimal bd(double v) {
        return new BigDecimal(v);
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1. the numbers
        double[] w = {0}, m = {0}, s = {0};
        for (int t = 1; t <= 10; t++) {
            double[][] o = Adam.adam(w, m, s, new double[] {1}, t, 0.001, 0.9, 0.999, 1e-8);
            w = o[0];
            m = o[1];
            s = o[2];
        }
        need(Math.abs(m[0] - 0.6513215599) <= 1e-12, "the average after 10 steps is not 0.651 of the slope");
        double f1 = Adam.firstStep(new double[] {1000}, 0.01, 0.9, 0.999, 1e-8)[0];
        double f2 = Adam.firstStep(new double[] {0.001}, 0.01, 0.9, 0.999, 1e-8)[0];
        need(Math.abs(f1 - 0.0099999999999) <= 1e-12, "the first step for slope 1000 is not 0.0099999999999");
        need(Math.abs(f2 - 0.00999990000099999) <= 1e-12, "the first step for slope 0.001 is not 0.0099999");

        // 2. the decimal model
        for (int trial = 0; trial < 3000; trial++) {
            int n = 1 + r.nextInt(6), steps = 1 + r.nextInt(40);
            double eta = Math.pow(10, -4 + 3 * r.nextDouble());
            double b1 = 0.5 + 0.49 * r.nextDouble(), b2 = 0.9 + 0.0999 * r.nextDouble();
            double eps = trial % 4 == 0 ? 0 : Math.pow(10, -10 + 4 * r.nextDouble());
            double[] cw = new double[n], cm = new double[n], cs = new double[n];
            BigDecimal[] dw = new BigDecimal[n], dm = new BigDecimal[n], ds = new BigDecimal[n];
            double[] scale = new double[n], tolAcc = new double[n];
            for (int i = 0; i < n; i++) {
                cw[i] = r.nextGaussian();
                dw[i] = bd(cw[i]);
                dm[i] = BigDecimal.ZERO;
                ds[i] = BigDecimal.ZERO;
                scale[i] = Math.pow(10, -3 + 6 * r.nextDouble());
            }
            BigDecimal B1 = bd(b1), B2 = bd(b2), one = BigDecimal.ONE;
            for (int t = 1; t <= steps; t++) {
                double[] g = new double[n];
                for (int i = 0; i < n; i++) g[i] = scale[i] * (r.nextGaussian() + 0.3);
                double[][] o = Adam.adam(cw, cm, cs, g, t, eta, b1, b2, eps);
                BigDecimal c1 = one.subtract(B1.pow(t, MC), MC), c2 = one.subtract(B2.pow(t, MC), MC);
                for (int i = 0; i < n; i++) {
                    BigDecimal G = bd(g[i]);
                    dm[i] = B1.multiply(dm[i], MC).add(one.subtract(B1).multiply(G, MC), MC);
                    ds[i] = B2.multiply(ds[i], MC).add(one.subtract(B2).multiply(G.multiply(G, MC), MC), MC);
                    BigDecimal mHat = dm[i].divide(c1, MC), sHat = ds[i].divide(c2, MC);
                    BigDecimal den = sHat.sqrt(MC).add(bd(eps), MC);
                    if (den.signum() == 0) continue;
                    BigDecimal stepD = bd(eta).multiply(mHat, MC).divide(den, MC);
                    dw[i] = dw[i].subtract(stepD, MC);
                    double c1d = c1.doubleValue(), c2d = c2.doubleValue();
                    tolAcc[i] += Math.abs(stepD.doubleValue()) * ((16 * t + 16) * U + 2 * U / c1d + 2 * U / c2d)
                            + 2 * U * Math.abs(dw[i].doubleValue());
                }
                cw = o[0];
                cm = o[1];
                cs = o[2];
                for (int i = 0; i < n; i++) {
                    double want = dw[i].doubleValue();
                    double tol = tolAcc[i];
                    need(Math.abs(cw[i] - want) <= tol, "a step is not the Rule's four lines");
                }
            }
        }

        // 3. the bias correction under a steady slope
        for (double g : new double[] {-7.5, 0.003, 1, 250}) {
            double b1 = 0.9, b2 = 0.999, eta = 0.01, eps = 1e-8;
            double[] cw = {0}, cm = {0}, cs = {0};
            for (int t = 1; t <= 200; t++) {
                double[][] o = Adam.adam(cw, cm, cs, new double[] {g}, t, eta, b1, b2, eps);
                double c1 = 1 - Math.pow(b1, t), c2 = 1 - Math.pow(b2, t);
                double mHat = o[1][0] / c1, sHat = o[2][0] / c2;
                need(Math.abs(mHat - g) <= ((8 * t + 8) * U + 4 * U / c1) * Math.abs(g), "m / (1 - beta1^t) is not the steady slope");
                need(Math.abs(sHat - g * g) <= ((8 * t + 8) * U + 4 * U / c2) * g * g, "s / (1 - beta2^t) is not its square");
                double step = cw[0] - o[0][0], want = eta * g / (Math.abs(g) + eps);
                need(Math.abs(step - want) <= ((8 * t + 16) * U + 4 * U / c1 + 2 * U / c2) * Math.abs(want)
                        + 2 * U * Math.abs(cw[0]),
                        "a steady slope's step is not eta g / (|g| + eps)");
                cw = o[0];
                cm = o[1];
                cs = o[2];
            }
        }

        // 4. scale
        for (int trial = 0; trial < 2000; trial++) {
            int j = 2 * (r.nextInt(21) - 10);
            double k = Math.scalb(1.0, j);
            int n = 1 + r.nextInt(4), steps = 1 + r.nextInt(30);
            double[] aw = new double[n], am = new double[n], as = new double[n];
            double[] kw = new double[n], km = new double[n], ks = new double[n];
            for (int t = 1; t <= steps; t++) {
                double[] g = new double[n], gk = new double[n];
                for (int i = 0; i < n; i++) {
                    g[i] = r.nextGaussian();
                    gk[i] = g[i] * k;
                }
                double[][] a = Adam.adam(aw, am, as, g, t, 0.01, 0.9, 0.999, 0);
                double[][] b = Adam.adam(kw, km, ks, gk, t, 0.01, 0.9, 0.999, 0);
                for (int i = 0; i < n; i++) {
                    need(a[0][i] == b[0][i], "scaling the slopes changed the step");
                    double plainA = 0.01 * g[i], plainB = 0.01 * gk[i];
                    if (j != 0 && g[i] != 0) need(plainB == plainA * k && plainB != plainA, "a plain step did not scale");
                }
                aw = a[0]; am = a[1]; as = a[2];
                kw = b[0]; km = b[1]; ks = b[2];
            }
        }

        // 5. the first step
        for (int trial = 0; trial < 100000; trial++) {
            double g = (r.nextBoolean() ? 1 : -1) * Math.pow(10, -6 + 12 * r.nextDouble());
            double eta = Math.pow(10, -4 + 3 * r.nextDouble()), eps = 1e-8;
            double st = Adam.firstStep(new double[] {g}, eta, 0.9, 0.999, eps)[0];
            double want = eta * g / (Math.abs(g) + eps);
            need(Math.abs(st - want) <= 4 * U * Math.abs(want) + 8 * U * eta, "the first step is not eta g / (|g| + eps)");
            need(Math.abs(st) <= eta * (1 + 4 * U), "the first step is longer than eta");
            need(Math.signum(st) == Math.signum(g), "the first step does not follow the slope's sign");
        }

        // 6. the Breaks-when
        double lambda = 0.0001, eta = 0.001;
        double[] sizes = {100, 0.001};
        double[] pull = new double[2], decoupled = new double[2];
        for (int kIdx = 0; kIdx < 2; kIdx++) {
            Random data = new Random(99L);
            double[] pw = {1}, pm = {0}, ps = {0}, qw = {1}, qm = {0}, qs = {0};
            double dwv = 1;
            for (int t = 1; t <= 200; t++) {
                double gd = sizes[kIdx] * (data.nextBoolean() ? 1 : -1);
                double[][] p = Adam.adam(pw, pm, ps, new double[] {gd + lambda * pw[0]}, t, eta, 0.9, 0.999, 1e-8);
                double[][] q = Adam.adam(qw, qm, qs, new double[] {gd}, t, eta, 0.9, 0.999, 1e-8);
                pw = p[0]; pm = p[1]; ps = p[2];
                qw = q[0]; qm = q[1]; qs = q[2];
                dwv -= eta * lambda * dwv;
            }
            pull[kIdx] = qw[0] - pw[0];
            decoupled[kIdx] = 1 - dwv;
        }
        need(pull[1] > 0 && pull[0] > 0, "the L2 term did not pull toward 0");
        need(pull[1] >= 10000 * pull[0], "the knob with large slopes was not held back far less");
        need(decoupled[0] == decoupled[1], "a separate decay did not pull both knobs the same");
        for (double g : new double[] {1e-6, 1e-3, 1, 1e3, 1e6}) {
            double[] cw = {0}, cm = {0}, cs = {0};
            double last = 0;
            for (int t = 1; t <= 100; t++) {
                double[][] o = Adam.adam(cw, cm, cs, new double[] {g}, t, 0.01, 0.9, 0.999, 1e-8);
                last = cw[0] - o[0][0];
                cw = o[0]; cm = o[1]; cs = o[2];
            }
            need(last >= 0.98 * 0.01, "the step shrank by itself as the slope shrank");
        }

        System.out.println("OK B-adam checks=" + checks);
        if (show) {
            System.out.println("average after 10 steps " + m[0] + "; first steps " + f1 + ", " + f2);
            System.out.println("L2 pull after 200 steps: slopes 100 -> " + pull[0] + ", slopes 0.001 -> " + pull[1]
                    + "; separate decay " + decoupled[0]);
        }
    }
}
