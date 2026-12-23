// V1 · 2026-12-23 15:27 CST
import atlas.DecoderLanguageModel;
import atlas.TransformerBlock;
import java.util.Random;

// Model: a whole second decoder written here (marks, norms, masked attention, feed-forward, tied head)
// with a first-order rounding bound.  1. Outputs agree within twice the bound, 0 to 2 blocks.
// 2. Later tokens change no earlier row; without the mask they do.  3. The loss is the mean over n - 1 next tokens.
// 4. Zero table: ln 20.  Left out: the window limit, which the class does not have.
public class BkDecoderLanguageModel {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-decoder-language-model " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m, double scale) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = scale * (2 * r.nextDouble() - 1);
            }
        }
        return a;
    }

    /** Values and a bound on the rounding error of any one of them, on either side. */
    static class Num {
        final double[][] v;
        final double err;

        Num(double[][] v, double err) {
            this.v = v;
            this.err = err;
        }
    }

    static double top(double[][] a) {
        double m = 0;
        for (double[] row : a) {
            for (double x : row) {
                m = Math.max(m, Math.abs(x));
            }
        }
        return m;
    }

    static double[][] times(double[][] x, double[][] w) {
        double[][] y = new double[x.length][w.length];
        for (int a = 0; a < w.length; a++) {
            for (int c = 0; c < w[a].length; c++) {
                for (int i = 0; i < x.length; i++) {
                    y[i][a] += x[i][c] * w[a][c];
                }
            }
        }
        return y;
    }

    // |d n| <= (2 + sqrt d) |d x| / sd, since |n| <= sqrt d; gains and shifts are within 1.
    static Num norm(Num x, double[] g, double[] s) {
        int d = g.length;
        double[][] y = new double[x.v.length][d];
        double err = 0;
        for (int i = 0; i < x.v.length; i++) {
            double sum = 0, squares = 0;
            for (double a : x.v[i]) {
                sum += a;
                squares += a * a;
            }
            double mean = sum / d, var = 0;
            for (double a : x.v[i]) {
                var += (a - mean) * (a - mean);
            }
            double sd = Math.sqrt(var / d + 1e-5);
            for (int c = 0; c < d; c++) {
                y[i][c] = (x.v[i][c] - mean) / sd * g[c] + s[c];
            }
            err = Math.max(err, (2 + Math.sqrt(d)) * (x.err + (d + 8) * EPS * top(x.v)) / sd);
        }
        return new Num(y, err + 8 * EPS * (Math.sqrt(d) + 1));
    }

    static double mapError(Num x, double[][] w) {
        int d = x.v[0].length;
        return d * top(w) * (x.err + (d + 2) * EPS * top(x.v));
    }

    /** Heads of attention, mixed by wo (null: the one head as it is). causal hides j > i. */
    static Num attention(Num from, Num to, double[][][] wq, double[][][] wk, double[][][] wv, double[][] wo,
            boolean causal) {
        int m = from.v.length, n = to.v.length, heads = wq.length, dv = wv[0].length;
        double[][] joined = new double[m][heads * dv];
        double headErr = 0;
        for (int h = 0; h < heads; h++) {
            double[][] q = times(from.v, wq[h]), k = times(to.v, wk[h]), v = times(to.v, wv[h]);
            int dk = wq[h].length;
            double big = Math.max(top(q), Math.max(top(k), top(v)));
            double mapErr = Math.max(mapError(from, wq[h]), Math.max(mapError(to, wk[h]), mapError(to, wv[h])));
            double scoreErr = 2 * Math.sqrt(dk) * big * mapErr + (dk + 4) * EPS * Math.sqrt(dk) * big * big;
            double shareErr = 2 * scoreErr + (n + 4) * EPS;
            headErr = Math.max(headErr, mapErr + 2 * shareErr * big + (n + 4) * EPS * big);
            for (int i = 0; i < m; i++) {
                double[] weight = new double[n];
                for (int j = 0; j < n; j++) {
                    if (causal && j > i) {
                        continue;
                    }
                    double s = 0;
                    for (int c = 0; c < dk; c++) {
                        s += q[i][c] * k[j][c];
                    }
                    weight[j] = Math.exp(s / Math.sqrt(dk));
                }
                double sum = 0;
                for (double w : weight) {
                    sum += w;
                }
                for (int j = 0; j < n; j++) {
                    for (int c = 0; c < dv; c++) {
                        joined[i][h * dv + c] += weight[j] / sum * v[j][c];
                    }
                }
            }
        }
        if (wo == null) {
            return new Num(joined, headErr);
        }
        return new Num(times(joined, wo), mapError(new Num(joined, headErr), wo));
    }

    static Num plus(Num a, Num b) {
        double[][] y = new double[a.v.length][a.v[0].length];
        for (int i = 0; i < y.length; i++) {
            for (int c = 0; c < y[i].length; c++) {
                y[i][c] = a.v[i][c] + b.v[i][c];
            }
        }
        return new Num(y, a.err + b.err + 2 * EPS * top(y));
    }

    static Num ffn(Num x, TransformerBlock.Weights w) {
        double[][] hidden = times(x.v, w.w1);
        for (double[] row : hidden) {
            for (int c = 0; c < row.length; c++) {
                row[c] = (row[c] + w.b1[c] + Math.abs(row[c] + w.b1[c])) / 2;
            }
        }
        double hidErr = mapError(x, w.w1) + 3 * EPS * top(hidden);
        double[][] y = times(hidden, w.w2);
        for (double[] row : y) {
            for (int c = 0; c < row.length; c++) {
                row[c] += w.b2[c];
            }
        }
        return new Num(y, mapError(new Num(hidden, hidErr), w.w2) + 3 * EPS * top(y));
    }

    static Num selfStep(Num x, TransformerBlock.Weights w, boolean causal) {
        Num n = norm(x, w.g1, w.s1);
        return plus(x, attention(n, n, w.wq, w.wk, w.wv, w.wo, causal));
    }

    static Num feedStep(Num h, TransformerBlock.Weights w) {
        return plus(h, ffn(norm(h, w.g2, w.s2), w));
    }

    static double[] vec(Random r, int n, double scale) {
        return mat(r, 1, n, scale)[0];
    }

    static TransformerBlock.Weights weights(Random r, int heads, int dh, int dff, double scale) {
        int d = heads * dh;
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[heads][][];
        w.wk = new double[heads][][];
        w.wv = new double[heads][][];
        for (int h = 0; h < heads; h++) {
            w.wq[h] = mat(r, dh, d, scale);
            w.wk[h] = mat(r, dh, d, scale);
            w.wv[h] = mat(r, dh, d, scale);
        }
        w.wo = mat(r, d, d, scale);
        w.g1 = vec(r, d, 1);
        w.s1 = vec(r, d, 1);
        w.g2 = vec(r, d, 1);
        w.s2 = vec(r, d, 1);
        w.w1 = mat(r, dff, d, scale);
        w.b1 = vec(r, dff, scale);
        w.w2 = mat(r, d, dff, scale);
        w.b2 = vec(r, d, scale);
        return w;
    }

    /** Largest difference between two matrices of one shape. */
    static double gap(double[][] a, double[][] b) {
        check(a.length == b.length && a[0].length == b[0].length, "shape");
        double m = 0;
        for (int i = 0; i < a.length; i++) {
            for (int c = 0; c < a[i].length; c++) {
                m = Math.max(m, Math.abs(a[i][c] - b[i][c]));
            }
        }
        return m;
    }

    static Num head(Num h, double[] g, double[] s, double[][] table) {
        Num n = norm(h, g, s);
        double[][] y = times(n.v, table);
        for (double[] row : y) {
            double[] score = row.clone();
            for (int t = 0; t < row.length; t++) {
                double inverse = 0;
                for (double other : score) {
                    inverse += Math.exp(other - score[t]);
                }
                row[t] = 1 / inverse;
            }
        }
        return new Num(y, 2 * mapError(n, table) + (table.length + 4) * EPS);
    }

    /** Table rows plus the sine and cosine marks, from the usual formula. */
    static Num embed(int[] ids, double[][] table) {
        int d = table[0].length;
        double[][] x = new double[ids.length][d];
        for (int i = 0; i < ids.length; i++) {
            for (int c = 0; c < d; c++) {
                double angle = i * Math.exp(-Math.log(10000) * (c - c % 2) / d);
                x[i][c] = table[ids[i]][c] + (c % 2 == 0 ? Math.sin(angle) : Math.cos(angle));
            }
        }
        return new Num(x, 16 * EPS * (ids.length + 1));
    }

    static int[] ids(Random r, int n, int vocabulary) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = r.nextInt(vocabulary);
        }
        return a;
    }

    static Num model(int[] ids, double[][] table, TransformerBlock.Weights[] blocks, double[] g, double[] s,
            boolean causal) {
        Num h = embed(ids, table);
        for (TransformerBlock.Weights w : blocks) {
            h = feedStep(selfStep(h, w, causal), w);
        }
        return head(h, g, s, table);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double widest = 0;
        int leaks = 0;
        for (int t = 0; t < 150; t++) {
            int heads = 1 + r.nextInt(2), dh = 2, d = heads * dh, v = 2 + r.nextInt(6), n = 2 + r.nextInt(4);
            int layers = t % 3;
            TransformerBlock.Weights[] blocks = new TransformerBlock.Weights[layers];
            for (int l = 0; l < layers; l++) {
                blocks[l] = weights(r, heads, dh, 1 + r.nextInt(5), 0.25);
            }
            double[][] table = mat(r, v, d, 0.5);
            double[] g = vec(r, d, 1), s = vec(r, d, 1);
            int[] text = ids(r, n, v);
            double[][] p = DecoderLanguageModel.decoderLanguageModel(text, table, blocks, g, s);
            Num want = model(text, table, blocks, g, s, true);
            widest = Math.max(widest, want.err);
            check(want.err < 1e-3, "the bound is small enough to tell models apart");
            check(gap(p, want.v) <= 2 * want.err, "model");
            int j = 1 + r.nextInt(n - 1);
            int[] other = text.clone();
            other[j] = (text[j] + 1) % v;
            double[][] q = DecoderLanguageModel.decoderLanguageModel(other, table, blocks, g, s);
            for (int i = 0; i < j; i++) {
                check(java.util.Arrays.equals(p[i], q[i]), "no look ahead");
            }
            if (layers > 0) {
                Num a = model(text, table, blocks, g, s, false), b = model(other, table, blocks, g, s, false);
                if (Math.abs(a.v[j - 1][0] - b.v[j - 1][0]) > 2 * (a.err + b.err)) {
                    leaks++;
                }
            }
            double mean = 0;
            for (int i = 0; i + 1 < n; i++) {
                mean -= Math.log(model(java.util.Arrays.copyOf(text, i + 1), table, blocks, g, s, true).v[i][text[i + 1]]);
            }
            mean /= n - 1;
            double got = DecoderLanguageModel.loss(text, table, blocks, g, s);
            double least = 1;
            for (int i = 0; i + 1 < n; i++) {
                least = Math.min(least, want.v[i][text[i + 1]]);
            }
            check(Math.abs(got - mean) <= 4 * want.err / least + 16 * EPS * (1 + mean), "loss");
        }
        check(leaks > 0, "without the mask a row reads the next token");
        TransformerBlock.Weights[] two = {weights(r, 2, 2, 5, 0.25), weights(r, 2, 2, 5, 0.25)};
        double[][] zero = new double[20][4];
        double[] g = vec(r, 4, 1), s = vec(r, 4, 1);
        int[] text = {3, 1, 4, 1, 5};
        check(Math.abs(DecoderLanguageModel.loss(text, zero, two, g, s) - Math.log(20)) <= 64 * EPS, "ln 20");
        check(Math.abs(Math.log(20) - 2.996) <= 5e-4, "page loss");
        double[][] table = mat(r, 20, 4, 0.5);
        double[][] p = DecoderLanguageModel.decoderLanguageModel(text, table, two, g, s);
        double[][] q = DecoderLanguageModel.decoderLanguageModel(new int[] {3, 1, 4, 9, 5}, table, two, g, s);
        check(java.util.Arrays.equals(p[2], q[2]), "page: fourth token, third row");
        check(!java.util.Arrays.equals(p[3], q[3]), "the fourth row does change");
        System.out.println("OK B-decoder-language-model checks=" + checks);
        if (args.length > 0) {
            System.out.println("largest rounding bound " + widest + ", unmasked leaks " + leaks);
        }
    }
}
