// V1 · 2026-12-23 16:17 CST
package atlas;

/** Evaluate a policy exactly, act greedily on the values,
 *  and repeat until the policy stops changing. */
public class PolicyIteration {
    /** Solve (I - gamma·T) v = r for the policy's values, by
     *  Gaussian elimination with the largest pivot. */
    public static double[] evaluate(double[][][] p,
            double[][] r, int[] pi, double gamma) {
        double[][] t = MarkovDecisionProcess.chain(p, pi);
        double[] rew = MarkovDecisionProcess.reward(r, pi);
        int k = t.length;
        double[][] a = new double[k][k + 1];
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                a[i][j] = (i == j ? 1 : 0) - gamma * t[i][j];
            }
            a[i][k] = rew[i];
        }
        for (int c = 0; c < k; c++) {
            int piv = c;
            for (int i = c + 1; i < k; i++) {
                if (Math.abs(a[i][c]) > Math.abs(a[piv][c])) piv = i;
            }
            double[] tmp = a[c]; a[c] = a[piv]; a[piv] = tmp;
            for (int i = 0; i < k; i++) {
                if (i == c) continue;
                double f = a[i][c] / a[c][c];
                for (int j = c; j <= k; j++) a[i][j] -= f * a[c][j];
            }
        }
        double[] v = new double[k];
        for (int i = 0; i < k; i++) v[i] = a[i][k] / a[i][i];
        return v;
    }

    /** In each state, the action with the largest backup;
     *  the old action is kept unless another is better by
     *  more than tol, so the loop cannot flip on a tie. */
    public static int[] improve(double[][][] p, double[][] r,
            double gamma, double[] v, int[] old, double tol) {
        int[] pi = old.clone();
        for (int s = 0; s < p.length; s++) {
            double keep = ValueFunction.backup(p, r, gamma, v, s, old[s]);
            for (int a = 0; a < r[s].length; a++) {
                double q = ValueFunction.backup(p, r, gamma, v, s, a);
                if (q > keep + tol) {
                    keep = q;
                    pi[s] = a;
                }
            }
        }
        return pi;
    }

    /** From pi0: returns {rounds, pi[0], ..., pi[k-1]}, where
     *  a round is one evaluation and one improvement. */
    public static int[] policyIteration(double[][][] p,
            double[][] r, double gamma, int[] pi0) {
        int[] pi = pi0.clone();
        for (int round = 1; round <= 1000; round++) {
            double[] v = evaluate(p, r, pi, gamma);
            int[] next = improve(p, r, gamma, v, pi, 1e-9);
            if (java.util.Arrays.equals(next, pi)) {
                int[] out = new int[pi.length + 1];
                out[0] = round;
                System.arraycopy(pi, 0, out, 1, pi.length);
                return out;
            }
            pi = next;
        }
        throw new IllegalStateException("no fixed policy");
    }
}
