// V1 · 2026-12-23 16:05 CST
package atlas;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A sentence passes only if its cited passages share its words, hold its numbers and imply it. */
public class ClaimChecking {
    private static final Pattern MARK = Pattern.compile("\\[(\\d{1,6})\\]");
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:[.,]\\d+)*");

    /** entails gets (claim, cited passages); it is a model or a person, and it can be wrong. */
    public static boolean[] claimChecking(String answer, String[] shown, double least,
            BiPredicate<String, String> entails) {
        String[] claims = CitationGrounding.sentences(answer);
        List<CitationGrounding.Verdict> first = CitationGrounding.citationGrounding(answer, shown, least);
        boolean[] passed = new boolean[claims.length];
        for (int i = 0; i < claims.length; i++) {
            if (first.get(i) != CitationGrounding.Verdict.SUPPORTED) {
                continue;
            }
            StringBuilder cited = new StringBuilder();
            for (Matcher m = MARK.matcher(claims[i]); m.find();) {
                cited.append(shown[Integer.parseInt(m.group(1)) - 1]).append('\n');
            }
            String claim = MARK.matcher(claims[i]).replaceAll("").trim();
            passed[i] = numbers(cited.toString()).containsAll(numbers(claim))
                    && entails.test(claim, cited.toString());
        }
        return passed;
    }

    /** The numbers written in digits, exactly as written. */
    public static Set<String> numbers(String text) {
        Set<String> out = new HashSet<>();
        for (Matcher m = NUMBER.matcher(text); m.find();) {
            out.add(m.group());
        }
        return out;
    }
}
