// V1 · 2026-12-23 15:16 CST
package atlas;

/** The weights of the decoder model: from its shape by formula, or by walking its arrays. */
public class ParameterCount {
    /** Tied output table, fixed position marks, heads of width d/h, biases in the feed-forward block. */
    public static long parameterCount(long vocabulary, long d, long layers, long dff) {
        long attention = 4 * d * d;
        long feedForward = 2 * d * dff + dff + d;
        long norms = 4 * d;
        return vocabulary * d + layers * (attention + feedForward + norms) + 2 * d;
    }

    /** Every number held by the arrays of a model. */
    public static long count(double[][] table, TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        long n = size(table) + gain.length + shift.length;
        for (TransformerBlock.Weights w : blocks) {
            for (int h = 0; h < w.wq.length; h++) {
                n += size(w.wq[h]) + size(w.wk[h]) + size(w.wv[h]);
            }
            n += size(w.wo) + size(w.w1) + size(w.w2);
            n += w.g1.length + w.s1.length + w.g2.length + w.s2.length + w.b1.length + w.b2.length;
        }
        return n;
    }

    public static long size(double[][] matrix) {
        return (long) matrix.length * matrix[0].length;
    }

    /** Bytes to hold the weights when each takes the given number of bits. */
    public static long weightBytes(long parameters, int bits) {
        return BytesFromBits.bytesFromBits(parameters, bits);
    }
}
