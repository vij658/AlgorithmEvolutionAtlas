// V1 · 2026-12-23 15:26 CST
package atlas;

import java.util.List;

/** The mean of -ln of the probability of each true next token, over every token of every document. */
public class PretrainingObjective {
    /** A document of n ids gives n - 1 predictions; one of fewer than two ids gives none. */
    public static double pretrainingObjective(List<int[]> documents, double[][] table,
            TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        double[] loss = new double[documents.size()];
        int[] count = new int[documents.size()];
        for (int k = 0; k < loss.length; k++) {
            int[] ids = documents.get(k);
            if (ids.length >= 2) {
                loss[k] = DecoderLanguageModel.loss(ids, table, blocks, gain, shift);
                count[k] = ids.length - 1;
            }
        }
        return perToken(loss, count);
    }

    /** Joins the mean losses of pieces into the mean over all their tokens. */
    public static double perToken(double[] meanLoss, int[] tokens) {
        double sum = 0;
        long n = 0;
        for (int k = 0; k < meanLoss.length; k++) {
            sum += meanLoss[k] * tokens[k];
            n += tokens[k];
        }
        if (n == 0) {
            throw new IllegalArgumentException("need at least one next token");
        }
        return sum / n;
    }
}
