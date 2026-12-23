// V1 · 2026-12-23 16:17 CST
package atlas;

/** Find the best values by applying the best one-step
 *  equation again and again: v[s] = max_a backup(s, a). */
public class ValueIteration {
    /** The action with the largest backup in each state
     *  (the lower number wins a tie). */
    public static int[] greedy(double[][][] p, double[][] r,
            double gamma, double[] v) {
        int[] pi = new int[p.length];
        for (int s = 0; s < p.length; s++) {
            double best = Double.NEGATIVE_INFINITY;
            for (int a = 0; a < r[s].length; a++) {
                double q = ValueFunction.backup(p, r, gamma, v, s, a);
                if (q > best) {
                    best = q;
                    pi[s] = a;
                }
            }
        }
        return pi;
    }

    /** From v = 0, sweep until no value moves by more than
     *  tol. Returns {sweeps, v[0], ..., v[k-1]}; the best
     *  policy is greedy(p, r, gamma, v). */
    public static double[] valueIteration(double[][][] p,
            double[][] r, double gamma, double tol) {
        int k = p.length;
        double[] v = new double[k];
        for (int sweep = 1; sweep <= 100000; sweep++) {
            int[] pi = greedy(p, r, gamma, v);
            double[] w = new double[k];
            double gap = 0;
            for (int s = 0; s < k; s++) {
                w[s] = ValueFunction.backup(p, r, gamma, v, s, pi[s]);
                gap = Math.max(gap, Math.abs(w[s] - v[s]));
            }
            v = w;
            if (gap <= tol) {
                double[] out = new double[k + 1];
                out[0] = sweep;
                System.arraycopy(v, 0, out, 1, k);
                return out;
            }
        }
        throw new IllegalStateException("gamma must be below 1");
    }
}
