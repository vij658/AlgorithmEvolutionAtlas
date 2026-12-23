// V1 · 2026-12-23 16:17 CST
package atlas;

/** Learn vectors from pairs: the true partner must score
 *  higher than every other item in the batch. */
public class ContrastiveLearning {
    /** Scores of the batch: s[i][j] = cos(a_i, b_j) / τ, where
     *  a_i is row left[i] and b_j is row right[j] of the table. */
    public static double[][] scores(double[][] table, int[] left,
            int[] right, double tau) {
        int n = left.length;
        double[][] s = new double[n][n];
        for (int i = 0; i < n; i++) {
            double[] a = EmbeddingLookup.embeddingLookup(table, left[i]);
            for (int j = 0; j < n; j++) {
                double[] b = EmbeddingLookup.embeddingLookup(table, right[j]);
                s[i][j] = CosineSimilarity.cosineSimilarity(a, b) / tau;
            }
        }
        return s;
    }

    /** The mean loss over the batch: row i is a classification
     *  over the n items whose right answer is item i. */
    public static double contrastiveLearning(double[][] table,
            int[] left, int[] right, double tau) {
        double[][] s = scores(table, left, right, tau);
        double sum = 0;
        for (int i = 0; i < s.length; i++) {
            sum += CrossEntropy.crossEntropy(s[i], i);
        }
        return sum / s.length;
    }

    /** The slope of row i's loss on its n scores: softmax minus
     *  the one-hot of i. It pulls s[i][i] up and the rest down. */
    public static double[] scoreSlopes(double[][] s, int i) {
        return CrossEntropy.gradient(s[i], i);
    }

    /** One step down the slope, by the chain rule: the loss moves
     *  with each score, and the score cos(a, b)/τ moves with a by
     *  (b/(‖a‖‖b‖) − cos·a/‖a‖²)/τ, and the same way with b.
     *  Every row of the batch is changed; returns the new loss. */
    public static double step(double[][] table, int[] left,
            int[] right, double tau, double eta) {
        int n = left.length, d = table[0].length;
        double[][] s = scores(table, left, right, tau);
        double[][] grad = new double[table.length][d];
        for (int i = 0; i < n; i++) {
            double[] g = scoreSlopes(s, i);
            double[] a = table[left[i]];
            double na = DotProduct.norm(a);
            for (int j = 0; j < n; j++) {
                double[] b = table[right[j]];
                double nb = DotProduct.norm(b);
                double c = s[i][j] * tau;
                double w = g[j] / (n * tau);
                for (int t = 0; t < d; t++) {
                    grad[left[i]][t] += w * (b[t] / (na * nb) - c * a[t] / (na * na));
                    grad[right[j]][t] += w * (a[t] / (na * nb) - c * b[t] / (nb * nb));
                }
            }
        }
        for (int r = 0; r < table.length; r++) {
            for (int t = 0; t < d; t++) {
                table[r][t] -= eta * grad[r][t];
            }
        }
        return contrastiveLearning(table, left, right, tau);
    }
}
