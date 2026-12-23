// V1 · 2026-12-23 16:21 CST
package atlas;

/** A second problem over the prices: every price gives a
 *  floor under the best value, and the best price meets it. */
public class Duality {
    /** The dual of: minimise Σ c[i]·x[i]²/2 with a·x = b.
     *  For a price lambda the best x of goal - lambda·(a·x - b)
     *  is x[i] = lambda·a[i]/c[i], which gives
     *  g(lambda) = lambda·b - lambda²·S/2, S = Σ a[i]²/c[i]. */
    public static double duality(
            double[] c, double[] a, double b, double lambda) {
        double s = 0;
        for (int i = 0; i < c.length; i++) {
            s += a[i] * a[i] / c[i];
        }
        return lambda * b - lambda * lambda * s / 2;
    }

    /** The best value itself, from the multiplier solution. */
    public static double primal(double[] c, double[] a, double b) {
        double[] xl = LagrangeMultipliers.lagrangeMultipliers(c, a, b);
        return LagrangeMultipliers.goal(
                c, java.util.Arrays.copyOf(xl, c.length));
    }

    /** The gap between the best value and the floor that the
     *  price lambda gives: never below 0, and 0 at the best
     *  price. */
    public static double gap(
            double[] c, double[] a, double b, double lambda) {
        return primal(c, a, b) - duality(c, a, b, lambda);
    }

    /** With the limit a·x ≥ b instead (the KKT case): if the
     *  free best point x = 0 already obeys it (b ≤ 0) the price
     *  is 0; otherwise the limit is tight and the price is the
     *  multiplier. Returns {x..., lambda}; lambda·(a·x - b) = 0
     *  either way. */
    public static double[] kkt(double[] c, double[] a, double b) {
        if (b <= 0) {
            return new double[c.length + 1];
        }
        return LagrangeMultipliers.lagrangeMultipliers(c, a, b);
    }
}
