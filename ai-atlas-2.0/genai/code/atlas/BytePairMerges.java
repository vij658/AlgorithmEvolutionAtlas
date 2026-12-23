// V1 · 2026-12-23 14:48 CST
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Learns merges: the most frequent neighbouring pair becomes one new id, again and again. */
public class BytePairMerges {
    /** Replaces each pair (a, b), scanning left to right without overlap, by the id fresh. */
    public static List<Integer> merge(List<Integer> ids, int a, int b, int fresh) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            if (i + 1 < ids.size() && ids.get(i) == a && ids.get(i + 1) == b) {
                out.add(fresh);
                i++;
            } else {
                out.add(ids.get(i));
            }
        }
        return out;
    }

    /** Merge number k is {a, b} and makes id 256 + k. A tie goes to the smallest pair. */
    public static List<int[]> bytePairMerges(String text, int count) {
        List<Integer> ids = ByteTokens.byteTokens(text);
        List<int[]> merges = new ArrayList<>();
        while (merges.size() < count) {
            Map<Long, Integer> seen = new TreeMap<>();
            for (int i = 0; i + 1 < ids.size(); i++) {
                seen.merge(((long) ids.get(i) << 32) | ids.get(i + 1), 1, Integer::sum);
            }
            long best = 0;
            int times = 1;
            for (Map.Entry<Long, Integer> e : seen.entrySet()) {
                if (e.getValue() > times) {
                    best = e.getKey();
                    times = e.getValue();
                }
            }
            if (times < 2) {
                break;
            }
            int a = (int) (best >> 32);
            int b = (int) best;
            ids = merge(ids, a, b, 256 + merges.size());
            merges.add(new int[] {a, b});
        }
        return merges;
    }
}
