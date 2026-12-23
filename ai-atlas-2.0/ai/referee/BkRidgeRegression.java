// V1 · 2026-12-23 15:48 CST
import atlas.RidgeRegression;
import java.math.BigInteger;
import java.util.Random;

/**
 * Referee for B-ridge-regression. The second model solves (A^T A + lambda I) theta = A^T y in exact
 * rationals (BigInteger fractions) with lambda = l / 4, and reads the condition number of the
 * penalised matrix from its exact inverse. Every bound was derived before the first run.
 *  1. small whole-number A and y: the class's answer is within 2 * 2^(p-1) * 3p * u * kappa * max|theta|
 *     of the exact one (A^T A + lambda I is formed exactly, so only the solve rounds);
 *  2. the Logic: d^T (A^T A + lambda I) d = |A d|^2 + lambda |d|^2 > 0 for every whole-number d != 0
 *     (times 4, in whole numbers), so the answer is unique even when columns repeat, and two equal
 *     columns get equal weights (within the same bound);
 *  3. the stability bound: a label change delta moves the answer by at most |delta| / (2 sqrt(lambda))
 *     (plus the bound of 1 for each of the two solves); plain least squares on the page's two nearly
 *     equal rows breaks that bound by far, so the check can fail;
 *  4. withShift leaves the shift out of the penalty: it equals the exact rational answer with no
 *     lambda on the last diagonal entry, and moving every label by c moves only the shift, by c;
 *     penalising the column of ones (ridgeRegression on A with ones) does not have that property;
 *  5. byDecay, descent with weight decay from zero, reaches the ridge answer within 1e-9 when its
 *     step is 1 / (the largest row sum of A^T A plus lambda) and it runs until the slowest factor
 *     1 - eta lambda reaches 1e-15;
 *  6. the numbers: plain least squares answers (2, 0), then (-8, 10) after the nudge (within 1e-6:
 *     that system's kappa is about 4 million); with lambda = 0.01 the second weight is 0.997 and 1.000.
 */
public class BkRidgeRegression {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-ridge-regression " + why);
            System.exit(1);
        }
    }

    static final class Q {
        final BigInteger n, d;

        Q(BigInteger n, BigInteger d) {
            if (d.signum() < 0) {
                n = n.negate();
                d = d.negate();
            }
            BigInteger g = n.gcd(d);
            if (g.signum() == 0) g = BigInteger.ONE;
            this.n = n.divide(g);
            this.d = d.divide(g);
        }

        static Q of(long v) { return new Q(BigInteger.valueOf(v), BigInteger.ONE); }
        static Q of(long v, long d) { return new Q(BigInteger.valueOf(v), BigInteger.valueOf(d)); }
        Q add(Q o) { return new Q(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Q sub(Q o) { return new Q(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d)); }
        Q mul(Q o) { return new Q(n.multiply(o.n), d.multiply(o.d)); }
        Q div(Q o) { return new Q(n.multiply(o.d), d.multiply(o.n)); }
        boolean zero() { return n.signum() == 0; }
        double val() { return new java.math.BigDecimal(n).divide(new java.math.BigDecimal(d), java.math.MathContext.DECIMAL64).doubleValue(); }
    }

    /** Exact {theta, kappa} for (A^T A + diag(pen)) theta = A^T y; pen[j] = l_j / 4. */
    static Object[] exact(long[][] a, long[] y, long[] pen4) {
        int m = y.length, p = a[0].length;
        Q[][] g = new Q[p][2 * p + 1];
        double[] rowM = new double[p];
        for (int i = 0; i < p; i++) {
            for (int j = 0; j < p; j++) {
                long s = 0;
                for (int k = 0; k < m; k++) s += a[k][i] * a[k][j];
                g[i][j] = Q.of(4 * s + (i == j ? pen4[i] : 0), 4);
                rowM[i] += Math.abs(s + (i == j ? pen4[i] / 4.0 : 0));
            }
            long s = 0;
            for (int k = 0; k < m; k++) s += a[k][i] * y[k];
            g[i][p] = Q.of(s);
            for (int j = 0; j < p; j++) g[i][p + 1 + j] = Q.of(i == j ? 1 : 0);
        }
        for (int c = 0; c < p; c++) {
            int piv = -1;
            for (int i = c; i < p && piv < 0; i++) if (!g[i][c].zero()) piv = i;
            if (piv < 0) return null;
            Q[] h = g[piv];
            g[piv] = g[c];
            g[c] = h;
            Q lead = g[c][c];
            for (int j = 0; j <= 2 * p; j++) g[c][j] = g[c][j].div(lead);
            for (int i = 0; i < p; i++) {
                if (i == c || g[i][c].zero()) continue;
                Q f = g[i][c];
                for (int j = 0; j <= 2 * p; j++) g[i][j] = g[i][j].sub(f.mul(g[c][j]));
            }
        }
        double[] t = new double[p];
        double normM = 0, normI = 0;
        for (int i = 0; i < p; i++) {
            t[i] = g[i][p].val();
            double ri = 0;
            for (int j = 0; j < p; j++) ri += Math.abs(g[i][p + 1 + j].val());
            normM = Math.max(normM, rowM[i]);
            normI = Math.max(normI, ri);
        }
        return new Object[] {t, normM * normI};
    }

    static double bound(int p, double kappa, double[] t) {
        double big = 1;
        for (double v : t) big = Math.max(big, Math.abs(v));
        return 2 * Math.pow(2, p - 1) * 3 * p * U * kappa * big;
    }

    static double norm(double[] v) {
        double s = 0;
        for (double e : v) s += e * e;
        return Math.sqrt(s);
    }

    static double[][] d(long[][] a) {
        double[][] o = new double[a.length][a[0].length];
        for (int i = 0; i < a.length; i++) for (int j = 0; j < a[0].length; j++) o[i][j] = a[i][j];
        return o;
    }

    static double[] d(long[] a) {
        double[] o = new double[a.length];
        for (int i = 0; i < a.length; i++) o[i] = a[i];
        return o;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        for (int trial = 0; trial < 2000; trial++) {
            int p = 1 + r.nextInt(4), m = 1 + r.nextInt(7);
            long[][] a = new long[m][p];
            long[] y = new long[m];
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < p; j++) a[i][j] = r.nextInt(11) - 5;
                y[i] = r.nextInt(21) - 10;
            }
            if (p >= 2 && r.nextBoolean()) for (int i = 0; i < m; i++) a[i][1] = a[i][0];   // a repeated column
            long l4 = 1 + r.nextInt(16);
            long[] pen = new long[p];
            java.util.Arrays.fill(pen, l4);
            double lambda = l4 / 4.0;

            // 1. against exact rationals
            Object[] ex = exact(a, y, pen);
            need(ex != null, "the penalised matrix was singular");
            double[] t = (double[]) ex[0];
            double kappa = (double) ex[1];
            double[] got = RidgeRegression.ridgeRegression(d(a), d(y), lambda);
            double tol = bound(p, kappa, t);
            for (int j = 0; j < p; j++) need(Math.abs(got[j] - t[j]) <= tol, "the ridge answer is not the exact one");

            // 2. positive in every direction; equal columns, equal weights
            long[] dd = new long[p];
            boolean any = false;
            for (int j = 0; j < p; j++) any |= (dd[j] = r.nextInt(7) - 3) != 0;
            if (any) {
                long q = 0, ad = 0, d2 = 0;
                for (int i = 0; i < m; i++) {
                    long s = 0;
                    for (int j = 0; j < p; j++) s += a[i][j] * dd[j];
                    ad += s * s;
                }
                for (int j = 0; j < p; j++) {
                    d2 += dd[j] * dd[j];
                    for (int k = 0; k < p; k++) {
                        long s = 0;
                        for (int i = 0; i < m; i++) s += a[i][j] * a[i][k];
                        q += dd[j] * (4 * s + (j == k ? l4 : 0)) * dd[k];
                    }
                }
                need(q == 4 * ad + l4 * d2 && q > 0, "d^T (A^T A + lambda I) d is not |A d|^2 + lambda |d|^2 > 0");
            }
            boolean repeated = p >= 2;
            for (int i = 0; i < m && repeated; i++) repeated = a[i][1] == a[i][0];
            if (repeated) need(Math.abs(got[0] - got[1]) <= 2 * tol, "two equal columns got different weights");

            // 3. the stability bound
            double[] y2 = d(y), delta = new double[m];
            for (int i = 0; i < m; i++) {
                delta[i] = r.nextGaussian();
                y2[i] += delta[i];
            }
            double[] moved = RidgeRegression.ridgeRegression(d(a), y2, lambda);
            double[] diff = new double[p];
            for (int j = 0; j < p; j++) diff[j] = moved[j] - got[j];
            need(norm(diff) <= norm(delta) / (2 * Math.sqrt(lambda)) + 2 * Math.sqrt(p) * (tol + bound(p, kappa, moved)) + 1e-12,
                    "a label change moved the answer more than |delta| / (2 sqrt(lambda))");

            // 4. the shift is not penalised
            long[][] a1 = new long[m][p + 1];
            for (int i = 0; i < m; i++) {
                System.arraycopy(a[i], 0, a1[i], 0, p);
                a1[i][p] = 1;
            }
            long[] pen1 = new long[p + 1];
            java.util.Arrays.fill(pen1, l4);
            pen1[p] = 0;
            Object[] ex1 = exact(a1, y, pen1);
            if (ex1 != null) {
                double[] t1 = (double[]) ex1[0];
                double tol1 = bound(p + 1, (double) ex1[1], t1);
                double[] ws = RidgeRegression.withShift(d(a), d(y), lambda);
                for (int j = 0; j <= p; j++) need(Math.abs(ws[j] - t1[j]) <= tol1, "withShift is not the answer with an unpenalised shift");
                double[] up = d(y);
                for (int i = 0; i < m; i++) up[i] += 3;
                double[] wsUp = RidgeRegression.withShift(d(a), up, lambda);
                double[] t1up = (double[]) exact(a1, shifted(y, 3), pen1)[0];
                for (int j = 0; j < p; j++) need(Math.abs(wsUp[j] - ws[j]) <= 2 * tol1 + bound(p + 1, (double) ex1[1], t1up), "moving every label moved a weight");
                need(Math.abs(wsUp[p] - ws[p] - 3) <= 2 * tol1 + bound(p + 1, (double) ex1[1], t1up), "moving every label by 3 did not move the shift by 3");
            }
        }
        double[][] ones = {{1, 1}, {2, 1}, {3, 1}};
        double[] base = RidgeRegression.ridgeRegression(ones, new double[] {1, 2, 4}, 1);
        double[] lifted = RidgeRegression.ridgeRegression(ones, new double[] {4, 5, 7}, 1);
        need(Math.abs(lifted[0] - base[0]) > 1e-3, "a penalised column of ones also leaves the weights alone: the check cannot fail");

        // 5. descent with weight decay reaches the same answer
        for (int trial = 0; trial < 300; trial++) {
            int p = 1 + r.nextInt(4), m = 1 + r.nextInt(7);
            double[][] a = new double[m][p];
            double[] y = new double[m];
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < p; j++) a[i][j] = r.nextGaussian();
                y[i] = r.nextGaussian();
            }
            double lambda = 0.2 + r.nextDouble();
            double big = 0;
            for (int j = 0; j < p; j++) {
                double s = 0;
                for (int k = 0; k < p; k++) {
                    double c = 0;
                    for (int i = 0; i < m; i++) c += a[i][j] * a[i][k];
                    s += Math.abs(c);
                }
                big = Math.max(big, s);
            }
            double eta = 1 / (big + lambda);
            int steps = (int) Math.ceil(Math.log(1e-15) / Math.log(1 - eta * lambda));
            double[] byDecay = RidgeRegression.byDecay(a, y, lambda, eta, steps);
            double[] direct = RidgeRegression.ridgeRegression(a, y, lambda);
            for (int j = 0; j < p; j++) need(Math.abs(byDecay[j] - direct[j]) <= 1e-9 * (1 + norm(direct)), "descent with decay does not reach the ridge answer");
        }

        // 6. the numbers
        double[][] near = {{1, 1}, {1, 1.001}};
        double[] plain = RidgeRegression.ridgeRegression(near, new double[] {2, 2}, 0);
        double[] nudged = RidgeRegression.ridgeRegression(near, new double[] {2, 2.01}, 0);
        need(Math.abs(plain[0] - 2) <= 1e-6 && Math.abs(plain[1]) <= 1e-6, "plain least squares does not answer (2, 0)");
        need(Math.abs(nudged[0] + 8) <= 1e-6 && Math.abs(nudged[1] - 10) <= 1e-6, "the nudge does not give (-8, 10)");
        double[] soft = RidgeRegression.ridgeRegression(near, new double[] {2, 2}, 0.01);
        double[] softNudged = RidgeRegression.ridgeRegression(near, new double[] {2, 2.01}, 0.01);
        need(Math.round(soft[1] * 1000) == 997 && Math.round(softNudged[1] * 1000) == 1000, "ridge does not give 0.997 and 1.000");
        double plainMove = Math.hypot(nudged[0] - plain[0], nudged[1] - plain[1]);
        need(plainMove > 0.01 / (2 * Math.sqrt(0.01)), "plain least squares keeps the ridge bound: the check cannot fail");
        double ridgeMove = Math.hypot(softNudged[0] - soft[0], softNudged[1] - soft[1]);
        need(ridgeMove <= 0.01 / (2 * Math.sqrt(0.01)), "the ridge answer moved more than the bound");

        System.out.println("OK B-ridge-regression checks=" + checks);
        if (args.length > 0) System.out.println("plain " + plain[0] + "," + plain[1] + " nudged " + nudged[0] + "," + nudged[1] + "; ridge " + soft[1] + " -> " + softNudged[1] + "; moves " + plainMove + " vs " + ridgeMove);
    }

    static long[] shifted(long[] y, long c) {
        long[] o = y.clone();
        for (int i = 0; i < o.length; i++) o[i] += c;
        return o;
    }
}
