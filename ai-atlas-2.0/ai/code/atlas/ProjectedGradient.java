// V1 · 2026-12-23 16:18 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Step downhill, then put the point back into the allowed
 *  set: the nearest allowed point. */
public class ProjectedGradient {
    /** The nearest point of the box lo ≤ x ≤ hi: clip each
     *  input on its own. */
    public static double[] box(double[] x, double[] lo, double[] hi) {
        double[] p = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            p[i] = Math.min(hi[i], Math.max(lo[i], x[i]));
        }
        return p;
    }

    /** The nearest point of the ball ‖x‖ ≤ r: shrink x toward
     *  0 if it is outside. */
    public static double[] ball(double[] x, double r) {
        double s = 0;
        for (double v : x) {
            s += v * v;
        }
        double n = Math.sqrt(s);
        double[] p = x.clone();
        if (n > r) {
            for (int i = 0; i < p.length; i++) {
                p[i] *= r / n;
            }
        }
        return p;
    }

    /** Steps of x ← box(x - eta·g(x)), the slope measured with
     *  nudge h before each step. */
    public static double[] projectedGradient(
            ToDoubleFunction<double[]> f, double[] x0,
            double[] lo, double[] hi, double eta, int steps,
            double h) {
        double[] x = box(x0, lo, hi);
        for (int t = 0; t < steps; t++) {
            double[] g = Gradient.gradient(f, x, h);
            x = box(GradientDescent.step(x, g, eta), lo, hi);
        }
        return x;
    }

    /** At a best point of a convex f on the box, one more
     *  step and its clip give the same point back. Returns the
     *  largest change; near 0 at the answer. */
    public static double fixedPointGap(
            ToDoubleFunction<double[]> f, double[] x,
            double[] lo, double[] hi, double eta, double h) {
        double[] g = Gradient.gradient(f, x, h);
        double[] y = box(GradientDescent.step(x, g, eta), lo, hi);
        double big = 0;
        for (int i = 0; i < x.length; i++) {
            big = Math.max(big, Math.abs(y[i] - x[i]));
        }
        return big;
    }
}
