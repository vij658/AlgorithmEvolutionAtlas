// V1 · 2026-12-23 16:16 CST
package atlas;

/** v[s]: the expected discounted reward from state s on,
 *  forever, when the policy is followed. */
public class ValueFunction {
    /** The one-step equation: take a in s, then be worth v.
     *  r[s][a] + gamma · Σ_j p[s][a][j] · v[j]. */
    public static double backup(double[][][] p, double[][] r,
            double gamma, double[] v, int s, int a) {
        double next = 0;
        for (int j = 0; j < v.length; j++) {
            next += p[s][a][j] * v[j];
        }
        return r[s][a] + gamma * next;
    }

    /** Apply the equation of the policy to every state at
     *  once, from v = 0, until no value moves by more than
     *  tol. Each sweep shrinks the error by gamma. */
    public static double[] valueFunction(double[][][] p,
            double[][] r, int[] pi, double gamma, double tol) {
        MarkovDecisionProcess.chain(p, pi); // rows must add to one
        double[] v = new double[p.length];
        for (int sweep = 0; sweep < 100000; sweep++) {
            double[] w = new double[v.length];
            double gap = 0;
            for (int s = 0; s < v.length; s++) {
                w[s] = backup(p, r, gamma, v, s, pi[s]);
                gap = Math.max(gap, Math.abs(w[s] - v[s]));
            }
            v = w;
            if (gap <= tol) return v;
        }
        throw new IllegalStateException("gamma must be below 1");
    }
}
