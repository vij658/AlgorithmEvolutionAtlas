<!-- V1 · 2026-12-23 15:56 CST -->
# B-model-judge · A model that grades answers

Layer 8 · level 16 · keep or derive: KEEP

## The pressure

Open answers have no exact match, and people cannot read every answer of every version.

## The block

**Picture.** A teaching assistant with a marking sheet. The teacher first marks a pile alongside the assistant, and trusts it only for the kind of work where the two agree.

**Rule.** `verdict = judge(rubric, graded examples, answer)` at temperature 0. Use it only if `κ(judge, people) ≥ floor` on cases not used to write the rubric. With sensitivity s (good answers passed) and specificity t (bad answers failed), a judged pass rate q means a true rate `p = (q + t − 1)/(s + t − 1)`.

**Cost.** one model call per answer and per version, plus the human labels used to test the judge.

**Breaks when.** κ with people falls below the floor, s + t ≤ 1, the judge model or its prompt changes without a new test, or answers differ in kind from those it was tested on.

**Unlocks.** B-judge-bias.

## Logic, Fact and Story

**Logic** The judge is a system too, so it gets its own B-evaluation-set, with human labels as the expected results and B-rater-agreement as the score. The correction follows from the sum rule: q = s·p + (1 − t)(1 − p); solve for p. It also shows that a true gain g appears as (s + t − 1)·g, so a weak judge shrinks differences and needs more cases. The correction assumes s and t are the same for both versions. Compare versions with B-paired-comparison-eval. An answer may try to instruct the judge; treat it as data.

**Fact** F-S2-025: Zheng and others proposed a strong model as judge for open chat answers, as of 2026-12-23.

**Story** [label: documented] Their 2023 work tested the idea on a set of multi-turn questions and on a public arena where people compared two answers [src: src-zheng-2023].

## In numbers

With s = 0.9 and t = 0.8, a judged 0.69 means a true 0.7 (drill DR-L8a-011).

## In code

Uses: `Prompting`, `RaterAgreement`, `PairedComparisonEval`

```java
package atlas;

import java.util.List;
import java.util.function.Function;

/** A model reads a rubric, graded examples and an answer, and writes a verdict. */
public class ModelJudge {
    /**
     * examples are {answer, verdict} pairs; next gives the judge model's distribution after some ids;
     * the verdict is pass only if the first id it writes is passId. Temperature 0 makes it repeatable.
     */
    public static boolean modelJudge(List<int[]> merges, String rubric, String[][] examples, String answer,
            int max, Function<List<Integer>, double[]> next, int passId) {
        List<Integer> prompt = Prompting.prompt(merges, rubric, examples, answer, max);
        List<Integer> written = Prompting.prompting(merges, prompt, next, 0, () -> 0, 1);
        return written.size() == 1 && written.get(0) == passId;
    }

    /** May the judge be used? Its kappa with people, on cases kept out of the rubric, against a floor. */
    public static boolean trusted(int[] people, int[] judge, double floor) {
        return RaterAgreement.raterAgreement(people, judge, 2) >= floor;
    }

    /**
     * The true pass rate behind a judged one. sensitivity: share of good answers it passes;
     * specificity: share of bad answers it fails.
     */
    public static double corrected(double judged, double sensitivity, double specificity) {
        double slope = sensitivity + specificity - 1;
        if (slope <= 0) {
            throw new IllegalArgumentException("a judge no better than chance");
        }
        return (judged + specificity - 1) / slope;
    }

    /** New minus old judged score on the same cases. */
    public static double compare(boolean[] oldVerdicts, boolean[] newVerdicts) {
        return PairedComparisonEval.pairedComparisonEval(oldVerdicts, newVerdicts);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock evaluations offers a model as judge; test it against your own labels first.

## Referee

none: cited
