// V2 · 2026-12-23 14:29 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** The slopes of f at x, and their straight-line guess. */
public class Gradient {
    /** One slope per input: (f(x+he_i) - f(x-he_i)) / 2h. */
    public static double[] gradient(ToDoubleFunction<double[]> f,
            double[] x, double h) {
        double[] g = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            double[] up = x.clone();
            double[] down = x.clone();
            up[i] += h;
            down[i] -= h;
            double rise = f.applyAsDouble(up) - f.applyAsDouble(down);
            g[i] = rise / (2 * h);
        }
        return g;
    }

    /** f(x+d) minus the guess f(x) + g·d; small if g is right. */
    public static double linearError(ToDoubleFunction<double[]> f,
            double[] x, double[] g, double[] d) {
        if (g.length != x.length || d.length != x.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double[] moved = x.clone();
        double guess = f.applyAsDouble(x);
        for (int i = 0; i < x.length; i++) {
            moved[i] += d[i];
            guess += g[i] * d[i];
        }
        return f.applyAsDouble(moved) - guess;
    }
}
