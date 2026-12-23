// V1 · 2026-12-23 16:21 CST
package atlas;

import java.util.Random;

/** Noisy slopes: steps must shrink so that the noise averages
 *  away, but slowly enough that the walk still arrives. */
public class StochasticApproximation {
    /** Find the mean of a distribution by steps
     *  x ← x - eta_t·(x - sample), eta_t = a/(t + t0).
     *  With a = 1, t0 = 1 this is exactly the running average. */
    public static double stochasticApproximation(
            double[] values, double[] probs, double x0,
            double a, double t0, int steps, long seed) {
        Random r = new Random(seed);
        double x = x0;
        for (int t = 0; t < steps; t++) {
            double s = LargeNumbers.draw(r, values, probs);
            x -= a / (t + t0) * (x - s);
        }
        return x;
    }

    /** The same with a fixed step eta. */
    public static double fixedStep(
            double[] values, double[] probs, double x0,
            double eta, int steps, long seed) {
        Random r = new Random(seed);
        double x = x0;
        for (int t = 0; t < steps; t++) {
            x -= eta * (x - LargeNumbers.draw(r, values, probs));
        }
        return x;
    }

    /** A fixed step never settles: in the long run x keeps a
     *  spread of sqrt(eta·sigma²/(2 - eta)) around the mean. */
    public static double fixedSpread(double eta, double sigma) {
        return Math.sqrt(eta * sigma * sigma / (2 - eta));
    }

    /** With steps 1/t the spread after n steps is that of an
     *  average of n samples: sigma/sqrt(n). */
    public static double shrinkingSpread(double sigma, int n) {
        return LargeNumbers.standardError(sigma, n);
    }
}
