// V1 · 2026-12-23 15:34 CST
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
