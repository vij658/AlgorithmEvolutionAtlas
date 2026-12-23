// V1 · 2026-12-23 15:54 CST
package atlas;

/** How far a score from n independent cases may sit from the long-run score. */
public class ScoreUncertainty {
    /** Standard error of a pass rate p on n cases. */
    public static double standardError(double p, int n) {
        return Math.sqrt(p * (1 - p) / n);
    }

    /** Standard error of the mean of any per-case numbers, from their own spread. */
    public static double meanError(double[] x) {
        if (x.length < 2) {
            throw new IllegalArgumentException("one case shows no spread");
        }
        double mean = 0;
        for (double v : x) {
            mean += v / x.length;
        }
        double squares = 0;
        for (double v : x) {
            squares += (v - mean) * (v - mean);
        }
        return Math.sqrt(squares / (x.length - 1) / x.length);
    }

    /** Wilson interval {low, high}: it keeps a width when every case passes. */
    public static double[] scoreUncertainty(boolean[] passed, double z) {
        int n = passed.length;
        double p = EvaluationSet.score(passed);
        double shrink = 1 + z * z / n;
        double middle = (p + z * z / (2 * n)) / shrink;
        double half = z * Math.sqrt(p * (1 - p) / n + z * z / (4.0 * n * n)) / shrink;
        return new double[] {middle - half, middle + half};
    }

    /** Cases needed for a half width w near pass rate p (normal approximation). */
    public static int casesNeeded(double p, double w, double z) {
        return (int) Math.ceil(z * z * p * (1 - p) / (w * w));
    }
}
