// V1 · 2026-12-23 15:54 CST
package atlas;

import java.util.List;
import java.util.Set;

/** Marks test cases whose text is already in the training documents. */
public class TestContamination {
    /** Share of the case's k-word runs that one training document holds. */
    public static double overlap(String testCase, String document, int k) {
        Set<String> mine = CorpusCleaning.shingles(CorpusCleaning.words(testCase), k);
        Set<String> theirs = CorpusCleaning.shingles(CorpusCleaning.words(document), k);
        int found = 0;
        for (String run : mine) {
            found += theirs.contains(run) ? 1 : 0;
        }
        return (double) found / mine.size();
    }

    /** true for each case that some training document covers to at least limit. */
    public static boolean[] testContamination(EvaluationSet set, List<String> training, int k, double limit) {
        boolean[] seen = new boolean[set.cases.size()];
        for (int i = 0; i < seen.length; i++) {
            for (String document : training) {
                seen[i] |= overlap(set.cases.get(i)[0], document, k) >= limit;
            }
        }
        return seen;
    }

    /** The score on the cases whose mark equals wanted; NaN if there are none. */
    public static double scoreWhere(boolean[] passed, boolean[] seen, boolean wanted) {
        int n = 0;
        int right = 0;
        for (int i = 0; i < passed.length; i++) {
            if (seen[i] == wanted) {
                n++;
                right += passed[i] ? 1 : 0;
            }
        }
        return (double) right / n;
    }
}
