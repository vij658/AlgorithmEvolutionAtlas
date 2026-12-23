// V1 · 2026-12-23 15:34 CST
package atlas;

/** Multiply the loss by S before the backward pass, divide the gradient by S before the update. */
public class LossScaling {
    /** S and the count of clean steps since it last changed. */
    public static class Scale {
        public double factor;
        public int clean;

        public Scale(double factor) {
            this.factor = factor;
        }
    }

    /**
     * The gradient as it comes back through the short format, or null if an entry overflowed.
     * A loss times S has a gradient times S, so scaling the gradient here stands for scaling the loss.
     */
    public static double[] lossScaling(double[] gradient, double factor, MixedPrecision.Format f) {
        double[] out = new double[gradient.length];
        for (int i = 0; i < out.length; i++) {
            double held = MixedPrecision.round(gradient[i] * factor, f);
            if (Double.isNaN(held) || Double.isInfinite(held)) {
                return null;
            }
            out[i] = held / factor;
        }
        return out;
    }

    /** Skips the step and halves S on overflow; doubles S after `interval` clean steps. */
    public static boolean step(double[] master, TrainingStep.Objective objective, TrainingStep.State state,
            double rate, double decay, MixedPrecision.Format f, Scale scale, int interval) {
        double[] gradient = new double[master.length];
        objective.lossAndGradient(MixedPrecision.round(master, f), gradient);
        double[] back = lossScaling(gradient, scale.factor, f);
        if (back == null) {
            scale.factor /= 2;
            scale.clean = 0;
            return false;
        }
        TrainingStep.update(master, back, state, rate, decay);
        if (++scale.clean == interval) {
            scale.factor *= 2;
            scale.clean = 0;
        }
        return true;
    }
}
