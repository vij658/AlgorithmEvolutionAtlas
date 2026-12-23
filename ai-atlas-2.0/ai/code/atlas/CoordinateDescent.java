// V1 · 2026-12-23 16:26 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Settle one knob at a time, the others held fixed. */
public class CoordinateDescent {
    /** The slope and the bend of f along knob i alone, by
     *  nudging that knob by h: {slope, bend}. */
    public static double[] along(
            ToDoubleFunction<double[]> f, double[] x, int i, double h) {
        double[] up = x.clone(), down = x.clone();
        up[i] += h;
        down[i] -= h;
        double fu = f.applyAsDouble(up), fd = f.applyAsDouble(down);
        double f0 = f.applyAsDouble(x);
        return new double[] {(fu - fd) / (2 * h),
            (fu - 2 * f0 + fd) / (h * h)};
    }

    /** Sweeps over the knobs in order; each move is
     *  x_i ← x_i - slope_i / bend_i, the bottom of the parabola
     *  along that knob (exact when f is a bowl). */
    public static double[] coordinateDescent(
            ToDoubleFunction<double[]> f, double[] x0, int sweeps,
            double h) {
        double[] x = x0.clone();
        for (int s = 0; s < sweeps; s++) {
            for (int i = 0; i < x.length; i++) {
                double[] sb = along(f, x, i, h);
                if (!(sb[1] > 0)) {
                    throw new IllegalArgumentException("no bowl along " + i);
                }
                x[i] -= sb[0] / sb[1];
            }
        }
        return x;
    }

    /** With knobs picked at random, n knobs, step 1/L_i and
     *  curvature at least m: each move keeps on average at most
     *  1 - m/(n·Lmax) of the error; n moves cost about one full
     *  gradient, and keep at most this to the power n. */
    public static double randomShrink(double m, double lMax, int n) {
        return 1 - m / (n * lMax);
    }

    /** The full-gradient rate per step on the same bowl, for
     *  comparison (B-smoothness-convergence). */
    public static double fullShrink(double m, double L) {
        return SmoothnessConvergence.shrink(m, L);
    }
}
