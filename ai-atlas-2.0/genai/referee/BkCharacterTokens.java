// V1 · 2026-12-23 14:58 CST
import atlas.CharacterTokens;
import atlas.TokensAreACode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Model: code points kept as int[]; V is the numerically sorted distinct array; id found by binary search.
// 1. Every string up to length 5 over five characters, against every sample made from a subset of them: ids, count.
// 2. decode(encode(s)) equals s exactly when every character of s is in V.
// 3. The page numbers: 17 letters, 5 spaces, 22 ids, |V| = 10, dog gives [10, 7, 10].
// 4. True behaviour noted: "sorted" is Java string order, which is not code point order above U+DFFF.
// 5. A set of strings can be lossless without single characters as pieces.
public class BkCharacterTokens {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-character-tokens " + what);
            System.exit(1);
        }
        checks++;
    }

    static int[] sortedDistinct(String s) {
        return s.codePoints().sorted().distinct().toArray();
    }

    public static void main(String[] args) {
        int[] alphabet = {' ', 'a', 'b', 0xE9, 0x1F600};
        List<String> texts = new ArrayList<>();
        texts.add("");
        for (int i = 0; i < texts.size(); i++) {
            if (texts.get(i).codePointCount(0, texts.get(i).length()) < 5) {
                for (int c : alphabet) {
                    texts.add(texts.get(i) + new String(Character.toChars(c)));
                }
            }
        }
        for (int set = 0; set < 32; set++) {
            StringBuilder sample = new StringBuilder();
            for (int i = 4; i >= 0; i--) {
                if ((set >> i & 1) == 1) {
                    sample.appendCodePoint(alphabet[i]).appendCodePoint(alphabet[i]);
                }
            }
            int[] model = sortedDistinct(sample.toString());
            String[] vocab = CharacterTokens.vocabulary(sample.toString());
            check(vocab.length == model.length, "vocabulary size for set " + set);
            for (String t : texts) {
                int[] points = t.codePoints().toArray();
                List<Integer> want = new ArrayList<>();
                boolean known = true;
                for (int p : points) {
                    int at = Arrays.binarySearch(model, p);
                    known &= at >= 0;
                    want.add(at >= 0 ? at : model.length);
                }
                List<Integer> got = CharacterTokens.characterTokens(vocab, t);
                check(got.equals(want), "ids of " + t + " set " + set);
                check(CharacterTokens.decode(vocab, got).equals(t) == known, "round trip of " + t + " set " + set);
            }
        }
        String line = "the cat sat on the mat";
        long spaces = line.chars().filter(c -> c == ' ').count();
        String[] v = CharacterTokens.vocabulary(line);
        check(spaces == 5 && line.length() - spaces == 17, "letters and spaces");
        check(CharacterTokens.characterTokens(v, line).size() == 22, "22 ids");
        check(v.length == 10, "10 characters");
        check(CharacterTokens.characterTokens(v, "dog").equals(Arrays.asList(10, 7, 10)), "dog");
        String[] order = CharacterTokens.vocabulary("\uFF21\uD83D\uDE00");
        check(order[0].codePointAt(0) == 0x1F600 && order[1].codePointAt(0) == 0xFF21, "UTF-16 order");
        String[] pair = {"ab"};
        check(TokensAreACode.tokensAreACode(pair, "ab"), "the set {ab} is lossless with the one piece ab");
        System.out.println("OK B-character-tokens checks=" + checks);
        if (args.length > 0) {
            System.out.println("strings " + texts.size() + " |V| " + v.length + " order " + Arrays.toString(order));
        }
    }
}
