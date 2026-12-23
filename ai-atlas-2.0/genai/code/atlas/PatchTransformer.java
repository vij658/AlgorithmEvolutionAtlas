// V1 · 2026-12-23 15:25 CST
package atlas;

/** Patch vectors plus position marks, through transformer blocks in which every patch sees every patch. */
public class PatchTransformer {
    /** The block of the language model without its mask: a picture has no future to hide. */
    public static double[][] block(double[][] x, TransformerBlock.Weights w) {
        double[][] n = TransformerBlock.layerNorm(x, w.g1, w.s1);
        double[][][] heads = new double[w.wq.length][][];
        for (int h = 0; h < heads.length; h++) {
            double[][][] qkv = QueryKeyValue.queryKeyValue(n, w.wq[h], w.wk[h], w.wv[h]);
            heads[h] = ScaledDotProduct.scaledDotProduct(qkv[0], qkv[1], qkv[2], null);
        }
        double[][] mixed = QueryKeyValue.linear(MultiHeadAttention.concat(heads), w.wo);
        return TransformerBlock.feed(TransformerBlock.add(x, mixed), w);
    }

    /** Add positions to (n x d) vectors and run the stack. */
    public static double[][] encode(double[][] x, TransformerBlock.Weights[] blocks) {
        double[][] out = PositionalEncoding.add(x, PositionalEncoding.positionalEncoding(x.length, x[0].length));
        for (TransformerBlock.Weights w : blocks) {
            out = block(out, w);
        }
        return out;
    }

    public static double[][] patchTransformer(double[][][] image, int p, double[][] w, double[] b,
            TransformerBlock.Weights[] blocks) {
        return encode(ImagePatches.imagePatches(image, p, w, b), blocks);
    }
}
