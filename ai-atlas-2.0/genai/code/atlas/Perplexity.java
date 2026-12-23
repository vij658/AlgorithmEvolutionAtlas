// V1 · 2026-12-23 14:58 CST
package atlas;

/** The exponential of the next-token loss. */
public class Perplexity {
    /** q and target come from text the model was not fitted on. */
    public static double perplexity(double[][] q, int[] target) {
        return Math.exp(NextTokenLoss.nextTokenLoss(q, target));
    }

    /** The bits an ideal coder needs for the whole text with this predictor, before rounding. */
    public static double bits(double[][] q, int[] target) {
        return target.length * Math.log(perplexity(q, target)) / Math.log(2);
    }
}
