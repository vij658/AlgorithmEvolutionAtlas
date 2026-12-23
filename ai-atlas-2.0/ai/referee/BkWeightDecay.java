// V1 · 2026-12-23 15:47 CST
import atlas.WeightDecay;
import java.util.Random;

/**
 * Referee for B-weight-decay. The second models: the shrink-then-step form written out, the
 * penalised loss's slope written by hand, and quadratic losses whose settled point is known in
 * closed form, (H + lambda I)^-1 H a. Every bound was derived before the first run.
 *  1. the two forms of the Rule agree: w - eta (g + lambda w) equals (1 - eta lambda) w - eta g
 *     exactly when w, g, eta and lambda are whole numbers over powers of two small enough that
 *     nothing rounds, and within 4 u (|w| + eta |g| + eta lambda |w|) for random reals;
 *  2. it is one descent step on L + (lambda / 2) |w|^2: the hand slope of that sum gives the same
 *     step (same tolerance);
 *  3. with no slope from the data, eta = 0.1 and lambda = 0.01, a weight keeps 0.999^1000 = 0.3677
 *     after 1000 steps (within 2000 u of the power), which rounds to 0.37;
 *  4. walk on 2 (w - 2)^2 with lambda = 1 settles at 4 x 2 / (4 + 1) = 1.6 (within 1e-9: 400 steps of
 *     a factor 0.5 leave nothing, the central difference of a quadratic is exact up to rounding);
 *  5. the Logic: for random bowls (w - a)^T H (w - a) / 2 in 2 to 4 weights, the settled point
 *     matches (H + lambda I)^-1 H a (within 1e-9) and is never longer than a (within 1e-12 |a|);
 *     a negative lambda, the broken variant, makes it longer, so the check can fail;
 *  6. the Breaks-when: eta lambda = 1.5 flips the sign of a weight with no data slope, and
 *     eta lambda = 2.5 makes it grow; decaying the shift too drags a constant target of 10 to
 *     10 c / (c + lambda), below 10, where the undecayed shift reaches 10.
 * Left out: the Fact that Adam behaves otherwise (F-A0-015), which belongs to Adam's own block.
 */
public class BkWeightDecay {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-weight-decay " + why);
            System.exit(1);
        }
    }

    /** Settle by many decayed steps on the bowl with exact slope H (w - a). */
    static double[] settle(double[][] h, double[] a, double eta, double lambda, int steps) {
        int n = a.length;
        double[] w = new double[n];
        for (int t = 0; t < steps; t++) {
            double[] g = new double[n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) g[i] += h[i][j] * (w[j] - a[j]);
            w = WeightDecay.weightDecay(w, g, eta, lambda);
        }
        return w;
    }

    static double norm(double[] v) {
        double s = 0;
        for (double e : v) s += e * e;
        return Math.sqrt(s);
    }

    /** Solve a small system by Gaussian elimination with pivoting (the second model). */
    static double[] gauss(double[][] m, double[] c) {
        int n = c.length;
        double[][] a = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            System.arraycopy(m[i], 0, a[i], 0, n);
            a[i][n] = c[i];
        }
        for (int k = 0; k < n; k++) {
            int p = k;
            for (int i = k + 1; i < n; i++) if (Math.abs(a[i][k]) > Math.abs(a[p][k])) p = i;
            double[] h = a[p];
            a[p] = a[k];
            a[k] = h;
            for (int i = k + 1; i < n; i++) {
                double f = a[i][k] / a[k][k];
                for (int j = k; j <= n; j++) a[i][j] -= f * a[k][j];
            }
        }
        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double s = a[i][n];
            for (int j = i + 1; j < n; j++) s -= a[i][j] * x[j];
            x[i] = s / a[i][i];
        }
        return x;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. the two forms, and the penalised slope
        for (int trial = 0; trial < 20000; trial++) {
            int n = 1 + r.nextInt(5);
            double eta = Math.scalb(1.0, -r.nextInt(6)), lambda = Math.scalb(1.0 + r.nextInt(8), -r.nextInt(6));
            double[] w = new double[n], g = new double[n];
            for (int i = 0; i < n; i++) {
                w[i] = r.nextInt(65) - 32;
                g[i] = r.nextInt(65) - 32;
            }
            double[] got = WeightDecay.weightDecay(w, g, eta, lambda);
            for (int i = 0; i < n; i++) need(got[i] == (1 - eta * lambda) * w[i] - eta * g[i], "shrink then step is not the Rule");
            for (int i = 0; i < n; i++) {
                w[i] = 10 * r.nextGaussian();
                g[i] = 10 * r.nextGaussian();
            }
            eta = r.nextDouble();
            lambda = r.nextDouble();
            got = WeightDecay.weightDecay(w, g, eta, lambda);
            for (int i = 0; i < n; i++) {
                double tol = 4 * U * (Math.abs(w[i]) + eta * Math.abs(g[i]) + eta * lambda * Math.abs(w[i]));
                need(Math.abs(got[i] - ((1 - eta * lambda) * w[i] - eta * g[i])) <= tol, "the two forms of the Rule disagree");
                double slope = g[i] + lambda * w[i];
                need(Math.abs(got[i] - (w[i] - eta * slope)) <= tol, "it is not a descent step on loss plus penalty");
            }
        }

        // 3. no data slope
        double[] w = {1};
        for (int t = 0; t < 1000; t++) w = WeightDecay.weightDecay(w, new double[] {0}, 0.1, 0.01);
        double want = Math.pow(1 - 0.1 * 0.01, 1000);
        need(Math.abs(w[0] - want) <= 2000 * U * want && Math.round(w[0] * 100) == 37, "decay alone does not leave 0.37");

        // 4. the worked walk
        double[] settled = WeightDecay.walk(v -> 2 * (v[0] - 2) * (v[0] - 2), new double[] {0}, 0.1, 1, 400, 1e-3);
        need(Math.abs(settled[0] - 1.6) <= 1e-9, "the walk does not settle at 1.6");

        // 5. never longer than the bottom of the data loss
        boolean brokenLonger = false;
        for (int trial = 0; trial < 2000; trial++) {
            int n = 2 + r.nextInt(3);
            double[][] b = new double[n][n], h = new double[n][n];
            for (double[] row : b) for (int j = 0; j < n; j++) row[j] = r.nextGaussian();
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                for (int k = 0; k < n; k++) h[i][j] += b[k][i] * b[k][j];
                if (i == j) h[i][j] += 0.5;
            }
            double big = 0;
            for (double[] row : h) {
                double s = 0;
                for (double v : row) s += Math.abs(v);
                big = Math.max(big, s);
            }
            double[] a = new double[n];
            for (int i = 0; i < n; i++) a[i] = 3 * r.nextGaussian();
            double lambda = 0.1 + r.nextDouble();
            double eta = 1 / (big + lambda);
            // contraction at least 1 - eta (0.5 + lambda) per step; take enough steps to reach 1e-15
            int steps = (int) Math.ceil(Math.log(1e-15) / Math.log(1 - eta * (0.5 + lambda)));
            double[] ws = settle(h, a, eta, lambda, steps);
            double[][] hl = new double[n][n];
            double[] ha = new double[n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    hl[i][j] = h[i][j] + (i == j ? lambda : 0);
                    ha[i] += h[i][j] * a[j];
                }
            }
            double[] exact = gauss(hl, ha);
            for (int i = 0; i < n; i++) need(Math.abs(ws[i] - exact[i]) <= 1e-9 * (1 + norm(exact)), "the settled point is not (H + lambda I)^-1 H a");
            need(norm(ws) <= norm(a) * (1 + 1e-12), "the settled weights are longer than the data's bottom");
            double[][] hb = new double[n][n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) hb[i][j] = h[i][j] - (i == j ? 0.4 : 0);
            double[] neg = gauss(hb, ha);
            brokenLonger |= norm(neg) > norm(a) * (1 + 1e-12);
        }
        need(brokenLonger, "a negative penalty never lengthens: the check cannot fail");

        // 6. the Breaks-when
        double flip = WeightDecay.weightDecay(new double[] {1}, new double[] {0}, 1, 1.5)[0];
        double grow = WeightDecay.weightDecay(new double[] {1}, new double[] {0}, 1, 2.5)[0];
        need(flip < 0 && Math.abs(flip) < 1, "eta lambda over 1 does not overshoot zero");
        need(Math.abs(grow) > 1, "eta lambda over 2 does not make the weight grow");
        double c = 2, lam = 0.5;
        double[] shift = {0};
        double[] free = {0};
        for (int t = 0; t < 2000; t++) {
            shift = WeightDecay.weightDecay(shift, new double[] {c * (shift[0] - 10)}, 0.1, lam);
            free = WeightDecay.weightDecay(free, new double[] {c * (free[0] - 10)}, 0.1, 0);
        }
        need(Math.abs(shift[0] - 10 * c / (c + lam)) <= 1e-9 && shift[0] < 10, "a decayed shift is not dragged below the target");
        need(Math.abs(free[0] - 10) <= 1e-9, "an undecayed shift does not reach the target");

        System.out.println("OK B-weight-decay checks=" + checks);
        if (args.length > 0) System.out.println("decay alone " + w[0] + "; walk " + settled[0] + "; flip " + flip + " grow " + grow + "; shift " + shift[0]);
    }
}
