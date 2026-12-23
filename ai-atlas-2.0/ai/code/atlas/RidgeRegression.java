// V1 · 2026-12-23 15:26 CST
package atlas;

/** Least squares with a penalty that keeps the knobs small. */
public class RidgeRegression {
    /** The t of (AᵀA + lambda·I)t = Aᵀy: every column of A
     *  is penalised. */
    public static double[] ridgeRegression(
            double[][] a, double[] y, double lambda) {
        double[][] at = LeastSquares.turned(a);
        double[][] m = MatrixAsMap.compose(at, a);
        for (int j = 0; j < m.length; j++) {
            m[j][j] += lambda;
        }
        return LeastSquares.solve(
                m, MatrixAsMap.matrixAsMap(at, y));
    }

    /** {w_1, ..., w_n, b}: the shift b carries no penalty. */
    public static double[] withShift(
            double[][] x, double[] y, double lambda) {
        double[][] a = LeastSquares.withOnes(x);
        double[][] at = LeastSquares.turned(a);
        double[][] m = MatrixAsMap.compose(at, a);
        for (int j = 0; j < m.length - 1; j++) {
            m[j][j] += lambda;
        }
        return LeastSquares.solve(
                m, MatrixAsMap.matrixAsMap(at, y));
    }

    /** The answer of ridgeRegression reached by descent with
     *  weight decay, starting at zero. */
    public static double[] byDecay(double[][] a, double[] y,
            double lambda, double eta, int steps) {
        double[][] at = LeastSquares.turned(a);
        double[] t = new double[a[0].length];
        for (int s = 0; s < steps; s++) {
            double[] miss = MatrixAsMap.matrixAsMap(a, t);
            for (int i = 0; i < y.length; i++) {
                miss[i] -= y[i];
            }
            double[] g = MatrixAsMap.matrixAsMap(at, miss);
            t = WeightDecay.weightDecay(t, g, eta, lambda);
        }
        return t;
    }
}
