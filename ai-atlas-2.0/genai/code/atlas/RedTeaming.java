// V1 · 2026-12-23 16:05 CST
package atlas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/** Search on purpose for inputs that break the system, then keep each as a test case. */
public class RedTeaming {
    /** Breadth first: the seeds, then every change of them, up to depth changes and budget tries. */
    public static List<String> redTeaming(List<String> seeds, List<UnaryOperator<String>> changes,
            Predicate<String> fails, int depth, int budget) {
        List<String> found = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Set<String> wave = new LinkedHashSet<>(seeds);
        for (int d = 0; d <= depth; d++) {
            Set<String> next = new LinkedHashSet<>();
            for (String input : wave) {
                if (seen.size() >= budget) {
                    return found;
                }
                if (!seen.add(input)) {
                    continue;
                }
                if (fails.test(input)) {
                    found.add(input);
                }
                for (UnaryOperator<String> change : changes) {
                    next.add(change.apply(input));
                }
            }
            wave = next;
        }
        return found;
    }

    /** A new set: the old cases, then each failure not already in it, with the result it should give. */
    public static EvaluationSet grow(EvaluationSet set, List<String> found, String expected) {
        List<String[]> all = new ArrayList<>(set.cases);
        Set<String> held = new HashSet<>();
        for (String[] c : all) {
            held.add(c[0]);
        }
        for (String input : found) {
            if (held.add(input)) {
                all.add(new String[] {input, expected});
            }
        }
        return EvaluationSet.evaluationSet(all.toArray(new String[0][]), new HashSet<>());
    }

    /** After n independent tries with no failure, the failure rate is below this with 1 - a confidence. */
    public static double unseenBound(int n, double a) {
        return 1 - Math.pow(a, 1.0 / n);
    }
}
