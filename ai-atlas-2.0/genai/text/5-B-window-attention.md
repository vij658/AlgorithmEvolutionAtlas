<!-- V2 · 2026-12-23 15:37 CST -->
# B-window-attention · Looking back only a fixed distance

Layer 5 · level 12 · keep or derive: DERIVE

## The pressure

The cache gains a row with every token and every step reads all rows. A conversation that never ends runs out of memory.

## The block

**Picture.** A reading slot that moves with the writer. The newest w tokens are visible; each new one pushes the oldest out.

**Rule.** `allowed(i, j) = i − w < j <= i`. In the cache: drop the oldest rows until w − 1 remain, then append the new one and attend.

**Cost.** Memory `2·w·d` per head and layer and w rows read per step, whatever the length.

**Breaks when.** the answer needs a token further back than the reach of the stack; a test can plant a fact early and ask for it late.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derive it from B-kv-cache: a row that no later query may read need not be stored. One layer sees w positions. A second layer reads states that already mix w positions, so influence travels w − 1 further back per layer, at most `L·(w − 1)` in L layers. That is a path, not a promise: what is carried that far may be faint. It is not the same output as full attention once the text is longer than w.

**Fact** F-S1-061: Longformer limited most attention to a local window so that cost grows linearly with length, as of 2026-12-23. F-S1-062: Mistral 7B let each token attend to a window of 4096 positions and kept the cache in a rolling buffer of that size, as of 2026-12-23.

**Story** [label: documented] Longformer paired the window with a few tokens that see everything [src: src-beltagy-2020].

## In numbers

With 32 layers and w = 4096 the reach is 131040 positions (drill DR-L5a-017). In the test run with w = 3, the ring cache equals full attention under the window mask bit for bit and never holds more than 3 rows.

## In code

Uses: `KvCache`

```java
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
```

## On the shelf

`torch.triu` and `torch.tril` together build the band of allowed pairs.

## Referee

`BkWindowAttention`: the ring cache against windowed attention written here and, bit for bit, the masked full one; never more than w rows; reach through stacked layers by perturbing the first token; the page numbers.
