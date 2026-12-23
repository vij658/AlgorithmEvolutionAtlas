// V1 · 2026-12-23 15:34 CST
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
