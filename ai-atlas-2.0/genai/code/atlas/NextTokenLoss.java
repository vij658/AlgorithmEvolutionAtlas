// V1 · 2026-12-23 14:58 CST
package atlas;

/** The mean of -ln of the probability that was given to the token that really came next. */
public class NextTokenLoss {
    /** q[i] is the predicted distribution at place i, target[i] the true token. Infinite if any truth got 0. */
    public static double nextTokenLoss(double[][] q, int[] target) {
        if (target.length == 0 || q.length != target.length) {
            throw new IllegalArgumentException("need one distribution per target, and at least one");
        }
        double sum = 0;
        for (int i = 0; i < target.length; i++) {
            sum -= Math.log(q[i][target[i]]);
        }
        return sum / target.length;
    }
}
