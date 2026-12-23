// V1 · 2026-12-23 15:13 CST
package atlas;

/** The extra surprise of believing q when the world is p. */
public class KlDivergence {
    /** KL(p || q) = Σ p·ln(p/q) in nats: 0 when q = p,
     *  above 0 otherwise, infinite when q misses an outcome
     *  that p allows. */
    public static double klDivergence(double[] p, double[] q) {
        return GibbsInequality.gibbsInequality(p, q);
    }

    /** The same gap in bits, read as a cost of coding:
     *  −Σ p·log2 q (the average length of a code built for q)
     *  minus H(p) (the best possible for p). */
    public static double extraBits(double[] p, double[] q) {
        double cross = 0;
        for (int k = 0; k < p.length; k++) {
            if (p[k] == 0) continue;
            cross -= p[k] * Math.log(q[k]) / Math.log(2);
        }
        return cross - Entropy.entropy(p);
    }

    /** KL(p || q) − KL(q || p): not zero in general. */
    public static double asymmetry(double[] p, double[] q) {
        return klDivergence(p, q) - klDivergence(q, p);
    }
}
