// V1 · 2026-12-23 15:34 CST
package atlas;

/** A group of requests starts together and the machine is freed only when the longest one ends. */
public class StaticBatching {
    /** Model steps to serve answers of these lengths in fixed groups of b, in arrival order. */
    public static long steps(int[] lengths, int b) {
        long steps = 0;
        for (int from = 0; from < lengths.length; from += b) {
            int longest = 0;
            for (int i = from; i < Math.min(from + b, lengths.length); i++) {
                longest = Math.max(longest, lengths[i]);
            }
            steps += longest;
        }
        return steps;
    }

    /** Share of slot-steps that wrote a wanted token; an empty or finished slot is waste. */
    public static double usefulShare(int[] lengths, int b) {
        long wanted = 0;
        for (int m : lengths) {
            wanted += m;
        }
        return (double) wanted / (steps(lengths, b) * b);
    }

    /** Seconds when a step costs f once plus c for each of the b slots, finished or not. */
    public static double staticBatching(int[] lengths, int b, double f, double c) {
        return steps(lengths, b) * b * SharedFixedCost.sharedFixedCost(f, c, b);
    }

    /** Token positions computed for one request with a cache. */
    public static long positions(int prompt, int answer) {
        return KvCache.positionsWith(prompt, answer);
    }
}
