<!-- V1 · 2026-12-23 15:56 CST -->
# B-evaluation-set · A fixed set of cases

Layer 8 · level 13 · keep or derive: KEEP

## The pressure

A system that is right 70 times in 100 passes three tries by hand about once in three. The person who changed the prompt sees three good answers and ships.

## The block

**Picture.** An exam paper written before the lessons change. Every version sits the same paper, and nobody studies from it.

**Rule.** `score = (1/n) Σ pass(system(x_i), y_i)` for i = 1..n. x_i is an input, y_i its expected result, pass gives 0 or 1. The n cases are fixed, and named by a fingerprint, before the system changes. No case is one the system was tuned on.

**Cost.** n calls to the system and n checks for each version scored.

**Breaks when.** a case is repeated, a case was used for tuning or for writing the prompt, or two versions are scored on sets with different fingerprints.

**Unlocks.** B-program-scoring, B-test-contamination, B-score-uncertainty, B-rater-agreement, B-red-teaming, B-lineage-record.

## Logic, Fact and Story

**Logic** Two scores can be compared only if the same cases produced them. The split of ai/B-train-val-test carries over: a set used to choose among prompts stops being a test set, so keep a second set closed for the final check. Draw cases from real use, and add each new failure as a case; that changes the fingerprint, so score the old version again.

**Fact** F-S2-019: the MMLU test covers 57 subjects, and most 2020 models scored near chance on it, as of 2026-12-23.

**Story** [label: documented] Hendrycks and others released that test in 2020: one fixed list of questions that any model could be run against [src: src-hendrycks-2020].

## In numbers

With a true pass rate of 0.7, three tries all pass with chance 0.7^3 = 0.343 (drill DR-L8a-001).

## In code

Uses: none

```java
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
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock evaluations can run a stored prompt dataset; the choice of cases stays yours.

## Referee

none: cited
