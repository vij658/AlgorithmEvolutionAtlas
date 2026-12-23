// V1 · 2026-12-23 15:39 CST
package atlas;

/**
 * A hidden chain with start chances init, transitions t (rows add to one) and emissions e: e[i][o] is the chance
 * that hidden state i shows signal o. Only the signals obs[0..T-1] are seen.
 */
public class HiddenMarkovModel {
    /**
     * The forward pass, kept normalised: after each signal, belief[i] = P(state i now | signals so far).
     * Returns {ln P(all signals), belief after the last signal...}. The log of each step's total comes from
     * log-sum-exp over ln(predicted chance) + ln(emission chance), so tiny chances never underflow.
     */
    public static double[] hiddenMarkovModel(double[] init, double[][] t, double[][] e, int[] obs) {
        int k = init.length;
        double logLik = 0;
        double[] belief = init.clone();
        for (int step = 0; step < obs.length; step++) {
            // predict: the chain moves one step (for the first signal, the start chances stand as they are)
            double[] pred = step == 0 ? belief : MarkovChain.step(belief, t);
            double[] logJoint = new double[k];
            for (int i = 0; i < k; i++) logJoint[i] = Math.log(pred[i]) + Math.log(e[i][obs[step]]);
            double logTotal = LogSumExp.logSumExp(logJoint);
            logLik += logTotal;
            // correct: weigh by how well each state explains the signal, then divide by the total
            for (int i = 0; i < k; i++) belief[i] = Math.exp(logJoint[i] - logTotal);
        }
        double[] out = new double[k + 1];
        out[0] = logLik;
        System.arraycopy(belief, 0, out, 1, k);
        return out;
    }

    /** The same likelihood by brute force: the sum over all k^T hidden paths (for checking small cases only). */
    public static double bruteForce(double[] init, double[][] t, double[][] e, int[] obs) {
        int k = init.length, n = obs.length;
        long paths = 1;
        for (int s = 0; s < n; s++) paths *= k;
        double total = 0;
        for (long code = 0; code < paths; code++) {
            long c = code;
            int prev = -1;
            double pr = 1;
            for (int s = 0; s < n; s++) {
                int st = (int) (c % k);
                c /= k;
                pr *= (prev < 0 ? init[st] : t[prev][st]) * e[st][obs[s]];
                prev = st;
            }
            total += pr;
        }
        return total;
    }
}
