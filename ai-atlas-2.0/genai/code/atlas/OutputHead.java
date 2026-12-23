// V1 · 2026-12-23 15:16 CST
package atlas;

/** A last normalisation, one score per token by dot product with that token's vector, then softmax. */
public class OutputHead {
    /** h is (n x d), table is the (vocabulary x d) embedding table; the result is (n x vocabulary). */
    public static double[][] outputHead(double[][] h, double[] gain, double[] shift, double[][] table) {
        double[][] score = QueryKeyValue.linear(TransformerBlock.layerNorm(h, gain, shift), table);
        for (double[] row : score) {
            softmax(row);
        }
        return score;
    }

    /** Turns one row of scores into probabilities, in place. */
    public static void softmax(double[] row) {
        double top = Double.NEGATIVE_INFINITY;
        for (double s : row) {
            top = Math.max(top, s);
        }
        double sum = 0;
        for (int t = 0; t < row.length; t++) {
            row[t] = Math.exp(row[t] - top);
            sum += row[t];
        }
        for (int t = 0; t < row.length; t++) {
            row[t] /= sum;
        }
    }
}
