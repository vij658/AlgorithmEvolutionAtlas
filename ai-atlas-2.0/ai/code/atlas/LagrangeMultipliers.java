// V1 · 2026-12-23 16:18 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** A limit with a price: at the best allowed point the slope
 *  of the goal is a multiple of the slope of the limit. */
public class LagrangeMultipliers {
    /** Minimise the sum of c[i]·x[i]²/2 (every c[i] > 0) with
     *  a·x = b. Setting the slope of the goal equal to lambda·a
     *  gives x[i] = lambda·a[i]/c[i]; putting that into the limit
     *  gives lambda = b / Σ a[i]²/c[i]. Returns {x..., lambda}. */
    public static double[] lagrangeMultipliers(
            double[] c, double[] a, double b) {
        double s = 0;
        for (int i = 0; i < c.length; i++) {
            if (!(c[i] > 0)) {
                throw new IllegalArgumentException("c must be > 0");
            }
            s += a[i] * a[i] / c[i];
        }
        double lambda = b / s;
        double[] out = new double[c.length + 1];
        for (int i = 0; i < c.length; i++) {
            out[i] = lambda * a[i] / c[i];
        }
        out[c.length] = lambda;
        return out;
    }

    /** The goal: Σ c[i]·x[i]²/2. */
    public static double goal(double[] c, double[] x) {
        double v = 0;
        for (int i = 0; i < c.length; i++) {
            v += c[i] * x[i] * x[i] / 2;
        }
        return v;
    }

    /** For any smooth f: the largest part of the slope of f at x
     *  that is not lambda·a. Near 0 at a best point on a·x = b. */
    public static double stationarityGap(
            ToDoubleFunction<double[]> f, double[] x, double[] a,
            double lambda, double h) {
        double[] g = Gradient.gradient(f, x, h);
        double big = 0;
        for (int i = 0; i < x.length; i++) {
            big = Math.max(big, Math.abs(g[i] - lambda * a[i]));
        }
        return big;
    }

    /** The price, measured: how much the best value rises when
     *  the limit b moves by db, divided by db. Close to lambda. */
    public static double measuredPrice(
            double[] c, double[] a, double b, double db) {
        double[] lo = lagrangeMultipliers(c, a, b);
        double[] hi = lagrangeMultipliers(c, a, b + db);
        double[] xl = java.util.Arrays.copyOf(lo, c.length);
        double[] xh = java.util.Arrays.copyOf(hi, c.length);
        return (goal(c, xh) - goal(c, xl)) / db;
    }

    /** True when the tangent test of the goal finds no dent
     *  between the two points: the price then marks a best
     *  point, not a saddle. */
    public static boolean goalIsConvex(
            double[] c, double[] p, double[] q, double h) {
        ToDoubleFunction<double[]> f = x -> goal(c, x);
        return ConvexFunction.tangentGap(f, p, q, h) >= -1e-9
                && ConvexFunction.tangentGap(f, q, p, h) >= -1e-9;
    }
}
