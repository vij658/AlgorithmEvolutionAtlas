// V1 · 2026-12-23 16:24 CST
import atlas.CitationGrounding;
import atlas.ClaimChecking;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.BiPredicate;

// Model: the three tests rebuilt by hand, character by character: words split on anything that is not a
// letter or digit, numbers read as digit runs joined by one . or , before a digit, marks read as [digits].
// The judge is a fixed rule, counted each time it is asked.
// 1. claimChecking equals the hand-built chain on 6000 seeded answers, at three bars.
// 2. The chain only rejects: a pass needs the word test, the number test and the judge, each on its own.
// 3. The judge is asked only for sentences that passed the two cheap tests, once each.
// 4. The number test is exact: 40.0 is not 40, and a number in another sentence of the passage still counts.
// 5. A judge that says yes to all leaves the word and number tests; one that says no to all passes nothing.
// 6. Page numbers: share 4/5 = 0.8 for the 400-hour claim; word test alone passes 3, with numbers 2, with
//    a judge that reads the negation 1 of 3.
// Left out: whether a real judge model reads meaning well; here the judge is given.
public class BkClaimChecking {
    static int checks = 0;
    static int asked = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-claim-checking " + what);
            System.exit(1);
        }
        checks++;
    }

    static boolean alnum(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    static boolean digit(char c) {
        return c >= '0' && c <= '9';
    }

    /** Text with every [digits] mark cut out, each replaced by fill. */
    static String unmark(String s, String fill) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            if (s.charAt(i) == '[') {
                int j = i + 1;
                while (j < s.length() && digit(s.charAt(j))) {
                    j++;
                }
                if (j > i + 1 && j - i - 1 <= 6 && j < s.length() && s.charAt(j) == ']') {
                    out.append(fill);
                    i = j + 1;
                    continue;
                }
            }
            out.append(s.charAt(i));
            i++;
        }
        return out.toString();
    }

    static List<Integer> marks(String s) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '[') {
                int j = i + 1;
                while (j < s.length() && digit(s.charAt(j))) {
                    j++;
                }
                if (j > i + 1 && j - i - 1 <= 6 && j < s.length() && s.charAt(j) == ']') {
                    out.add(Integer.parseInt(s.substring(i + 1, j)));
                    i = j;
                }
            }
        }
        return out;
    }

    static Set<String> words(String s) {
        String plain = unmark(s, " ").toLowerCase();
        Set<String> out = new HashSet<>();
        StringBuilder w = new StringBuilder();
        for (int i = 0; i <= plain.length(); i++) {
            if (i < plain.length() && alnum(plain.charAt(i))) {
                w.append(plain.charAt(i));
            } else if (w.length() > 0) {
                out.add(w.toString());
                w.setLength(0);
            }
        }
        return out;
    }

    static Set<String> numbers(String s) {
        Set<String> out = new HashSet<>();
        int i = 0;
        while (i < s.length()) {
            if (!digit(s.charAt(i))) {
                i++;
                continue;
            }
            int j = i;
            while (true) {
                while (j < s.length() && digit(s.charAt(j))) {
                    j++;
                }
                if (j + 1 < s.length() && (s.charAt(j) == '.' || s.charAt(j) == ',') && digit(s.charAt(j + 1))) {
                    j++;
                } else {
                    break;
                }
            }
            out.add(s.substring(i, j));
            i = j;
        }
        return out;
    }

    /** Sentences end at . ? or ! when white space follows. */
    static List<String> sentences(String answer) {
        String a = answer.trim();
        List<String> out = new ArrayList<>();
        int from = 0;
        for (int i = 0; i < a.length(); i++) {
            char c = a.charAt(i);
            if ((c == '.' || c == '?' || c == '!') && i + 1 < a.length() && Character.isWhitespace(a.charAt(i + 1))) {
                out.add(a.substring(from, i + 1));
                int j = i + 1;
                while (j < a.length() && Character.isWhitespace(a.charAt(j))) {
                    j++;
                }
                from = j;
                i = j - 1;
            }
        }
        out.add(a.substring(from));
        return out;
    }

    static final int WORD = 1, NUMBER = 2, JUDGE = 4;

    /** For each sentence, which tests it passes; the judge is asked only when the first two pass. */
    static int[] model(String answer, String[] shown, double least, BiPredicate<String, String> entails) {
        List<String> ss = sentences(answer);
        int[] out = new int[ss.size()];
        for (int i = 0; i < ss.size(); i++) {
            String s = ss.get(i);
            List<Integer> m = marks(s);
            boolean valid = !m.isEmpty();
            StringBuilder cited = new StringBuilder();
            Set<String> held = new HashSet<>();
            for (int k : m) {
                if (k < 1 || k > shown.length) {
                    valid = false;
                } else {
                    held.addAll(words(shown[k - 1]));
                    cited.append(shown[k - 1]).append('\n');
                }
            }
            Set<String> said = words(s);
            int found = 0;
            for (String w : said) {
                if (held.contains(w)) {
                    found++;
                }
            }
            double share = said.isEmpty() ? 0 : (double) found / said.size();
            if (!(valid && share >= least)) {
                continue;
            }
            out[i] |= WORD;
            String claim = unmark(s, "").trim();
            if (numbers(cited.toString()).containsAll(numbers(claim))) {
                out[i] |= NUMBER;
                if (entails.test(claim, cited.toString())) {
                    out[i] |= JUDGE;
                }
            }
        }
        return out;
    }

    static final String[] VOCAB = {"the", "pump", "ran", "hours", "was", "not", "serviced", "in", "valve", "it"};
    static final String[] NUMS = {"40", "400", "40.0", "2019", "4,000", "7"};

    static String phrase(Random r, int len) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < len; i++) {
            if (i > 0) {
                b.append(' ');
            }
            b.append(r.nextInt(4) == 0 ? NUMS[r.nextInt(NUMS.length)] : VOCAB[r.nextInt(VOCAB.length)]);
        }
        return b.toString();
    }

    public static void main(String[] args) {
        // The judge: a negation in the claim must also be in what it cites.
        BiPredicate<String, String> reads = (claim, cited) -> {
            asked++;
            return !words(claim).contains("not") || words(cited).contains("not");
        };
        Random r = new Random(12345L);
        double[] bars = {0.5, 0.7, 0.8};
        for (int t = 0; t < 6000; t++) {
            String[] shown = new String[1 + r.nextInt(3)];
            for (int k = 0; k < shown.length; k++) {
                shown[k] = phrase(r, 3 + r.nextInt(6)) + ".";
            }
            int n = 1 + r.nextInt(4);
            StringBuilder answer = new StringBuilder();
            for (int i = 0; i < n; i++) {
                answer.append(i > 0 ? " " : "").append(phrase(r, 2 + r.nextInt(5)));
                int count = r.nextInt(3);
                for (int c = 0; c < count; c++) {
                    answer.append(" [").append(r.nextInt(shown.length + 2)).append(']');
                }
                answer.append('.');
            }
            String a = answer.toString();
            double least = bars[t % 3];
            asked = 0;
            int[] want = model(a, shown, least, reads);
            int wantAsked = asked;
            asked = 0;
            boolean[] got = ClaimChecking.claimChecking(a, shown, least, reads);
            check(got.length == want.length, "sentence count");
            check(asked == wantAsked, "judge asked only after the cheap tests");
            List<CitationGrounding.Verdict> first = CitationGrounding.citationGrounding(a, shown, least);
            for (int i = 0; i < got.length; i++) {
                check(got[i] == (want[i] == (WORD | NUMBER | JUDGE)), "chain equals model");
                check(!got[i] || first.get(i) == CitationGrounding.Verdict.SUPPORTED, "pass needs word test");
                check(((want[i] & WORD) != 0) == (first.get(i) == CitationGrounding.Verdict.SUPPORTED),
                        "word test equals grounding");
            }
            boolean[] yes = ClaimChecking.claimChecking(a, shown, least, (c, p) -> true);
            boolean[] no = ClaimChecking.claimChecking(a, shown, least, (c, p) -> false);
            for (int i = 0; i < got.length; i++) {
                check(yes[i] == ((want[i] & (WORD | NUMBER)) == (WORD | NUMBER)), "judge yes to all");
                check(!no[i], "judge no to all");
                check(!got[i] || yes[i], "judge only rejects");
            }
        }
        for (String s : new String[] {"40.0", "4,000", "2019"}) {
            check(ClaimChecking.numbers("x " + s + " y").equals(numbers("x " + s + " y")), "numbers equal model");
        }
        String[] exact = {"It ran 40.0 hours."};
        check(!ClaimChecking.claimChecking("It ran 40 hours [1].", exact, 0.5, (c, p) -> true)[0], "40 is not 40.0");
        String[] two = {"It ran 40 hours. In 2019 it was serviced."};
        check(ClaimChecking.claimChecking("It was serviced in 2019 [1].", two, 0.5, (c, p) -> true)[0],
                "number anywhere in the passage");

        String[] pump = {"The pump was serviced in 2019 and ran 40 hours."};
        String answer = "The pump ran 40 hours [1]. The pump ran 400 hours [1]. The pump was not serviced in 2019 [1].";
        Set<String> held = words(pump[0]);
        Set<String> said = words("The pump ran 400 hours");
        int found = 0;
        for (String w : said) {
            found += held.contains(w) ? 1 : 0;
        }
        check(found == 4 && said.size() == 5, "four words of five");
        double share = CitationGrounding.share("The pump ran 400 hours [1].", CitationGrounding.words(pump[0]));
        check(share == 0.8, "share 0.8");
        int wordOnly = 0;
        for (CitationGrounding.Verdict v : CitationGrounding.citationGrounding(answer, pump, 0.7)) {
            wordOnly += v == CitationGrounding.Verdict.SUPPORTED ? 1 : 0;
        }
        int withNumbers = 0;
        for (boolean b : ClaimChecking.claimChecking(answer, pump, 0.7, (c, p) -> true)) {
            withNumbers += b ? 1 : 0;
        }
        boolean[] full = ClaimChecking.claimChecking(answer, pump, 0.7, reads);
        int passed = 0;
        for (boolean b : full) {
            passed += b ? 1 : 0;
        }
        check(wordOnly == 3 && withNumbers == 2 && passed == 1 && full[0], "page: 3, 2, then 1 of 3");
        System.out.println("OK B-claim-checking checks=" + checks);
        if (args.length > 0) {
            System.out.println(share + " " + wordOnly + " " + withNumbers + " " + passed);
        }
    }
}
