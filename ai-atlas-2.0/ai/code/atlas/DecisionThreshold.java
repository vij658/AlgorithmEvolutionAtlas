// V1 · 2026-12-23 15:16 CST
package atlas;

/** Turn a probability into a yes or a no by the cost of each mistake. */
public class DecisionThreshold {
    /** The cut t = cFp / (cFp + cFn): say yes when p >= t.
     *  cFp is the cost of a false alarm, cFn of a miss;
     *  a right answer costs 0. */
    public static double decisionThreshold(double cFp, double cFn) {
        return cFp / (cFp + cFn);
    }

    /** Expected cost of each answer at probability p:
     *  {say yes: (1 − p)·cFp, say no: p·cFn}. */
    public static double[] expectedCosts(
            double p, double cFp, double cFn) {
        return new double[] {(1 - p) * cFp, p * cFn};
    }

    /** Total cost on held-out data when every probability
     *  at or above t is called yes. */
    public static double totalCost(boolean[] truth, double[] p,
            double t, double cFp, double cFn) {
        boolean[] said = new boolean[p.length];
        for (int i = 0; i < p.length; i++) said[i] = p[i] >= t;
        int[] c = EvaluationMetrics.evaluationMetrics(truth, said);
        return c[1] * cFp + c[2] * cFn;
    }
}
