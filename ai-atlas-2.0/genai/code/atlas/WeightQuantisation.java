// V1 · 2026-12-23 15:26 CST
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
