// V1 · 2026-12-23 15:16 CST
package atlas;

/** Score a classifier by its surprise at the true answer. */
public class CrossEntropy {
    /** −ln q[y] with q = softmax(s), computed as
     *  ln Σ exp(s) − s[y], in nats. */
    public static double crossEntropy(double[] s, int y) {
        return LogSumExp.logSumExp(s) - s[y];
    }

    /** The slope of the loss on each score: q − onehot(y). */
    public static double[] gradient(double[] s, int y) {
        double[] g = Softmax.softmax(s);
        g[y] -= 1;
        return g;
    }

    /** H(p, q) = −Σ p·ln q in nats, for a target p that is
     *  spread over the classes. */
    public static double between(double[] p, double[] q) {
        double h = 0;
        for (int k = 0; k < p.length; k++) {
            if (p[k] > 0) h -= p[k] * Math.log(q[k]);
        }
        return h;
    }

    /** The same number another way: H(p) in nats plus
     *  KL(p ‖ q). */
    public static double entropyPlusKl(double[] p, double[] q) {
        return Entropy.entropy(p) * Math.log(2)
            + KlDivergence.klDivergence(p, q);
    }
}
