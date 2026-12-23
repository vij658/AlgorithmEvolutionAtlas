// V1 · 2026-12-23 15:54 CST
package atlas;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Function;

/** Cases with their expected results, fixed before the system is changed. */
public class EvaluationSet {
    public final List<String[]> cases;
    public final int fingerprint;

    private EvaluationSet(List<String[]> cases, int fingerprint) {
        this.cases = cases;
        this.fingerprint = fingerprint;
    }

    /** Each case is {input, expected}. A repeated input, or one used for tuning, is refused. */
    public static EvaluationSet evaluationSet(String[][] cases, Set<String> tunedOn) {
        Set<String> seen = new HashSet<>();
        List<String[]> copy = new java.util.ArrayList<>();
        StringBuilder all = new StringBuilder();
        for (String[] c : cases) {
            if (tunedOn.contains(c[0]) || !seen.add(c[0])) {
                throw new IllegalArgumentException("repeated or tuned-on case: " + c[0]);
            }
            copy.add(c.clone());
            all.append(c[0].length()).append(':').append(c[0]).append(c[1].length()).append(':').append(c[1]);
        }
        if (copy.isEmpty()) {
            throw new IllegalArgumentException("no cases");
        }
        return new EvaluationSet(copy, all.toString().hashCode());
    }

    /** Runs the system on every case; check gets (output, expected). */
    public boolean[] run(Function<String, String> system, BiPredicate<String, String> check) {
        boolean[] passed = new boolean[cases.size()];
        for (int i = 0; i < passed.length; i++) {
            passed[i] = check.test(system.apply(cases.get(i)[0]), cases.get(i)[1]);
        }
        return passed;
    }

    public static double score(boolean[] passed) {
        int n = 0;
        for (boolean p : passed) {
            n += p ? 1 : 0;
        }
        return (double) n / passed.length;
    }
}
