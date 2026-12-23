// V1 · 2026-12-23 14:48 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Marks with ids above every text id, so that no text can produce them. */
public class SpecialTokens {
    /** The end-of-document id: the first id after the bytes and the merges. */
    public static int end(List<int[]> merges) {
        return 256 + merges.size();
    }

    /** Each document encoded as text, then the end mark, which the program adds. */
    public static List<Integer> specialTokens(List<int[]> merges, List<String> documents) {
        List<Integer> ids = new ArrayList<>();
        for (String doc : documents) {
            ids.addAll(SubwordEncoding.subwordEncoding(merges, doc));
            ids.add(end(merges));
        }
        return ids;
    }

    /** True when two ways of joining two parts give the same flat string: a typed mark is only text. */
    public static boolean typedMarkFails(String mark) {
        String one = FlatInput.flatInput(s -> s, "a" + mark, "b");
        String other = FlatInput.flatInput(s -> s, "a", mark + "b");
        return one.equals(other);
    }
}
