// V1 · 2026-12-23 14:54 CST
package atlas;

/** How wrong the model is, in one number. */
public class MeanSquaredError {
    /** The average of (prediction - target)² over the
     *  examples: x[i] is one input, y[i] its target. */
    public static double meanSquaredError(
            double[] w, double b, double[][] x, double[] y) {
        int m = y.length;
        if (m == 0 || x.length != m) {
            throw new IllegalArgumentException("need examples");
        }
        double[][] chance = new double[1][m];
        double[][] square = new double[1][m];
        for (int i = 0; i < m; i++) {
            double guess = LinearModel.linearModel(w, b, x[i]);
            double miss = guess - y[i];
            chance[0][i] = 1.0 / m;
            square[0][i] = miss * miss;
        }
        return ExpectationLinear.mean(chance, square);
    }
}
