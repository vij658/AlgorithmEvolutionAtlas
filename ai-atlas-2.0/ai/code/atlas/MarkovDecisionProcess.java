// V1 · 2026-12-23 16:16 CST
package atlas;

/** States 0..k-1 and actions 0..m-1: p[s][a][j] is the
 *  chance that action a in state s leads to j, r[s][a] the
 *  reward paid for taking it, and gamma (0 to 1) the
 *  weight of a reward one step later. */
public class MarkovDecisionProcess {
    /** A policy fixes one action per state; what is left is
     *  a Markov chain: t[s][j] = p[s][pi[s]][j]. */
    public static double[][] chain(double[][][] p, int[] pi) {
        double[][] t = new double[p.length][];
        for (int s = 0; s < p.length; s++) {
            t[s] = p[s][pi[s]].clone();
            if (!ProbabilityRules.isDistribution(t[s])) {
                throw new IllegalArgumentException(
                    "p[" + s + "][" + pi[s] + "] is not a distribution");
            }
        }
        return t;
    }

    /** The reward of each state under the policy. */
    public static double[] reward(double[][] r, int[] pi) {
        double[] out = new double[r.length];
        for (int s = 0; s < r.length; s++) out[s] = r[s][pi[s]];
        return out;
    }

    /** Σ_s q[s]·x[s]: the mean of A-expectation-linear,
     *  read through a joint table with one column. */
    static double mean(double[] q, double[] x) {
        double[][] pq = new double[q.length][1];
        double[][] f = new double[q.length][1];
        for (int s = 0; s < q.length; s++) {
            pq[s][0] = q[s];
            f[s][0] = x[s];
        }
        return ExpectationLinear.mean(pq, f);
    }

    /** Expected discounted reward of the first n steps from
     *  the start chances: Σ_t gamma^t · E[reward at t], the
     *  state chances moved one chain step at a time. */
    public static double markovDecisionProcess(double[][][] p,
            double[][] r, int[] pi, double[] start,
            double gamma, int n) {
        double[][] t = chain(p, pi);
        double[] rew = reward(r, pi);
        double[] q = start.clone();
        double total = 0, w = 1;
        for (int step = 0; step < n; step++) {
            total += w * mean(q, rew);
            q = MarkovChain.step(q, t);
            w *= gamma;
        }
        return total;
    }
}
