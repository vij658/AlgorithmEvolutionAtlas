// V1 · 2026-12-23 16:18 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Curvature between m and L, step 1/L: how fast the error
 *  of gradient descent must fall. */
public class SmoothnessConvergence {
    /** With curvature between m > 0 and L, each step of size
     *  1/L multiplies f(x) - f* by at most 1 - m/L. */
    public static double shrink(double m, double L) {
        return 1 - m / L;
    }

    /** Steps that make the factor (1 - m/L)^k reach ratio
     *  (0 < ratio < 1). */
    public static int stepsFor(double m, double L, double ratio) {
        return (int) Math.ceil(Math.log(ratio) / Math.log(shrink(m, L)));
    }

    /** Convex only (m may be 0): after k steps of size 1/L,
     *  f(x_k) - f* ≤ L·d0²/(2k), with d0 the start's distance
     *  to a best point. */
    public static double convexBound(double L, double d0, int k) {
        return L * d0 * d0 / (2.0 * k);
    }

    /** Run gradient descent with step eta and return
     *  f(x_t) - fStar for t = 0..steps. */
    public static double[] smoothnessConvergence(
            ToDoubleFunction<double[]> f, double[] x0, double fStar,
            double eta, int steps, double h) {
        double[] gaps = new double[steps + 1];
        double[] x = x0.clone();
        for (int t = 0; t <= steps; t++) {
            gaps[t] = f.applyAsDouble(x) - fStar;
            if (t < steps) {
                x = GradientDescent.step(
                        x, Gradient.gradient(f, x, h), eta);
            }
        }
        return gaps;
    }

    /** One input: the largest and smallest curvature seen at
     *  the points given, {m, L}; m below 0 means no bowl. */
    public static double[] bendRange(
            ToDoubleFunction<double[]> f, double[] points, double h) {
        double hi = Double.NEGATIVE_INFINITY;
        for (double p : points) {
            hi = Math.max(hi, Curvature.curvature(
                    f, new double[] {p}, h)[0][0]);
        }
        return new double[] {
            ConvexFunction.lowestBend(f, points, h), hi};
    }
}
