// V1 · 2026-12-23 14:48 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** A model reads at most max tokens; the rest is cut. Here the newest are kept. */
public class ContextWindow {
    public static List<Integer> contextWindow(List<int[]> merges, String text, int max) {
        if (max < 0) {
            throw new IllegalArgumentException("need max >= 0");
        }
        List<Integer> ids = SubwordEncoding.subwordEncoding(merges, text);
        return new ArrayList<>(ids.subList(Math.max(0, ids.size() - max), ids.size()));
    }
}
