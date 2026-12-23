// V1 · 2026-12-23 15:25 CST
package atlas;

import java.util.Arrays;

/** Score every passage against the query and keep the k best; a tie goes to the lower id. */
public class BruteForceSearch {
    public static int[] bruteForceSearch(double[][] passages, double[] query, int k) {
        if (k < 0) {
            throw new IllegalArgumentException("need k >= 0");
        }
        double[] score = new double[passages.length];
        Integer[] order = new Integer[passages.length];
        for (int i = 0; i < passages.length; i++) {
            score[i] = PassageEmbedding.dot(query, passages[i]);
            order[i] = i;
        }
        Arrays.sort(order, (a, b) -> score[a] != score[b] ? Double.compare(score[b], score[a]) : a - b);
        int[] ids = new int[Math.min(k, order.length)];
        for (int r = 0; r < ids.length; r++) {
            ids[r] = order[r];
        }
        return ids;
    }
}
