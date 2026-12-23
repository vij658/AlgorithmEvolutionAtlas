<!-- V2 · 2026-12-23 15:19 CST -->
# B-grouped-query-attention · Heads that share keys and values

Layer 2 · level 7 · keep or derive: DERIVE

## The pressure

At writing time every earlier key and value is kept in memory, one set per head and per layer. With many heads and long texts this, not arithmetic, fills the machine.

## The block

**Picture.** Keep many heads asking questions, but let each small group of them consult the same keys and values.

**Rule.** With H query heads and G key and value heads, H a multiple of G, query head h uses group `floor(h / (H/G))`, counting from 0. G = H is ordinary multi-head attention; G = 1 shares one set among all.

**Cost.** kept numbers per token and layer fall from 2·H·dhead to 2·G·dhead; the score arithmetic does not fall.

**Breaks when.** H is not a multiple of G; or G is so small that quality on held-out text drops below what is accepted, which only a measurement can tell.

**Unlocks.** B-kv-cache-size.

## Logic, Fact and Story

**Logic** Derive it from B-multi-head-attention: the cache holds keys and values only, so the queries can stay many while K and V are tied within a group. Each head still has its own weights over positions, because its queries differ. Keys and values are computed once per group and reused.

**Fact** none.

**Story** [label: documented] Shazeer shared one set of keys and values among all heads to save memory bandwidth while decoding, and Ainslie and others later named the case in between, with groups [src: src-shazeer-2019, src-ainslie-2023].

## In numbers

With H = 32, G = 8 and heads 128 wide, a token keeps 2 × 8 × 128 = 2048 numbers per layer (drill DR-L2a-010), against 8192 with a set for every head.

## In code

Uses: `QueryKeyValue`, `CausalMask`, `MultiHeadAttention`

```java
package atlas;

/** Many query heads, fewer key and value heads: neighbouring query heads share one. */
public class GroupedQueryAttention {
    /** wq has one matrix per query head; wk and wv have one per group; heads must divide evenly. */
    public static double[][] groupedQueryAttention(double[][] x, double[][][] wq, double[][][] wk, double[][][] wv,
            double[][] wo) {
        int heads = wq.length;
        int groups = wk.length;
        if (heads % groups != 0 || wv.length != groups) {
            throw new IllegalArgumentException("heads must split evenly into groups");
        }
        double[][][] out = new double[heads][][];
        for (int g = 0; g < groups; g++) {
            double[][] k = QueryKeyValue.linear(x, wk[g]);
            double[][] v = QueryKeyValue.linear(x, wv[g]);
            for (int h = g * (heads / groups); h < (g + 1) * (heads / groups); h++) {
                out[h] = CausalMask.causalAttention(QueryKeyValue.linear(x, wq[h]), k, v);
            }
        }
        return QueryKeyValue.linear(MultiHeadAttention.concat(out), wo);
    }
}
```

## On the shelf

There is no NumPy or PyTorch name for it here.

## Referee

`BkGroupedQueryAttention`: for every group count the output equals multi-head attention with shared maps, bit for bit; a wrong grouping differs; uneven splits are refused; kept numbers. Quality is not checked.
