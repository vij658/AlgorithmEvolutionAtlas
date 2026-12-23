// V1 · 2026-12-23 16:19 CST
package atlas;

/** One cell applied at every step, carrying a state forward. */
public class RecurrentNetwork {
    /** h_t = f(W [h_(t−1); x_t] + b) for t = 1 .. T, with h_0 = 0.
     *  W is (h × (h + n)): its first h columns act on the state,
     *  the other n on the input. Returns h_1 .. h_T. */
    public static double[][] recurrentNetwork(String kind,
            double[][] w, double[] b, double[][] xs) {
        int hidden = w.length;
        double[] h = new double[hidden];
        double[][] out = new double[xs.length][];
        for (int t = 0; t < xs.length; t++) {
            h = ActivationFunctions.activationFunctions(kind, w, b,
                    join(h, xs[t]));
            out[t] = h;
        }
        return out;
    }

    /** [h; x]: the state and the input in one column. */
    public static double[] join(double[] h, double[] x) {
        double[] z = new double[h.length + x.length];
        System.arraycopy(h, 0, z, 0, h.length);
        System.arraycopy(x, 0, z, h.length, x.length);
        return z;
    }

    /** The size (root of the sum of squares) of ∂h_T / ∂h_0 for
     *  a tanh cell: the product, over the steps, of the step
     *  Jacobians diag(1 − h_t²) · W_h, where W_h is the state part
     *  of W. Each step adds one factor, as in B-vanishing-gradient. */
    public static double stateSlope(double[][] w, double[] b,
            double[][] xs) {
        int hidden = w.length;
        double[][] states = recurrentNetwork("tanh", w, b, xs);
        double[][] jac = new double[hidden][hidden];
        for (int i = 0; i < hidden; i++) {
            jac[i][i] = 1;
        }
        for (double[] h : states) {
            double[][] step = new double[hidden][hidden];
            for (int i = 0; i < hidden; i++) {
                for (int j = 0; j < hidden; j++) {
                    step[i][j] = (1 - h[i] * h[i]) * w[i][j];
                }
            }
            jac = MatrixAsMap.compose(step, jac);
        }
        double sum = 0;
        for (double[] row : jac) {
            for (double v : row) {
                sum += v * v;
            }
        }
        return Math.sqrt(sum);
    }

    /** Knobs of one cell of h states over n inputs:
     *  the (h × (h + n)) matrix W and the shift b. */
    public static long parameters(long h, long n) {
        return LinearLayer.parameters(h, h + n);
    }

    /** The one-number version: a factor per step, over T steps. */
    public static double slopeThroughTime(double factor, int steps) {
        return VanishingGradient.chain(factor, steps);
    }
}
