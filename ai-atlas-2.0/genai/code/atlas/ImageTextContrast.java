// V1 · 2026-12-23 15:34 CST
package atlas;

/** One vector for a picture, one for its caption, trained so that true pairs score highest. */
public class ImageTextContrast {
    /** Patch transformer, average of the patches, length 1. */
    public static double[] imageVector(double[][][] image, int p, double[][] w, double[] b,
            TransformerBlock.Weights[] blocks) {
        return PassageEmbedding.pool(PatchTransformer.patchTransformer(image, p, w, b, blocks));
    }

    /** Row i of both belongs together. Pictures must find their captions and captions their pictures. */
    public static double imageTextContrast(double[][] images, double[][] texts, double temperature) {
        return (ContrastiveTraining.contrastiveTraining(images, texts, temperature)
                + ContrastiveTraining.contrastiveTraining(texts, images, temperature)) / 2;
    }

    /** Which of the candidate captions is closest to this picture. */
    public static int bestCaption(double[] image, double[][] captions) {
        int best = 0;
        for (int i = 1; i < captions.length; i++) {
            if (PassageEmbedding.dot(image, captions[i]) > PassageEmbedding.dot(image, captions[best])) {
                best = i;
            }
        }
        return best;
    }
}
