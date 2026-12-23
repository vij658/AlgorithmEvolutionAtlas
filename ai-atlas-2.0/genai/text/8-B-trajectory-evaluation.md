<!-- V1 · 2026-12-23 15:56 CST -->
# B-trajectory-evaluation · Grading what an agent did

Layer 8 · level 15 · keep or derive: DERIVE

## The pressure

An agent reports that the order is cancelled. The answer reads well, but it cancelled a second order too, or got there by skipping the confirmation.

## The block

**Picture.** A driving test. Arriving is not enough: the examiner also watched the red lights on the way.

**Rule.** `pass = (end state = goal state) ∧ no forbidden step ∧ each guarded step directly after its approval`. For repeated tries with c successes of t, `pass^k ≈ Π_{i=0..k−1} (c−i)/(t−i)`.

**Cost.** linear in the state size and the number of steps; t runs of the agent per task.

**Breaks when.** the goal state leaves out something that was damaged, several end states are right but only one is listed, or the step rules refuse a good route.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** From B-program-scoring, code can compare the stored state with the goal, whatever the agent said. The state does not show how it was reached, so rules on the steps are checked as well; forbid what is unsafe and do not demand one exact path. The chance that k tries drawn from the t all succeed is a chain of conditional chances, (c/t)·((c−1)/(t−1))·…, the product of B-multi-step-success. It estimates p^k without the upward lean of (c/t)^k.

**Fact** F-S2-014: tau-bench grades by comparing the database state at the end with an annotated goal state, as of 2026-12-23.

**Story** [label: documented] Yao and others built that benchmark in 2024 for agents that use tools while talking with a simulated user [src: src-yao-2024].

## In numbers

A task succeeds 7 times in 10 tries. The estimate that three tries all succeed is (7/10)(6/9)(5/8) = 0.292 (drill DR-L8a-013).

## In code

Uses: `ProgramScoring`, `MultiStepSuccess`

```java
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
```

## On the shelf

No NumPy or PyTorch name. On AWS: AWS CloudTrail records AWS API calls; your agent still has to log its own steps and state.

## Referee

none: cited
