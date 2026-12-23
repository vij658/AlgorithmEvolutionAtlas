// V1 · 2026-12-23 14:38 CST
import atlas.TokensAreACode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Model: all strings up to length 5 over {a, b, c, A} and every vocabulary drawn from nine candidate tokens.
// Second model: a vocabulary round-trips every such string exactly when all four characters are tokens.
// 1. Each string: a vocabulary with all four single characters returns it unchanged.
// 2. Each vocabulary: it is lossless on all strings exactly when it holds all four single characters.
// 3. Broken variant (lower-cases before encoding) changes some string although its vocabulary is complete.
public class AxTokensAreACode {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-tokens-are-a-code " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        String alphabet = "abcA";
        List<String> texts = new ArrayList<>();
        texts.add("");
        for (int i = 0; i < texts.size(); i++) {
            if (texts.get(i).length() < 5) {
                for (char c : alphabet.toCharArray()) {
                    texts.add(texts.get(i) + c);
                }
            }
        }
        String[] candidates = {"a", "b", "c", "A", "ab", "bc", "ca", "abc", "Aa"};
        int complete = 0;
        for (int set = 0; set < (1 << candidates.length); set++) {
            List<String> v = new ArrayList<>();
            for (int i = 0; i < candidates.length; i++) {
                if ((set >> i & 1) == 1) {
                    v.add(candidates[i]);
                }
            }
            String[] vocab = v.toArray(new String[0]);
            boolean allSingles = (set & 15) == 15;
            boolean lossless = true;
            for (String t : texts) {
                boolean same = TokensAreACode.tokensAreACode(vocab, t);
                lossless &= same;
                if (allSingles) {
                    check(same, "complete vocabulary lost " + t);
                }
            }
            check(lossless == allSingles, "lossless differs from the single-character rule, set " + set);
            complete += allSingles ? 1 : 0;
        }
        String[] full = {"a", "b", "c", "A"};
        String broken = TokensAreACode.decode(full, TokensAreACode.encode(full, "Ab".toLowerCase(Locale.ROOT)));
        check(!broken.equals("Ab"), "the lower-casing variant should lose the capital");
        String[] greedy = {"a", "ab", "bc"};
        check(!TokensAreACode.tokensAreACode(greedy, "abc"), "greedy should fail on abc");
        check(TokensAreACode.decode(greedy, java.util.Arrays.asList(0, 2)).equals("abc"), "another split writes abc");
        System.out.println("OK A-tokens-are-a-code checks=" + checks);
        if (args.length > 0) {
            System.out.println("strings " + texts.size() + " vocabularies " + (1 << candidates.length)
                    + " complete " + complete);
            System.out.println("greedy ids for abc " + TokensAreACode.encode(greedy, "abc") + " back "
                    + TokensAreACode.decode(greedy, TokensAreACode.encode(greedy, "abc")));
        }
    }
}
