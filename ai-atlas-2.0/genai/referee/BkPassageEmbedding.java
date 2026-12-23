// V1 · 2026-12-23 15:33 CST
import atlas.PassageEmbedding;
import atlas.TokenEmbedding;
import atlas.TransformerBlock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

// Model: with no merges a token id is the byte, so rows are picked from the table by hand, run through
// the transformer block (a need), then averaged and divided by the length here.
// 1. Vector equals the model within 8 (n + d + 4) eps; length 1; size d for every n.
// 2. Dot of two vectors equals the cosine of the two unscaled means.
// 3. Causal mask: changing the last token leaves earlier outputs bit for bit.
// 4. Empty text and zero vector refused; summing without dividing by n gives the same direction.
// 5. Page: (3,0),(1,4) gives (0.7071, 0.7071).
// Left out: what an average of several topics means, which training decides.
public class BkPassageEmbedding {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-passage-embedding " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = r.nextDouble() - 0.5;
            }
        }
        return a;
    }

    static TransformerBlock.Weights weights(Random r, int d, int heads, int dk) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[heads][][];
        w.wk = new double[heads][][];
        w.wv = new double[heads][][];
        for (int h = 0; h < heads; h++) {
            w.wq[h] = mat(r, dk, d);
            w.wk[h] = mat(r, dk, d);
            w.wv[h] = mat(r, dk, d);
        }
        w.wo = mat(r, d, heads * dk);
        w.g1 = mat(r, 1, d)[0];
        w.s1 = mat(r, 1, d)[0];
        w.g2 = mat(r, 1, d)[0];
        w.s2 = mat(r, 1, d)[0];
        w.w1 = mat(r, 2 * d, d);
        w.b1 = mat(r, 1, 2 * d)[0];
        w.w2 = mat(r, d, 2 * d);
        w.b2 = mat(r, 1, d)[0];
        return w;
    }

    static String text(Random r, int n) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) {
            s.append((char) ('a' + r.nextInt(26)));
        }
        return s.toString();
    }

    static double[] mean(double[][] rows) {
        double[] m = new double[rows[0].length];
        for (double[] row : rows) {
            for (int c = 0; c < m.length; c++) {
                m[c] += row[c];
            }
        }
        for (int c = 0; c < m.length; c++) {
            m[c] /= rows.length;
        }
        return m;
    }

    static double dot(double[] a, double[] b) {
        double s = 0;
        for (int c = 0; c < a.length; c++) {
            s += a[c] * b[c];
        }
        return s;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 200; t++) {
            int d = 2 + r.nextInt(5);
            double[][] table = mat(r, 256, d);
            TransformerBlock.Weights w = weights(r, d, 1 + r.nextInt(2), 1 + r.nextInt(3));
            double[][] means = new double[2][], es = new double[2][];
            for (int k = 0; k < 2; k++) {
                int n = 1 + r.nextInt(12);
                String s = text(r, n);
                double[][] x = new double[n][];
                for (int i = 0; i < n; i++) {
                    x[i] = table[s.charAt(i)].clone();
                }
                check(Arrays.deepEquals(x, TokenEmbedding.tokenEmbedding(table, new ArrayList<>(), s)), "byte ids");
                double[][] h = TransformerBlock.transformerBlock(x, w);
                means[k] = mean(h);
                es[k] = PassageEmbedding.passageEmbedding(table, new ArrayList<>(), s, w);
                check(es[k].length == d, "size d");
                double tol = 8 * (n + d + 4) * Math.ulp(1.0);
                double len = Math.sqrt(dot(means[k], means[k]));
                for (int c = 0; c < d; c++) {
                    check(Math.abs(es[k][c] - means[k][c] / len) <= tol, "model");
                }
                check(Math.abs(dot(es[k], es[k]) - 1) <= tol, "unit length");
                double[] sum = means[k].clone();
                for (int c = 0; c < d; c++) {
                    sum[c] *= n;
                }
                double[] u = PassageEmbedding.unit(sum);
                for (int c = 0; c < d; c++) {
                    check(Math.abs(u[c] - es[k][c]) <= tol, "size removed");
                }
                if (n > 1) {
                    double[][] x2 = x.clone();
                    x2[n - 1] = table[r.nextInt(256)].clone();
                    double[][] h2 = TransformerBlock.transformerBlock(x2, w);
                    for (int i = 0; i < n - 1; i++) {
                        check(Arrays.equals(h[i], h2[i]), "earlier tokens cannot read later ones");
                    }
                }
            }
            double cos = dot(means[0], means[1]) / Math.sqrt(dot(means[0], means[0]) * dot(means[1], means[1]));
            check(Math.abs(PassageEmbedding.dot(es[0], es[1]) - cos) <= 8 * (24 + d + 4) * Math.ulp(1.0), "cosine");
        }
        boolean refused = false;
        try {
            PassageEmbedding.passageEmbedding(mat(r, 256, 2), new ArrayList<>(), "", weights(r, 2, 1, 2));
        } catch (IllegalArgumentException no) {
            refused = true;
        }
        check(refused, "empty text");
        refused = false;
        try {
            PassageEmbedding.unit(new double[] {0, 0});
        } catch (IllegalArgumentException no) {
            refused = true;
        }
        check(refused, "zero vector");
        double[] page = PassageEmbedding.pool(new double[][] {{3, 0}, {1, 4}});
        check(Math.abs(page[0] - 0.7071) <= 5e-5 && Math.abs(page[1] - 0.7071) <= 5e-5, "page vector");
        System.out.println("OK B-passage-embedding checks=" + checks);
        if (args.length > 0) {
            System.out.println(page[0] + " " + page[1]);
        }
    }
}
