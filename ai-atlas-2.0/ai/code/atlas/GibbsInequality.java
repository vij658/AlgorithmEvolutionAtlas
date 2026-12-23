// V1 · 2026-12-23 14:20 CST
package atlas;

/** The gap Σ p(x)·ln(p(x)/q(x)) between two distributions on the same outcomes (the Kullback-Leibler divergence). */
public class GibbsInequality {
    /** Σ p·ln(p/q) in nats: terms with p = 0 count 0; a q = 0 under a p > 0 makes it infinite. */
    public static double gibbsInequality(double[] p, double[] q) {
        double s = 0;
        for (int k = 0; k < p.length; k++) {
            if (p[k] == 0) continue;
            if (q[k] == 0) return Double.POSITIVE_INFINITY;
            s += p[k] * Math.log(p[k] / q[k]);
        }
        return s;
    }

    /** The same gap in bits. */
    public static double inBits(double[] p, double[] q) {
        return gibbsInequality(p, q) / Math.log(2);
    }
}
