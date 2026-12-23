<!-- V2 · 2026-12-23 15:58 CST -->
# B-images-in-language-models · Pictures as extra tokens

Layer 9 · level 10 · keep or derive: DERIVE

## The pressure

A language model takes token vectors in. A question about a photograph arrives with no tokens for the photograph.

## The block

**Picture.** Let a picture encoder describe each patch with a vector. A small adapter reshapes those vectors to the width the language model uses. Place them in front of the words and let the model read the whole row.

**Rule.** `x = [P·W + b ; table[ids]] + positions`, then the usual blocks and output head. P is (n × dv) from the picture encoder, W·P maps it to (n × d), table is (V × d). Row n+i of the output is the distribution after word i.

**Cost.** n patches add n positions to the context: with T words there are (n+T)·(n+T+1)/2 attention pairs per head and layer.

**Breaks when.** n + T exceeds the context window; or the adapter is untrained, so the answer does not depend on the picture in any useful way.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-decoder-language-model never asks where a vector came from: its blocks mix rows of width d. So a picture only has to become rows of width d, and a linear map does that. Because of the causal mask the picture goes first, so that every word can look back at it. Training is the next-token loss on the text positions only; the picture positions have no token to predict. The picture encoder is often kept frozen while the adapter and model learn.

**Fact** F-S2-043: Liu and others connected a vision encoder to a language model and trained them end to end on instruction data about images, as of 2026-12-23.

**Story** [label: documented] LLaVA in 2023 got its instruction data by asking a text-only model to write about pictures it was told of in words [src: src-liu-llava-2023].

## In numbers

A 336 × 336 picture with patch side 14 costs 576 positions (drill DR-L9b-003), before one word of the question. In the program, three picture rows and two words give five output rows, and changing the picture changes the last one.

## In code

Uses: `ImagePatches`, `PositionalEncoding`, `TransformerBlock`, `OutputHead`

```java
package atlas;

/** Turn patch vectors into language-model vectors and put them in the sequence ahead of the words. */
public class ImagesInLanguageModels {
    /** project is (d x dv): the bridge from the picture encoder's width to the language model's. */
    public static double[][] sequence(double[][] patches, double[][] project, double[] bias, int[] ids,
            double[][] table) {
        double[][] seen = ImagePatches.linear(patches, project, bias);
        double[][] x = java.util.Arrays.copyOf(seen, seen.length + ids.length);
        for (int i = 0; i < ids.length; i++) {
            x[seen.length + i] = table[ids[i]].clone();
        }
        return PositionalEncoding.add(x, PositionalEncoding.positionalEncoding(x.length, table[0].length));
    }

    /** patches are the output of the patch transformer. Row i is the next-token distribution after item i. */
    public static double[][] imagesInLanguageModels(double[][] patches, double[][] project, double[] bias,
            int[] ids, double[][] table, TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        double[][] h = sequence(patches, project, bias, ids, table);
        for (TransformerBlock.Weights w : blocks) {
            h = TransformerBlock.transformerBlock(h, w);
        }
        return OutputHead.outputHead(h, gain, shift, table);
    }
}
```

## On the shelf

`torch.cat` of the two sets of rows along the sequence.

## Referee

`BkImagesInLanguageModels`: the sequence and decoder written again from the Rule; rows and distributions agree on random small models; a new picture moves the word rows while a later word leaves earlier rows exact, and a picture-last variant leaves words blind; the mask allows (n+T)(n+T+1)/2 pairs; 576 positions; five rows.
