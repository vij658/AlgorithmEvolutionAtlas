// V1 · 2026-12-23 14:58 CST
package atlas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Counts of the next token after each history of n - 1 tokens. */
public class NgramModel {
    /** n is at least 1; ids are below v. Only histories that occur are stored. */
    public static Map<List<Integer>, long[]> ngramModel(List<Integer> ids, int n, int v) {
        int windows = Math.max(ids.size() - n + 1, 0);
        Map<List<Integer>, Integer> number = new HashMap<>();
        List<List<Integer>> histories = new ArrayList<>();
        int[] before = new int[windows];
        int[] next = new int[windows];
        for (int i = 0; i < windows; i++) {
            List<Integer> h = new ArrayList<>(ids.subList(i, i + n - 1));
            Integer k = number.putIfAbsent(h, histories.size());
            if (k == null) {
                k = histories.size();
                histories.add(h);
            }
            before[i] = k;
            next[i] = ids.get(i + n - 1);
        }
        // With each history numbered, this is the pair count of a bigram model.
        long[][] c = BigramModel.count(before, next, histories.size(), v);
        Map<List<Integer>, long[]> model = new HashMap<>();
        for (int k = 0; k < c.length; k++) {
            model.put(histories.get(k), c[k]);
        }
        return model;
    }

    /** The counts after a history; all zero if the history never occurred. */
    public static long[] row(Map<List<Integer>, long[]> model, List<Integer> history, int v) {
        long[] c = model.get(history);
        return c == null ? new long[v] : c.clone();
    }
}
