// V1 · 2026-12-23 14:55 CST
package atlas;

import java.util.Arrays;

/** Predict, score, differentiate, step, stop. */
public class TrainingLoop {
    /** Start all knobs at 0 and train. Returns the weights,
     *  then the shift. */
    public static double[] trainingLoop(
            double[][] x, double[] y,
            double eta, int maxSteps, double flat) {
        int n = x[0].length;
        double[] knobs = new double[n + 1];
        double last = Double.POSITIVE_INFINITY;
        for (int t = 0; t < maxSteps; t++) {
            double[] w = Arrays.copyOf(knobs, n);
            double b = knobs[n];
            // predict and score
            double loss = MeanSquaredError
                    .meanSquaredError(w, b, x, y);
            if (!(loss <= last * (1 + 1e-9) + 1e-12)) {
                throw new ArithmeticException("error rose");
            }
            last = loss;
            // differentiate
            double[] g = SquaredErrorGradient
                    .squaredErrorGradient(w, b, x, y);
            if (largest(g) < flat) {
                break; // stop: the slopes are flat
            }
            knobs = GradientDescent.step(knobs, g, eta);
        }
        return knobs;
    }

    private static double largest(double[] g) {
        double big = 0;
        for (double v : g) {
            big = Math.max(big, Math.abs(v));
        }
        return big;
    }
}
