// V1 · 2026-12-23 15:26 CST
package atlas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Keeps a document only if it is long enough and not a near copy of one already kept. */
public class CorpusCleaning {
    /** Two documents are near copies when the Jaccard similarity of their k-word runs reaches the limit. */
    public static List<String> corpusCleaning(List<String> documents, int k, double limit, int minWords) {
        if (k < 1 || minWords < 1) {
            throw new IllegalArgumentException("need k >= 1 and minWords >= 1");
        }
        List<String> kept = new ArrayList<>();
        List<Set<String>> seen = new ArrayList<>();
        for (String text : documents) {
            String[] words = words(text);
            if (words.length < minWords) {
                continue;
            }
            Set<String> mine = shingles(words, k);
            boolean copy = false;
            for (Set<String> other : seen) {
                if (similarity(mine, other) >= limit) {
                    copy = true;
                    break;
                }
            }
            if (!copy) {
                kept.add(text);
                seen.add(mine);
            }
        }
        return kept;
    }

    /** Lower case and any run of white space counts as one gap. */
    public static String[] words(String text) {
        String s = text.toLowerCase(Locale.ROOT).trim();
        return s.isEmpty() ? new String[0] : s.split("\\s+");
    }

    /** Every run of k neighbouring words; a shorter text is one run. */
    public static Set<String> shingles(String[] words, int k) {
        Set<String> out = new HashSet<>();
        for (int i = 0; i == 0 || i + k <= words.length; i++) {
            out.add(String.join(" ", java.util.Arrays.copyOfRange(words, i, Math.min(words.length, i + k))));
        }
        return out;
    }

    /** Shared runs over all runs of the two. */
    public static double similarity(Set<String> a, Set<String> b) {
        int shared = 0;
        for (String s : a) {
            if (b.contains(s)) {
                shared++;
            }
        }
        return (double) shared / (a.size() + b.size() - shared);
    }
}
