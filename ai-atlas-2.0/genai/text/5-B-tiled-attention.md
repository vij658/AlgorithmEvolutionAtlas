<!-- V2 · 2026-12-23 15:37 CST -->
# B-tiled-attention · Attention in blocks that stay near the processor

Layer 5 · level 6 · keep or derive: DERIVE

## The pressure

Attention over 4096 tokens has millions of scores. Writing them to the large, slow memory and reading them back moves more bytes than the queries, keys and values themselves, while the processor waits.

## The block

**Picture.** Work through the keys a tile at a time. Each query keeps a running total and a running maximum, updates them from the tile, and the tile's scores are forgotten.

**Rule.** For each new score s of query i: `top' = max(top, s)`, rescale the running sum and output by `exp(top − top')`, then add `exp(s − top')` and `exp(s − top')·v_j`. Divide by the sum at the end.

**Cost.** Arithmetic is the same as before. Extra memory is one sum and one maximum per query, linear in n instead of n × n.

**Breaks when.** the tile is so small that keys and values are read over and over: then tiling moves more bytes, not fewer. The traffic model below can test it.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derive it from softmax. Multiplying every exponential by the same constant leaves the weights unchanged, so the reference maximum may move while the sum is being built, as long as the old partial sums are rescaled. The order of keys then does not matter, and the result equals ordinary attention up to rounding. By A-traffic-floor, fewer bytes through slow memory lowers the floor whenever reading was the larger term.

**Fact** F-S1-126: FlashAttention never writes the full score matrix to GPU main memory, keeps running softmax totals per row, and needs extra memory linear in length, as of 2026-12-23.

**Story** [label: documented] Dao and others named the cost as traffic between memories, not arithmetic, and tiled for it [src: src-dao-2022].

## In numbers

Model: n = 4096, width 64, 2 bytes. Stored scores move 69206016 bytes (drill DR-L5a-015); tiles of 512 queries move 9437184 (drill DR-L5a-016). On the made-up machine above the floor falls from about 69 to about 21 microseconds, and arithmetic is now the larger term.

## In code

Uses: `TrafficFloor`

```java
package atlas;

/** Causal attention one tile of keys at a time, with a running softmax: no score matrix is stored. */
public class TiledAttention {
    public static double[][] tiledAttention(double[][] q, double[][] k, double[][] v, int tile) {
        int n = q.length;
        double[][] out = new double[n][v[0].length];
        double[] top = new double[n];
        double[] sum = new double[n];
        java.util.Arrays.fill(top, Double.NEGATIVE_INFINITY);
        for (int from = 0; from < n; from += tile) {
            for (int i = from; i < n; i++) {
                for (int j = from; j < Math.min(from + tile, i + 1); j++) {
                    double score = 0;
                    for (int c = 0; c < q[i].length; c++) {
                        score += q[i][c] * k[j][c];
                    }
                    score /= Math.sqrt(q[i].length);
                    if (score > top[i]) {
                        double shrink = Math.exp(top[i] - score);
                        sum[i] *= shrink;
                        for (int c = 0; c < out[i].length; c++) {
                            out[i][c] *= shrink;
                        }
                        top[i] = score;
                    }
                    double weight = Math.exp(score - top[i]);
                    sum[i] += weight;
                    for (int c = 0; c < out[i].length; c++) {
                        out[i][c] += weight * v[j][c];
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) {
            for (int c = 0; c < out[i].length; c++) {
                out[i][c] /= sum[i];
            }
        }
        return out;
    }

    /** Model of slow-memory traffic when the n x n scores are written out and read back. */
    public static long storedBytes(long n, int d, int bytesEach) {
        return (4 * n * d + 2 * n * n) * bytesEach;
    }

    /** The same for tiles of r queries: keys and values are read once for every tile of queries. */
    public static long tiledBytes(long n, int d, int bytesEach, long r) {
        return (2 * n * d + (n + r - 1) / r * 2 * n * d) * bytesEach;
    }

    /** Least seconds: n^2/2 causal pairs, d multiply-adds each for score and average, 2 operations each. */
    public static double seconds(long n, int d, long bytesMoved, double rate, double bandwidth) {
        return TrafficFloor.trafficFloor(2.0 * n * n * d, bytesMoved, rate, bandwidth);
    }
}
```

## On the shelf

`torch.nn.functional.scaled_dot_product_attention` can choose such a kernel.

## Referee

`BkTiledAttention`: the tiled sum equals attention written out in full for every tile size; bytes counted loop by loop for stored and tiled scores; tiny tiles move more; the page numbers.
