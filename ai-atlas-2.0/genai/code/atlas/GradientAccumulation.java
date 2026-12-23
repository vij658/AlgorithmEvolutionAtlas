// V1 · 2026-12-23 15:26 CST
package atlas;

/** One update from several slices: their mean gradients are joined in proportion to their token counts. */
public class GradientAccumulation {
    /** slices[k] returns the mean loss and mean gradient over tokens[k] tokens. Returns the mean loss over all. */
    public static double gradientAccumulation(double[] weights, TrainingStep.Objective[] slices, int[] tokens,
            TrainingStep.State state, double rate, double decay) {
        double[] total = new double[weights.length];
        double loss = accumulate(weights, slices, tokens, total);
        TrainingStep.update(weights, total, state, rate, decay);
        return loss;
    }

    /** Adds into total (all zeros at the start) the gradient of the mean loss over every token. */
    public static double accumulate(double[] weights, TrainingStep.Objective[] slices, int[] tokens, double[] total) {
        long n = 0;
        for (int count : tokens) {
            n += count;
        }
        if (n == 0 || slices.length != tokens.length) {
            throw new IllegalArgumentException("need one token count per slice, and at least one token");
        }
        double loss = 0;
        double[] one = new double[weights.length];
        for (int k = 0; k < slices.length; k++) {
            java.util.Arrays.fill(one, 0);
            double share = (double) tokens[k] / n;
            loss += share * slices[k].lossAndGradient(weights, one);
            for (int i = 0; i < total.length; i++) {
                total[i] += share * one[i];
            }
        }
        return loss;
    }
}
