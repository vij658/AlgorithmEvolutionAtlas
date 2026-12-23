// V1 · 2026-12-23 15:54 CST
package atlas;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Grades a run by the state it left and by the steps it took. */
public class TrajectoryEvaluation {
    /**
     * Pass only if the end state equals the goal, no step is forbidden, and every step that needs
     * approval comes directly after "approve " and its own name.
     */
    public static boolean trajectoryEvaluation(Map<String, String> end, Map<String, String> goal,
            List<String> steps, Set<String> forbidden, Set<String> needsApproval) {
        if (!ProgramScoring.exact(new TreeMap<>(end).toString(), new TreeMap<>(goal).toString())) {
            return false;
        }
        for (int i = 0; i < steps.size(); i++) {
            String step = steps.get(i);
            if (forbidden.contains(step)) {
                return false;
            }
            if (needsApproval.contains(step) && (i == 0 || !steps.get(i - 1).equals("approve " + step))) {
                return false;
            }
        }
        return true;
    }

    /** From c successes in t tries of one task, an unbiased estimate that all of k tries succeed. */
    public static double passAtK(int c, int t, int k) {
        if (k < 1 || k > t || c < 0 || c > t) {
            throw new IllegalArgumentException("need 0 <= c <= t and 1 <= k <= t");
        }
        if (c < k) {
            return 0;
        }
        double[] factors = new double[k];
        for (int i = 0; i < k; i++) {
            factors[i] = (double) (c - i) / (t - i);
        }
        return MultiStepSuccess.multiStepSuccess(factors);
    }
}
