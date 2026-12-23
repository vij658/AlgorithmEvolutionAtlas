// V1 · 2026-12-23 15:27 CST
import atlas.TransformerBlock;
import java.util.Random;

// Model: a second norm, masked attention and feed-forward written here, with a first-order rounding bound.
// 1. Outputs agree within twice the bound.  2. A later row changes no earlier row.  3. Wo = W2 = 0 gives x + b2:
// the input itself only when b2 is 0 too.  4. Weights counted from the arrays; 3150336.  5. Widths and stacking.
public class BkTransformerBlock {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-transformer-block " + what);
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

    static long held(TransformerBlock.Weights w) {
        long n = 0;
        for (double[][][] set : new double[][][][] {w.wq, w.wk, w.wv}) {
            for (double[][] m : set) {
                n += (long) m.length * m[0].length;
            }
        }
        for (double[][] m : new double[][][] {w.wo, w.w1, w.w2}) {
            n += (long) m.length * m[0].length;
        }
        return n + w.g1.length + w.s1.length + w.g2.length + w.s2.length + w.b1.length + w.b2.length;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double widest = 0;
        for (int t = 0; t < 300; t++) {
            int heads = 1 + r.nextInt(2), dh = 1 + r.nextInt(2), d = heads * dh, n = 1 + r.nextInt(5);
            int f = 1 + r.nextInt(6);
            TransformerBlock.Weights w = weights(r, heads, dh, f, 0.5);
            double[][] x = mat(r, n, d, 1);
            double[][] y = TransformerBlock.transformerBlock(x, w);
            Num want = feedStep(selfStep(new Num(x, 0), w, true), w);
            widest = Math.max(widest, want.err);
            check(want.err < 1e-4, "the bound is small enough to tell models apart");
            check(gap(y, want.v) <= 2 * want.err, "model");
            check(held(w) == 4L * d * d + 2L * d * f + f + 5L * d, "weights");
            int j = r.nextInt(n);
            double[][] later = x.clone();
            later[j] = mat(r, 1, d, 1)[0];
            double[][] z = TransformerBlock.transformerBlock(later, w);
            for (int i = 0; i < j; i++) {
                check(java.util.Arrays.equals(y[i], z[i]), "mask");
            }
            w.wo = new double[d][d];
            w.w2 = new double[d][f];
            double[][] shifted = TransformerBlock.transformerBlock(x, w);
            for (int i = 0; i < n; i++) {
                for (int c = 0; c < d; c++) {
                    check(shifted[i][c] == x[i][c] + w.b2[c], "Wo and W2 zero leave x + b2");
                }
            }
            w.b2 = new double[d];
            check(gap(TransformerBlock.transformerBlock(x, w), x) == 0, "identity");
            // Stacked with a fixed b2 and nothing after the last block, the size grows with the depth.
            w.b2 = new double[d];
            java.util.Arrays.fill(w.b2, 1);
            double[][] deep = x;
            for (int l = 0; l < 20; l++) {
                deep = TransformerBlock.transformerBlock(deep, w);
            }
            check(deep[0][0] >= 19, "scale left free");
        }
        check(4L * 512 * 512 + 2L * 512 * 2048 + 2048 + 5 * 512 == 3150336L, "page weights");
        TransformerBlock.Weights narrow = weights(r, 2, 2, 3, 0.5);
        narrow.wo = mat(r, 3, 4, 0.5);
        boolean refused = false;
        try {
            TransformerBlock.transformerBlock(mat(r, 2, 4, 1), narrow);
        } catch (ArrayIndexOutOfBoundsException e) {
            refused = true;
        }
        check(refused, "a narrower output cannot be added");
        System.out.println("OK B-transformer-block checks=" + checks);
        if (args.length > 0) {
            System.out.println("largest rounding bound " + widest);
        }
    }
}
