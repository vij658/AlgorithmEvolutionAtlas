// V1 · 2026-12-23 16:24 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Look ahead along the last move, take the slope there, and
 *  step from the look-ahead point. */
public class AcceleratedGradient {
    /** One step: y = x + mu·(x - xPrev), then y - eta·g(y).
     *  Returns the new x. */
    public static double[] step(
            ToDoubleFunction<double[]> f, double[] x, double[] xPrev,
            double eta, double mu, double h) {
        double[] y = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            y[i] = x[i] + mu * (x[i] - xPrev[i]);
        }
        return GradientDescent.step(y, Gradient.gradient(f, y, h), eta);
    }

    /** Steps of size eta with the look-ahead weight
     *  (k - 1)/(k + 2) at step k = 1, 2, ...; returns
     *  f(x_k) - fStar for k = 0..steps. */
    public static double[] acceleratedGradient(
            ToDoubleFunction<double[]> f, double[] x0, double fStar,
            double eta, int steps, double h) {
        double[] gaps = new double[steps + 1];
        double[] x = x0.clone(), prev = x0.clone();
        gaps[0] = f.applyAsDouble(x) - fStar;
        for (int k = 1; k <= steps; k++) {
            double mu = (k - 1) / (k + 2.0);
            double[] next = step(f, x, prev, eta, mu, h);
            prev = x;
            x = next;
            gaps[k] = f.applyAsDouble(x) - fStar;
        }
        return gaps;
    }

    /** The guarantee with eta = 1/L on a convex bowl:
     *  f(x_k) - f* ≤ 2·L·d0²/(k + 1)², against L·d0²/(2k) for
     *  plain steps. Returns {plain, accelerated}. */
    public static double[] bounds(double L, double d0, int k) {
        return new double[] {
            SmoothnessConvergence.convexBound(L, d0, k),
            2 * L * d0 * d0 / ((k + 1.0) * (k + 1.0))};
    }

    /** With curvature from 1 to kappa: the share of the error
     *  kept per step, {plain 1 - 1/kappa, accelerated
     *  1 - 1/sqrt(kappa)}; the second uses the fixed weight
     *  mu = (sqrt(kappa) - 1)/(sqrt(kappa) + 1). */
    public static double[] strongRates(double kappa) {
        return new double[] {
            SmoothnessConvergence.shrink(1, kappa),
            1 - 1 / Math.sqrt(kappa)};
    }

    /** Heavy-ball momentum on the same bowl, for comparison:
     *  its best rate on a pure parabola (B-momentum). */
    public static double heavyBallRate(double kappa) {
        return Momentum.bestRates(1, kappa)[1];
    }
}
