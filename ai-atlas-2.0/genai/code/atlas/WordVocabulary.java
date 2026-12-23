// V1 · 2026-12-23 14:48 CST
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** One id per word; every word outside the vocabulary shares the single unknown id. */
public class WordVocabulary {
    /** Words are the runs of characters between spaces. */
    public static List<String> words(String text) {
        List<String> out = new ArrayList<>();
        StringBuilder word = new StringBuilder();
        for (String c : CharacterTokens.characters(text)) {
            if (!c.equals(" ")) {
                word.append(c);
            } else if (word.length() > 0) {
                out.add(word.toString());
                word.setLength(0);
            }
        }
        if (word.length() > 0) {
            out.add(word.toString());
        }
        return out;
    }

    public static String[] vocabulary(String sample) {
        return new TreeSet<>(words(sample)).toArray(new String[0]);
    }

    /** The id vocab.length is the unknown word. */
    public static List<Integer> wordVocabulary(String[] vocab, String text) {
        List<String> known = List.of(vocab);
        List<Integer> ids = new ArrayList<>();
        for (String w : words(text)) {
            int id = known.indexOf(w);
            ids.add(id < 0 ? vocab.length : id);
        }
        return ids;
    }
}
