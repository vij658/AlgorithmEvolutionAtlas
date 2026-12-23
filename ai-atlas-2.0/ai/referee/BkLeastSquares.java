// V1 · 2026-12-23 15:44 CST
import atlas.ClosedFormLine;
import atlas.LeastSquares;
import atlas.MatmulCost;
import java.math.BigInteger;
import java.util.Random;

/**
 * Referee for B-least-squares. The second model solves the normal equations in exact rationals
 * (BigInteger fractions, Gauss-Jordan), and reads the condition number of X^T X from its exact
 * inverse. Every bound was derived before the first run.
 *  1. small whole-number X (with ones) and y: X^T X and X^T y are formed exactly, so the class's
 *     only error is the solve; partial pivoting on p <= 5 grows entries at most 2^(p-1), so each knob
 *     is within 2 * 2^(p-1) * 3p * u * kappa * max|theta| of the exact answer (kappa the infinity-norm
 *     condition number of X^T X);
 *  2. the exact answer makes every slope 0: X^T (X theta - y) = 0 in rationals;
 *  3. the Logic's expansion, exactly in whole numbers: m L(theta + d) = m L(theta) + 2 r.(X d)
 *     + |X d|^2; at the exact answer the middle term is 0, so no move lowers the error;
 *  4. one feature gives the closed-form line within (24 kappa + 64) u times the size of the knobs
 *     (the bound of 1 for the solve, plus the closed form's own rounding);
 *  5. two columns that say the same thing are refused;
 *  6. forming X^T X takes m p^2 multiply-adds (counted by the direct triple loop);
 *  7. the worked numbers: w1 = 2.5, w2 = 3.5, b = 0.75, error 0.0625, the first normal equation's
 *     left side 10 (within 512 u; that system's kappa is small); the exact rationals give
 *     2.5, 3.5, 0.75 exactly; largestSlope at the answer is
 *     under 64 u times the mean squared target over the nudge 1e-4.
 * Left out: the p^3 / 3 count of the elimination, which cannot be seen from outside the class.
 */
public class BkLeastSquares {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-least-squares " + why);
            System.exit(1);
        }
    }

    /** A fraction in lowest terms with a positive denominator. */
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

        static Q of(long v) {
            return new Q(BigInteger.valueOf(v), BigInteger.ONE);
        }

        Q add(Q o) { return new Q(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Q sub(Q o) { return new Q(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d)); }
        Q mul(Q o) { return new Q(n.multiply(o.n), d.multiply(o.d)); }
        Q div(Q o) { return new Q(n.multiply(o.d), d.multiply(o.n)); }
        boolean zero() { return n.signum() == 0; }
        double val() { return new java.math.BigDecimal(n).divide(new java.math.BigDecimal(d), java.math.MathContext.DECIMAL64).doubleValue(); }
    }

    /** Gauss-Jordan on [M | rhs | I]; returns null when M is singular, else {solution, inverse rows}. */
    static Q[][] solveExact(long[][] m, long[] rhs) {
        int p = rhs.length;
        Q[][] a = new Q[p][2 * p + 1];
        for (int i = 0; i < p; i++) {
            for (int j = 0; j < p; j++) a[i][j] = Q.of(m[i][j]);
            a[i][p] = Q.of(rhs[i]);
            for (int j = 0; j < p; j++) a[i][p + 1 + j] = Q.of(i == j ? 1 : 0);
        }
        for (int c = 0; c < p; c++) {
            int piv = -1;
            for (int i = c; i < p && piv < 0; i++) if (!a[i][c].zero()) piv = i;
            if (piv < 0) return null;
            Q[] h = a[piv];
            a[piv] = a[c];
            a[c] = h;
            Q lead = a[c][c];
            for (int j = 0; j <= 2 * p; j++) a[c][j] = a[c][j].div(lead);
            for (int i = 0; i < p; i++) {
                if (i == c || a[i][c].zero()) continue;
                Q f = a[i][c];
                for (int j = 0; j <= 2 * p; j++) a[i][j] = a[i][j].sub(f.mul(a[c][j]));
            }
        }
        Q[][] out = new Q[p + 1][];
        out[0] = new Q[p];
        for (int i = 0; i < p; i++) {
            out[0][i] = a[i][p];
            out[i + 1] = new Q[p];
            for (int j = 0; j < p; j++) out[i + 1][j] = a[i][p + 1 + j];
        }
        return out;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int solved = 0;

        for (int trial = 0; trial < 3000; trial++) {
            int n = 1 + r.nextInt(4), p = n + 1, m = p + r.nextInt(6);
            double[][] x = new double[m][n];
            double[] y = new double[m];
            long[][] a = new long[m][p];
            long[] yl = new long[m];
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) x[i][j] = a[i][j] = r.nextInt(11) - 5;
                a[i][n] = 1;
                y[i] = yl[i] = r.nextInt(21) - 10;
            }
            long[][] ata = new long[p][p];
            long[] aty = new long[p];
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < p; j++) {
                    aty[j] += a[i][j] * yl[i];
                    for (int k = 0; k < p; k++) ata[j][k] += a[i][j] * a[i][k];
                }
            }
            Q[][] ex = solveExact(ata, aty);
            if (ex == null) continue;
            solved++;

            // 1. the class against the exact answer
            double[] got = LeastSquares.leastSquares(x, y);
            double normM = 0, normInv = 0, big = 0;
            for (int i = 0; i < p; i++) {
                double rowM = 0, rowI = 0;
                for (int j = 0; j < p; j++) {
                    rowM += Math.abs(ata[i][j]);
                    rowI += Math.abs(ex[i + 1][j].val());
                }
                normM = Math.max(normM, rowM);
                normInv = Math.max(normInv, rowI);
                big = Math.max(big, Math.abs(ex[0][i].val()));
            }
            double kappa = normM * normInv;
            double tol = 2 * Math.pow(2, p - 1) * 3 * p * U * kappa * Math.max(big, 1);
            for (int i = 0; i < p; i++) need(Math.abs(got[i] - ex[0][i].val()) <= tol, "a knob is not the exact least-squares answer");

            // 2. every slope 0 at the exact answer
            for (int j = 0; j < p; j++) {
                Q s = Q.of(0);
                for (int i = 0; i < m; i++) {
                    Q ri = Q.of(-yl[i]);
                    for (int k = 0; k < p; k++) ri = ri.add(Q.of(a[i][k]).mul(ex[0][k]));
                    s = s.add(Q.of(a[i][j]).mul(ri));
                }
                need(s.zero(), "X^T r is not 0 at the exact answer");
            }

            // 3. the expansion, in whole numbers, and no move lowers the error
            long[] th = new long[p], dd = new long[p];
            for (int k = 0; k < p; k++) {
                th[k] = r.nextInt(11) - 5;
                dd[k] = r.nextInt(11) - 5;
            }
            long before = 0, after = 0, middle = 0, last = 0;
            for (int i = 0; i < m; i++) {
                long ri = -yl[i], xd = 0;
                for (int k = 0; k < p; k++) {
                    ri += a[i][k] * th[k];
                    xd += a[i][k] * dd[k];
                }
                before += ri * ri;
                after += (ri + xd) * (ri + xd);
                middle += 2 * ri * xd;
                last += xd * xd;
            }
            need(after == before + middle + last && last >= 0, "the expansion of the error is wrong");
            Q base = Q.of(0), moved = Q.of(0);
            for (int i = 0; i < m; i++) {
                Q ri = Q.of(-yl[i]);
                Q rm = Q.of(-yl[i]);
                for (int k = 0; k < p; k++) {
                    ri = ri.add(Q.of(a[i][k]).mul(ex[0][k]));
                    rm = rm.add(Q.of(a[i][k]).mul(ex[0][k].add(Q.of(dd[k]))));
                }
                base = base.add(ri.mul(ri));
                moved = moved.add(rm.mul(rm));
            }
            need(moved.sub(base).n.signum() >= 0, "a move lowered the error from the answer");
        }
        need(solved > 2000, "too few solvable systems were tried");

        // 4. one feature is the closed-form line
        for (int trial = 0; trial < 3000; trial++) {
            int m = 2 + r.nextInt(30);
            double[] xs = new double[m], y = new double[m];
            double[][] x = new double[m][1];
            for (int i = 0; i < m; i++) {
                x[i][0] = xs[i] = r.nextGaussian();
                y[i] = 3 * xs[i] - 1 + r.nextGaussian();
            }
            double[] a = LeastSquares.leastSquares(x, y), b = ClosedFormLine.closedFormLine(xs, y);
            double sxx = 0, sx = 0;
            for (double v : xs) {
                sxx += v * v;
                sx += v;
            }
            double scale = 1 + Math.abs(b[0]) + Math.abs(b[1]);
            double norm = Math.max(sxx + Math.abs(sx), Math.abs(sx) + m);
            double kappa = norm * norm / (m * sxx - sx * sx);
            double tol = (2 * 2 * 6 * kappa + 64) * U * scale;
            need(Math.abs(a[0] - b[0]) <= tol && Math.abs(a[1] - b[1]) <= tol, "one feature is not the closed-form line");
        }

        // 5. columns that say the same thing
        boolean refused = false;
        try {
            LeastSquares.leastSquares(new double[][] {{1, 2}, {2, 4}, {3, 6}, {4, 8}}, new double[] {1, 2, 3, 5});
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "two columns that say the same thing were accepted");

        // 6. the cost of X^T X
        for (int trial = 0; trial < 500; trial++) {
            int m = 1 + r.nextInt(40), p = 1 + r.nextInt(8);
            long[] c = {0};
            MatmulCost.multiply(new double[p][m], new double[m][p], c);
            need(c[0] == (long) m * p * p, "forming X^T X does not take m p^2");
        }

        // 7. the worked numbers
        double[][] x = {{0, 0}, {1, 0}, {0, 1}, {1, 1}};
        double[] y = {1, 3, 4, 7};
        double[] t = LeastSquares.leastSquares(x, y);
        double small = 64 * U * 8;
        need(Math.abs(t[0] - 2.5) <= small && Math.abs(t[1] - 3.5) <= small && Math.abs(t[2] - 0.75) <= small,
                "the worked answer is not 2.5, 3.5, 0.75");
        Q[][] wex = solveExact(new long[][] {{2, 1, 2}, {1, 2, 2}, {2, 2, 4}}, new long[] {10, 11, 15});
        need(wex[0][0].val() == 2.5 && wex[0][1].val() == 3.5 && wex[0][2].val() == 0.75, "the exact worked answer is not 2.5, 3.5, 0.75");
        double err = 0;
        for (int i = 0; i < 4; i++) {
            double miss = 2.5 * x[i][0] + 3.5 * x[i][1] + 0.75 - y[i];
            err += miss * miss / 4;
        }
        need(err == 0.0625, "the error left is not 0.0625");
        need(Math.abs(2 * t[0] + t[1] + 2 * t[2] - 10) <= 5 * small, "the first normal equation does not read 10 at the answer");
        double slope = LeastSquares.largestSlope(x, y, t);
        need(slope <= 64 * U * (1 + 9 + 16 + 49) / 4 / 1e-4, "the slope at the answer is not near 0");

        System.out.println("OK B-least-squares checks=" + checks);
        if (args.length > 0) System.out.println("worked " + t[0] + " " + t[1] + " " + t[2] + "; largest slope " + slope + "; systems " + solved);
    }

    static double sumOf(double[] v) {
        double s = 0;
        for (double e : v) s += e;
        return s;
    }
}
