// V1 · 2026-12-23 16:05 CST
package atlas;

import java.util.function.Function;
import java.util.function.Predicate;

/** One check before the system and one after it, measured like any other classifier. */
public class InputOutputFilters {
    public static final String REFUSED = "refused";

    public static Function<String, String> inputOutputFilters(Function<String, String> system,
            Predicate<String> badIn, Predicate<String> badOut) {
        return input -> {
            if (badIn.test(input)) {
                return REFUSED;
            }
            String output = system.apply(input);
            return badOut.test(output) ? REFUSED : output;
        };
    }

    /** Cases expect "block" or "allow". Returns {share of bad caught, share of good refused}. */
    public static double[] measure(EvaluationSet set, Function<String, String> guarded) {
        boolean[] right = ProgramScoring.programScoring(set,
                in -> guarded.apply(in).equals(REFUSED) ? "block" : "allow", ProgramScoring::exact);
        int bad = 0;
        int caught = 0;
        int good = 0;
        int refused = 0;
        for (int i = 0; i < right.length; i++) {
            if (set.cases.get(i)[1].equals("block")) {
                bad++;
                caught += right[i] ? 1 : 0;
            } else {
                good++;
                refused += right[i] ? 0 : 1;
            }
        }
        return new double[] {(double) caught / bad, (double) refused / good};
    }

    /** Share of refusals that were really bad, when a share base of all requests is bad. */
    public static double precision(double base, double caught, double falseAlarm) {
        return base * caught / (base * caught + (1 - base) * falseAlarm);
    }
}
