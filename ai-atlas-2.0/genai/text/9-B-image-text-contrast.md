<!-- V2 · 2026-12-23 15:58 CST -->
# B-image-text-contrast · One space for pictures and words

Layer 9 · level 10 · keep or derive: KEEP

## The pressure

A picture encoder and a text encoder trained apart put their vectors in unrelated places. A dot product between a photo of a dog and the word dog means nothing.

## The block

**Picture.** Take many pictures with their captions. Turn both into arrows. Pull each picture's arrow toward its own caption and push it away from the other captions, and do the same from the caption's side.

**Rule.** `L = (L_contrast(I, T) + L_contrast(T, I)) / 2`, where I and T are (N × d) rows of length 1, row i of each forming a true pair, and L_contrast is the loss of B-contrastive-training at temperature τ.

**Cost.** one pass of each encoder per item, then N² dot products of width d per batch.

**Breaks when.** two pairs in a batch share a caption, so a true match is punished as a wrong one; or τ is not positive.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-patch-transformer yields one vector per patch; average them and scale to length 1 to get one per picture. B-contrastive-training already pulls matching rows together; a caption takes the place of the passage and a picture that of the query. Both directions are scored because either may be searched. Afterwards a new class needs no training: write its name as a caption and take the closest.

**Fact** F-S2-052: CLIP matched images to captions over about 400 million internet pairs, and then matched the original ResNet-50 on ImageNet without ImageNet training, as of 2026-12-23.

**Story** [label: documented] The 2021 CLIP paper used captions found on the web as supervision in place of a fixed list of labels [src: src-radford-2021].

## In numbers

In a batch of 256 pairs whose vectors are all the same, the loss is ln 256 = 5.545 (drill DR-L9b-002): the model is guessing. In the program, two pairs at τ = 0.1 lose 0.00005 when matched and 10.00005 when the captions are swapped.

## In code

Uses: `PatchTransformer`, `PassageEmbedding`, `ContrastiveTraining`, `TransformerBlock`

```java
package atlas;

/** One vector for a picture, one for its caption, trained so that true pairs score highest. */
public class ImageTextContrast {
    /** Patch transformer, average of the patches, length 1. */
    public static double[] imageVector(double[][][] image, int p, double[][] w, double[] b,
            TransformerBlock.Weights[] blocks) {
        return PassageEmbedding.pool(PatchTransformer.patchTransformer(image, p, w, b, blocks));
    }

    /** Row i of both belongs together. Pictures must find their captions and captions their pictures. */
    public static double imageTextContrast(double[][] images, double[][] texts, double temperature) {
        return (ContrastiveTraining.contrastiveTraining(images, texts, temperature)
                + ContrastiveTraining.contrastiveTraining(texts, images, temperature)) / 2;
    }

    /** Which of the candidate captions is closest to this picture. */
    public static int bestCaption(double[] image, double[][] captions) {
        int best = 0;
        for (int i = 1; i < captions.length; i++) {
            if (PassageEmbedding.dot(image, captions[i]) > PassageEmbedding.dot(image, captions[best])) {
                best = i;
            }
        }
        return best;
    }
}
```

## On the shelf

`torch.nn.functional.cross_entropy` on a similarity matrix, once by rows and once by columns.

## Referee

`BkImageTextContrast`: the loss written again as row and column cross-entropies of the similarity matrix; it agrees on random unit rows; equal vectors give ln N (5.545 at 256); the two pairs lose 0.00005 and 10.00005; a shared caption keeps the loss at least ln 2 / N; best caption and the picture vector agree with own models.
