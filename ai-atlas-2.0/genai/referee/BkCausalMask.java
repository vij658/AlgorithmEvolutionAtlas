// V1 · 2026-12-23 15:16 CST
import atlas.CausalMask;
import atlas.ScaledDotProduct;
import java.util.Random;

// Model: adding minus infinity to each shut score and taking a plain softmax; and prefixes computed alone.
// 1. n = 1..40: open exactly when j <= i, so n(n+1)/2 open pairs of n^2.
// 2. Outputs equal the minus-infinity model within 8 (n + dk + 8) eps (1 + dk) (entries in [-1, 1]).
// 3. Changing any later token leaves every earlier row bit for bit, and row i equals the run on the first
//    i+1 tokens alone; without the mask the same change does move an earlier row.
// 4. Page: 36 open and 28 shut for 8 tokens; middle row weights 0.3302, 0.6698, 0.
public class BkCausalMask {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-causal-mask " + what);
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

    static double[] model(double[][] q, double[][] k, double[][] v, int i) {
        int n = k.length;
        double[] s = new double[n];
        double sum = 0;
        for (int j = 0; j < n; j++) {
            for (int c = 0; c < q[i].length; c++) {
                s[j] += q[i][c] * k[j][c] / Math.sqrt(q[i].length);
            }
            if (j > i) {
                s[j] += Double.NEGATIVE_INFINITY;
            }
            sum += Math.exp(s[j]);
        }
        double[] y = new double[v[0].length];
        for (int j = 0; j < n; j++) {
            for (int c = 0; c < y.length; c++) {
                y[c] += Math.exp(s[j]) / sum * v[j][c];
            }
        }
        return y;
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 40; n++) {
            boolean[][] a = CausalMask.causalMask(n);
            int open = 0;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    check(a[i][j] == (j <= i), "staircase");
                    open += a[i][j] ? 1 : 0;
                }
            }
            check(open == n * (n + 1) / 2, "open pairs");
        }
        Random r = new Random(12345L);
        int moved = 0;
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(7), dk = 1 + r.nextInt(5), dv = 1 + r.nextInt(4);
            double[][] q = mat(r, n, dk), k = mat(r, n, dk), v = mat(r, n, dv);
            double[][] y = CausalMask.causalAttention(q, k, v);
            double tol = 8 * (n + dk + 8) * Math.ulp(1.0) * (1 + dk);
            for (int i = 0; i < n; i++) {
                double[] want = model(q, k, v, i);
                for (int c = 0; c < dv; c++) {
                    check(Math.abs(y[i][c] - want[c]) <= tol, "minus infinity model");
                }
                double[][] head = CausalMask.causalAttention(java.util.Arrays.copyOf(q, i + 1),
                        java.util.Arrays.copyOf(k, i + 1), java.util.Arrays.copyOf(v, i + 1));
                check(java.util.Arrays.equals(head[i], y[i]), "prefix alone");
            }
            int later = 1 + r.nextInt(n - 1);
            double[][] q2 = q.clone(), k2 = k.clone(), v2 = v.clone();
            q2[later] = mat(r, 1, dk)[0];
            k2[later] = mat(r, 1, dk)[0];
            v2[later] = mat(r, 1, dv)[0];
            double[][] z = CausalMask.causalAttention(q2, k2, v2);
            for (int i = 0; i < later; i++) {
                check(java.util.Arrays.equals(z[i], y[i]), "a later token moved an earlier row");
            }
            double[][] open1 = ScaledDotProduct.scaledDotProduct(q, k, v, null);
            double[][] open2 = ScaledDotProduct.scaledDotProduct(q2, k2, v2, null);
            moved += java.util.Arrays.equals(open1[0], open2[0]) ? 0 : 1;
        }
        check(moved == 300, "without the mask an earlier row moves");
        boolean[][] eight = CausalMask.causalMask(8);
        int open = 0;
        for (boolean[] row : eight) {
            for (boolean b : row) {
                open += b ? 1 : 0;
            }
        }
        check(open == 36 && 64 - open == 28, "page 36 and 28");
        double[][] x = {{1, 0}, {0, 1}, {1, 1}};
        double[][] w = ScaledDotProduct.weights(x, x, CausalMask.causalMask(3));
        check(Math.abs(w[1][0] - 0.3302) <= 5e-5 && Math.abs(w[1][1] - 0.6698) <= 5e-5 && w[1][2] == 0,
                "page middle row");
        System.out.println("OK B-causal-mask checks=" + checks);
        if (args.length > 0) {
            System.out.println("middle row " + w[1][0] + " " + w[1][1] + " " + w[1][2]);
        }
    }
}
