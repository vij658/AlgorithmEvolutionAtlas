// V1 · 2026-12-23 16:22 CST
package atlas;

/** The state is hidden; act on a belief, a chance for
 *  every state. e[s][o] is the chance that state s shows
 *  signal o; p and r are those of the MDP. */
public class PartiallyObservableProcess {
    /** After action a and signal o: move the belief one step
     *  of the chain of a, then weigh it by the signal (one
     *  step of the hidden model's forward pass). Returns
     *  {chance of o, new belief...}. */
    public static double[] update(double[] b, double[][][] p,
            int a, double[][] e, int o) {
        int[] all = new int[p.length];
        java.util.Arrays.fill(all, a);
        double[][] t = MarkovDecisionProcess.chain(p, all);
        double[] pred = MarkovChain.step(b, t);
        double[] f = HiddenMarkovModel.hiddenMarkovModel(
                pred, t, e, new int[] {o});
        f[0] = Math.exp(f[0]);
        return f;
    }

    /** The action whose values, averaged over the belief,
     *  are largest: q[s][a] may be the rewards (a choice for
     *  one step) or action values of the seen-state MDP. */
    public static int choose(double[] b, double[][] q) {
        if (!ProbabilityRules.isDistribution(b)) {
            throw new IllegalArgumentException("not a belief");
        }
        int best = 0;
        double top = Double.NEGATIVE_INFINITY;
        for (int a = 0; a < q[0].length; a++) {
            double m = 0;
            for (int s = 0; s < b.length; s++) m += b[s] * q[s][a];
            if (m > top) {
                top = m;
                best = a;
            }
        }
        return best;
    }

    /** Filter a whole history of actions and signals from
     *  the start belief; returns the final belief. */
    public static double[] partiallyObservableProcess(
            double[] start, double[][][] p, double[][] e,
            int[] actions, int[] signals) {
        double[] b = start.clone();
        for (int i = 0; i < actions.length; i++) {
            double[] f = update(b, p, actions[i], e, signals[i]);
            b = java.util.Arrays.copyOfRange(f, 1, f.length);
        }
        return b;
    }
}
