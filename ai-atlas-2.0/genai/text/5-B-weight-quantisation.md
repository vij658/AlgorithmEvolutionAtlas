<!-- V2 · 2026-12-23 15:35 CST -->
# B-weight-quantisation · Weights in few bits

Layer 5 · level 10 · keep or derive: KEEP

## The pressure

A model of five billion weights at 16 bits is over ten gigabytes to hold and to read for every token. Many of those bits may make no difference to the answer.

## The block

**Picture.** Lay a ruler with evenly spaced marks over the weights and move each weight to the nearest mark. Keep only the mark's number and the spacing.

**Rule.** `s = max|w| / (2^(bits−1) − 1)`, `q = round(w / s)`, `w' = q·s`. Inside the range the error `|w − w'|` is at most s / 2. One s may serve a whole tensor, a row or a small group.

**Cost.** `P·bits / 8` bytes for the weights plus 4 bytes per group for the scales. Turning q back into a number costs one multiply each.

**Breaks when.** one large weight stretches s so far that ordinary weights round to 0; or the loss on held-out text rises by more than the product can accept. Both are measurable.

**Unlocks.** B-quantisation-calibration.

## Logic, Fact and Story

**Logic** Rounding to the nearest mark is off by at most half the spacing; A-bytes-from-bits gives the size. A narrower format saves memory always, and saves time when decoding is limited by reading. What it costs in quality cannot be derived from s alone, because errors pass through every later layer: it has to be measured on the model.

**Fact** F-S1-059: Jacob and others described a scheme that runs neural network inference with integer arithmetic only, with training adjusted to keep accuracy, as of 2026-12-23.

**Story** [label: documented] A 2017 paper set out a scheme for running networks on integers alone [src: src-jacob-2017].

## In numbers

The weights 0.8, −0.31, 0.05, −1.27 at 4 bits have s = 0.1814 (drill DR-L5a-011) and become 4, −2, 0, −7. The 5165252608 weights above at 4 bits, one 32-bit scale per 32 weights, take 3228282880 bytes (drill DR-L5a-010).

## In code

Uses: `DecoderLanguageModel`, `TransformerBlock`, `BytesFromBits`

```java
package atlas;

/** Each weight becomes a whole number of few bits times a shared scale. */
public class WeightQuantisation {
    /** The largest level of b signed bits, 2^(b-1) - 1; the range is kept symmetric. */
    public static int top(int bits) {
        if (bits < 2 || bits > 31) {
            throw new IllegalArgumentException("bits must be 2 to 31");
        }
        return (1 << (bits - 1)) - 1;
    }

    /** The scale that just holds the largest weight. */
    public static double scale(double[] w, int bits) {
        double most = 0;
        for (double v : w) {
            most = Math.max(most, Math.abs(v));
        }
        return most == 0 ? 1 : most / top(bits);
    }

    /** Round to the nearest level; values past the ends are clipped. */
    public static int[] quantise(double[] w, double scale, int bits) {
        int top = top(bits);
        int[] q = new int[w.length];
        for (int i = 0; i < w.length; i++) {
            q[i] = (int) Math.max(-top, Math.min(top, Math.round(w[i] / scale)));
        }
        return q;
    }

    public static double[] dequantise(int[] q, double scale) {
        double[] w = new double[q.length];
        for (int i = 0; i < q.length; i++) {
            w[i] = q[i] * scale;
        }
        return w;
    }

    /** A matrix after storing it with one scale per row. */
    public static double[][] weightQuantisation(double[][] m, int bits) {
        double[][] out = new double[m.length][];
        for (int i = 0; i < m.length; i++) {
            double s = scale(m[i], bits);
            out[i] = dequantise(quantise(m[i], s, bits), s);
        }
        return out;
    }

    /** Bytes for n weights in b bits plus one 32-bit scale for every group of them. */
    public static long bytes(long n, int bits, long groups) {
        return BytesFromBits.bytesFromBits(n, bits) + BytesFromBits.bytesFromBits(groups, 32);
    }

    /** How far the model's loss on a text moves when its token table is rounded. */
    public static double lossChange(int[] ids, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift, int bits) {
        return DecoderLanguageModel.loss(ids, weightQuantisation(table, bits), blocks, gain, shift)
                - DecoderLanguageModel.loss(ids, table, blocks, gain, shift);
    }
}
```

## On the shelf

`torchao.quantization.quantize_` in PyTorch's torchao library. On AWS: SageMaker AI inference optimization jobs.

## Referee

`BkWeightQuantisation`: every short vector against a search over all marks, error within half a step; scales per row; bytes bit by bit; a large weight zeroes small ones; model loss under coarse and fine tables; the page numbers.
