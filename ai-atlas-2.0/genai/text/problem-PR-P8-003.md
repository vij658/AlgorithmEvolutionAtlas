<!-- V1 · 2026-12-23 16:30 CST -->
# PR-P8-003 · May the judge replace the raters?

## The ask

People graded 10 answers pass or fail, and a model judge graded the same 10. They agree on 8. That sounds good, but most answers are passes, so two graders who both mostly say pass agree often by luck. Measure the agreement beyond chance, decide with a floor of 0.6 whether the judge may be used, and compare a second judge. Then correct a judged pass rate of 0.69 for a judge whose mistakes are known.

## The walk

B-rater-agreement compares the share of matching labels with the share two graders would match by chance given how often each says pass, and reports Cohen's kappa. B-model-judge uses that kappa, on cases kept out of the judge's own examples, as the test it must pass before it grades alone, and turns a judged pass rate back into the true one.

## The answer

```java
import atlas.*;

public class JudgeTrust {
    public static void main(String[] args) {
        int[] people = {1, 1, 1, 1, 1, 1, 1, 1, 0, 0};
        int[] judge  = {1, 1, 1, 1, 1, 1, 1, 0, 1, 0};
        System.out.println("agree " + RaterAgreement.observed(people, judge)
            + ", by chance " + RaterAgreement.byChance(people, judge, 2));
        System.out.printf("kappa %.4f%n", RaterAgreement.raterAgreement(people, judge, 2));
        System.out.println("trusted at 0.6: " + ModelJudge.trusted(people, judge, 0.6));
        int[] judge2 = {1, 1, 1, 1, 1, 1, 1, 1, 0, 1};
        System.out.printf("second judge kappa %.4f, trusted %b%n",
            RaterAgreement.raterAgreement(people, judge2, 2), ModelJudge.trusted(people, judge2, 0.6));
        System.out.printf("true rate behind a judged 0.69: %.4f%n", ModelJudge.corrected(0.69, 0.9, 0.8));
    }
}
```

Both people and the first judge say pass 8 times in 10, so they would match 0.68 of the time by chance alone: 0.8 × 0.8 for both saying pass plus 0.2 × 0.2 for both saying fail (drill DR-P8-008). Their 0.8 is only a little more than that, and kappa is (0.8 − 0.68) / (1 − 0.68) = 0.375 (drill DR-P8-009). The program prints the same and refuses the judge at the floor of 0.6.

The second judge disagrees on one answer only. It says pass 9 times, so chance agreement is 0.74 and kappa is 0.6154 (drill DR-P8-010): it clears the floor. Ten answers are far too few to trust either number in practice; the same arithmetic on a few hundred cases is what a team would use.

A judge that passes 90 percent of good answers and fails 80 percent of bad ones reports 0.69 when the true pass rate is 0.70 (drill DR-L8a-011). The program inverts that and prints 0.7000. The correction needs the two rates measured on cases people graded, and it breaks when they drift, so measure them again whenever the judge or the answers change.
