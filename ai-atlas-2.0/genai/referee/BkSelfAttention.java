// V1 · 2026-12-23 15:17 CST
import atlas.SelfAttention;
import atlas.TokenEmbedding;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: for each position i, maps and a softmax over tokens 0..i only, written from the definition.
// 1. Outputs agree with the model within 8 (n + dk + 8) eps (1 + dk B^2) B, B the largest mapped entry or 1.
// 2. A changed later token leaves earlier rows bit for bit.
// 3. Reversing the earlier tokens leaves the last row the same within that bound, and moves some earlier row.
// 4. From text: the result is the model on the embedded rows.
// 5. Page outputs, the third row at (5, 5), and 1000*1001/2*64 = 32032000 score multiply-adds by counting.
public class BkSelfAttention {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-self-attention " + what);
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

    static double[] map(double[][] w, double[] x) {
        double[] out = new double[w.length];
        for (int a = 0; a < w.length; a++) {
            for (int c = 0; c < x.length; c++) {
                out[a] += w[a][c] * x[c];
            }
        }
        return out;
    }

    static double[] model(double[][] x, int i, double[][] wq, double[][] wk, double[][] wv) {
        double[] q = map(wq, x[i]);
        double[] y = new double[wv.length];
        double sum = 0;
        for (int j = 0; j <= i; j++) {
            double[] k = map(wk, x[j]), v = map(wv, x[j]);
            double s = 0;
            for (int c = 0; c < q.length; c++) {
                s += q[c] * k[c];
            }
            double e = Math.exp(s / Math.sqrt(q.length));
            sum += e;
            for (int c = 0; c < y.length; c++) {
                y[c] += e * v[c];
            }
        }
        for (int c = 0; c < y.length; c++) {
            y[c] /= sum;
        }
        return y;
    }

    /** Entries of x and the maps are in [-1, 1], so a mapped entry is at most d. */
    static double tol(int n, int d, int dk) {
        return 8 * (n + d + dk + 8) * Math.ulp(1.0) * (1 + (double) dk * d * d) * d;
    }

    static boolean near(double[] a, double[] b, double t) {
        for (int c = 0; c < a.length; c++) {
            if (Math.abs(a[c] - b[c]) > t) {
                return false;
            }
        }
        return a.length == b.length;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int movedEarlier = 0, cases = 0;
        for (int t = 0; t < 400; t++) {
            int n = 3 + r.nextInt(6), d = 1 + r.nextInt(4), dk = 1 + r.nextInt(3), dv = 1 + r.nextInt(3);
            double[][] x = mat(r, n, d), wq = mat(r, dk, d), wk = mat(r, dk, d), wv = mat(r, dv, d);
            double[][] y = SelfAttention.selfAttention(x, wq, wk, wv);
            check(y.length == n && y[0].length == dv, "shape n by dv");
            for (int i = 0; i < n; i++) {
                check(near(y[i], model(x, i, wq, wk, wv), tol(n, d, dk)), "model");
            }
            int later = 1 + r.nextInt(n - 1);
            double[][] x2 = x.clone();
            x2[later] = mat(r, 1, d)[0];
            double[][] z = SelfAttention.selfAttention(x2, wq, wk, wv);
            for (int i = 0; i < later; i++) {
                check(java.util.Arrays.equals(z[i], y[i]), "a later token moved an earlier row");
            }
            double[][] back = x.clone();
            for (int i = 0; i < n - 1; i++) {
                back[i] = x[n - 2 - i];
            }
            double[][] b = SelfAttention.selfAttention(back, wq, wk, wv);
            check(near(b[n - 1], y[n - 1], 2 * tol(n, d, dk)), "order of earlier tokens read by the last row");
            cases++;
            movedEarlier += near(b[0], y[0], 2 * tol(n, d, dk)) ? 0 : 1;
        }
        check(movedEarlier == cases, "the reversal is a real change");

        List<int[]> merges = new ArrayList<>();
        double[][] table = mat(r, 257, 3);
        double[][] wq = mat(r, 2, 3), wk = mat(r, 2, 3), wv = mat(r, 2, 3);
        double[][] got = SelfAttention.ofText(table, merges, "lower", wq, wk, wv);
        double[][] rows = TokenEmbedding.tokenEmbedding(table, merges, "lower");
        check(got.length == 5, "one row per token");
        for (int i = 0; i < 5; i++) {
            check(near(got[i], model(rows, i, wq, wk, wv), tol(5, 3, 2)), "from text");
        }

        double[][] id = {{1, 0}, {0, 1}};
        double[][] y = SelfAttention.selfAttention(new double[][] {{1, 0}, {0, 1}, {1, 1}}, id, id, id);
        check(near(y[0], new double[] {1, 0}, 0), "page row 1");
        check(near(y[1], new double[] {0.3302, 0.6698}, 5e-5), "page row 2");
        check(near(y[2], new double[] {0.7517, 0.7517}, 5e-5), "page row 3");
        double[][] z = SelfAttention.selfAttention(new double[][] {{1, 0}, {0, 1}, {5, 5}}, id, id, id);
        check(java.util.Arrays.equals(z[0], y[0]) && java.util.Arrays.equals(z[1], y[1]), "page third row changed");
        long ops = 0;
        for (int i = 0; i < 1000; i++) {
            for (int j = 0; j <= i; j++) {
                ops += 64;
            }
        }
        check(ops == 32032000L && ops == 500500L * 64, "page score count");
        System.out.println("OK B-self-attention checks=" + checks);
        if (args.length > 0) {
            System.out.println(java.util.Arrays.deepToString(y));
        }
    }
}
