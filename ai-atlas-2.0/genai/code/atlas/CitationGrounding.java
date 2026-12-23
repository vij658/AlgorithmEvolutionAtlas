// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Each sentence of an answer must name a passage that exists and that holds most of its words. */
public class CitationGrounding {
    public enum Verdict { SUPPORTED, NO_CITATION, NO_SUCH_PASSAGE, WEAK }

    private static final Pattern MARK = Pattern.compile("\\[(\\d{1,6})\\]");

    /** A sentence ends at . ? or ! followed by a space, so a mark goes before the full stop. */
    public static String[] sentences(String answer) {
        return answer.trim().split("(?<=[.?!])\\s+");
    }

    /** Lower-case words, with punctuation and marks removed. */
    public static Set<String> words(String text) {
        String plain = MARK.matcher(text).replaceAll(" ").toLowerCase(Locale.ROOT);
        return new HashSet<>(WordVocabulary.words(plain.replaceAll("[^\\p{L}\\p{N}]+", " ")));
    }

    /** shown[0] is passage [1]. least is the share of a sentence's words its cited passages must hold. */
    public static List<Verdict> citationGrounding(String answer, String[] shown, double least) {
        List<Verdict> out = new ArrayList<>();
        for (String sentence : sentences(answer)) {
            Set<String> held = new HashSet<>();
            int marks = 0;
            boolean unknown = false;
            for (Matcher m = MARK.matcher(sentence); m.find(); marks++) {
                int n = Integer.parseInt(m.group(1));
                if (n < 1 || n > shown.length) {
                    unknown = true;
                } else {
                    held.addAll(words(shown[n - 1]));
                }
            }
            out.add(marks == 0 ? Verdict.NO_CITATION : unknown ? Verdict.NO_SUCH_PASSAGE
                    : share(sentence, held) >= least ? Verdict.SUPPORTED : Verdict.WEAK);
        }
        return out;
    }

    public static double share(String sentence, Set<String> held) {
        Set<String> said = words(sentence);
        int found = 0;
        for (String w : said) {
            found += held.contains(w) ? 1 : 0;
        }
        return said.isEmpty() ? 0 : (double) found / said.size();
    }
}
