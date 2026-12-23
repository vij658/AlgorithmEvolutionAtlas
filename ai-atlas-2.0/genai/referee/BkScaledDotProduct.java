// V1 · 2026-12-23 15:16 CST
import atlas.QueryKeyValue;
import atlas.ScaledDotProduct;
import java.util.Random;

// Model: the weight of key j written as 1 / sum over open keys l of exp(s_l - s_j), no shift and no normalising pass.
// 1. Weights and outputs of seeded cases agree within 8 (n + dk + 8) eps e^0 M (M = 1 plus the largest score
//    magnitude or value): each sum of k terms errs by at most k eps times the sum of magnitudes.
// 2. A hidden key weighs exactly 0 and its values cannot move the output; a query with no open key is refused.
// 3. Every sign vector of dk <= 6 (4^dk pairs): sum of q.k is 0 and sum of (q.k)^2 is dk 4^dk, so variance dk.
//    For dk = 64 the same from the binomial counts, exactly; sd 8, and 1 after dividing by sqrt(dk).
// 4. Page weights 0.9997 without the divisor and 0.7311 with it.
// Left out: the normal-parts claim of The pressure is measured only (argument show), not checked.
public class BkScaledDotProduct {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-scaled-dot-product " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = 2 * r.nextDouble() - 1;
            }
        }
        return a;
    }

    static double dot(double[] a, double[] b) {
        double s = 0;
        for (int c = 0; c < a.length; c++) {
            s += a[c] * b[c];
        }
        return s;
    }

    static double[] model(double[] q, double[][] k, boolean[] open, double divisor) {
        double[] w = new double[k.length];
        for (int j = 0; j < k.length; j++) {
            if (open != null && !open[j]) {
                continue;
            }
            double sum = 0;
            for (int l = 0; l < k.length; l++) {
                if (open == null || open[l]) {
                    sum += Math.exp((dot(q, k[l]) - dot(q, k[j])) / divisor);
                }
            }
            w[j] = 1 / sum;
        }
        return w;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 600; t++) {
            int m = 1 + r.nextInt(4), n = 1 + r.nextInt(7), dk = 1 + r.nextInt(6), dv = 1 + r.nextInt(4);
            double[][] q = mat(r, m, dk), k = mat(r, n, dk), v = mat(r, n, dv);
            boolean[][] open = null;
            if (t % 2 == 1) {
                open = new boolean[m][n];
                for (int i = 0; i < m; i++) {
                    for (int j = 0; j < n; j++) {
                        open[i][j] = r.nextBoolean();
                    }
                    open[i][r.nextInt(n)] = true;
                }
            }
            double[][] w = ScaledDotProduct.weights(q, k, open);
            double[][] y = ScaledDotProduct.scaledDotProduct(q, k, v, open);
            check(y.length == m && y[0].length == dv, "shape m by dv");
            double tol = 8 * (n + dk + 8) * EPS * (1 + dk);
            for (int i = 0; i < m; i++) {
                double[] want = model(q[i], k, open == null ? null : open[i], Math.sqrt(dk));
                double row = 0;
                for (int j = 0; j < n; j++) {
                    check(Math.abs(w[i][j] - want[j]) <= tol, "weight");
                    if (open != null && !open[i][j]) {
                        check(w[i][j] == 0, "a hidden key weighs 0");
                    }
                    row += w[i][j];
                }
                check(Math.abs(row - 1) <= tol, "a row adds to one");
                for (int c = 0; c < dv; c++) {
                    double s = 0;
                    for (int j = 0; j < n; j++) {
                        s += want[j] * v[j][c];
                    }
                    check(Math.abs(y[i][c] - s) <= tol, "output");
                }
            }
            if (open != null) {
                double[][] other = new double[n][];
                for (int j = 0; j < n; j++) {
                    other[j] = v[j].clone();
                    if (!open[0][j]) {
                        other[j][0] += 100;
                    }
                }
                double[][] z = ScaledDotProduct.scaledDotProduct(q, k, other, open);
                check(java.util.Arrays.equals(z[0], y[0]), "hidden values do not move the output");
            }
        }
        boolean refused = false;
        try {
            ScaledDotProduct.weights(mat(r, 1, 2), mat(r, 3, 2), new boolean[1][3]);
        } catch (IllegalArgumentException no) {
            refused = true;
        }
        check(refused, "no open key is refused");

        for (int dk = 1; dk <= 6; dk++) {
            long sum = 0, squares = 0;
            for (int a = 0; a < 1 << dk; a++) {
                for (int b = 0; b < 1 << dk; b++) {
                    int s = dk - 2 * Integer.bitCount(a ^ b);
                    sum += s;
                    squares += s * s;
                }
            }
            check(sum == 0 && squares == (long) dk << (2 * dk), "mean 0, variance dk");
        }
        java.math.BigInteger c = java.math.BigInteger.ONE, total = java.math.BigInteger.ZERO;
        for (int b = 0; b <= 64; b++) {
            long s = 64 - 2 * b;
            total = total.add(c.multiply(java.math.BigInteger.valueOf(s * s)));
            c = c.multiply(java.math.BigInteger.valueOf(64 - b)).divide(java.math.BigInteger.valueOf(b + 1));
        }
        check(total.equals(java.math.BigInteger.valueOf(64).shiftLeft(64)), "variance 64 at width 64");
        check(Math.sqrt(64) == 8, "sd 8");

        // Page: scores 8 and 0. Width 1 has divisor 1, so it is the unscaled case; width 64 is the scaled one.
        double[][] raw = ScaledDotProduct.weights(new double[][] {{8}}, new double[][] {{1}, {0}}, null);
        double[] q = new double[64], one = new double[64];
        q[0] = 8;
        one[0] = 1;
        double[][] scaled = ScaledDotProduct.weights(new double[][] {q}, new double[][] {one, new double[64]}, null);
        check(Math.abs(raw[0][0] - 0.9997) <= 5e-5, "page weight 0.9997");
        check(Math.abs(scaled[0][0] - 0.7311) <= 5e-5, "page weight 0.7311");
        System.out.println("OK B-scaled-dot-product checks=" + checks);
        if (args.length > 0) {
            System.out.println("raw " + raw[0][0] + " scaled " + scaled[0][0]);
            for (int n : new int[] {2, 8, 64, 1024}) {
                double top = 0, far = 0;
                int trials = 2000, over = 0;
                Random g = new Random(12345L);
                for (int t = 0; t < trials; t++) {
                    double[] a = new double[64];
                    for (int c2 = 0; c2 < 64; c2++) {
                        a[c2] = g.nextGaussian();
                    }
                    double[] s = new double[n];
                    double best = -1e300;
                    for (int j = 0; j < n; j++) {
                        for (int c2 = 0; c2 < 64; c2++) {
                            s[j] += a[c2] * g.nextGaussian();
                        }
                        best = Math.max(best, s[j]);
                        far += Math.abs(s[j]) / (n * trials);
                    }
                    double sum = 0;
                    for (int j = 0; j < n; j++) {
                        sum += Math.exp(s[j] - best);
                    }
                    top += 1 / sum / trials;
                    if (1 / sum > 0.9) {
                        over++;
                    }
                }
                System.out.println("unit normal parts, keys " + n + ": mean |score| " + far + " mean top weight " + top
                        + " share above 0.9: " + (double) over / trials);
            }
        }
    }
}
