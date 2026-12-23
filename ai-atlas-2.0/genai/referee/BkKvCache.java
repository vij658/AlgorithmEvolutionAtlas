// V1 · 2026-12-23 15:36 CST
import atlas.KvCache;
import atlas.QueryKeyValue;
import atlas.ScaledDotProduct;
import java.util.Arrays;
import java.util.Random;

// Model: attention written here with no cache: at step t every key and value is made again from the inputs.
// Entries are in [-1, 1) and width at most 4, so scores are within 32 and both sides agree within 1e-12.
// 1. The cached step matches the model and, bit for bit, full causal attention over all rows.
// 2. A stored row never changes; the memory is 2 t d numbers.
// 3. Positions counted by running both loops equal positionsWithout and positionsWith.
// 4. An edit to an earlier token after it was stored, or to the weights, makes the cache wrong.
// 5. Page numbers: 624750 and 1499.
public class BkKvCache {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-kv-cache " + what);
            System.exit(1);
        }
        checks++;
    }


    static double[] apply(double[][] w, double[] x) {
        double[] y = new double[w.length];
        for (int a = 0; a < w.length; a++) {
            for (int c = 0; c < x.length; c++) {
                y[a] += w[a][c] * x[c];
            }
        }
        return y;
    }

    static double[] full(double[][] x, int t, double[][] wq, double[][] wk, double[][] wv) {
        double[] q = apply(wq, x[t]);
        double[] out = new double[wv.length];
        double sum = 0;
        for (int j = 0; j <= t; j++) {
            double[] k = apply(wk, x[j]), v = apply(wv, x[j]);
            double s = 0;
            for (int c = 0; c < q.length; c++) {
                s += q[c] * k[c];
            }
            double e = Math.exp(s / Math.sqrt(q.length));
            sum += e;
            for (int c = 0; c < out.length; c++) {
                out[c] += e * v[c];
            }
        }
        for (int c = 0; c < out.length; c++) {
            out[c] /= sum;
        }
        return out;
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

    static boolean near(double[] a, double[] b) {
        boolean ok = a.length == b.length;
        for (int c = 0; ok && c < a.length; c++) {
            ok = Math.abs(a[c] - b[c]) <= 1e-12;
        }
        return ok;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int stale = 0;
        for (int trial = 0; trial < 500; trial++) {
            int d = 1 + r.nextInt(4), n = 2 + r.nextInt(19);
            double[][] x = mat(r, n, d), wq = mat(r, d, d), wk = mat(r, d, d), wv = mat(r, d, d);
            double[][][] all = QueryKeyValue.queryKeyValue(x, wq, wk, wv);
            boolean[][] causal = new boolean[n][n];
            for (int i = 0; i < n; i++) {
                Arrays.fill(causal[i], 0, i + 1, true);
            }
            double[][] whole = ScaledDotProduct.scaledDotProduct(all[0], all[1], all[2], causal);
            KvCache.Cache cache = new KvCache.Cache();
            for (int t = 0; t < n; t++) {
                double[] got = KvCache.kvCache(cache, x[t], wq, wk, wv);
                check(near(got, full(x, t, wq, wk, wv)), "model step " + t);
                check(Arrays.equals(got, whole[t]), "bit for bit step " + t);
                long held = 0;
                for (int j = 0; j <= t; j++) {
                    check(near(cache.keys.get(j), apply(wk, x[j])) && near(cache.values.get(j), apply(wv, x[j])),
                            "row " + j + " after step " + t);
                    held += cache.keys.get(j).length + cache.values.get(j).length;
                }
                check(cache.length() == t + 1 && held == 2L * (t + 1) * d, "memory");
            }
            // edit the first token behind the cache's back
            for (int c = 0; c < d; c++) {
                x[0][c] = -x[0][c];
            }
            double[] after = mat(r, 1, d)[0];
            double[][] longer = Arrays.copyOf(x, n + 1);
            longer[n] = after;
            stale += near(KvCache.kvCache(cache, after, wq, wk, wv), full(longer, n, wq, wk, wv)) ? 0 : 1;
            stale += near(KvCache.kvCache(cache, after, wq, wk, mat(r, d, d)), full(longer, n, wq, wk, wv)) ? 0 : 1;
        }
        check(stale >= 990, "stale cache cases " + stale);
        for (int n = 1; n <= 40; n++) {
            for (int m = 1; m <= 40; m++) {
                long without = 0, with = n;
                for (int step = 0; step < m; step++) {
                    for (int position = 0; position < n + step; position++) {
                        without++;
                    }
                    with += step > 0 ? 1 : 0;
                }
                check(without == KvCache.positionsWithout(n, m) && with == KvCache.positionsWith(n, m),
                        "positions " + n + " " + m);
            }
        }
        check(KvCache.positionsWithout(1000, 500) == 624750 && KvCache.positionsWith(1000, 500) == 1499, "page");
        System.out.println("OK B-kv-cache checks=" + checks);
        if (args.length > 0) {
            System.out.println("stale " + stale + "/1000");
        }
    }
}
