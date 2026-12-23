// V1 · 2026-12-23 15:48 CST
package atlas;

import java.util.function.ToDoubleBiFunction;

/** Ridge regression in a feature space that is never built:
 *  only dot products of features are needed. */
public class KernelTrick {

    /** (1 + x·z)^p: all products up to degree p, weighted. */
    public static double polynomial(
            double[] x, double[] z, int p) {
        return Math.pow(1 + DotProduct.dotProduct(x, z), p);
    }

    /** exp(-gamma·‖x - z‖²), from three dot products. */
    public static double radial(
            double[] x, double[] z, double gamma) {
        double square = DotProduct.dotProduct(x, x)
                - 2 * DotProduct.dotProduct(x, z)
                + DotProduct.dotProduct(z, z);
        return Math.exp(-gamma * square);
    }

    /** The weights alpha, one per row: (K + lambda·I) alpha
     *  = y with K[i][j] = k(x_i, x_j). */
    public static double[] kernelTrick(double[][] x,
            double[] y, double lambda,
            ToDoubleBiFunction<double[], double[]> k) {
        int n = y.length;
        double[][] gram = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                gram[i][j] = k.applyAsDouble(x[i], x[j]);
            }
            gram[i][i] += lambda;
        }
        return LeastSquares.solve(gram, y);
    }

    /** The answer at one input: sum of alpha_i·k(x_i, at). */
    public static double predict(double[][] x, double[] alpha,
            ToDoubleBiFunction<double[], double[]> k,
            double[] at) {
        double[] row = new double[alpha.length];
        for (int i = 0; i < alpha.length; i++) {
            row[i] = k.applyAsDouble(x[i], at);
        }
        return DotProduct.dotProduct(alpha, row);
    }

    /** The features whose dot product is (1 + x·z)²: 1,
     *  the √2·x_i, the x_i² and the √2·x_i·x_j. */
    public static double[] features(double[] x) {
        double[] a = new double[x.length + 1];
        a[0] = 1;
        System.arraycopy(x, 0, a, 1, x.length);
        double[] two = FeatureMaps.featureMaps(a, 2);
        double[] phi = new double[two.length - a.length];
        int k = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = i; j < a.length; j++) {
                double weight = i == j ? 1 : Math.sqrt(2);
                phi[k] = weight * two[a.length + k];
                k++;
            }
        }
        return phi;
    }

    /** The same ridge answer by building the features: what
     *  predict gives with polynomial(.., .., 2). */
    public static double explicit(double[][] x, double[] y,
            double lambda, double[] at) {
        double[][] phi = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            phi[i] = features(x[i]);
        }
        double[] theta = RidgeRegression.ridgeRegression(
                phi, y, lambda);
        return DotProduct.dotProduct(theta, features(at));
    }
}
