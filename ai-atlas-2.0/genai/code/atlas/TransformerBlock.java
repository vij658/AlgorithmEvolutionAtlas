// V1 · 2026-12-23 15:16 CST
package atlas;

/** Attention, then a feed-forward block: each on a normalised copy, each added back to its input. */
public class TransformerBlock {
    /** The weights of one block. wq[h], wk[h], wv[h] belong to head h; g is a gain, s a shift. */
    public static class Weights {
        public double[][][] wq;
        public double[][][] wk;
        public double[][][] wv;
        public double[][] wo;
        public double[] g1;
        public double[] s1;
        public double[] g2;
        public double[] s2;
        public double[][] w1;
        public double[] b1;
        public double[][] w2;
        public double[] b2;
    }

    public static double[][] transformerBlock(double[][] x, Weights w) {
        return feed(attend(x, w), w);
    }

    /** x plus masked multi-head attention of the normalised x. */
    public static double[][] attend(double[][] x, Weights w) {
        double[][] n = layerNorm(x, w.g1, w.s1);
        return add(x, MultiHeadAttention.multiHeadAttention(n, w.wq, w.wk, w.wv, w.wo));
    }

    /** y plus the feed-forward block of the normalised y. */
    public static double[][] feed(double[][] y, Weights w) {
        double[][] n = layerNorm(y, w.g2, w.s2);
        return add(y, FeedForwardBlock.feedForwardBlock(n, w.w1, w.b1, w.w2, w.b2));
    }

    /** Each row minus its mean, over its standard deviation, then gain and shift. */
    public static double[][] layerNorm(double[][] x, double[] gain, double[] shift) {
        double[][] out = new double[x.length][gain.length];
        for (int i = 0; i < x.length; i++) {
            double mean = 0;
            for (double value : x[i]) {
                mean += value / x[i].length;
            }
            double variance = 0;
            for (double value : x[i]) {
                variance += (value - mean) * (value - mean) / x[i].length;
            }
            for (int c = 0; c < gain.length; c++) {
                out[i][c] = gain[c] * (x[i][c] - mean) / Math.sqrt(variance + 1e-5) + shift[c];
            }
        }
        return out;
    }

    public static double[][] add(double[][] a, double[][] b) {
        double[][] out = new double[a.length][];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i].clone();
            for (int c = 0; c < out[i].length; c++) {
                out[i][c] += b[i][c];
            }
        }
        return out;
    }
}
