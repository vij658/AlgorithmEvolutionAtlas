// V1 · 2026-12-23 15:34 CST
package atlas;

/** Turn patch vectors into language-model vectors and put them in the sequence ahead of the words. */
public class ImagesInLanguageModels {
    /** project is (d x dv): the bridge from the picture encoder's width to the language model's. */
    public static double[][] sequence(double[][] patches, double[][] project, double[] bias, int[] ids,
            double[][] table) {
        double[][] seen = ImagePatches.linear(patches, project, bias);
        double[][] x = java.util.Arrays.copyOf(seen, seen.length + ids.length);
        for (int i = 0; i < ids.length; i++) {
            x[seen.length + i] = table[ids[i]].clone();
        }
        return PositionalEncoding.add(x, PositionalEncoding.positionalEncoding(x.length, table[0].length));
    }

    /** patches are the output of the patch transformer. Row i is the next-token distribution after item i. */
    public static double[][] imagesInLanguageModels(double[][] patches, double[][] project, double[] bias,
            int[] ids, double[][] table, TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        double[][] h = sequence(patches, project, bias, ids, table);
        for (TransformerBlock.Weights w : blocks) {
            h = TransformerBlock.transformerBlock(h, w);
        }
        return OutputHead.outputHead(h, gain, shift, table);
    }
}
