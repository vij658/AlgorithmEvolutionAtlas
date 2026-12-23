// V1 · 2026-12-23 15:22 CST
package atlas;

import java.util.Arrays;

/** Many features: the knobs where every slope is zero. */
public class LeastSquares {
    /** The rows of x with a column of ones after them. */
    public static double[][] withOnes(double[][] x) {
        int m = x.length, n = x[0].length;
        double[][] a = new double[m][n + 1];
        for (int i = 0; i < m; i++) {
            System.arraycopy(x[i], 0, a[i], 0, n);
            a[i][n] = 1;
        }
        return a;
    }

    /** Rows become columns. */
    public static double[][] turned(double[][] a) {
        double[][] t = new double[a[0].length][a.length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[0].length; j++) {
                t[j][i] = a[i][j];
            }
        }
        return t;
    }

    /** Solve a·t = c by elimination, dividing each time by the
     *  largest entry left in the column. */
    public static double[] solve(double[][] a, double[] c) {
        int n = c.length;
        double[][] w = new double[n][];
        double big = 0;
        for (int i = 0; i < n; i++) {
            w[i] = Arrays.copyOf(a[i], n + 1);
            w[i][n] = c[i];
            for (int j = 0; j < n; j++) {
                big = Math.max(big, Math.abs(a[i][j]));
            }
        }
        for (int k = 0; k < n; k++) {
            int p = k;
            for (int i = k + 1; i < n; i++) {
                if (Math.abs(w[i][k]) > Math.abs(w[p][k])) {
                    p = i;
                }
            }
            if (Math.abs(w[p][k]) <= 1e-12 * big) {
                throw new IllegalArgumentException(
                        "columns are not independent");
            }
            double[] held = w[p];
            w[p] = w[k];
            w[k] = held;
            for (int i = k + 1; i < n; i++) {
                double f = w[i][k] / w[k][k];
                for (int j = k; j <= n; j++) {
                    w[i][j] -= f * w[k][j];
                }
            }
        }
        double[] t = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double rest = w[i][n];
            for (int j = i + 1; j < n; j++) {
                rest -= w[i][j] * t[j];
            }
            t[i] = rest / w[i][i];
        }
        return t;
    }

    /** {w_1, ..., w_n, b} of least squared error: the answer
     *  of (AᵀA)t = Aᵀy, where A is x with ones. */
    public static double[] leastSquares(
            double[][] x, double[] y) {
        double[][] a = withOnes(x);
        double[][] at = turned(a);
        return solve(MatrixAsMap.compose(at, a),
                MatrixAsMap.matrixAsMap(at, y));
    }

    /** The largest slope of the mean squared error at the
     *  knobs {w, b}: near 0 at the answer. */
    public static double largestSlope(
            double[][] x, double[] y, double[] knobs) {
        int n = x[0].length;
        double[] g = Gradient.gradient(
                k -> MeanSquaredError.meanSquaredError(
                        Arrays.copyOf(k, n), k[n], x, y),
                knobs, 1e-4);
        double big = 0;
        for (double v : g) {
            big = Math.max(big, Math.abs(v));
        }
        return big;
    }
}
