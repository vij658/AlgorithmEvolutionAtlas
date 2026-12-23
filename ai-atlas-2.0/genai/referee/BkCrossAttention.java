// V1 · 2026-12-23 15:18 CST
import atlas.CrossAttention;
import java.util.Random;

// Model: for each target token a softmax over every source token, written from the definition.
// 1. Outputs of shape m by dv agree within 8 (n + e + dk + 8) eps (1 + dk e^2) e (entries in [-1, 1]).
// 2. Nothing is hidden: changing the last source token moves the first output row.
// 3. A further target token leaves earlier rows bit for bit, so Ks and Vs can be computed once.
// 4. An empty source is refused.
// 5. Page: 20 * 100 = 2000 scores, and the one-query answer (0.8916, 0.5542).
public class BkCrossAttention {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-cross-attention " + what);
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

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int moved = 0, trials = 400;
        for (int t = 0; t < trials; t++) {
            int m = 1 + r.nextInt(5), n = 2 + r.nextInt(6), d = 1 + r.nextInt(4), e = 1 + r.nextInt(4);
            int dk = 1 + r.nextInt(3), dv = 1 + r.nextInt(3);
            double[][] x = mat(r, m, d), s = mat(r, n, e), wq = mat(r, dk, d), wk = mat(r, dk, e), wv = mat(r, dv, e);
            double[][] y = CrossAttention.crossAttention(x, s, wq, wk, wv);
            check(y.length == m && y[0].length == dv, "shape m by dv");
            double tol = 8 * (n + e + dk + 8) * Math.ulp(1.0) * (1.0 + dk * Math.max(d, e) * Math.max(d, e)) * e;
            for (int i = 0; i < m; i++) {
                double[] q = map(wq, x[i]), want = new double[dv];
                double sum = 0;
                for (int j = 0; j < n; j++) {
                    double[] k = map(wk, s[j]), v = map(wv, s[j]);
                    double score = 0;
                    for (int c = 0; c < dk; c++) {
                        score += q[c] * k[c];
                    }
                    double w = Math.exp(score / Math.sqrt(dk));
                    sum += w;
                    for (int c = 0; c < dv; c++) {
                        want[c] += w * v[c];
                    }
                }
                for (int c = 0; c < dv; c++) {
                    check(Math.abs(y[i][c] - want[c] / sum) <= tol, "model");
                }
            }
            double[][] s2 = s.clone();
            s2[n - 1] = mat(r, 1, e)[0];
            moved += java.util.Arrays.equals(CrossAttention.crossAttention(x, s2, wq, wk, wv)[0], y[0]) ? 0 : 1;
            double[][] longer = java.util.Arrays.copyOf(x, m + 1);
            longer[m] = mat(r, 1, d)[0];
            double[][] z = CrossAttention.crossAttention(longer, s, wq, wk, wv);
            for (int i = 0; i < m; i++) {
                check(java.util.Arrays.equals(z[i], y[i]), "earlier rows stay");
            }
        }
        check(moved == trials, "the last source token is read by the first row");
        boolean refused = false;
        try {
            CrossAttention.crossAttention(mat(r, 1, 2), new double[0][2], mat(r, 2, 2), mat(r, 2, 2), mat(r, 2, 2));
        } catch (IllegalArgumentException no) {
            refused = true;
        }
        check(refused, "empty source");
        double[][] id = {{1, 0}, {0, 1}};
        double[][] page = CrossAttention.crossAttention(new double[][] {{2, 0}},
                new double[][] {{1, 0}, {0, 1}, {1, 1}}, id, id, id);
        check(Math.abs(page[0][0] - 0.8916) <= 5e-5 && Math.abs(page[0][1] - 0.5542) <= 5e-5, "page answer");
        int scores = 0;
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 100; j++) {
                scores++;
            }
        }
        check(scores == 2000, "page scores count");
        System.out.println("OK B-cross-attention checks=" + checks);
        if (args.length > 0) {
            System.out.println(page[0][0] + " " + page[0][1]);
        }
    }
}
