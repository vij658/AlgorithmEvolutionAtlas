// V1 · 2026-12-23 14:25 CST
package atlas;

/** The Jacobian of a composition is the product of the steps' Jacobians. */
public class ChainRule {
    /** One step: its value at a point, and its Jacobian there. */
    public interface Step {
        double[] value(double[] x);

        /** Row i, column j: the slope of output i in input j. */
        double[][] jacobian(double[] x);
    }

    /** Walk forward; each Jacobian is taken where its step stands. */
    public static double[][] chainRule(Step[] steps, double[] x) {
        double[][] total = new double[x.length][x.length];
        for (int i = 0; i < x.length; i++) {
            total[i][i] = 1;                       // no step yet: identity
        }
        double[] at = x;
        for (Step step : steps) {
            total = times(step.jacobian(at), total); // the later, on the left
            at = step.value(at);
        }
        return total;
    }

    /** The matrix product: entry (i, j) is the sum over k of a_ik b_kj. */
    private static double[][] times(double[][] a, double[][] b) {
        double[][] c = new double[a.length][b[0].length];
        for (int i = 0; i < a.length; i++) {
            if (a[i].length != b.length) {
                throw new IllegalArgumentException("Jacobians do not fit");
            }
            for (int k = 0; k < b.length; k++) {
                for (int j = 0; j < b[0].length; j++) {
                    c[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return c;
    }
}
