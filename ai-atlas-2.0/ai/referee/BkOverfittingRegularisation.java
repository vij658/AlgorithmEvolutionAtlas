// V1 · 2026-12-23 15:45 CST
import atlas.LeastSquares;
import atlas.OverfittingRegularisation;
import atlas.TrainValTest;
import java.math.BigInteger;
import java.util.Random;

/**
 * Referee for B-overfitting-regularisation. The second models: least squares in exact rationals
 * (BigInteger fractions) for every capacity, and seeded noisy lines for the cure by more data.
 * Every bound was derived before the first run.
 *  1. the Logic: k columns and a shift (p = k + 1 knobs) on p training rows with independent
 *     whole-number features fit any targets exactly: the exact residual is 0, and the class's
 *     training error is under (8 p 2^p kappa u (1 + max|y|))^2, kappa the infinity-norm condition
 *     number of X^T X read from its exact inverse;
 *  2. errors(): for whole-number features, every capacity's training and validation errors equal
 *     the exact rational errors within 16 p 2^p kappa u (1 + max y^2) (mean squares of the knobs'
 *     error times the rows); the exact training error never rises as columns are added;
 *  3. the choice: overfittingRegularisation returns the capacity whose validation error, by
 *     errors() on the same seeded split, is smallest;
 *  4. the cure by more data: noisy lines (sigma = 1), 4 knobs; least-squares theory puts the mean
 *     gap between validation and training error near 2 p sigma^2 / n = 0.16 at n = 50; at n = 5 that
 *     formula does not hold (one row more than knobs: a few wild fits dominate the mean, which runs
 *     far higher); the check only asks that the gap at 50 is under a third of the gap at 5
 *     (2000 trials each);
 *  5. the worked numbers: on three points the line scores 1 / 18 = 0.056 and misses x = 4 by
 *     1 / 9 = 0.11 squared; the quadratic scores 0, says 8, misses by 4; the cubic through all four
 *     says 4 at x = 5, the line of all four 7.5 (within 1e-12, and 1e-9 for the cubic, whose powers
 *     up to 64 make its system the least well conditioned of these tiny ones).
 * Left out: whether the validation rows are too few to tell two settings apart, which the page leaves
 * to A-generalisation-gap; the penalty cure, which B-weight-decay and B-ridge-regression referee.
 */
public class BkOverfittingRegularisation {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-overfitting-regularisation " + why);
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
        Q add(Q o) { return new Q(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Q sub(Q o) { return new Q(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d)); }
        Q mul(Q o) { return new Q(n.multiply(o.n), d.multiply(o.d)); }
        Q div(Q o) { return new Q(n.multiply(o.d), d.multiply(o.n)); }
        boolean zero() { return n.signum() == 0; }
        int cmp(Q o) { return n.multiply(o.d).compareTo(o.n.multiply(d)); }
        double val() { return new java.math.BigDecimal(n).divide(new java.math.BigDecimal(d), java.math.MathContext.DECIMAL64).doubleValue(); }
    }

    /** Exact least squares on rows (with a column of ones added): {knobs, kappa as a 1-entry array} or null. */
    static Object[] exactFit(long[][] x, long[] y, int k) {
        int m = y.length, p = k + 1;
        long[][] ata = new long[p][p];
        long[] aty = new long[p];
        for (int i = 0; i < m; i++) {
            long[] a = new long[p];
            for (int j = 0; j < k; j++) a[j] = x[i][j];
            a[k] = 1;
            for (int j = 0; j < p; j++) {
                aty[j] += a[j] * y[i];
                for (int l = 0; l < p; l++) ata[j][l] += a[j] * a[l];
            }
        }
        Q[][] g = new Q[p][2 * p + 1];
        for (int i = 0; i < p; i++) {
            for (int j = 0; j < p; j++) g[i][j] = Q.of(ata[i][j]);
            g[i][p] = Q.of(aty[i]);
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
        Q[] t = new Q[p];
        double normM = 0, normI = 0;
        for (int i = 0; i < p; i++) {
            t[i] = g[i][p];
            double rm = 0, ri = 0;
            for (int j = 0; j < p; j++) {
                rm += Math.abs(ata[i][j]);
                ri += Math.abs(g[i][p + 1 + j].val());
            }
            normM = Math.max(normM, rm);
            normI = Math.max(normI, ri);
        }
        return new Object[] {t, new double[] {normM * normI}};
    }

    /** The exact mean squared miss of knobs t (first k weights, then the shift) on rows. */
    static Q exactError(Q[] t, long[][] x, long[] y, int k) {
        Q s = Q.of(0);
        for (int i = 0; i < y.length; i++) {
            Q g = t[k].sub(Q.of(y[i]));
            for (int j = 0; j < k; j++) g = g.add(t[j].mul(Q.of(x[i][j])));
            s = s.add(g.mul(g));
        }
        return s.div(Q.of(y.length));
    }

    static long[][] sub(long[][] x, int[] rows) {
        long[][] o = new long[rows.length][];
        for (int i = 0; i < rows.length; i++) o[i] = x[rows[i]];
        return o;
    }

    static long[] sub(long[] y, int[] rows) {
        long[] o = new long[rows.length];
        for (int i = 0; i < rows.length; i++) o[i] = y[rows[i]];
        return o;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. p knobs fit p rows exactly
        int tried = 0;
        for (int trial = 0; trial < 2000; trial++) {
            int k = 1 + r.nextInt(3), p = k + 1;
            long[][] xl = new long[p][k];
            long[] yl = new long[p];
            double[][] x = new double[p][k];
            double[] y = new double[p];
            double maxY = 0;
            for (int i = 0; i < p; i++) {
                for (int j = 0; j < k; j++) x[i][j] = xl[i][j] = r.nextInt(11) - 5;
                y[i] = yl[i] = r.nextInt(201) - 100;
                maxY = Math.max(maxY, Math.abs(y[i]));
            }
            Object[] fit = exactFit(xl, yl, k);
            if (fit == null) continue;
            tried++;
            Q[] t = (Q[]) fit[0];
            double kappa = ((double[]) fit[1])[0];
            need(exactError(t, xl, yl, k).zero(), "p knobs do not fit p independent rows exactly");
            int[] all = new int[p];
            for (int i = 0; i < p; i++) all[i] = i;
            double train = OverfittingRegularisation.errors(x, y, all, new int[] {0})[k - 1][0];
            double bound = 8 * p * Math.pow(2, p) * kappa * U * (1 + maxY);
            need(train <= bound * bound, "the class does not fit p rows with p knobs");
        }
        need(tried > 1500, "too few independent row sets were tried");

        // 2. every capacity against exact rationals
        for (int trial = 0; trial < 800; trial++) {
            int cols = 1 + r.nextInt(3), m = cols + 3 + r.nextInt(6);
            long[][] xl = new long[m][cols];
            long[] yl = new long[m];
            double[][] x = new double[m][cols];
            double[] y = new double[m];
            double maxY2 = 0;
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < cols; j++) x[i][j] = xl[i][j] = r.nextInt(11) - 5;
                y[i] = yl[i] = r.nextInt(41) - 20;
                maxY2 = Math.max(maxY2, y[i] * y[i]);
            }
            int held = 1 + r.nextInt(2);
            int[][] part = TrainValTest.trainValTest(m, held, 0, r.nextLong());
            long[][] xt = sub(xl, part[0]), xv = sub(xl, part[1]);
            long[] yt = sub(yl, part[0]), yv = sub(yl, part[1]);
            boolean ok = true;
            Object[][] fits = new Object[cols][];
            for (int k = 1; k <= cols && ok; k++) ok = (fits[k - 1] = exactFit(xt, yt, k)) != null;
            if (!ok) continue;
            double[][] e = OverfittingRegularisation.errors(x, y, part[0], part[1]);
            need(e.length == Math.min(cols, part[0].length - 1), "errors() does not cover every capacity");
            Q prev = null;
            for (int k = 1; k <= e.length; k++) {
                Q[] t = (Q[]) fits[k - 1][0];
                double kappa = ((double[]) fits[k - 1][1])[0];
                int p = k + 1;
                double tol = 16 * p * Math.pow(2, p) * kappa * U * (1 + maxY2);
                Q et = exactError(t, xt, yt, k), ev = exactError(t, xv, yv, k);
                need(Math.abs(e[k - 1][0] - et.val()) <= tol, "a training error is not the exact one");
                need(Math.abs(e[k - 1][1] - ev.val()) <= tol, "a validation error is not the exact one");
                if (prev != null) need(et.cmp(prev) <= 0, "the exact training error rose with more columns");
                prev = et;
            }
        }

        // 3. the choice is the smallest validation error
        for (int trial = 0; trial < 1000; trial++) {
            int cols = 2 + r.nextInt(3), m = 12 + r.nextInt(10);
            double[][] x = new double[m][cols];
            double[] y = new double[m];
            for (int i = 0; i < m; i++) {
                double v = r.nextGaussian();
                for (int j = 0; j < cols; j++) x[i][j] = Math.pow(v, j + 1);
                y[i] = 2 * v + r.nextGaussian();
            }
            int held = 3 + r.nextInt(4);
            long seed = r.nextLong();
            int[][] part = TrainValTest.trainValTest(m, held, 0, seed);
            double[][] e = OverfittingRegularisation.errors(x, y, part[0], part[1]);
            int best = 0;
            for (int k = 1; k < e.length; k++) if (e[k][1] < e[best][1]) best = k;
            need(OverfittingRegularisation.overfittingRegularisation(x, y, held, seed) == best + 1,
                    "the capacity chosen is not the one with the smallest validation error");
        }

        // 4. more data shrinks the gap
        double[] gap = new double[2];
        int[] sizes = {5, 50};
        for (int s = 0; s < 2; s++) {
            int n = sizes[s];
            for (int trial = 0; trial < 2000; trial++) {
                int m = n + 50;
                double[][] x = new double[m][3];
                double[] y = new double[m];
                for (int i = 0; i < m; i++) {
                    double v = r.nextDouble() * 2 - 1;
                    x[i] = new double[] {v, v * v, v * v * v};
                    y[i] = v + r.nextGaussian();
                }
                int[] train = new int[n], val = new int[50];
                for (int i = 0; i < n; i++) train[i] = i;
                for (int i = 0; i < 50; i++) val[i] = n + i;
                double[][] e = OverfittingRegularisation.errors(x, y, train, val);
                gap[s] += (e[2][1] - e[2][0]) / 2000;
            }
        }
        need(gap[1] < gap[0] / 3, "more data did not shrink the gap");

        // 5. the worked numbers
        double[][] f = {{1, 1}, {2, 4}, {3, 9}, {4, 16}};
        double[] t = {2, 3, 5, 6};
        double[][] e = OverfittingRegularisation.errors(f, t, new int[] {0, 1, 2}, new int[] {3});
        double small = 1e-12;
        need(Math.abs(e[0][0] - 1.0 / 18) <= small && Math.round(e[0][0] * 1000) == 56, "the line's training error is not 0.056");
        need(Math.abs(e[0][1] - 1.0 / 9) <= small && Math.round(e[0][1] * 100) == 11, "the line's miss at 4 is not 0.11");
        need(Math.abs(e[1][0]) <= small && Math.abs(e[1][1] - 4) <= small, "the quadratic is not 0 on training and 4 at x = 4");
        double[] quad = LeastSquares.leastSquares(new double[][] {{1, 1}, {2, 4}, {3, 9}}, new double[] {2, 3, 5});
        need(Math.abs(quad[0] * 4 + quad[1] * 16 + quad[2] - 8) <= small, "the quadratic does not say 8 at x = 4");
        double[] cubic = LeastSquares.leastSquares(new double[][] {{1, 1, 1}, {2, 4, 8}, {3, 9, 27}, {4, 16, 64}}, t);
        need(Math.abs(cubic[0] * 5 + cubic[1] * 25 + cubic[2] * 125 + cubic[3] - 4) <= 1e-9, "the cubic does not say 4 at x = 5");
        double[] line = LeastSquares.leastSquares(new double[][] {{1}, {2}, {3}, {4}}, t);
        need(Math.abs(line[0] * 5 + line[1] - 7.5) <= small, "the line of all four does not say 7.5 at x = 5");

        System.out.println("OK B-overfitting-regularisation checks=" + checks);
        if (args.length > 0) System.out.println("gap at 5 " + gap[0] + ", at 50 " + gap[1] + "; worked " + e[0][0] + " " + e[0][1] + " " + e[1][0] + " " + e[1][1]);
    }
}
