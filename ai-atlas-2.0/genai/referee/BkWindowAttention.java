// V1 · 2026-12-23 15:36 CST
import atlas.KvCache;
import atlas.QueryKeyValue;
import atlas.ScaledDotProduct;
import atlas.WindowAttention;
import java.util.Arrays;
import java.util.Random;

// Model: attention of position t over positions t - w + 1 .. t, written here from the inputs.
// 1. The ring cache matches it (within 1e-12) and, bit for bit, full attention under that window; never more than
// w rows. 2. Equal to unwindowed attention while the text is at most w long, not after. 3. Stacked layers: a change
// to token 0 moves outputs through position L (w - 1) and no further. 4. Page: 131040, and at most 3 rows for w 3.
// Left out: how faint the far influence is.
public class BkWindowAttention {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-window-attention " + what);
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

    static double[] model(double[][] x, int t, int w, double[][] wq, double[][] wk, double[][] wv) {
        int d = wq.length;
        double[] q = new double[d], out = new double[d];
        for (int c = 0; c < d; c++) {
            q[c] = dot(wq[c], x[t]);
        }
        double sum = 0;
        for (int j = Math.max(0, t - w + 1); j <= t; j++) {
            double s = 0;
            for (int c = 0; c < d; c++) {
                s += q[c] * dot(wk[c], x[j]);
            }
            double e = Math.exp(s / Math.sqrt(d));
            sum += e;
            for (int c = 0; c < d; c++) {
                out[c] += e * dot(wv[c], x[j]);
            }
        }
        for (int c = 0; c < d; c++) {
            out[c] /= sum;
        }
        return out;
    }

    static double[][] layer(double[][] x, int w, double[][] wq, double[][] wk, double[][] wv) {
        KvCache.Cache cache = new KvCache.Cache();
        double[][] out = new double[x.length][];
        for (int t = 0; t < x.length; t++) {
            out[t] = WindowAttention.windowAttention(cache, x[t], w, wq, wk, wv);
            if (cache.length() != Math.min(t + 1, w)) {
                check(false, "rows held " + cache.length() + " at " + t + " w " + w);
            }
        }
        check(true, "rows");
        return out;
    }

    static int differ = 0;

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 500; trial++) {
            int d = 1 + r.nextInt(4), n = 1 + r.nextInt(16), w = 1 + r.nextInt(6);
            if (trial % 2 == 0) {
                w = 3;
            }
            double[][] x = mat(r, n, d), wq = mat(r, d, d), wk = mat(r, d, d), wv = mat(r, d, d);
            double[][] ring = layer(x, w, wq, wk, wv);
            boolean[][] allowed = new boolean[n][n], causal = new boolean[n][n];
            boolean[][] theirs = WindowAttention.mask(n, w);
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    allowed[i][j] = i - w < j && j <= i;
                    causal[i][j] = j <= i;
                    check(theirs[i][j] == allowed[i][j], "mask");
                }
            }
            double[][][] all = QueryKeyValue.queryKeyValue(x, wq, wk, wv);
            double[][] masked = ScaledDotProduct.scaledDotProduct(all[0], all[1], all[2], allowed);
            double[][] unwindowed = ScaledDotProduct.scaledDotProduct(all[0], all[1], all[2], causal);
            for (int t = 0; t < n; t++) {
                double[] want = model(x, t, w, wq, wk, wv);
                for (int c = 0; c < d; c++) {
                    check(Math.abs(ring[t][c] - want[c]) <= 1e-12, "model");
                }
                check(Arrays.equals(ring[t], masked[t]), "bit for bit at " + t);
                if (t < w) {
                    check(Arrays.equals(ring[t], unwindowed[t]), "short text");
                } else {
                    differ += Arrays.equals(ring[t], unwindowed[t]) ? 0 : 1;
                }
            }
        }
        check(differ > 500, "long texts equal full attention " + differ);
        for (int layers = 1; layers <= 4; layers++) {
            for (int w = 1; w <= 5; w++) {
                int n = layers * (w - 1) + 4;
                double[][] x = mat(r, n, 3), y = new double[n][];
                for (int i = 0; i < n; i++) {
                    y[i] = x[i].clone();
                }
                y[0][0] += 1;
                for (int l = 0; l < layers; l++) {
                    double[][] wq = mat(r, 3, 3), wk = mat(r, 3, 3), wv = mat(r, 3, 3);
                    x = layer(x, w, wq, wk, wv);
                    y = layer(y, w, wq, wk, wv);
                }
                int far = -1;
                for (int i = 0; i < n; i++) {
                    far = Arrays.equals(x[i], y[i]) ? far : i;
                }
                check(far == layers * (w - 1) && WindowAttention.reach(layers, w) == far,
                        "reach " + far + " layers " + layers + " w " + w);
            }
        }
        check(WindowAttention.reach(32, 4096) == 131040, "page");
        System.out.println("OK B-window-attention checks=" + checks);
        if (args.length > 0) {
            System.out.println("long positions that differ from full: " + differ);
        }
    }
}
