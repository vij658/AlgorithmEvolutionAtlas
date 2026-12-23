// V1 · 2026-12-23 14:48 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Encodes new text by replaying learned merges in the order they were learned. */
public class SubwordEncoding {
    public static List<Integer> subwordEncoding(List<int[]> merges, String text) {
        List<Integer> ids = ByteTokens.byteTokens(text);
        for (int k = 0; k < merges.size(); k++) {
            ids = BytePairMerges.merge(ids, merges.get(k)[0], merges.get(k)[1], 256 + k);
        }
        return ids;
    }

    public static String decode(List<int[]> merges, List<Integer> ids) {
        List<Integer> bytes = new ArrayList<>();
        for (int id : ids) {
            expand(merges, id, bytes);
        }
        return ByteTokens.decode(bytes);
    }

    private static void expand(List<int[]> merges, int id, List<Integer> out) {
        if (id < 256) {
            out.add(id);
            return;
        }
        expand(merges, merges.get(id - 256)[0], out);
        expand(merges, merges.get(id - 256)[1], out);
    }
}
