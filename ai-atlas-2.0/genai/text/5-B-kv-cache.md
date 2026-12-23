<!-- V2 · 2026-12-23 15:35 CST -->
# B-kv-cache · Keeping keys and values

Layer 5 · level 11 · keep or derive: KEEP

## The pressure

Writing 500 tokens after a 1000-token prompt by running the whole text each time puts 624750 token positions through every layer. Almost all of that work repeats what the step before already did.

## The block

**Picture.** A notebook with one line per token read. Each new token adds its own line, then asks its question of every line. Old lines are never rewritten.

**Rule.** `K <- [K; x_t·W_k]`, `V <- [V; x_t·W_v]`, `o_t = softmax(q_t K^T / √d) V` with q_t = x_t·W_q of length d and K, V of shape (t × d).

**Cost.** Positions computed fall from `m·n + m(m−1)/2` to `n + m − 1` for a prompt of n and m new tokens. Each step still reads t rows, and the memory is 2·t·d numbers per head and layer.

**Breaks when.** an earlier row changes after it was stored: the weights are updated, or text before the end is edited. A program can compare the cached step with full attention; here they agree bit for bit.

**Unlocks.** B-kv-cache-size, B-speculative-decoding, B-window-attention, B-static-batching, B-prefix-cache, B-best-of-samples.

## Logic, Fact and Story

**Logic** Under a causal mask, row i of the attention output depends on tokens 1 to i only. So the key and value of token i are fixed the moment token i exists. Storing them trades arithmetic for memory and for the traffic of reading them back. The class shows one head of one layer; a model holds one such pair of lists for every key-value head of every layer.

**Fact** F-S1-065: Shazeer described incremental decoding that keeps earlier keys and values, and found that reloading them costs memory bandwidth, as of 2026-12-23.

**Story** [label: documented] Shazeer's 2019 note on faster decoding wrote out the incremental step and named its new cost [src: src-shazeer-2019].

## In numbers

For n = 1000 and m = 500, the positions fall from 624750 (drill DR-L5a-003) to 1499 (drill DR-L5a-004).

## In code

Uses: `QueryKeyValue`, `ScaledDotProduct`

```java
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
```

## On the shelf

No NumPy or PyTorch name. Model code often passes the stored pairs around as `past_key_values`, a name used in the Hugging Face Transformers library.

## Referee

`BkKvCache`: attention rebuilt without a cache at every step; full causal attention bit for bit; stored rows never change; positions counted by running both loops; an edited earlier token breaks it; the page numbers.
