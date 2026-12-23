<!-- V2 · 2026-12-23 15:56 CST -->
# B-text-to-speech · Speaking written text

Layer 9 · level 10 · keep or derive: DERIVE

## The pressure

A language model can write an answer but cannot say it. The same sentence may be spoken in many ways, so one averaged wave per text sounds flat.

## The block

**Picture.** Show the model the text, then let it write sound ids one after another, as it would write words. When it says stop, hand the ids to the codec, which turns them into sound.

**Rule.** `id_(f,b) = argmax P(· | text, ids so far)` over the range of book b, frame by frame and book by book, until a stop id; then `wave = D(codes)`. The vocabulary is the text ids, then size ids for each of B books, then stop.

**Cost.** frames × B calls of the model, each longer than the last unless keys and values are cached; then one codec decode.

**Breaks when.** the model writes fewer than (rate/hop)·B ids per second of wall time, so playback overtakes it; or the frame limit is reached before stop.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-audio-codec-tokens turns sound into ids and B-decoder-language-model predicts ids, so speech is one more language: train on text followed by the codec ids of its recording, with the next-token loss. This class takes the likeliest id to keep runs repeatable; sampling gives more natural variety. Putting a short recording's ids before the new text asks the model to carry on in that voice, which is also why such systems can be misused to imitate people.

**Fact** F-S2-045: VALL-E treats text-to-speech as language modelling over codec codes, trained on 60 thousand hours of English, and copies a new voice from a 3-second sample, as of 2026-12-23.

**Story** [label: documented] The 2023 VALL-E paper framed speech synthesis as continuing a sequence of codec tokens [src: src-wang-valle-2023].

## In numbers

At 75 frames a second and 8 books, 10 seconds of speech take 6000 ids, so 6000 model calls (drill DR-L9b-006). In the program, a scripted model writes two frames and stops, and the codec returns four samples.

## In code

Uses: `DecoderLanguageModel`, `TransformerBlock`, `AudioCodecTokens`

```java
package atlas;

import java.util.Arrays;
import java.util.function.Function;

/** A language model writes sound ids after the text; the codec turns the ids into sound. */
public class TextToSpeech {
    /** The language-model id of row e of code book b: text ids come first, then one range per book. */
    public static int token(int textSize, int size, int b, int e) {
        return textSize + b * size + e;
    }

    /** The next-token distribution of a decoder language model, as a function of the ids so far. */
    public static Function<int[], double[]> model(double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        return ids -> DecoderLanguageModel.decoderLanguageModel(ids, table, blocks, gain, shift)[ids.length - 1];
    }

    /**
     * Write codec ids after the text, frame by frame, taking the likeliest legal id. The id stop, allowed only
     * between frames, ends the sound; at most cap frames are written.
     */
    public static int[][] write(Function<int[], double[]> model, int[] text, int textSize, int books, int size,
            int stop, int cap) {
        int[] ids = text.clone();
        int[][] frames = new int[cap][books];
        for (int f = 0; f < cap; f++) {
            for (int b = 0; b < books; b++) {
                double[] p = model.apply(ids);
                int best = token(textSize, size, b, 0);
                for (int e = 1; e < size; e++) {
                    if (p[token(textSize, size, b, e)] > p[best]) {
                        best = token(textSize, size, b, e);
                    }
                }
                if (b == 0 && p[stop] > p[best]) {
                    return Arrays.copyOf(frames, f);
                }
                frames[f][b] = best - token(textSize, size, b, 0);
                ids = Arrays.copyOf(ids, ids.length + 1);
                ids[ids.length - 1] = best;
            }
        }
        return frames;
    }

    public static double[] textToSpeech(Function<int[], double[]> model, int[] text, int textSize, int stop,
            int cap, double[][] dec, double[][][] books) {
        int[][] frames = write(model, text, textSize, books.length, books[0].length, stop, cap);
        return AudioCodecTokens.decode(frames, dec, books);
    }
}
```

## On the shelf

No NumPy or PyTorch name: it is a generation loop followed by a decoder.

## Referee

`BkTextToSpeech`: the writing loop written again and run against seeded scripted models; frames, calls (frames times books, plus one at stop) and the ids each call sees agree; stop only between frames; the distribution matches a second decoder language model; two frames then stop give four samples; 6000 ids and calls for ten seconds.
