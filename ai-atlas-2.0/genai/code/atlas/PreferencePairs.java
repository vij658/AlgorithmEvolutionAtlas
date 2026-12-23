// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Judgements between two answers, recorded as {chosen, rejected}. */
public class PreferencePairs {
    /** The chance that a rater prefers answer i to answer j, from hidden scores (logistic in the gap). */
    public static double[][] chances(double[] hidden) {
        return OrderOnly.orderOnly(hidden, d -> 1 / (1 + Math.exp(-d)));
    }

    /** shown[n] = the two answers a rater saw; u[n] is a uniform number in [0, 1) that the caller draws. */
    public static List<int[]> preferencePairs(int[][] shown, double[] hidden, double[] u) {
        double[][] p = chances(hidden);
        List<int[]> pairs = new ArrayList<>();
        for (int n = 0; n < shown.length; n++) {
            int a = shown[n][0];
            int b = shown[n][1];
            pairs.add(u[n] < p[a][b] ? new int[] {a, b} : new int[] {b, a});
        }
        return pairs;
    }

    /** wins[i][j] counts the pairs in which i was chosen over j. */
    public static int[][] wins(List<int[]> pairs, int answers) {
        int[][] wins = new int[answers][answers];
        for (int[] pair : pairs) {
            wins[pair[0]][pair[1]]++;
        }
        return wins;
    }
}
