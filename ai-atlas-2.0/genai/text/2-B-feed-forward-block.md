<!-- V3 · 2026-12-23 15:53 CST -->
# B-feed-forward-block · A small network at each position

Layer 2 · level 6 · keep or derive: KEEP

## The pressure

Attention only averages values from other positions. An average passed through more averages is still a weighted sum of the same values, so something must transform each position after it has gathered.

## The block

**Picture.** Every token goes alone through the same small two-layer network: widen, bend, narrow again. Tokens do not see each other here.

**Rule.** `y_i = W2 · max(0, W1 · x_i + b1) + b2`, with x_i and y_i of length d, W1: (dff × d), W2: (d × dff), b1 of length dff and b2 of length d. The same weights serve every i.

**Cost.** 2·n·d·dff multiply-adds for n positions, and 2·d·dff + dff + d weights.

**Breaks when.** the maximum is taken away, since the two maps then collapse into one; or the answer at one position needs another position, which this step cannot reach.

**Unlocks.** B-gated-feed-forward, B-transformer-block, B-mixture-of-experts.

## Logic, Fact and Story

**Logic** ai/B-mlp says that linear maps with a nonlinearity between them can represent what one linear map cannot. Applying one such network to each row keeps any length of text and adds no weights as the text grows. B-self-attention mixes across positions; this step works within a position. The two alternate.

**Fact** F-S1-104: each layer of the 2017 transformer applies the same two-layer network with a ReLU to every position separately, as of 2026-12-23.

**Story** [label: documented] The 2017 transformer paper placed such a network after attention in every layer [src: src-vaswani-2017].

## In numbers

With d = 512 and dff = 2048 the two maps hold 2 × 512 × 2048 = 2097152 weights (drill DR-L2b-002), twice as many as the 4 × 512² = 1048576 of the four attention maps of the same width. A toy of width 2 and hidden width 3 has W1 with rows (1, 0), (0, 1), (−1, 0), W2 with rows (1, 0, 2), (0, 1, 2) and zero biases. It sends the rows (2, −1) and (−1, −1) to (2, 0) and (2, 2), each on its own.

## In code

Uses: `QueryKeyValue`

```java
package atlas;

/** The same two-layer network, applied to every position on its own. */
public class FeedForwardBlock {
    /** x is (n x d), w1 is (dff x d), w2 is (d x dff); the result is (n x d). */
    public static double[][] feedForwardBlock(double[][] x, double[][] w1, double[] b1, double[][] w2, double[] b2) {
        double[][] hidden = QueryKeyValue.linear(x, w1);
        for (double[] row : hidden) {
            for (int c = 0; c < row.length; c++) {
                row[c] = Math.max(0, row[c] + b1[c]);
            }
        }
        double[][] out = QueryKeyValue.linear(hidden, w2);
        for (double[] row : out) {
            for (int c = 0; c < row.length; c++) {
                row[c] += b2[c];
            }
        }
        return out;
    }
}
```

## On the shelf

`torch.nn.Linear` twice with `torch.nn.GELU` or `torch.nn.ReLU` between.

## Referee

`BkFeedForwardBlock`: the Rule in exact integers; positions never see each other; the maps collapse without the maximum; weight and work counts; the page toy.
