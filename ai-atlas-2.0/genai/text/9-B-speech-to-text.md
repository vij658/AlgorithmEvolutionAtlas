<!-- V2 · 2026-12-23 15:53 CST -->
# B-speech-to-text · Writing down speech

Layer 9 · level 11 · keep or derive: DERIVE

## The pressure

A spoken sentence is hundreds of frames and perhaps a dozen words. No rule says which frame belongs to which word, and speakers differ in pace.

## The block

**Picture.** One part listens to the whole clip and notes what it heard. A second part writes one word at a time, each time looking back over those notes to find the stretch of sound that matters now.

**Rule.** `M = Encoder(log S · W + positions)` with no mask, S the spectrogram; then `y_i = argmax P(· | y_1..y_(i−1), M)` from a masked decoder with cross-attention to M, until an end id.

**Cost.** m² pairs per encoder block for m stacked frames, plus n·m cross pairs per decoder block for n words. M is computed once per clip.

**Breaks when.** the clip is longer than the longest one trained on; or the audio holds no speech and the decoder still writes fluent words, which a silence test can catch.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-audio-spectrogram gives a row per frame and B-encoder-decoder was built for inputs and outputs of different lengths, so no alignment has to be given: cross-attention finds it. The only new parts are the first linear map, from stacked frequency columns to width d, in place of a word table, and the loop. Stacking two frames halves m and so quarters the encoder pairs.

**Fact** F-S2-053: Whisper was trained on about 680 thousand hours of internet audio with transcripts and often matched fully supervised systems without fine-tuning, as of 2026-12-23.

**Story** [label: documented] The 2022 Whisper paper relied on very large amounts of weakly labelled audio rather than on a new kind of network [src: src-radford-2022].

## In numbers

A 30 second clip at one frame per 10 milliseconds is 3000 frames; stacked in twos it is 1500 (drill DR-L9b-008), so 2250000 encoder pairs per head, and 100 words add 150000 cross pairs.

## In code

Uses: `AudioSpectrogram`, `QueryKeyValue`, `PositionalEncoding`, `EncoderDecoder`, `DecoderLanguageModel`, `TransformerBlock`, `CrossAttention`, `OutputHead`

```java
package atlas;

import java.util.Arrays;

/** An encoder reads the frames of the spectrogram; a decoder writes words while looking across at them. */
public class SpeechToText {
    /** Join every stack frames into one vector and map it to width d; into is (d x stack*bins). */
    public static double[][] frames(double[] wave, int n, int hop, int stack, double[][] into) {
        double[][] s = AudioSpectrogram.log(AudioSpectrogram.audioSpectrogram(wave, n, hop), 1e-6);
        double[][] joined = new double[s.length / stack][stack * s[0].length];
        for (int f = 0; f < joined.length * stack; f++) {
            System.arraycopy(s[f], 0, joined[f / stack], f % stack * s[0].length, s[0].length);
        }
        return QueryKeyValue.linear(joined, into);
    }

    /** Position marks, then encoder blocks with no mask: the whole clip is already there. */
    public static double[][] listen(double[][] x, TransformerBlock.Weights[] encoder) {
        double[][] memory = PositionalEncoding.add(x, PositionalEncoding.positionalEncoding(x.length, x[0].length));
        for (TransformerBlock.Weights w : encoder) {
            memory = EncoderDecoder.encode(memory, w);
        }
        return memory;
    }

    /** Start from the id begin and keep taking the likeliest next word until end, or cap words. */
    public static int[] speechToText(double[][] memory, int begin, int end, int cap, double[][] table,
            TransformerBlock.Weights[] decoder, EncoderDecoder.Cross[] cross, double[] gain, double[] shift) {
        int[] ids = {begin};
        while (ids.length <= cap) {
            double[][] h = DecoderLanguageModel.embed(ids, table);
            for (int l = 0; l < decoder.length; l++) {
                h = TransformerBlock.attend(h, decoder[l]);
                EncoderDecoder.Cross c = cross[l];
                double[][] q = TransformerBlock.layerNorm(h, c.g, c.s);
                h = TransformerBlock.add(h, CrossAttention.crossAttention(q, memory, c.wq, c.wk, c.wv));
                h = TransformerBlock.feed(h, decoder[l]);
            }
            double[] p = OutputHead.outputHead(h, gain, shift, table)[ids.length - 1];
            int best = 0;
            for (int v = 1; v < p.length; v++) {
                best = p[v] > p[best] ? v : best;
            }
            if (best == end) {
                break;
            }
            ids = Arrays.copyOf(ids, ids.length + 1);
            ids[ids.length - 1] = best;
        }
        return Arrays.copyOfRange(ids, 1, ids.length);
    }
}
```

## On the shelf

No NumPy or PyTorch name: it is an encoder, a decoder and a writing loop.

## Referee

`BkSpeechToText`: a second speech-to-text written from the Rule alone; frames, the unmasked encoder and the greedy words agree with it on random small models; an early row sees the last frame where a masked variant does not; a shorter cap gives a prefix; different sounds give different words; the pair counts 2250000 and 150000.
