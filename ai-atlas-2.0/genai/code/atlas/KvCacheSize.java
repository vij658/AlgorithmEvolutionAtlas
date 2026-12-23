// V1 · 2026-12-23 15:26 CST
package atlas;

/** Two numbers per token, layer, key-value head and head width. */
public class KvCacheSize {
    public static long numbers(int layers, int kvHeads, int headWidth, long tokens) {
        return 2L * layers * kvHeads * headWidth * tokens;
    }

    public static long kvCacheSize(int layers, int kvHeads, int headWidth, long tokens, int bits) {
        return BytesFromBits.bytesFromBits(numbers(layers, kvHeads, headWidth, tokens), bits);
    }

    /** The numbers really held by one head's cache: the formula with one layer and one head. */
    public static long held(KvCache.Cache cache) {
        long n = 0;
        for (int i = 0; i < cache.length(); i++) {
            n += cache.keys.get(i).length + cache.values.get(i).length;
        }
        return n;
    }

    /** Sequences of full length that fit beside the weights. */
    public static long sequences(long memoryBytes, long weightBytes, long bytesPerSequence) {
        return Math.max(0, memoryBytes - weightBytes) / bytesPerSequence;
    }
}
