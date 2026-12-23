// V1 · 2026-12-23 15:25 CST
package atlas;

/** Noise a clean example, ask the model which noise was added, score the squared miss. */
public class DenoisingObjective {
    /** Any network that takes a noisy vector and its step and returns a vector of the same length. */
    public interface Model {
        double[] guess(double[] x, int t);
    }

    /** Mean squared difference. */
    public static double squaredError(double[] guess, double[] truth) {
        double sum = 0;
        for (int i = 0; i < truth.length; i++) {
            sum += (guess[i] - truth[i]) * (guess[i] - truth[i]);
        }
        return sum / truth.length;
    }

    /** The loss of one training example: keep comes from the noising schedule, noise is the known answer. */
    public static double denoisingObjective(double[] x0, int t, double[] keep, double[] noise, Model model) {
        double[] noisy = ForwardNoising.forwardNoising(x0, keep[t], noise);
        return squaredError(model.guess(noisy, t), noise);
    }

    /** The best guess when the clean numbers are normal with mean 0 and spread s: a known answer to test with. */
    public static Model bestForNormalData(double s, double[] keep) {
        return (x, t) -> {
            double weight = Math.sqrt(1 - keep[t]) / (keep[t] * s * s + 1 - keep[t]);
            double[] out = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                out[i] = weight * x[i];
            }
            return out;
        };
    }
}
