<!-- V2 · 2026-12-23 15:17 CST -->
# B-query-key-value · Queries, keys and values

Layer 2 · level 1 · keep or derive: KEEP

## The pressure

A window of the last few tokens cannot know that the word it needs stood a page back. A position must be able to choose what to read, and the choice must depend on what it is reading now.

## The block

**Picture.** Each position writes three notes from its own vector. The query says what it is looking for, the key says what it can be found by, and the value is what it hands over when chosen.

**Rule.** `Q = X Wq^T, K = X Wk^T, V = X Wv^T` where X: (n × d) holds one row per token, Wq and Wk: (dk × d), Wv: (dv × d). So row i of Q is Wq times row i of X. A look-up then returns `r = Σj wj · V[j]` with weights wj ≥ 0 that add to one.

**Cost.** 3 maps hold d·(2·dk + dv) weights and take n times that many multiply-adds.

**Breaks when.** a query and a key have different lengths, so no dot product between them exists; or the weights of a look-up do not add to one.

**Unlocks.** B-scaled-dot-product, B-rotary-position.

## Logic, Fact and Story

**Logic** Each map is the linear layer ai/B-linear-layer without a bias, so it is learned like any other weights. The answer of a look-up is an average, so by A-soft-lookup each coordinate of it stays between the smallest and largest value in that coordinate. Three separate maps let a token be searched for by one property and hand over another.

**Fact** none.

**Story** [label: documented] Bahdanau and others let a translator softly search the source sentence for the parts that matter to each target word, in place of one summary of fixed length [src: src-bahdanau-2014].

## In numbers

Take weights 0.25, 0.25, 0.5 on the values (4, 0), (8, 0), (2, 6). The look-up gives (1 + 2 + 1, 0 + 0 + 3) = (4, 3). With d = 512 and dk = dv = 64 the three maps hold 3 × 512 × 64 = 98304 weights (drill DR-L2a-001).

## In code

Uses: `SoftLookup`

```java
package atlas;

/** Three linear maps of the same vectors, and a weighted look-up over the values. */
public class QueryKeyValue {
    /** x is (n x d), w is (k x d); row i of the result is w times row i of x. No bias term. */
    public static double[][] linear(double[][] x, double[][] w) {
        double[][] out = new double[x.length][w.length];
        for (int i = 0; i < x.length; i++) {
            for (int r = 0; r < w.length; r++) {
                if (w[r].length != x[i].length) {
                    throw new IllegalArgumentException("shapes do not match");
                }
                for (int c = 0; c < w[r].length; c++) {
                    out[i][r] += w[r][c] * x[i][c];
                }
            }
        }
        return out;
    }

    /** Returns {Q, K, V}. */
    public static double[][][] queryKeyValue(double[][] x, double[][] wq, double[][] wk, double[][] wv) {
        return new double[][][] {linear(x, wq), linear(x, wk), linear(x, wv)};
    }

    /** The values averaged under one weight per key, coordinate by coordinate. */
    public static double[] lookup(double[] weight, double[][] v) {
        double[] out = new double[v[0].length];
        double[] column = new double[v.length];
        for (int c = 0; c < out.length; c++) {
            for (int j = 0; j < v.length; j++) {
                column[j] = v[j][c];
            }
            out[c] = SoftLookup.softLookup(weight, column);
        }
        return out;
    }
}
```

## On the shelf

`torch.nn.Linear`, three of them. The class writes the maps itself because this track has no class for ai/B-linear-layer.

## Referee

`BkQueryKeyValue`: maps equal integer matrix products, row by row; look-ups are exact weighted sums between the column extremes; wrong widths and bad weights are refused; weight and multiply-add counts.
