// V1 · 2026-12-23 15:34 CST
package atlas;

/** Gradients and the forward copy in a short format; the weights that are updated stay wide. */
public class MixedPrecision {
    /** A binary format: significant bits, and the lowest and highest exponent of a normal number. */
    public static class Format {
        public final int precision;
        public final int minExponent;
        public final int maxExponent;

        public Format(int precision, int minExponent, int maxExponent) {
            this.precision = precision;
            this.minExponent = minExponent;
            this.maxExponent = maxExponent;
        }
    }

    /** The nearest number of the format, ties to even; too large becomes infinite, too small zero. */
    public static double round(double x, Format f) {
        if (x == 0 || Double.isNaN(x) || Double.isInfinite(x)) {
            return x;
        }
        double step = Math.scalb(1.0, Math.max(Math.getExponent(x), f.minExponent) - f.precision + 1);
        double r = Math.rint(x / step) * step;
        return Math.abs(r) >= Math.scalb(1.0, f.maxExponent + 1) ? Math.copySign(Double.POSITIVE_INFINITY, x) : r;
    }

    public static double[] round(double[] x, Format f) {
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = round(x[i], f);
        }
        return out;
    }

    /** One step: forward and backward on a short copy, the update on the wide weights. Returns the loss. */
    public static double mixedPrecision(double[] master, TrainingStep.Objective objective,
            TrainingStep.State state, double rate, double decay, Format f) {
        double[] gradient = new double[master.length];
        double loss = objective.lossAndGradient(round(master, f), gradient);
        TrainingStep.update(master, round(gradient, f), state, rate, decay);
        return loss;
    }
}
