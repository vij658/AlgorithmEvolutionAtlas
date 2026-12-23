// V1 · 2026-12-23 15:54 CST
package atlas;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.function.BiPredicate;
import java.util.function.Function;

/** Checks that code can decide: the same output always gets the same verdict. */
public class ProgramScoring {
    /** Equal after trimming, lower case and single spaces. */
    public static boolean exact(String output, String expected) {
        return plain(output).equals(plain(expected));
    }

    /** Equal as numbers, so 42, 42.0 and 4.2e1 agree; text that is not a number fails. */
    public static boolean number(String output, String expected) {
        try {
            return new BigDecimal(output.trim()).compareTo(new BigDecimal(expected.trim())) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean[] programScoring(EvaluationSet set, Function<String, String> system,
            BiPredicate<String, String> check) {
        return set.run(system, check);
    }

    private static String plain(String s) {
        return s.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
