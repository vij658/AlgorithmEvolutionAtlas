// V1 · 2026-12-23 14:39 CST
package atlas;

/** Softmax of log probabilities divided by a temperature. */
public class Temperature {
    /** t must be above 0. An item with log probability minus infinity keeps probability 0. */
    public static double[] temperature(double[] logp, double t) {
        if (!(t > 0)) {
            throw new IllegalArgumentException("temperature must be above 0");
        }
        double top = Double.NEGATIVE_INFINITY;
        for (double l : logp) {
            top = Math.max(top, l);
        }
        double[] q = new double[logp.length];
        double sum = 0;
        for (int i = 0; i < q.length; i++) {
            q[i] = Math.exp((logp[i] - top) / t);
            sum += q[i];
        }
        for (int i = 0; i < q.length; i++) {
            q[i] /= sum;
        }
        return q;
    }
}
