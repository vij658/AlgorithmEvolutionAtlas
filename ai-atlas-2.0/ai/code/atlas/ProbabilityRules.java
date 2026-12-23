// V1 · 2026-12-23 14:15 CST
package atlas;

/** The rules of probability on a finite sample space: p[k] is the chance of outcome k; an event is a mask. */
public class ProbabilityRules {
    /** True when no chance is negative and the chances total one (within the rounding of the sum). */
    public static boolean isDistribution(double[] p) {
        double s = 0;
        for (double x : p) {
            if (x < 0) return false;
            s += x;
        }
        return Math.abs(s - 1) <= 4 * p.length * Math.ulp(1.0);
    }

    /** P(A): the sum of the chances of the outcomes in A. */
    public static double prob(double[] p, boolean[] a) {
        double s = 0;
        for (int k = 0; k < p.length; k++) if (a[k]) s += p[k];
        return s;
    }

    /** P(A and B). */
    public static double both(double[] p, boolean[] a, boolean[] b) {
        double s = 0;
        for (int k = 0; k < p.length; k++) if (a[k] && b[k]) s += p[k];
        return s;
    }

    /** P(A or B) = P(A) + P(B) - P(A and B). */
    public static double either(double[] p, boolean[] a, boolean[] b) {
        return prob(p, a) + prob(p, b) - both(p, a, b);
    }

    /** P(A | B) = P(A and B) / P(B); B must have a positive chance. */
    public static double given(double[] p, boolean[] a, boolean[] b) {
        return both(p, a, b) / prob(p, b);
    }

    /** Bayes rule: P(A | B) = P(B | A) P(A) / P(B). */
    public static double bayes(double bGivenA, double pA, double pB) {
        return bGivenA * pA / pB;
    }

    /** The largest gap, over the rules, between the two sides on one pair of events (zero up to rounding). */
    public static double probabilityRules(double[] p, boolean[] a, boolean[] b) {
        double union = 0;
        for (int k = 0; k < p.length; k++) if (a[k] || b[k]) union += p[k];
        double gap = Math.abs(union - either(p, a, b));
        if (prob(p, b) > 0) gap = Math.max(gap, Math.abs(both(p, a, b) - given(p, a, b) * prob(p, b)));
        if (prob(p, a) > 0 && prob(p, b) > 0)
            gap = Math.max(gap, Math.abs(given(p, a, b) - bayes(given(p, b, a), prob(p, a), prob(p, b))));
        return gap;
    }
}
