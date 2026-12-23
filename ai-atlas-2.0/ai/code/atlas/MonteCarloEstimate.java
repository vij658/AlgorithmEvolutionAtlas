// V1 · 2026-12-23 15:37 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** An expectation estimated by an average of seeded random samples, with its standard error. */
public class MonteCarloEstimate {
    /**
     * f draws one sample from rng and returns the quantity whose mean is wanted. Returns {mean, standard error},
     * where the error is s / √n and s is the sample standard deviation (divided by n − 1).
     */
    public static double[] monteCarloEstimate(ToDoubleFunction<SeededRandomness> f, long seed, int n) {
        SeededRandomness rng = new SeededRandomness(seed);
        double sum = 0, sumSq = 0;
        for (int i = 0; i < n; i++) {
            double v = f.applyAsDouble(rng);
            sum += v;
            sumSq += v * v;
        }
        double mean = sum / n;
        double var = Math.max(0, (sumSq - n * mean * mean) / (n - 1));
        return new double[] {mean, LargeNumbers.standardError(Math.sqrt(var), n)};
    }

    /** The share of the unit square under the quarter circle x² + y² < 1; its true value is π/4. */
    public static double[] quarterCircle(long seed, int n) {
        return monteCarloEstimate(r -> {
            double x = r.nextDouble(), y = r.nextDouble();
            return x * x + y * y < 1 ? 1 : 0;
        }, seed, n);
    }
}
