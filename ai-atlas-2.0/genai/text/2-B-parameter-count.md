<!-- V3 · 2026-12-23 15:53 CST -->
# B-parameter-count · Counting the weights of a model

Layer 2 · level 10 · keep or derive: KEEP

## The pressure

Before a model is built or bought one needs the memory it takes. That starts from the number of weights, and it follows from a few shape numbers.

## The block

**Picture.** Add the sizes of all matrices: one table for the vocabulary, then the same attention and feed-forward maps in every layer.

**Rule.** `N = V·d + L·(4·d² + 2·d·dff + dff + 5·d) + 2·d`, with V tokens, width d, L layers and hidden width dff, for this model: tied table, fixed position marks, head width d/h, biases only in the feed-forward block.

**Cost.** N·b/8 bytes at b bits per weight; training state comes on top.

**Breaks when.** the model differs from these choices: an untied head adds V·d, learned positions add window·d, gates, experts or grouped heads change the layer term. Comparing with a walk over the real arrays shows it.

**Unlocks.** B-forward-operation-count, B-training-memory, B-decode-bandwidth-limit.

## Logic, Fact and Story

**Logic** A map from width a to width b has a·b weights (ai/A-matmul-cost uses the same shapes). Four attention maps give 4·d², two feed-forward maps 2·d·dff. For dff = 4·d a layer is about 12·d², so width counts squared and depth once. The number of heads does not appear. Bytes follow from A-bytes-from-bits.

**Fact** F-S1-108: Kaplan and others estimated the non-embedding parameters of their standard shape as about 12 times the layer count times the width squared, as of 2026-12-23.

**Story** [label: documented] Kaplan and others gave that estimate in their study of scaling laws [src: src-kaplan-2020].

## In numbers

V = 50000, d = 512, L = 6 and dff = 2048 give 44503040 weights (drill DR-L2b-009), of which the table is 25600000. At 16 bits that is 89006080 bytes. On a toy model with V = 20, d = 8, L = 2 and dff = 32 the formula and the walk over the arrays both give 1856.

## In code

Uses: `TransformerBlock`, `BytesFromBits`

```java
package atlas;

/** The weights of the decoder model: from its shape by formula, or by walking its arrays. */
public class ParameterCount {
    /** Tied output table, fixed position marks, heads of width d/h, biases in the feed-forward block. */
    public static long parameterCount(long vocabulary, long d, long layers, long dff) {
        long attention = 4 * d * d;
        long feedForward = 2 * d * dff + dff + d;
        long norms = 4 * d;
        return vocabulary * d + layers * (attention + feedForward + norms) + 2 * d;
    }

    /** Every number held by the arrays of a model. */
    public static long count(double[][] table, TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        long n = size(table) + gain.length + shift.length;
        for (TransformerBlock.Weights w : blocks) {
            for (int h = 0; h < w.wq.length; h++) {
                n += size(w.wq[h]) + size(w.wk[h]) + size(w.wv[h]);
            }
            n += size(w.wo) + size(w.w1) + size(w.w2);
            n += w.g1.length + w.s1.length + w.g2.length + w.s2.length + w.b1.length + w.b2.length;
        }
        return n;
    }

    public static long size(double[][] matrix) {
        return (long) matrix.length * matrix[0].length;
    }

    /** Bytes to hold the weights when each takes the given number of bits. */
    public static long weightBytes(long parameters, int bits) {
        return BytesFromBits.bytesFromBits(parameters, bits);
    }
}
```

## On the shelf

The sum of `numel` over `parameters()` of a `torch.nn.Module`.

## Referee

`BkParameterCount`: formula, a walk over real arrays and a list of shapes agree on every small model; the page counts; the page toy.
