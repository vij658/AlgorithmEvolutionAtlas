// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Set;

/** Judge the ranked ids alone, against the ids a person marked as holding the answer. No model is involved. */
public class RetrievalMeasures {
    /** Relevant ids among the first k, over all relevant ids. */
    public static double recall(int[] found, Set<Integer> relevant, int k) {
        if (relevant.isEmpty()) {
            throw new IllegalArgumentException("recall needs at least one relevant id");
        }
        int hit = 0;
        for (int r = 0; r < Math.min(k, found.length); r++) {
            hit += relevant.contains(found[r]) ? 1 : 0;
        }
        return (double) hit / relevant.size();
    }

    /** One over the rank of the first relevant id within k, or 0 if there is none. */
    public static double reciprocalRank(int[] found, Set<Integer> relevant, int k) {
        for (int r = 0; r < Math.min(k, found.length); r++) {
            if (relevant.contains(found[r])) {
                return 1.0 / (r + 1);
            }
        }
        return 0;
    }

    /** Returns {mean recall at k, mean reciprocal rank at k} of the exact search over all queries. */
    public static double[] retrievalMeasures(double[][] passages, double[][] queries,
            Set<Integer>[] relevant, int k) {
        double[] mean = new double[2];
        for (int q = 0; q < queries.length; q++) {
            int[] found = BruteForceSearch.bruteForceSearch(passages, queries[q], k);
            mean[0] += recall(found, relevant[q], k) / queries.length;
            mean[1] += reciprocalRank(found, relevant[q], k) / queries.length;
        }
        return mean;
    }
}
