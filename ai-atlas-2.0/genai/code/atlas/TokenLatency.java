// V1 · 2026-12-23 15:34 CST
package atlas;

import java.util.Arrays;

/** Two numbers for each request: the wait for the first token, then the time for each later one. */
public class TokenLatency {
    /** times are when each token appeared; returns {first-token wait, mean time per later token}. */
    public static double[] tokenLatency(double arrival, double[] times) {
        int m = times.length;
        double gap = m > 1 ? (times[m - 1] - times[0]) / (m - 1) : 0;
        return new double[] {times[0] - arrival, gap};
    }

    /** Whole time of an answer of m tokens from the two numbers. */
    public static double total(double firstWait, double perToken, int m) {
        return firstWait + (m - 1) * perToken;
    }

    /** Nearest-rank percentile: the smallest value with at least p percent of all at or below it. */
    public static double percentile(double[] values, int p) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        int rank = (int) ((p * (long) sorted.length + 99) / 100);
        return sorted[Math.max(1, rank) - 1];
    }
}
