<!-- V1 · 2026-12-23 16:30 CST -->
# PR-P8-001 · Is the new prompt really better?

## The ask

A team changed the prompt of an assistant that answers sums. On a fixed set of 200 cases the old prompt passes 75 percent and the new one 79 percent: 14 cases now pass that failed before, and 6 fail that passed before. Is the gain of four points real, or could it be the luck of these 200 cases? First show the same steps on a set of 8 cases, where every result can be checked by hand.

## The walk

B-evaluation-set fixes the cases and their expected answers before either prompt is run, and refuses a repeated case. B-program-scoring decides each answer by code, so the same output always gets the same verdict. B-score-uncertainty gives the width of a single score. B-paired-comparison-eval runs both prompts on the same cases and looks only at the cases that changed.

## The answer

```java
import atlas.*;
import java.util.HashSet;
import java.util.Map;

public class PromptAB {
    public static void main(String[] args) {
        String[][] cases = {{"2+3", "5"}, {"7*6", "42"}, {"10/4", "2.5"}, {"9-12", "-3"},
            {"0.5*8", "4"}, {"3*3*3", "27"}, {"100/8", "12.5"}, {"6+6+6", "18"}};
        EvaluationSet set = EvaluationSet.evaluationSet(cases, new HashSet<>());
        Map<String, String> before = Map.of("2+3", "5", "7*6", "42", "10/4", "2", "9-12", "-3",
            "0.5*8", "4", "3*3*3", "27", "100/8", "12", "6+6+6", "18");
        Map<String, String> after = Map.of("2+3", "5", "7*6", "42.0", "10/4", "2.5", "9-12", "-3",
            "0.5*8", "4.0", "3*3*3", "27", "100/8", "12.5", "6+6+6", "17");
        boolean[] oldExact = ProgramScoring.programScoring(set, before::get, ProgramScoring::exact);
        boolean[] newExact = ProgramScoring.programScoring(set, after::get, ProgramScoring::exact);
        boolean[] oldNum = ProgramScoring.programScoring(set, before::get, ProgramScoring::number);
        boolean[] newNum = ProgramScoring.programScoring(set, after::get, ProgramScoring::number);
        System.out.println("text match: old " + EvaluationSet.score(oldExact) + ", new " + EvaluationSet.score(newExact));
        System.out.println("number match: old " + EvaluationSet.score(oldNum) + ", new " + EvaluationSet.score(newNum));
        int[] f = PairedComparisonEval.flips(oldNum, newNum);
        System.out.println("gained " + f[0] + ", lost " + f[1] + ", sign test " + PairedComparisonEval.signTest(f[0], f[1]));
        double[] w = ScoreUncertainty.scoreUncertainty(newNum, 1.96);
        System.out.printf("new score %.3f to %.3f%n", w[0], w[1]);
    }
}
```

The program prints a text match of 0.75 for the old prompt and 0.625 for the new one, then a number match of 0.75 and 0.875. The new prompt writes 42.0 and 4.0, which a text match fails and a number match passes, so the choice of check alone turned a gain into a loss. Pick the check before looking at the outputs. With the number check the new prompt gained 2 cases and lost 1, and the sign test gives 1.0: three flips say nothing. Its score of 7 in 8 has a Wilson interval from 0.529 to 0.978.

Now the real set. Each score alone carries a half width of about 6 points at 75 percent on 200 cases (drill DR-P8-001), so two separate intervals overlap widely and seem to say nothing. The paired view is sharper. The gain is 0.04 (drill DR-P8-002) with a standard error of 0.0222 (drill DR-P8-003), because the 180 cases that did not change add no noise. Even so, 14 gained against 6 lost has a sign-test chance of 0.115 (drill DR-P8-004): a split this uneven comes about one time in nine from a coin. The gain is likely but not shown.

To pin one score to within two points at 75 percent would take 1801 cases (drill DR-P8-005). The cheaper road is to keep the paired view and add cases until the flips are many enough to decide.
