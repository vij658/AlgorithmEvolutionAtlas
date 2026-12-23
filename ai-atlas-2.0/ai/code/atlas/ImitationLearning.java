// V1 · 2026-12-23 16:22 CST
package atlas;

/** No reward, only an expert's choices: fit a classifier
 *  from what the expert saw to what the expert did. */
public class ImitationLearning {
    /** Behaviour cloning: logistic regression on the
     *  expert's (situation, did yes) pairs. Returns the
     *  knobs {w[0..n−1], b}. */
    public static double[] imitationLearning(double[][] seen,
            boolean[] did, double eta, int steps) {
        return LogisticRegression.logisticRegression(
                seen, did, eta, steps);
    }

    /** The copy's choice: yes when P(yes | x) ≥ 0.5. */
    public static boolean act(double[] knobs, double[] x) {
        int n = x.length;
        double[] w = java.util.Arrays.copyOf(knobs, n);
        return LogisticRegression.probability(w, knobs[n], x) >= 0.5;
    }

    /** Why copies drift: state 0 is on the expert's path,
     *  state 1 off it, where the copy has never seen the
     *  expert and stays lost. Slipping off costs eps a step.
     *  Returns {chance still on the path after n steps,
     *  expected steps on the path out of n}. */
    public static double[] offPath(double eps, int n) {
        double[][][] p = {{{1 - eps, eps}}, {{0, 1}}};
        double[][] r = {{1}, {0}};
        int[] pi = {0, 0};
        double[] start = {1, 0};
        double[] end = MarkovChain.markovChain(start,
                MarkovDecisionProcess.chain(p, pi), n);
        double on = MarkovDecisionProcess.markovDecisionProcess(
                p, r, pi, start, 1.0, n);
        return new double[] {end[0], on};
    }
}
