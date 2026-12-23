// V1 · 2026-12-23 14:48 CST
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** One id per character. A character here is a Unicode code point. */
public class CharacterTokens {
    /** The text cut into its characters, in order. */
    public static List<String> characters(String text) {
        List<String> out = new ArrayList<>();
        text.codePoints().forEach(c -> out.add(new String(Character.toChars(c))));
        return out;
    }

    /** The vocabulary: every character of the sample, once, sorted. */
    public static String[] vocabulary(String sample) {
        return new TreeSet<>(characters(sample)).toArray(new String[0]);
    }

    /** One id per character; the id vocab.length stands for a character the sample never held. */
    public static List<Integer> characterTokens(String[] vocab, String text) {
        List<Integer> ids = new ArrayList<>();
        for (String c : characters(text)) {
            ids.add(TokensAreACode.encode(vocab, c).get(0));
        }
        return ids;
    }

    public static String decode(String[] vocab, List<Integer> ids) {
        return TokensAreACode.decode(vocab, ids);
    }
}
