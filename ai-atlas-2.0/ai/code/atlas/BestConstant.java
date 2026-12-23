// V1 · 2026-12-23 14:54 CST
package atlas;

/** The answer to beat: one number for every example. */
public class BestConstant {
    /** The constant with the smallest squared error: the mean. */
    public static double bestConstant(double[] y) {
        int m = y.length;
        if (m == 0) {
            throw new IllegalArgumentException("need examples");
        }
        double[][] chance = new double[1][m];
        double[][] value = new double[1][m];
        for (int i = 0; i < m; i++) {
            chance[0][i] = 1.0 / m;
            value[0][i] = y[i];
        }
        return ExpectationLinear.mean(chance, value);
    }

    /** The error of always answering c: a model with no
     *  inputs, only the shift. */
    public static double errorOfConstant(double c, double[] y) {
        double[][] noInputs = new double[y.length][0];
        return MeanSquaredError.meanSquaredError(
                new double[0], c, noInputs, y);
    }
}
