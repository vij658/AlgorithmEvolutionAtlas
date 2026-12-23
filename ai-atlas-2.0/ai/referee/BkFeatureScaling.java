// V1 · 2026-12-23 15:39 CST
import atlas.FeatureScaling;
import java.util.Random;

/**
 * Referee for B-feature-scaling. The second models: exact whole-number sums for the means and
 * deviations; the squared-error loss written out again and its curvature read off by second
 * differences (exact for a quadratic); and plain gradient descent run on the loss.
 * Every bound was derived before the first run.
 *  1. whole-number columns, m a power of two: the means are S / m and the deviations
 *     sqrt((m S2 - S^2) / m^2) exactly (divisor m, as the page's sigma);
 *  2. random columns: every scaled column has mean 0 within 8 (m + 4) u max|x_j| / sigma_j (the
 *     rounding of the mean is of the size of x, not of z; a first draft bounded it by max|z|,
 *     which was a wrong derivation, not a wrong class) and variance 1 within 16 (m + 4) u; a column that never changes is scaled to zeros, not to NaN;
 *  3. the Logic: second differences of the loss with step 1 at whole-number data give exactly
 *     2 E[x_j^2] along w_j (the class's curvatures), 2 E[x_j] between w_j and b, and
 *     2 E[x_j x_k] between w_j and w_k; after centring the w_j-b term is exactly 0;
 *  4. unscale: knobs on z, rewritten, predict the same on raw x within 64 (n + 2) u times the
 *     size of the terms;
 *  5. the worked numbers: raw curvatures 50000 and 5; deviations 50 and 0.5; centred 5000 and 0.5;
 *     scaled 2 and 2; a raw step of 0.00004 = 2 / 50000 does not converge (the true largest
 *     curvature, with the shift and the cross term, is a little above 50000) while 0.000039 does;
 *     with step 0.0002 on centred data the room weight still has 0.9999^1000 = 0.9048 of its way
 *     to go after 1000 steps (within 1e-9: the directions are uncoupled); on scaled data one step
 *     of 0.5 lands where the gradient is 0 (within 1e-12 of the start's gradient);
 *  6. the Breaks-when: two columns that move together keep a slant after scaling: their
 *     scaled curvature matrix [[2, 2r], [2r, 2]] has eigenvalue ratio (1 + r) / (1 - r) over 100.
 */
public class BkFeatureScaling {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-feature-scaling " + why);
            System.exit(1);
        }
    }

    /** Mean squared error of knobs (w, b) on rows x and targets y, written out. */
    static double loss(double[] w, double b, double[][] x, double[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            double g = b;
            for (int j = 0; j < w.length; j++) g += w[j] * x[i][j];
            s += (g - y[i]) * (g - y[i]);
        }
        return s / x.length;
    }

    /** The gradient of that loss, knobs then shift. */
    static double[] grad(double[] w, double b, double[][] x, double[] y) {
        int n = w.length;
        double[] g = new double[n + 1];
        for (int i = 0; i < x.length; i++) {
            double miss = b - y[i];
            for (int j = 0; j < n; j++) miss += w[j] * x[i][j];
            for (int j = 0; j < n; j++) g[j] += 2 * miss * x[i][j] / x.length;
            g[n] += 2 * miss / x.length;
        }
        return g;
    }

    /** Run plain gradient descent; returns the knobs and shift. */
    static double[] descend(double[][] x, double[] y, double step, int steps) {
        int n = x[0].length;
        double[] k = new double[n + 1];
        for (int t = 0; t < steps; t++) {
            double[] w = java.util.Arrays.copyOf(k, n);
            double[] g = grad(w, k[n], x, y);
            for (int j = 0; j <= n; j++) k[j] -= step * g[j];
        }
        return k;
    }

    /** Second difference of the loss in knob p and knob q (index n is the shift), step 1. */
    static double second(double[][] x, double[] y, int p, int q) {
        int n = x[0].length;
        double[] at = new double[n + 1];
        double s = 0;
        for (int a = -1; a <= 1; a += 2) {
            for (int c = -1; c <= 1; c += 2) {
                double[] k = at.clone();
                k[p] += a;
                k[q] += c;
                s += a * c * loss(java.util.Arrays.copyOf(k, n), k[n], x, y);
            }
        }
        return s / 4;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 3. exact cases
        for (int trial = 0; trial < 5000; trial++) {
            int m = 1 << (1 + r.nextInt(5)), n = 1 + r.nextInt(3);
            double[][] x = new double[m][n];
            double[] y = new double[m];
            long[] s = new long[n], s2 = new long[n];
            for (int i = 0; i < m; i++) {
                y[i] = r.nextInt(21) - 10;
                for (int j = 0; j < n; j++) {
                    long v = r.nextInt(21) - 10;
                    x[i][j] = v;
                    s[j] += v;
                    s2[j] += v * v;
                }
            }
            double[][] fit = FeatureScaling.fit(x);
            double[] c = FeatureScaling.curvatures(x);
            for (int j = 0; j < n; j++) {
                need(fit[0][j] == (double) s[j] / m, "the mean is not S / m");
                long top = m * s2[j] - s[j] * s[j];
                double dev = top == 0 ? 1 : Math.sqrt((double) top / ((long) m * m));
                need(fit[1][j] == dev, "the deviation is not the exact one with divisor m");
                need(c[j] == second(x, y, j, j), "the curvature is not the loss's second difference");
                need(c[j] == 2.0 * s2[j] / m, "the curvature is not 2 E[x^2]");
                need(second(x, y, j, n) == 2.0 * s[j] / m, "the weight-shift curvature is not 2 E[x]");
                for (int k = j + 1; k < n; k++) {
                    long sjk = 0;
                    for (int i = 0; i < m; i++) sjk += (long) (x[i][j] * x[i][k]);
                    need(second(x, y, j, k) == 2.0 * sjk / m, "the cross curvature is not 2 E[x_j x_k]");
                }
            }
            double[][] centred = new double[m][n];
            for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) centred[i][j] = x[i][j] - fit[0][j];
            for (int j = 0; j < n; j++) need(second(centred, y, j, n) == 0, "centring leaves the weight tied to the shift");
        }

        // 2 and 4. random reals
        for (int trial = 0; trial < 5000; trial++) {
            int m = 2 + r.nextInt(40), n = 1 + r.nextInt(4);
            double[][] x = new double[m][n];
            for (double[] row : x) for (int j = 0; j < n; j++) row[j] = 100 * r.nextGaussian() + 1000 * j;
            double[][] fit = FeatureScaling.fit(x);
            double[][] z = FeatureScaling.featureScaling(x, fit);
            for (int j = 0; j < n; j++) {
                double mean = 0, var = 0, big = 0;
                for (int i = 0; i < m; i++) {
                    mean += z[i][j];
                    big = Math.max(big, Math.abs(x[i][j]) / fit[1][j]);
                }
                mean /= m;
                for (double[] row : z) var += (row[j] - mean) * (row[j] - mean);
                var /= m;
                need(Math.abs(mean) <= 8 * (m + 4) * U * big, "a scaled column does not have mean 0");
                need(Math.abs(var - 1) <= 16 * (m + 4) * U, "a scaled column does not have variance 1");
            }
            double[] knobs = new double[n + 1];
            for (int j = 0; j <= n; j++) knobs[j] = r.nextGaussian();
            double[] raw = FeatureScaling.unscale(knobs, fit);
            for (int i = 0; i < m; i++) {
                double a = knobs[n], b = raw[n], size = Math.abs(knobs[n]) + Math.abs(raw[n]);
                for (int j = 0; j < n; j++) {
                    a += knobs[j] * z[i][j];
                    b += raw[j] * x[i][j];
                    size += Math.abs(knobs[j] * z[i][j]) + Math.abs(raw[j] * x[i][j]) + Math.abs(raw[j] * fit[0][j]);
                }
                need(Math.abs(a - b) <= 64 * (n + 2) * U * size, "unscaled knobs predict differently");
            }
        }
        double[][] flat = {{3, 1}, {3, 2}, {3, 4}};
        double[][] zf = FeatureScaling.featureScaling(flat, FeatureScaling.fit(flat));
        for (double[] row : zf) need(row[0] == 0, "a column that never changes is not scaled to 0");

        // 5. the worked numbers
        double[][] house = {{100, 1}, {200, 1}, {100, 2}, {200, 2}};
        double[] price = {3, 5, 4, 7};
        double[] c = FeatureScaling.curvatures(house);
        need(c[0] == 50000 && c[1] == 5, "the raw curvatures are not 50000 and 5");
        double[][] fit = FeatureScaling.fit(house);
        need(fit[1][0] == 50 && fit[1][1] == 0.5, "the deviations are not 50 and 0.5");
        double[][] centred = new double[4][2];
        for (int i = 0; i < 4; i++) for (int j = 0; j < 2; j++) centred[i][j] = house[i][j] - fit[0][j];
        double[] cc = FeatureScaling.curvatures(centred);
        need(cc[0] == 5000 && cc[1] == 0.5, "the centred curvatures are not 5000 and 0.5");
        double[][] z = FeatureScaling.featureScaling(house, fit);
        double[] cz = FeatureScaling.curvatures(z);
        need(cz[0] == 2 && cz[1] == 2, "the scaled curvatures are not 2");

        double[] over = descend(house, price, 0.00004, 4000), under = descend(house, price, 0.000039, 4000);
        double[] gOver = grad(new double[] {over[0], over[1]}, over[2], house, price);
        double[] gUnder = grad(new double[] {under[0], under[1]}, under[2], house, price);
        double[] g0 = grad(new double[2], 0, house, price);
        need(Math.abs(gOver[0]) > Math.abs(g0[0]), "a step of 2 / 50000 does not run away");
        need(Math.abs(gUnder[0]) < Math.abs(g0[0]), "a step just under 2 / 50000 runs away");

        // centred: the room weight's share of the way left, against its own optimum
        double[] best = descend(z, price, 0.5, 1);
        double roomOpt = best[1] / fit[1][1];
        double[] slow = descend(centred, price, 0.0002, 1000);
        double left = (roomOpt - slow[1]) / roomOpt;
        need(Math.abs(left - Math.pow(0.9999, 1000)) <= 1e-9, "the flat weight does not keep 90% of its way");
        need(Math.round(left * 100) == 90, "the share left is not about 90%");

        double[] gz = grad(new double[] {best[0], best[1]}, best[2], z, price);
        double[] gz0 = grad(new double[2], 0, z, price);
        double norm0 = Math.abs(gz0[0]) + Math.abs(gz0[1]) + Math.abs(gz0[2]);
        for (double g : gz) need(Math.abs(g) <= 1e-12 * norm0, "one step of 0.5 does not land on the bottom");

        // 6. correlated columns keep their slant
        double[][] pair = new double[200][2];
        for (double[] row : pair) {
            row[0] = r.nextGaussian();
            row[1] = row[0] + 0.05 * r.nextGaussian();
        }
        double[][] zp = FeatureScaling.featureScaling(pair, FeatureScaling.fit(pair));
        double rho = 0;
        for (double[] row : zp) rho += row[0] * row[1];
        rho /= pair.length;
        need((1 + rho) / (1 - rho) > 100, "scaling undid the slant of two columns that move together");

        System.out.println("OK B-feature-scaling checks=" + checks);
        if (args.length > 0) {
            System.out.println("share left " + left + " rho " + rho + " ratio " + (1 + rho) / (1 - rho));
            System.out.println("grad after 4000 steps: over " + gOver[0] + " under " + gUnder[0] + " start " + g0[0]);
        }
    }
}
