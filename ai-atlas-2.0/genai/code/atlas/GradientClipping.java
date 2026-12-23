// V1 · 2026-12-23 15:26 CST
package atlas;

/** If the length of the whole gradient passes the limit, shrinks every entry by one common factor. */
public class GradientClipping {
    /** Clips the gradient in place and returns the length it had before. */
    public static double gradientClipping(double[] gradient, double limit) {
        double norm = norm(gradient);
        if (Double.isNaN(norm) || Double.isInfinite(norm)) {
            throw new ArithmeticException("the gradient is not finite");
        }
        if (norm > limit) {
            for (int i = 0; i < gradient.length; i++) {
                gradient[i] *= limit / norm;
            }
        }
        return norm;
    }

    public static double norm(double[] x) {
        double sum = 0;
        for (double value : x) {
            sum += value * value;
        }
        return Math.sqrt(sum);
    }

    /** A training step with the clip between the gradient and the update. */
    public static double step(double[] weights, TrainingStep.Objective objective, TrainingStep.State state,
            double rate, double decay, double limit) {
        double[] gradient = new double[weights.length];
        double loss = objective.lossAndGradient(weights, gradient);
        gradientClipping(gradient, limit);
        TrainingStep.update(weights, gradient, state, rate, decay);
        return loss;
    }
}
