// V1 · 2026-12-23 14:38 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** A greedy longest-match tokeniser over a finite vocabulary, and the test that it loses nothing. */
public class TokensAreACode {
    /** The id of a token is its index in vocab; the id vocab.length means "not in the vocabulary". */
    public static List<Integer> encode(String[] vocab, String text) {
        List<Integer> ids = new ArrayList<>();
        int at = 0;
        while (at < text.length()) {
            int best = vocab.length;
            int length = 0;
            for (int id = 0; id < vocab.length; id++) {
                if (vocab[id].length() > length && text.startsWith(vocab[id], at)) {
                    best = id;
                    length = vocab[id].length();
                }
            }
            ids.add(best);
            at += Math.max(length, 1);
        }
        return ids;
    }

    /** The unknown id writes nothing: what it stood for is gone. */
    public static String decode(String[] vocab, List<Integer> ids) {
        StringBuilder out = new StringBuilder();
        for (int id : ids) {
            if (id < vocab.length) {
                out.append(vocab[id]);
            }
        }
        return out.toString();
    }

    /** True when this text survives the round trip. */
    public static boolean tokensAreACode(String[] vocab, String text) {
        return decode(vocab, encode(vocab, text)).equals(text);
    }
}
