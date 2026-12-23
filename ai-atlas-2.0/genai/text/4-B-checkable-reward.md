<!-- V2 · 2026-12-23 16:10 CST -->
# B-checkable-reward · Rewards a program can compute

Layer 4 · level 16 · keep or derive: DERIVE

## The pressure

A learned reward is a guess about taste and can be fooled. For a sum or a piece of code, whether the answer is right need not be a matter of taste.

## The block

**Picture.** An answer key in place of a judge. The pupil may reason however she likes on scrap paper; the marker reads only the boxed result.

**Rule.** `r(y) = 1` if the marked result of y equals the expected one, else 0; then reinforce whole answers.

**Cost.** A check is cheap; the answers are not: every attempt is written out in full, and hard prompts need many.

**Breaks when.** no sampled answer is right, so all rewards are equal and there is nothing to learn from; or the check is weaker than the task, so that a lucky or cheating answer passes.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derivation. The gradient of B-answer-reinforcement never differentiates r, so r may be any program. With r in {0, 1} the expected reward is P(pass), and the exact gradient `p(y)(r(y) − P)` raises every passing answer and lowers the rest. B-worked-steps supplies the mark that lets a program find the result. The check sees only that result: wrong steps with a right end also score 1.

**Fact** F-S1-043: DeepSeek-R1-Zero got its reward from rules checking answer and format; learned reward models were left out as open to gaming, as of 2026-12-23.

**Story** [label: documented] The DeepSeek-R1 report describes this choice [src: src-deepseek-2025].

## In numbers

Three answers with chances 0.2 (steps, then `Answer: 408`), 0.5 (`Answer: 398`) and 0.3 (`408` with no mark). Rewards are 1, 0, 0, so P = 0.2 and the gradient is (0.16, −0.10, −0.06) (drill DR-L4b-007). The unmarked right number earns nothing.

## In code

Uses: `WorkedSteps`, `AnswerReinforcement`

```java
package atlas;

/** A reward that a program computes: 1 if the marked result equals the expected one, else 0. */
public class CheckableReward {
    public static double checkableReward(String answer, String expected) {
        return expected.equals(WorkedSteps.result(answer)) ? 1 : 0;
    }

    public static double[] rewards(String[] answers, String expected) {
        double[] r = new double[answers.length];
        for (int a = 0; a < answers.length; a++) {
            r[a] = checkableReward(answers[a], expected);
        }
        return r;
    }

    /** Draws, checks and reinforces; theta has one score per candidate answer. */
    public static double[] train(double[] theta, String[] answers, String expected, double[][] u, double rate) {
        return AnswerReinforcement.answerReinforcement(theta, rewards(answers, expected), u, rate);
    }
}
```

## On the shelf

No NumPy or PyTorch name. AWS pointer: AWS Lambda can run a checker.

## Referee

`referee/BkCheckableReward.java`: the reward against a second reader of the marked result on seeded strings; the page rewards 1, 0, 0, P(pass) 0.2 and the gradient (0.16, −0.10, −0.06); wrong steps with a right end pass; every passing answer rises; nothing passing moves nothing; each batch keeps or raises the pass chance.
