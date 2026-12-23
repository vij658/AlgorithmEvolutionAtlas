<!-- V2 · 2026-12-23 15:55 CST -->
# B-patch-transformer · A transformer over patches

Layer 9 · level 8 · keep or derive: KEEP

## The pressure

After cutting, each patch vector knows only its own tile. A tile of fur cannot tell whether it is part of a cat or a coat, and shuffling the tiles would change nothing.

## The block

**Picture.** Give every patch a mark that says where it sat. Then let all patches look at all others, again and again, through the same kind of block a language model uses, with the no-peeking rule switched off.

**Rule.** `x = patches(image) + positions`, then for each block `h = x + Attention(Norm(x))`, `x = h + FeedForward(Norm(h))`, where Attention has no mask. x is (n × d) throughout.

**Cost.** per block about 4·n·d² + 2·n²·d + 2·n·d·dff multiply-adds; the n² term grows sixteenfold when the patch side halves.

**Breaks when.** a causal mask is left on, so early tiles cannot see later ones; or positions are left out, so two pictures with the same tiles in different places give the same set of outputs.

**Unlocks.** B-diffusion-transformer, B-image-text-contrast, B-images-in-language-models.

## Logic, Fact and Story

**Logic** B-image-patches supplies the sequence, B-positional-encoding the marks and B-transformer-block the step. Only the mask goes: a picture is given all at once, so there is no future to hide. Without marks, reordering the patches merely reorders the outputs. This class numbers patches along one line; marks built from row and column are another choice. To get one answer for the whole picture, average the output rows or add one extra learned vector and read it at the end.

**Fact** F-S2-048: the Vision Transformer did well against leading convolutional networks only after pretraining on large datasets, and then needed much less compute to train, as of 2026-12-23.

**Story** [label: documented] Dosovitskiy and co-authors found that a plain transformer lacks the built-in habits of convolutional networks and makes up for it when given much more data [src: src-dosovitskiy-2020].

## In numbers

For a 224 × 224 picture, patch side 16 gives 196 patches and 38416 scored pairs per head; side 8 gives 784 patches and 614656 pairs, 16 times as many (drill DR-L9a-010). In the program, one block without marks gives shuffled patches the same outputs, shuffled, to within rounding.

## In code

Uses: `ImagePatches`, `PositionalEncoding`, `TransformerBlock`, `QueryKeyValue`, `ScaledDotProduct`, `MultiHeadAttention`

```java
package atlas;

/** Patch vectors plus position marks, through transformer blocks in which every patch sees every patch. */
public class PatchTransformer {
    /** The block of the language model without its mask: a picture has no future to hide. */
    public static double[][] block(double[][] x, TransformerBlock.Weights w) {
        double[][] n = TransformerBlock.layerNorm(x, w.g1, w.s1);
        double[][][] heads = new double[w.wq.length][][];
        for (int h = 0; h < heads.length; h++) {
            double[][][] qkv = QueryKeyValue.queryKeyValue(n, w.wq[h], w.wk[h], w.wv[h]);
            heads[h] = ScaledDotProduct.scaledDotProduct(qkv[0], qkv[1], qkv[2], null);
        }
        double[][] mixed = QueryKeyValue.linear(MultiHeadAttention.concat(heads), w.wo);
        return TransformerBlock.feed(TransformerBlock.add(x, mixed), w);
    }

    /** Add positions to (n x d) vectors and run the stack. */
    public static double[][] encode(double[][] x, TransformerBlock.Weights[] blocks) {
        double[][] out = PositionalEncoding.add(x, PositionalEncoding.positionalEncoding(x.length, x[0].length));
        for (TransformerBlock.Weights w : blocks) {
            out = block(out, w);
        }
        return out;
    }

    public static double[][] patchTransformer(double[][][] image, int p, double[][] w, double[] b,
            TransformerBlock.Weights[] blocks) {
        return encode(ImagePatches.imagePatches(image, p, w, b), blocks);
    }
}
```

## On the shelf

`torch.nn.TransformerEncoder` without a causal mask.

## Referee

`referee/BkPatchTransformer.java` writes one unmasked block by hand and matches the class, counting exactly 4·n·d² + 2·n²·d + 2·n·d·dff multiply-adds. Without marks a shuffle only reorders the outputs; with marks a swap changes them. The first patch sees a change to the last, while the masked block does not. It counts 38416 and 614656 pairs.
