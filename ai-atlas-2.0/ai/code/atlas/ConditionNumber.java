// V1 · 2026-12-23 16:21 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** The steepest bend over the gentlest: how slowly plain
 *  descent crawls along a narrow valley. */
public class ConditionNumber {
    /** The bends of a symmetric matrix along its own directions
     *  (its eigenvalues), by Jacobi turns: each turn clears one
     *  off-diagonal pair, until all are below tol. */
    public static double[] bends(double[][] h, double tol) {
        int n = h.length;
        double[][] a = new double[n][];
        for (int i = 0; i < n; i++) {
            a[i] = h[i].clone();
        }
        for (int sweep = 0; sweep < 100; sweep++) {
            double off = 0;
            for (int p = 0; p < n; p++) {
                for (int q = p + 1; q < n; q++) {
                    off = Math.max(off, Math.abs(a[p][q]));
                }
            }
            if (off <= tol) {
                break;
            }
            for (int p = 0; p < n; p++) {
                for (int q = p + 1; q < n; q++) {
                    if (a[p][q] == 0) {
                        continue;
                    }
                    double theta = (a[q][q] - a[p][p]) / (2 * a[p][q]);
                    double t = Math.signum(theta)
                            / (Math.abs(theta)
                            + Math.sqrt(theta * theta + 1));
                    if (theta == 0) {
                        t = 1;
                    }
                    double c = 1 / Math.sqrt(t * t + 1), s = t * c;
                    for (int k = 0; k < n; k++) {
                        double akp = a[k][p], akq = a[k][q];
                        a[k][p] = c * akp - s * akq;
                        a[k][q] = s * akp + c * akq;
                    }
                    for (int k = 0; k < n; k++) {
                        double apk = a[p][k], aqk = a[q][k];
                        a[p][k] = c * apk - s * aqk;
                        a[q][k] = s * apk + c * aqk;
                    }
                }
            }
        }
        double[] e = new double[n];
        for (int i = 0; i < n; i++) {
            e[i] = a[i][i];
        }
        java.util.Arrays.sort(e);
        return e;
    }

    /** kappa = largest bend / smallest bend of a symmetric
     *  matrix whose bends are all above 0. */
    public static double conditionNumber(double[][] h) {
        double[] e = bends(h, 1e-13);
        if (!(e[0] > 0)) {
            throw new IllegalArgumentException("not a bowl");
        }
        return e[e.length - 1] / e[0];
    }

    /** kappa of f at x, from the measured curvature matrix. */
    public static double ofFunction(
            ToDoubleFunction<double[]> f, double[] x, double h) {
        return conditionNumber(Curvature.curvature(f, x, h));
    }

    /** Steps of size 1/L for one more correct digit of the
     *  error: ln 10 / -ln(1 - 1/kappa), about kappa·ln 10. */
    public static double stepsPerDigit(double kappa) {
        return Math.log(10) / -Math.log(
                SmoothnessConvergence.shrink(1, kappa));
    }
}
