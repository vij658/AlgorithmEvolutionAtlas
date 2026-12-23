// V1 · 2026-12-23 14:23 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** The slopes of f at x, and how good their straight-line guess is. */
public class Gradient {
    /** One slope per input: (f(x + h e_i) - f(x - h e_i)) / 2h. */
    public static double[] gradient(ToDoubleFunction<double[]> f, double[] x, double h) {
        double[] g = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            double[] up = x.clone();
            double[] down = x.clone();
            up[i] += h;
            down[i] -= h;
            g[i] = (f.applyAsDouble(up) - f.applyAsDouble(down)) / (2 * h);
        }
        return g;
    }

    /** f(x + d) minus the guess f(x) + g·d. With the true g it shrinks faster than d. */
    public static double linearError(ToDoubleFunction<double[]> f, double[] x, double[] g,
            double[] d) {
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
