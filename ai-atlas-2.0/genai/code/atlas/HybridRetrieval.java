// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Each list gives a passage 1 / (k + its rank there); the sums are sorted. Raw scores are never compared. */
public class HybridRetrieval {
    /** One sum per passage id 0 .. n-1. Ranks start at 1; a passage absent from a list gets nothing from it. */
    public static double[] fused(int[][] rankings, int n, double k) {
        double[] sum = new double[n];
        for (int[] ranking : rankings) {
            for (int r = 0; r < ranking.length; r++) {
                sum[ranking[r]] += 1.0 / (k + r + 1);
            }
        }
        return sum;
    }

    /** The ids of the passages that share a word with the query, best first. */
    public static int[] keywordRanking(String[] passages, String query, int depth) {
        double[] score = KeywordScoring.keywordScoring(passages, query);
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < score.length; i++) {
            if (score[i] > 0) {
                ids.add(i);
            }
        }
        ids.sort((a, b) -> score[a] != score[b] ? Double.compare(score[b], score[a]) : a - b);
        return ids.stream().limit(depth).mapToInt(Integer::intValue).toArray();
    }

    /** Fuses the first depth of the vector list and of the keyword list; returns at most top ids. */
    public static int[] hybridRetrieval(String[] passages, double[][] vectors, String query, double[] queryVector,
            int depth, double k, int top) {
        int[][] rankings = {
            BruteForceSearch.bruteForceSearch(vectors, queryVector, depth),
            keywordRanking(passages, query, depth)
        };
        double[] sum = fused(rankings, passages.length, k);
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < sum.length; i++) {
            if (sum[i] > 0) {
                ids.add(i);
            }
        }
        ids.sort((a, b) -> sum[a] != sum[b] ? Double.compare(sum[b], sum[a]) : a - b);
        return ids.stream().limit(top).mapToInt(Integer::intValue).toArray();
    }
}
