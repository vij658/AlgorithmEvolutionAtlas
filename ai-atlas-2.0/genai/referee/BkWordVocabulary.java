// V1 · 2026-12-23 14:58 CST
import atlas.WordVocabulary;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;

// Model: words found by String.split, ids by a HashMap over the sorted distinct words.
// 1. Seeded random samples and texts with repeated spaces, tabs and new words: ids, one per word, unknown = |V|.
// 2. Spacing is dropped: a text with doubled spaces gives the same ids.
// 3. The page numbers: 5 words, ids [4, 5, 3, 2, 4, 5], 2 of 6 words unknown.
public class BkWordVocabulary {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-word-vocabulary " + what);
            System.exit(1);
        }
        checks++;
    }

    static List<String> split(String s) {
        List<String> out = new ArrayList<>();
        for (String w : s.split(" ")) {
            if (!w.isEmpty()) {
                out.add(w);
            }
        }
        return out;
    }

    static String text(Random r, int words, int letters) {
        StringBuilder s = new StringBuilder();
        for (int i = r.nextInt(words); i > 0; i--) {
            for (int k = r.nextInt(3); k >= 0; k--) {
                s.append("abcd\t".charAt(r.nextInt(letters)));
            }
            s.append(r.nextBoolean() ? " " : "  ");
        }
        return s.toString();
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int unknown = 0;
        for (int trial = 0; trial < 4000; trial++) {
            String sample = text(r, 20, 3);
            String t = text(r, 20, 5);
            String[] words = new TreeSet<>(split(sample)).toArray(new String[0]);
            Map<String, Integer> id = new HashMap<>();
            for (int i = 0; i < words.length; i++) {
                id.put(words[i], i);
            }
            String[] vocab = WordVocabulary.vocabulary(sample);
            check(Arrays.equals(vocab, words), "vocabulary of " + sample);
            List<Integer> want = new ArrayList<>();
            for (String w : split(t)) {
                want.add(id.getOrDefault(w, words.length));
                unknown += id.containsKey(w) ? 0 : 1;
            }
            List<Integer> got = WordVocabulary.wordVocabulary(vocab, t);
            check(got.equals(want), "ids of " + t);
            check(WordVocabulary.wordVocabulary(vocab, " " + t.replace(" ", "  ")).equals(got), "spacing " + t);
        }
        check(unknown > 0, "the unknown word was exercised");
        String[] v = WordVocabulary.vocabulary("the cat sat on the mat");
        List<Integer> ids = WordVocabulary.wordVocabulary(v, "the dog sat on the rug");
        check(v.length == 5, "5 words");
        check(ids.equals(Arrays.asList(4, 5, 3, 2, 4, 5)), "the page ids");
        check(ids.size() == 6 && Collections.frequency(ids, 5) * 3 == ids.size(), "one third unknown");
        System.out.println("OK B-word-vocabulary checks=" + checks);
        if (args.length > 0) {
            System.out.println("unknown words seen " + unknown + " ids " + ids);
        }
    }
}
