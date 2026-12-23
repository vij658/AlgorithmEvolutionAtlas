// V1 · 2026-12-23 15:13 CST
package atlas;

/** ln Σ exp(s[i]) without overflow: take the largest out first. */
public class LogSumExp {
    /** m + ln Σ exp(s[i] − m), with m the largest score.
     *  Every exp is at most 1, and the one for m is exactly 1. */
    public static double logSumExp(double[] s) {
        double m = Double.NEGATIVE_INFINITY;
        for (double v : s) m = Math.max(m, v);
        if (m == Double.NEGATIVE_INFINITY) return m;
        double sum = 0;
        for (double v : s) sum += Math.exp(v - m);
        return m + Math.log(sum);
    }

    /** The textbook form, for comparison: overflows to
     *  infinity once one score is too large for exp. */
    public static double naive(double[] s) {
        double sum = 0;
        for (double v : s) sum += Math.exp(v);
        return Math.log(sum);
    }
}
