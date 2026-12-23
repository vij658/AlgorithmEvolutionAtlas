<!-- V2 · 2026-12-23 15:18 CST -->
# B-self-attention · Self-attention over a sequence

Layer 2 · level 5 · keep or derive: KEEP

## The pressure

A count of short runs cannot use a word from a page back, and a fixed summary squeezes every past word into the same few numbers.

## The block

**Picture.** Every token looks at itself and all tokens before it, decides how much each one matters to it now, and takes that mix of their values.

**Rule.** `Y = softmax(mask(Q K^T / √dk)) V` with Q, K, V all made from the same X: (n × d). Row i of Y is (dv) long and depends on rows 1 to i of X only.

**Cost.** about n·d·(2·dk + dv) for the maps and n²/2 · (dk + dv) for scores and averages. Doubling n roughly quadruples the second part.

**Breaks when.** the text is so long that the n²/2 term no longer fits the time or memory there is; or two orders of the earlier tokens must give different answers, since attention alone cannot tell them apart.

**Unlocks.** B-multi-head-attention, B-positional-encoding, B-feed-forward-block, B-kv-cache, B-tiled-attention.

## Logic, Fact and Story

**Logic** Nothing here is a new operation: B-token-embedding gives X, B-query-key-value gives the three matrices and B-causal-mask does the rest. The weights are computed from the input, so the same token reads differently in different sentences while the parameters stay fixed. Any earlier position is one step away, however far back it is.

**Fact** none.

**Story** [label: documented] The 2017 transformer paper built a network for sequences on attention alone, with no recurrence and no convolution [src: src-vaswani-2017].

## In numbers

With identity maps and the rows (1, 0), (0, 1), (1, 1), the outputs are (1, 0), (0.3302, 0.6698) and (0.7517, 0.7517). Change the third row to (5, 5) and the first two outputs do not move. For 1000 tokens and dk = 64 the scores alone take 500500 × 64 = 32032000 multiply-adds (drill DR-L2a-005).

## In code

Uses: `QueryKeyValue`, `CausalMask`, `TokenEmbedding`

```java
package atlas;

import java.util.List;

/** Queries, keys and values all come from one sequence, and no position sees a later one. */
public class SelfAttention {
    /** x is (n x d); the result is (n x dv). */
    public static double[][] selfAttention(double[][] x, double[][] wq, double[][] wk, double[][] wv) {
        double[][][] qkv = QueryKeyValue.queryKeyValue(x, wq, wk, wv);
        return CausalMask.causalAttention(qkv[0], qkv[1], qkv[2]);
    }

    /** The same, starting from text: look up one vector per token first. */
    public static double[][] ofText(double[][] table, List<int[]> merges, String text,
            double[][] wq, double[][] wk, double[][] wv) {
        return selfAttention(TokenEmbedding.tokenEmbedding(table, merges, text), wq, wk, wv);
    }
}
```

## On the shelf

`torch.nn.MultiheadAttention` with one head.

## Referee

`BkSelfAttention`: outputs match a row-by-row model of the definition; later tokens cannot move earlier rows; reordering earlier tokens leaves the last row; the from-text path; the page outputs and score count.
