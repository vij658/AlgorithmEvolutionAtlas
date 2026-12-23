// V1 · 2026-12-23 16:21 CST
package atlas;

/** Play one point, then see the loss: compare the total with
 *  the best single point chosen in hindsight. */
public class OnlineLearningRegret {
    /** Online projected gradient on [lo, hi] against the losses
     *  (x - z[t])², one per round, with step eta0/sqrt(t+1).
     *  Returns {learner's total loss, best fixed total, regret}. */
    public static double[] onlineLearningRegret(
            double[] z, double lo, double hi, double eta0) {
        double[] x = {lo};
        double total = 0;
        double sum = 0;
        for (int t = 0; t < z.length; t++) {
            double d = x[0] - z[t];
            total += d * d;
            sum += z[t];
            double[] g = {2 * d};
            double eta = eta0 / Math.sqrt(t + 1);
            x = ProjectedGradient.box(
                    new double[] {x[0] - eta * g[0]},
                    new double[] {lo}, new double[] {hi});
        }
        double best = ProjectedGradient.box(
                new double[] {sum / z.length},
                new double[] {lo}, new double[] {hi})[0];
        double bestTotal = 0;
        for (double v : z) {
            bestTotal += (best - v) * (best - v);
        }
        return new double[] {total, bestTotal, total - bestTotal};
    }

    /** The guarantee for step D/(G·sqrt(t)): regret ≤
     *  (3/2)·G·D·sqrt(T), with D the width of the allowed set
     *  and G the largest slope. */
    public static double bound(double g, double d, int rounds) {
        return 1.5 * g * d * Math.sqrt(rounds);
    }

    /** A hard sequence for a learner that chases the last
     *  round: targets at the two ends in turn. */
    public static double[] alternating(int rounds, double lo, double hi) {
        double[] z = new double[rounds];
        for (int t = 0; t < rounds; t++) {
            z[t] = t % 2 == 0 ? hi : lo;
        }
        return z;
    }
}
