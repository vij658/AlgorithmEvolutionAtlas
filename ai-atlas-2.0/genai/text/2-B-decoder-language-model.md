<!-- V2 · 2026-12-23 15:28 CST -->
# B-decoder-language-model · The decoder-only language model

Layer 2 · level 9 · keep or derive: KEEP

## The pressure

One block gathers once and transforms once. Text needs many rounds, and training should learn from every position of a text, not only its end.

## The block

**Picture.** Look up token vectors, mark their places, run them through a stack of blocks, and read a guess for the next token at every position at once.

**Rule.** `p = Head(B_L(… B_1(E[ids] + P)))`, where E[ids] and the position marks P are (n × d), B_l is transformer block l, and row i of p is the distribution of token i + 1.

**Cost.** L blocks and one head per pass; V·d + L·(one block) + 2·d weights with a tied table.

**Breaks when.** the text is longer than the window the model was built and trained for; or the mask is missing, so a position can read the answer it is asked to guess.

**Unlocks.** B-parameter-count, B-encoder-decoder, B-pretraining-objective, B-depth-scaled-initialisation, B-prefill-and-decode, B-weight-quantisation, B-constrained-decoding, B-images-in-language-models, B-text-to-speech.

## Logic, Fact and Story

**Logic** Because of the causal mask, row i depends on tokens 1 to i only. So one pass over n tokens yields n − 1 training examples, scored by B-next-token-loss, and the same network writes text by sampling from its last row and appending. B-positional-encoding supplies the order that attention lacks.

**Fact** F-S1-020: the first GPT paper trained a 12-layer decoder-only transformer with masked self-attention and learned position vectors to predict the next token, as of 2026-12-23. The class here uses the fixed sine marks instead.

**Story** [label: documented] Radford and others trained such a decoder-only transformer on next-token prediction in 2018 [src: src-radford-2018].

## In numbers

A model whose table is all zeros rates all 20 tokens of a toy vocabulary alike, and its loss is ln 20 = 2.996 nats (drill DR-L2b-007). The class returns the same. Changing the fourth token of a five-token input leaves the third row of p exactly as it was.

## In code

Uses: `TransformerBlock`, `OutputHead`, `PositionalEncoding`, `NextTokenLoss`

```java
package atlas;

/** Embedding, position marks, a stack of transformer blocks and the output head. */
public class DecoderLanguageModel {
    /** Row i of the result is the distribution of the token after ids[0..i]. */
    public static double[][] decoderLanguageModel(int[] ids, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        double[][] h = embed(ids, table);
        for (TransformerBlock.Weights w : blocks) {
            h = TransformerBlock.transformerBlock(h, w);
        }
        return OutputHead.outputHead(h, gain, shift, table);
    }

    /** One table row per id, plus the sine and cosine marks of its place. */
    public static double[][] embed(int[] ids, double[][] table) {
        double[][] x = new double[ids.length][];
        for (int i = 0; i < ids.length; i++) {
            x[i] = table[ids[i]].clone();
        }
        return PositionalEncoding.add(x, PositionalEncoding.positionalEncoding(ids.length, table[0].length));
    }

    /** The mean loss over all the next tokens of one text, in one pass. */
    public static double loss(int[] ids, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        int[] input = java.util.Arrays.copyOfRange(ids, 0, ids.length - 1);
        int[] target = java.util.Arrays.copyOfRange(ids, 1, ids.length);
        return NextTokenLoss.nextTokenLoss(decoderLanguageModel(input, table, blocks, gain, shift), target);
    }
}
```

## On the shelf

A `torch.nn.Module` that holds the blocks; no single ready name.

## Referee

`BkDecoderLanguageModel`: up to two blocks match a second decoder within a rounding bound; no look ahead, unlike an unmasked one; the loss; ln 20. The window limit is not checked.
