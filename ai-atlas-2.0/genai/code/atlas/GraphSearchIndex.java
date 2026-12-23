// V1 · 2026-12-23 15:25 CST
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Link each vector to its nearest ones; a query walks the links, always from the best point not yet opened. */
public class GraphSearchIndex {
    /** Each vector is linked to its m nearest others, and every link runs both ways. */
    public static List<TreeSet<Integer>> links(double[][] v, int m) {
        List<TreeSet<Integer>> out = new ArrayList<>();
        for (int i = 0; i < v.length; i++) {
            out.add(new TreeSet<>());
        }
        for (int i = 0; i < v.length; i++) {
            int added = 0;
            for (int j : BruteForceSearch.bruteForceSearch(v, v[i], m + 1)) {
                if (j != i && added < m) {
                    out.get(i).add(j);
                    out.get(j).add(i);
                    added++;
                }
            }
        }
        return out;
    }

    /** Keeps the width best points seen; stops when all of them have been opened. */
    public static int[] graphSearchIndex(double[][] v, List<TreeSet<Integer>> links, double[] query, int k,
            int width, int entry) {
        List<Integer> best = new ArrayList<>(List.of(entry));
        boolean[] seen = new boolean[v.length];
        boolean[] opened = new boolean[v.length];
        seen[entry] = true;
        for (int at = entry; at >= 0;) {
            opened[at] = true;
            for (int j : links.get(at)) {
                if (!seen[j]) {
                    seen[j] = true;
                    best.add(j);
                }
            }
            best.sort((a, b) -> {
                int byScore = Double.compare(PassageEmbedding.dot(query, v[b]), PassageEmbedding.dot(query, v[a]));
                return byScore != 0 ? byScore : a - b;
            });
            while (best.size() > Math.max(width, k)) {
                best.remove(best.size() - 1);
            }
            at = -1;
            for (int j : best) {
                if (!opened[j]) {
                    at = j;
                    break;
                }
            }
        }
        int[] ids = new int[Math.min(k, best.size())];
        for (int r = 0; r < ids.length; r++) {
            ids[r] = best.get(r);
        }
        return ids;
    }
}
