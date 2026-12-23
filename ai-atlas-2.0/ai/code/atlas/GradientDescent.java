// V1 · 2026-12-23 14:54 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Walk downhill: step against the slope, again and again. */
public class GradientDescent {
    /** One step: x - eta·g, as a new array. */
    public static double[] step(
            double[] x, double[] g, double eta) {
        double[] next = x.clone();
        for (int i = 0; i < x.length; i++) {
            next[i] -= eta * g[i];
        }
        return next;
    }

    /** Take the given number of steps from x0, measuring the
     *  slope (with nudge h) before each one. */
    public static double[] gradientDescent(
            ToDoubleFunction<double[]> f, double[] x0,
            double eta, int steps, double h) {
        double[] x = x0.clone();
        for (int t = 0; t < steps; t++) {
            x = step(x, Gradient.gradient(f, x, h), eta);
        }
        return x;
    }

    /** For one input: 1 / curvature, the step that lands a
     *  parabola on its bottom at once. */
    public static double goodStep(
            ToDoubleFunction<double[]> f, double x, double h) {
        double c = Curvature.curvature(f, new double[] {x}, h)[0][0];
        if (!(c > 0)) {
            throw new IllegalArgumentException("no bowl here");
        }
        return 1 / c;
    }
}
