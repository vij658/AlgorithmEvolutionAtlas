// V1 · 2026-12-23 15:25 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Cut a document's ids into pieces of size tokens; each piece repeats the last overlap of the one before. */
public class Chunking {
    public static List<List<Integer>> chunking(List<int[]> merges, String text, int size, int overlap, int window) {
        if (overlap < 0 || size <= overlap || size > window) {
            throw new IllegalArgumentException("need 0 <= overlap < size <= window");
        }
        return cut(ContextWindow.contextWindow(merges, text, Integer.MAX_VALUE), size, overlap);
    }

    public static List<List<Integer>> cut(List<Integer> ids, int size, int overlap) {
        List<List<Integer>> out = new ArrayList<>();
        for (int start = 0; start < ids.size(); start += size - overlap) {
            int end = Math.min(ids.size(), start + size);
            out.add(new ArrayList<>(ids.subList(start, end)));
            if (end == ids.size()) {
                break;
            }
        }
        return out;
    }
}
