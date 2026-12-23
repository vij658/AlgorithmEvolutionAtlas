// V1 · 2026-12-23 15:16 CST
package atlas;

/** Embedding, position marks, a stack of transformer blocks and the output head. */
public class DecoderLanguageModel {
    /** Row i of the result is the distribution of the token after ids[0..i]. */
    public static double[][] decoderLanguageModel(int[] ids, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        double[][] h = embed(ids, table);
        for (TransformerBlock.Weights w : blocks) {
            h = TransformerBlock.transformerBlock(h, w);
        }
        return OutputHead.outputHead(h, gain, shift, table);
    }

    /** One table row per id, plus the sine and cosine marks of its place. */
    public static double[][] embed(int[] ids, double[][] table) {
        double[][] x = new double[ids.length][];
        for (int i = 0; i < ids.length; i++) {
            x[i] = table[ids[i]].clone();
        }
        return PositionalEncoding.add(x, PositionalEncoding.positionalEncoding(ids.length, table[0].length));
    }

    /** The mean loss over all the next tokens of one text, in one pass. */
    public static double loss(int[] ids, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        int[] input = java.util.Arrays.copyOfRange(ids, 0, ids.length - 1);
        int[] target = java.util.Arrays.copyOfRange(ids, 1, ids.length);
        return NextTokenLoss.nextTokenLoss(decoderLanguageModel(input, table, blocks, gain, shift), target);
    }
}
