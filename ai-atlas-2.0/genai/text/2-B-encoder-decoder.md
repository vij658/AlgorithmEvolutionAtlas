<!-- V2 · 2026-12-23 15:28 CST -->
# B-encoder-decoder · Encoder and decoder

Layer 2 · level 10 · keep or derive: DERIVE

## The pressure

Some tasks read a whole input before writing, as translation does. Under a causal mask a source word cannot take account of the words after it.

## The block

**Picture.** One stack reads the source with every word seeing every word. A second writes the target and at each block looks across at what the first one made.

**Rule.** `M = Encoder(source)` (m × d), with no mask. Each decoder block does `h = h + SelfAttn(Norm(h))`, `h = h + CrossAttn(Norm(h), M)`, `h = h + FeedForward(Norm(h))`, with masked self-attention and h of shape (n × d).

**Cost.** m² pairs per encoder block; n·(n+1)/2 self pairs and n·m cross pairs per decoder block. M is computed once per source.

**Breaks when.** the output must start before the input has ended, since the encoder needs the whole source.

**Unlocks.** B-speech-to-text.

## Logic, Fact and Story

**Logic** Take B-decoder-language-model. A copy without the mask reads in both directions, because nothing has to be guessed in the source. B-cross-attention then lets each target position take what it needs from M. The mask stays on the target, so training still scores every position at once. A decoder alone can also take source and target as one sequence, but it then reads the source one way only.

**Fact** F-S1-106: the original transformer is an encoder and a decoder, with decoder queries reading keys and values from the encoder output, as of 2026-12-23.

**Story** [label: documented] The 2017 transformer was built this way, for translation [src: src-vaswani-2017].

## In numbers

A source of 100 tokens has 100² = 10000 pairs per head in each encoder block (drill DR-L2b-008), where a causal mask would leave 5050. A target of 20 tokens adds 2000 cross pairs per head in each decoder block.

## In code

Uses: `DecoderLanguageModel`, `TransformerBlock`, `CrossAttention`, `ScaledDotProduct`, `QueryKeyValue`, `MultiHeadAttention`, `OutputHead`

```java
package atlas;

/** One stack reads the whole source in both directions; another writes and looks across at it. */
public class EncoderDecoder {
    /** An encoder block: like a transformer block, but every position sees every position. */
    public static double[][] encode(double[][] x, TransformerBlock.Weights w) {
        double[][] n = TransformerBlock.layerNorm(x, w.g1, w.s1);
        double[][][] heads = new double[w.wq.length][][];
        for (int h = 0; h < heads.length; h++) {
            double[][][] qkv = QueryKeyValue.queryKeyValue(n, w.wq[h], w.wk[h], w.wv[h]);
            heads[h] = ScaledDotProduct.scaledDotProduct(qkv[0], qkv[1], qkv[2], null);
        }
        double[][] mixed = QueryKeyValue.linear(MultiHeadAttention.concat(heads), w.wo);
        return TransformerBlock.feed(TransformerBlock.add(x, mixed), w);
    }

    /** The extra step of a decoder block: queries from y, keys and values from the encoder's output. */
    public static class Cross {
        public double[][] wq;
        public double[][] wk;
        public double[][] wv;
        public double[] g;
        public double[] s;
    }

    /** Row i of the result is the distribution of the target token after target[0..i], given the source. */
    public static double[][] encoderDecoder(int[] source, int[] target, double[][] table,
            TransformerBlock.Weights[] encoder, TransformerBlock.Weights[] decoder, Cross[] cross,
            double[] gain, double[] shift) {
        double[][] memory = DecoderLanguageModel.embed(source, table);
        for (TransformerBlock.Weights w : encoder) {
            memory = encode(memory, w);
        }
        double[][] h = DecoderLanguageModel.embed(target, table);
        for (int l = 0; l < decoder.length; l++) {
            h = TransformerBlock.attend(h, decoder[l]);
            Cross c = cross[l];
            double[][] n = TransformerBlock.layerNorm(h, c.g, c.s);
            h = TransformerBlock.add(h, CrossAttention.crossAttention(n, memory, c.wq, c.wk, c.wv));
            h = TransformerBlock.feed(h, decoder[l]);
        }
        return OutputHead.outputHead(h, gain, shift, table);
    }
}
```

## On the shelf

`torch.nn.Transformer`.

## Referee

`BkEncoderDecoder`: outputs match a second encoder and decoder within a rounding bound; no mask on the source, a mask on the target; pair counts.
