// V1 · 2026-12-23 14:18 CST
package atlas;

/** Hoeffding's bound for the average of n independent values in [0, 1]. */
public class HoeffdingBound {
    /** An upper limit on P(|average − mean| >= eps): 2·exp(−2·n·eps²). Above 1 it says nothing. */
    public static double hoeffdingBound(int n, double eps) {
        return 2 * Math.exp(-2.0 * n * eps * eps);
    }

    /** The one-sided limit on P(average − mean >= eps): exp(−2·n·eps²). */
    public static double oneSided(int n, double eps) {
        return Math.exp(-2.0 * n * eps * eps);
    }

    /** The fewest samples n with 2·exp(−2·n·eps²) <= delta: n = ceil(ln(2 / delta) / (2·eps²)). */
    public static int samplesFor(double eps, double delta) {
        return (int) Math.ceil(Math.log(2 / delta) / (2 * eps * eps));
    }
}
