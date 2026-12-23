// V1 · 2026-12-23 15:18 CST
package atlas;

/** Choose the chances that make the data most probable. */
public class MaximumLikelihood {
    /** For outcomes seen counts[k] times: the chances
     *  counts[k] / n, which maximise the likelihood. */
    public static double[] maximumLikelihood(int[] counts) {
        double n = 0;
        for (int c : counts) n += c;
        double[] q = new double[counts.length];
        for (int k = 0; k < counts.length; k++) {
            q[k] = counts[k] / n;
        }
        return q;
    }

    /** −(1/n) ln of the chance of the data under q: the
     *  cross-entropy between the data's own shares and q. */
    public static double averageNegLogLikelihood(
            int[] counts, double[] q) {
        if (!ProbabilityRules.isDistribution(q)) {
            throw new IllegalArgumentException("q is no distribution");
        }
        return CrossEntropy.between(maximumLikelihood(counts), q);
    }
}
