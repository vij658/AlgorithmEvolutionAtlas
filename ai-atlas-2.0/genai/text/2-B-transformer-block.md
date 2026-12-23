<!-- V4 · 2026-12-23 15:53 CST -->
# B-transformer-block · The transformer block

Layer 2 · level 7 · keep or derive: KEEP

## The pressure

Stacked layers of attention and small networks stop learning when the gradient has to pass through every one of them, and the size of the vectors drifts from layer to layer.

## The block

**Picture.** Each step takes a normalised copy, works on it and adds the result to what came in. First positions share by attention, then each thinks alone.

**Rule.** `h = x + Attention(Norm(x))`, then `y = h + FeedForward(Norm(h))`. x, h and y are (n × d); Attention is masked multi-head attention and Norm is layer normalisation over each row.

**Cost.** the work of B-multi-head-attention plus 2·n·d·dff; 4·d² + 2·d·dff + dff + 5·d weights as written here.

**Breaks when.** the output width differs from the input width, so the sum cannot be formed; or the blocks are stacked and no normalisation follows the last one, leaving its scale free.

**Unlocks.** B-output-head, B-passage-embedding, B-reranking, B-patch-transformer.

## Logic, Fact and Story

**Logic** ai/B-residual-connection gives the gradient a path that skips each step, so a step only has to learn a correction. ai/B-layer-norm puts each input at a known scale. Input and output have one shape, so blocks stack to any depth. Normalising inside the branch, as here, leaves the skip path untouched; the other order normalises after the sum.

**Fact** F-S1-014: Xiong and others argued that normalisation inside the residual branch keeps early gradients well behaved and lets training do without warm-up, as of 2026-12-23. F-A0-001: the 2017 transformer paper built its network on attention alone, as of 2026-12-23.

**Story** [label: documented] The block comes from the 2017 transformer paper, and the order with the norm first was later studied by Xiong and others [src: src-vaswani-2017, src-xiong-2020].

## In numbers

With d = 512 and dff = 2048 one block holds 3150336 weights (drill DR-L2b-005). If both output maps Wo and W2 and the bias b2 are zero, the block returns its input unchanged, which the class does exactly.

## In code

Uses: `MultiHeadAttention`, `FeedForwardBlock`

```java
package atlas;

/** Attention, then a feed-forward block: each on a normalised copy, each added back to its input. */
public class TransformerBlock {
    /** The weights of one block. wq[h], wk[h], wv[h] belong to head h; g is a gain, s a shift. */
    public static class Weights {
        public double[][][] wq;
        public double[][][] wk;
        public double[][][] wv;
        public double[][] wo;
        public double[] g1;
        public double[] s1;
        public double[] g2;
        public double[] s2;
        public double[][] w1;
        public double[] b1;
        public double[][] w2;
        public double[] b2;
    }

    public static double[][] transformerBlock(double[][] x, Weights w) {
        return feed(attend(x, w), w);
    }

    /** x plus masked multi-head attention of the normalised x. */
    public static double[][] attend(double[][] x, Weights w) {
        double[][] n = layerNorm(x, w.g1, w.s1);
        return add(x, MultiHeadAttention.multiHeadAttention(n, w.wq, w.wk, w.wv, w.wo));
    }

    /** y plus the feed-forward block of the normalised y. */
    public static double[][] feed(double[][] y, Weights w) {
        double[][] n = layerNorm(y, w.g2, w.s2);
        return add(y, FeedForwardBlock.feedForwardBlock(n, w.w1, w.b1, w.w2, w.b2));
    }

    /** Each row minus its mean, over its standard deviation, then gain and shift. */
    public static double[][] layerNorm(double[][] x, double[] gain, double[] shift) {
        double[][] out = new double[x.length][gain.length];
        for (int i = 0; i < x.length; i++) {
            double mean = 0;
            for (double value : x[i]) {
                mean += value / x[i].length;
            }
            double variance = 0;
            for (double value : x[i]) {
                variance += (value - mean) * (value - mean) / x[i].length;
            }
            for (int c = 0; c < gain.length; c++) {
                out[i][c] = gain[c] * (x[i][c] - mean) / Math.sqrt(variance + 1e-5) + shift[c];
            }
        }
        return out;
    }

    public static double[][] add(double[][] a, double[][] b) {
        double[][] out = new double[a.length][];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i].clone();
            for (int c = 0; c < out[i].length; c++) {
                out[i][c] += b[i][c];
            }
        }
        return out;
    }
}
```

## On the shelf

`torch.nn.TransformerEncoderLayer` with a causal mask and `norm_first` set.

## Referee

`BkTransformerBlock`: outputs match a second block within a rounding bound; the mask; zero Wo and W2 give x + b2, and x itself when b2 is zero too; weight count.
