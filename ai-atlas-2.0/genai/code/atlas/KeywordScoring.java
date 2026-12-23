// V1 · 2026-12-23 15:25 CST
package atlas;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Each query word a passage holds adds ln(N / df): the rarer the word, the more it adds. */
public class KeywordScoring {
    public static double[] keywordScoring(String[] passages, String query) {
        List<Set<String>> held = new java.util.ArrayList<>();
        for (String p : passages) {
            held.add(new HashSet<>(WordVocabulary.words(p)));
        }
        double[] score = new double[passages.length];
        for (String word : new LinkedHashSet<>(WordVocabulary.words(query))) {
            int df = 0;
            for (Set<String> h : held) {
                df += h.contains(word) ? 1 : 0;
            }
            for (int i = 0; i < passages.length; i++) {
                if (held.get(i).contains(word)) {
                    score[i] += weight(passages.length, df);
                }
            }
        }
        return score;
    }

    /** Minus the log of the share of passages that hold the word. */
    public static double weight(int passages, int df) {
        if (df < 1 || df > passages) {
            throw new IllegalArgumentException("need 1 <= df <= passages");
        }
        return Math.log((double) passages / df);
    }
}
