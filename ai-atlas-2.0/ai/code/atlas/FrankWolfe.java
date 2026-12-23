// V1 · 2026-12-23 16:26 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** No projection: find the best corner for the current slope,
 *  and move part of the way toward it. */
public class FrankWolfe {
    /** On the simplex (x ≥ 0, Σ x = 1) the best corner for a
     *  straight goal g·s is the corner e_i with the smallest
     *  g_i. Steps x ← x + gamma·(e_i - x), gamma = 2/(k + 2),
     *  for k = 0..steps-1. Every x stays a mix of corners. */
    public static double[] frankWolfe(
            ToDoubleFunction<double[]> f, double[] x0, int steps,
            double h) {
        double[] x = x0.clone();
        for (int k = 0; k < steps; k++) {
            double[] g = Gradient.gradient(f, x, h);
            int best = 0;
            for (int i = 1; i < g.length; i++) {
                if (g[i] < g[best]) {
                    best = i;
                }
            }
            double gamma = 2.0 / (k + 2);
            for (int i = 0; i < x.length; i++) {
                x[i] = (1 - gamma) * x[i] + (i == best ? gamma : 0);
            }
        }
        return x;
    }

    /** Two knobs on the polygon a·x ≤ b, x ≥ 0: the best corner
     *  for the slope g is the linear program that maximises
     *  -g·s. Steps as above. */
    public static double[] onPolygon(
            ToDoubleFunction<double[]> f, double[][] a, double[] b,
            double[] x0, int steps, double h) {
        double[] x = x0.clone();
        for (int k = 0; k < steps; k++) {
            double[] g = Gradient.gradient(f, x, h);
            double[] s = LinearProgramming.linearProgramming(
                    a, b, new double[] {-g[0], -g[1]});
            double gamma = 2.0 / (k + 2);
            for (int i = 0; i < 2; i++) {
                x[i] = (1 - gamma) * x[i] + gamma * s[i];
            }
        }
        return x;
    }

    /** The guarantee with curvature at most L on a set of
     *  width D: f(x_k) - f* ≤ 2·L·D²/(k + 2). */
    public static double bound(double L, double d, int k) {
        return 2 * L * d * d / (k + 2.0);
    }

    /** For comparison, projected steps of size 1/L keep the
     *  convex rate L·D²/(2k) of B-smoothness-convergence. */
    public static double projectedBound(double L, double d, int k) {
        return SmoothnessConvergence.convexBound(L, d, k);
    }
}
