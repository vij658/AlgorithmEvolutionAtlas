// V1 · 2026-12-23 16:18 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** A bowl with no dents: it lies above every tangent. */
public class ConvexFunction {
    /** f(y) minus the tangent at x, read at y:
     *  f(y) - f(x) - g(x)·(y - x). Never below 0 when f is
     *  convex. */
    public static double tangentGap(
            ToDoubleFunction<double[]> f, double[] x, double[] y,
            double h) {
        double[] g = Gradient.gradient(f, x, h);
        double tangent = f.applyAsDouble(x);
        for (int i = 0; i < x.length; i++) {
            tangent += g[i] * (y[i] - x[i]);
        }
        return f.applyAsDouble(y) - tangent;
    }

    /** The chord minus the curve at the point a share t of the
     *  way from y to x: t·f(x) + (1-t)·f(y) - f(t·x + (1-t)·y).
     *  Never below 0 when f is convex. */
    public static double chordGap(
            ToDoubleFunction<double[]> f, double[] x, double[] y,
            double t) {
        double[] mid = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            mid[i] = t * x[i] + (1 - t) * y[i];
        }
        return t * f.applyAsDouble(x) + (1 - t) * f.applyAsDouble(y)
                - f.applyAsDouble(mid);
    }

    /** One input: the smallest curvature seen at the points
     *  given. Not below 0 means no dent was found there. */
    public static double lowestBend(
            ToDoubleFunction<double[]> f, double[] points, double h) {
        double low = Double.POSITIVE_INFINITY;
        for (double p : points) {
            double c = Curvature.curvature(
                    f, new double[] {p}, h)[0][0];
            low = Math.min(low, c);
        }
        return low;
    }

    /** True if no tangent gap among the pairs of points is
     *  below -tol: a test that can find a dent, never a proof
     *  that there is none. */
    public static boolean convexFunction(
            ToDoubleFunction<double[]> f, double[][] points,
            double h, double tol) {
        for (double[] x : points) {
            for (double[] y : points) {
                if (tangentGap(f, x, y, h) < -tol) {
                    return false;
                }
            }
        }
        return true;
    }
}
