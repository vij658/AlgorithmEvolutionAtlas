// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Collections;
import java.util.Set;
import java.util.function.IntToDoubleFunction;
import java.util.stream.IntStream;

/** Drop what the asker may not see before anything is scored, counted or shown. */
public class PermissionFilteredRetrieval {
    /** The ids whose reader groups include one of the asker's. No listed group means nobody. */
    public static int[] visible(Set<String>[] readers, Set<String> asker) {
        return IntStream.range(0, readers.length)
                .filter(i -> !Collections.disjoint(readers[i], asker))
                .toArray();
    }

    /** Search and rerank a copy that holds only the visible passages; answers are ids of the full set. */
    public static int[] permissionFilteredRetrieval(String[] passages, double[][] vectors, Set<String>[] readers,
            Set<String> asker, String query, double[] queryVector, int n, IntToDoubleFunction score, int k) {
        int[] ids = visible(readers, asker);
        String[] text = new String[ids.length];
        double[][] some = new double[ids.length][];
        for (int i = 0; i < ids.length; i++) {
            text[i] = passages[ids[i]];
            some[i] = vectors[ids[i]];
        }
        int[] best = Reranking.search(text, some, query, queryVector, n, i -> score.applyAsDouble(ids[i]), k);
        for (int r = 0; r < best.length; r++) {
            best[r] = ids[best[r]];
        }
        return best;
    }

    /** The broken order, kept for contrast: rank everything, then drop. It can return fewer than k. */
    public static int[] filterAfter(int[] topOfAll, Set<String>[] readers, Set<String> asker) {
        return IntStream.of(topOfAll).filter(i -> !Collections.disjoint(readers[i], asker)).toArray();
    }
}
