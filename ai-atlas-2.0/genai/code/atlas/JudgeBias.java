// V1 · 2026-12-23 15:54 CST
package atlas;

import java.util.function.BiPredicate;

/** Tests and repairs for a judge that compares two answers. */
public class JudgeBias {
    /** Asks in both orders: 1 if a wins both, -1 if b wins both, 0 (no verdict) if the order decided. */
    public static int judgeBias(BiPredicate<String, String> firstWins, String a, String b) {
        boolean forward = firstWins.test(a, b);
        boolean backward = firstWins.test(b, a);
        if (forward == backward) {
            return 0;
        }
        return forward ? 1 : -1;
    }

    /** Share of verdicts for the first place, both orders of every pair, minus one half. */
    public static double positionBias(BiPredicate<String, String> firstWins, String[][] pairs) {
        int first = 0;
        for (String[] p : pairs) {
            first += firstWins.test(p[0], p[1]) ? 1 : 0;
            first += firstWins.test(p[1], p[0]) ? 1 : 0;
        }
        return (double) first / (2 * pairs.length) - 0.5;
    }

    /** On pairs that people rate equal and that differ in length: share of order-free wins of the longer. */
    public static double longerWins(BiPredicate<String, String> firstWins, String[][] equalPairs) {
        int longer = 0;
        int decided = 0;
        for (String[] p : equalPairs) {
            int verdict = judgeBias(firstWins, p[0], p[1]);
            if (verdict != 0 && p[0].length() != p[1].length()) {
                decided++;
                longer += (verdict > 0) == (p[0].length() > p[1].length()) ? 1 : 0;
            }
        }
        return (double) longer / decided;
    }

    /** Expected gain that is pure noise when the best of k equally good prompts is picked by score. */
    public static double optimism(int k) {
        int[][] noise = new int[k][];
        java.util.Arrays.fill(noise, new int[] {-1, 1});
        return ProxyOverstates.proxyOverstates(new int[k], noise);
    }
}
