// V1 · 2026-12-23 15:16 CST
package atlas;

/** Scores in, probabilities out: positive, and adding to one. */
public class Softmax {
    /** q[i] = exp(s[i] − ln Σ exp(s)): the same as
     *  exp(s[i]) / Σ exp(s), with no overflow. Large scores
     *  leave a rounding drift in the total, so the last loop
     *  divides it out. */
    public static double[] softmax(double[] s) {
        double lse = LogSumExp.logSumExp(s);
        double[] q = new double[s.length];
        double total = 0;
        for (int i = 0; i < s.length; i++) {
            q[i] = Math.exp(s[i] - lse);
            total += q[i];
        }
        for (int i = 0; i < s.length; i++) q[i] /= total;
        if (!ProbabilityRules.isDistribution(q)) {
            throw new IllegalStateException("not a distribution");
        }
        return q;
    }

    /** Two classes with scores z and 0: the first chance is
     *  1 / (1 + exp(−z)), the sigmoid. */
    public static double sigmoid(double z) {
        return softmax(new double[] {z, 0})[0];
    }
}
