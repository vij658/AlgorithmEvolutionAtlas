<!-- V1 · 2026-12-23 15:56 CST -->
# B-program-scoring · Scoring what code can check

Layer 8 · level 14 · keep or derive: DERIVE

## The pressure

The same reader grades the same answer differently on two days. A change of a few cases then cannot be told apart from a change of mood.

## The block

**Picture.** A turnstile, not a doorman. The same ticket always gets the same result, and a thousand tickets cost little more than one.

**Rule.** `pass_i = check(output_i, expected_i) ∈ {0, 1}`, where check is a program: exact text after cleaning, equal numbers, a parser that accepts, or unit tests that run.

**Cost.** n runs of the check; no person and no grading model.

**Breaks when.** a right answer can be written in a way the check refuses, or a wrong one satisfies it (tests that are too weak).

**Unlocks.** B-trajectory-evaluation, B-input-output-filters.

## Logic, Fact and Story

**Logic** From B-evaluation-set the score is a mean of pass values. If check is a function of the output and the expected result only, scoring one output twice gives one verdict, so every change in the score comes from the system. That removes the noise of the grader, not its errors: a strict check is wrong in the same way every time. So read a sample of the failures. Compare parsed values where a format can vary, and run generated code only in a sandbox.

**Fact** F-S2-020: HumanEval scores generated programs by running unit tests on them, as of 2026-12-23.

**Story** [label: documented] Chen and others introduced that benchmark in 2021, so that code was judged by what it did when run and not by how close its text was to one reference [src: src-chen-codex-2021].

## In numbers

The expected answer is 42 and four outputs are "42", "42.0", " 42 " and "forty-two". Text match after trimming passes 2 of 4, 0.5 (drill DR-L8a-002). Number match passes 3 of 4, 0.75 (drill DR-L8a-003).

## In code

Uses: `EvaluationSet`

```java
package atlas;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.function.BiPredicate;
import java.util.function.Function;

/** Checks that code can decide: the same output always gets the same verdict. */
public class ProgramScoring {
    /** Equal after trimming, lower case and single spaces. */
    public static boolean exact(String output, String expected) {
        return plain(output).equals(plain(expected));
    }

    /** Equal as numbers, so 42, 42.0 and 4.2e1 agree; text that is not a number fails. */
    public static boolean number(String output, String expected) {
        try {
            return new BigDecimal(output.trim()).compareTo(new BigDecimal(expected.trim())) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean[] programScoring(EvaluationSet set, Function<String, String> system,
            BiPredicate<String, String> check) {
        return set.run(system, check);
    }

    private static String plain(String s) {
        return s.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: AWS Lambda or AWS CodeBuild can run a check; a sandbox for generated code is your job.

## Referee

none: cited
