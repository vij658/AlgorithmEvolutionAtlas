// V1 · 2026-12-23 15:19 CST
package atlas;

import java.util.Arrays;

/** Put every feature on one scale before walking downhill. */
public class FeatureScaling {
    /** {means, deviations}, one of each per column. A column
     *  that never changes gets deviation 1. */
    public static double[][] fit(double[][] x) {
        int m = x.length, n = x[0].length;
        double[] mean = new double[n];
        double[] dev = new double[n];
        double[][] chance = new double[1][m];
        Arrays.fill(chance[0], 1.0 / m);
        for (int j = 0; j < n; j++) {
            double[][] value = new double[1][m];
            boolean flat = true;
            for (int i = 0; i < m; i++) {
                value[0][i] = x[i][j];
                flat &= x[i][j] == x[0][j];
            }
            mean[j] = ExpectationLinear.mean(chance, value);
            double[][] square = new double[1][m];
            for (int i = 0; i < m; i++) {
                double gap = x[i][j] - mean[j];
                square[0][i] = gap * gap;
            }
            double var = ExpectationLinear.mean(chance, square);
            dev[j] = flat ? 1 : Math.sqrt(var);
        }
        return new double[][] {mean, dev};
    }

    /** z = (x - mean) / deviation, column by column. */
    public static double[][] featureScaling(
            double[][] x, double[][] fitted) {
        double[][] z = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            z[i] = new double[x[i].length];
            for (int j = 0; j < x[i].length; j++) {
                double gap = x[i][j] - fitted[0][j];
                z[i][j] = gap / fitted[1][j];
            }
        }
        return z;
    }

    /** The curvature of squared error along each weight: twice
     *  the average of the squared feature. */
    public static double[] curvatures(double[][] x) {
        int m = x.length, n = x[0].length;
        double[][] chance = new double[1][m];
        Arrays.fill(chance[0], 1.0 / m);
        double[] c = new double[n];
        for (int j = 0; j < n; j++) {
            double[][] square = new double[1][m];
            for (int i = 0; i < m; i++) {
                square[0][i] = x[i][j] * x[i][j];
            }
            c[j] = 2 * ExpectationLinear.mean(chance, square);
        }
        return c;
    }

    /** Knobs {w, b} learned on scaled features, rewritten so
     *  that they act on the raw ones. */
    public static double[] unscale(
            double[] knobs, double[][] fitted) {
        int n = fitted[0].length;
        double[] raw = new double[n + 1];
        raw[n] = knobs[n];
        for (int j = 0; j < n; j++) {
            raw[j] = knobs[j] / fitted[1][j];
            raw[n] -= raw[j] * fitted[0][j];
        }
        return raw;
    }
}
