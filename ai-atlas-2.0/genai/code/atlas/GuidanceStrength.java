// V1 · 2026-12-23 15:25 CST
package atlas;

/** Two guesses of the noise, with and without the request; push further in the direction the request moves it. */
public class GuidanceStrength {
    /** g = 0 ignores the request, g = 1 follows it as trained, g above 1 exaggerates it. */
    public static double[] combine(double[] without, double[] with, double g) {
        double[] out = new double[without.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = without[i] + g * (with[i] - without[i]);
        }
        return out;
    }

    /** A model that can be handed to the sampler; each call runs both models once. */
    public static DenoisingObjective.Model guidanceStrength(DenoisingObjective.Model without,
            DenoisingObjective.Model with, double g) {
        return (x, t) -> combine(without.guess(x, t), with.guess(x, t), g);
    }

    public static double[] sample(double[] start, int[] steps, double[] keep, DenoisingObjective.Model without,
            DenoisingObjective.Model with, double g) {
        return ReverseSampling.reverseSampling(start, steps, keep, guidanceStrength(without, with, g));
    }
}
