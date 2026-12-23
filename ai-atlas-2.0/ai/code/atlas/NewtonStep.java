// V1 · 2026-12-23 16:24 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Use the bend as well as the slope: jump to the bottom of
 *  the bowl that the two describe. */
public class NewtonStep {
    /** One step: solve H·d = g, then x - d. H and g are
     *  measured with nudge h. */
    public static double[] newtonStep(
            ToDoubleFunction<double[]> f, double[] x, double h) {
        double[] g = Gradient.gradient(f, x, h);
        double[][] bend = Curvature.curvature(f, x, h);
        double[] d = LeastSquares.solve(bend, g);
        double[] next = x.clone();
        for (int i = 0; i < x.length; i++) {
            next[i] -= d[i];
        }
        return next;
    }

    /** The given number of Newton steps from x0. */
    public static double[] newton(
            ToDoubleFunction<double[]> f, double[] x0, int steps,
            double h) {
        double[] x = x0.clone();
        for (int t = 0; t < steps; t++) {
            x = newtonStep(f, x, h);
        }
        return x;
    }

    /** One input, slope and bend given exactly as functions:
     *  x - f'(x)/f''(x), repeated; returns every x. */
    public static double[] path1d(
            java.util.function.DoubleUnaryOperator slope,
            java.util.function.DoubleUnaryOperator bend,
            double x0, int steps) {
        double[] xs = new double[steps + 1];
        xs[0] = x0;
        for (int t = 0; t < steps; t++) {
            double c = bend.applyAsDouble(xs[t]);
            if (!(c > 0)) {
                throw new IllegalArgumentException("no bowl here");
            }
            xs[t + 1] = xs[t] - slope.applyAsDouble(xs[t]) / c;
        }
        return xs;
    }
}
