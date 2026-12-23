<!-- V2 · 2026-12-23 15:35 CST -->
# B-kv-cache-size · Bytes of the cache

Layer 5 · level 12 · keep or derive: KEEP

## The pressure

The weights are loaded once, but every running request brings its own cache. With many long requests the caches together outgrow the weights and no further request fits.

## The block

**Picture.** A box with four edges: layers, key-value heads, head width, tokens held. Double it for keys and values, then give every number its bytes.

**Rule.** `bytes = 2 · L · h_kv · d_head · t · bits / 8` for one sequence, with L layers, h_kv key-value heads, d_head the head width and t the tokens held. A batch multiplies by the number of sequences.

**Cost.** Linear in every edge. Heads that share keys and values divide it by the number of query heads per key-value head.

**Breaks when.** the measured cache of a running model differs from the formula by more than the allocator's rounding: the model stores something else, such as another width or format per layer.

**Unlocks.** B-paged-cache, B-serving-admission, B-token-capacity-plan.

## Logic, Fact and Story

**Logic** B-kv-cache stores one key and one value of width d_head per token in each head. B-grouped-query-attention lets h_kv be smaller than the number of query heads, and only h_kv counts. A-bytes-from-bits turns numbers into bytes. The weights do not appear: cache and weights are separate bills.

**Fact** F-S1-066: Pope and others worked out that for a model above 500 billion parameters with multi-head attention, at batch 512 and 2048 tokens, the cache can be about three times the weights, as of 2026-12-23.

**Story** [label: documented] The same study of transformer serving made this count to show where memory goes [src: src-pope-2022].

## In numbers

With 32 layers, 32 key-value heads of width 128, 4096 tokens and 16 bits, one sequence takes 2147483648 bytes (drill DR-L5a-005). With 8 key-value heads it takes 536870912 (drill DR-L5a-006). In 48·10^9 bytes of memory holding 14·10^9 bytes of weights, 63 such sequences fit (drill DR-L5a-007).

## In code

Uses: `KvCache`, `BytesFromBits`

```java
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
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkKvCacheSize`: the cache walked number by number and bit by bit; batch and shared heads; a real one-head cache's count; capacity by placing sequences one at a time; the page numbers.
