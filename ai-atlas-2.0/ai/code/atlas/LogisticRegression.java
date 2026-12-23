// V1 · 2026-12-23 15:18 CST
package atlas;

/** A line squashed into a chance, fitted by walking downhill
 *  on cross-entropy. */
public class LogisticRegression {
    /** P(yes | x) = sigmoid(w·x + b). */
    public static double probability(
            double[] w, double b, double[] x) {
        return Softmax.sigmoid(LinearModel.linearModel(w, b, x));
    }

    /** Cross-entropy of one example: the scores are (z, 0),
     *  class 0 is yes and class 1 is no. */
    public static double loss(
            double[] w, double b, double[] x, boolean yes) {
        double z = LinearModel.linearModel(w, b, x);
        return CrossEntropy.crossEntropy(
            new double[] {z, 0}, yes ? 0 : 1);
    }

    /** Fit the knobs {w[0..n−1], b} from zero: each step moves
     *  them by −eta times the average of (p − y)·(x, 1). */
    public static double[] logisticRegression(
            double[][] xs, boolean[] ys, double eta, int steps) {
        int n = xs[0].length;
        double[] k = new double[n + 1];
        for (int t = 0; t < steps; t++) {
            double[] g = new double[n + 1];
            double[] w = java.util.Arrays.copyOf(k, n);
            for (int i = 0; i < xs.length; i++) {
                double e = probability(w, k[n], xs[i])
                    - (ys[i] ? 1 : 0);
                for (int j = 0; j < n; j++) {
                    g[j] += e * xs[i][j] / xs.length;
                }
                g[n] += e / xs.length;
            }
            k = GradientDescent.step(k, g, eta);
        }
        return k;
    }
}
