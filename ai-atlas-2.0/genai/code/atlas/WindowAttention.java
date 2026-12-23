// V1 · 2026-12-23 15:26 CST
package atlas;

/** Each token reads only the last w positions, itself included, so the cache stops growing. */
public class WindowAttention {
    public static double[] windowAttention(KvCache.Cache cache, double[] x, int window,
            double[][] wq, double[][] wk, double[][] wv) {
        cache.keepLast(window - 1);
        return KvCache.kvCache(cache, x, wq, wk, wv);
    }

    /** The same rule as a mask: j may be read from i when i - window < j <= i. */
    public static boolean[][] mask(int n, int window) {
        boolean[][] allowed = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = Math.max(0, i - window + 1); j <= i; j++) {
                allowed[i][j] = true;
            }
        }
        return allowed;
    }

    /** How many positions back a token can still be influenced through a stack of layers. */
    public static long reach(int layers, int window) {
        return (long) layers * (window - 1);
    }
}
