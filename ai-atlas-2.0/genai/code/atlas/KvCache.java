// V1 · 2026-12-23 15:26 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Keep the key and value of every token seen, so each new token computes only its own. */
public class KvCache {
    /** The stored keys and values of one head, one row per token. */
    public static class Cache {
        public final List<double[]> keys = new ArrayList<>();
        public final List<double[]> values = new ArrayList<>();

        public int length() {
            return keys.size();
        }

        /** Forget every token from position n on. */
        public void truncate(int n) {
            keys.subList(n, keys.size()).clear();
            values.subList(n, values.size()).clear();
        }

        /** Forget the oldest tokens until at most n are left. */
        public void keepLast(int n) {
            int drop = Math.max(0, keys.size() - n);
            keys.subList(0, drop).clear();
            values.subList(0, drop).clear();
        }
    }

    /** Store the new token's key and value, then let its query read everything stored. */
    public static double[] kvCache(Cache cache, double[] x, double[][] wq, double[][] wk, double[][] wv) {
        double[][][] qkv = QueryKeyValue.queryKeyValue(new double[][] {x}, wq, wk, wv);
        cache.keys.add(qkv[1][0]);
        cache.values.add(qkv[2][0]);
        return ScaledDotProduct.scaledDotProduct(qkv[0], cache.keys.toArray(new double[0][]),
                cache.values.toArray(new double[0][]), null)[0];
    }

    /** Token positions put through a layer to write m tokens after n, recomputing everything each time. */
    public static long positionsWithout(long n, long m) {
        return m * n + m * (m - 1) / 2;
    }

    /** The same with a cache: the prompt once, then each new token but the last once. */
    public static long positionsWith(long n, long m) {
        return n + m - 1;
    }
}
