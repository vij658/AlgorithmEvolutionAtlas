// V1 · 2026-12-23 15:16 CST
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
