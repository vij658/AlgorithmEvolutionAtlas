// V1 · 2026-12-23 14:17 CST
package atlas;

import java.util.Random;

/** Averages of independent samples from a finite distribution: values[k] turns up with chance probs[k]. */
public class LargeNumbers {
    /** One sample: walk the running total of the chances until it passes a uniform number in [0, 1). */
    public static double draw(Random rng, double[] values, double[] probs) {
        double u = rng.nextDouble(), run = 0;
        for (int k = 0; k < values.length - 1; k++) {
            run += probs[k];
            if (u < run) return values[k];
        }
        return values[values.length - 1];
    }

    /** The mean μ = Σ p·v and the variance σ² = Σ p·(v − μ)² of the distribution. */
    public static double[] meanAndVariance(double[] values, double[] probs) {
        double mu = 0, var = 0;
        for (int k = 0; k < values.length; k++) mu += probs[k] * values[k];
        for (int k = 0; k < values.length; k++) var += probs[k] * (values[k] - mu) * (values[k] - mu);
        return new double[] {mu, var};
    }

    /** The standard error of an average of n samples: σ / √n. */
    public static double standardError(double sigma, int n) {
        return sigma / Math.sqrt(n);
    }

    /** The average of n independent samples. */
    public static double largeNumbers(Random rng, double[] values, double[] probs, int n) {
        double s = 0;
        for (int i = 0; i < n; i++) s += draw(rng, values, probs);
        return s / n;
    }
}
