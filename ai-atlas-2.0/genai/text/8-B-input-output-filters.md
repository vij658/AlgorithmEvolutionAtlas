<!-- V2 · 2026-12-23 16:32 CST -->
# B-input-output-filters · Screening what goes in and out

Layer 8 · level 15 · keep or derive: DERIVE

## The pressure

Some requests should not be served and some replies should not be shown, and the model that writes them is the thing that can be talked round. A second, separate check is needed, and its errors must be known.

## The block

**Picture.** A guard at the door and another at the exit. Each stops some of what it should and some of what it should not, so both counts are written down.

**Rule.** `reply = refused if badIn(x) or badOut(f(x)), else f(x)`; `precision = b·c / (b·c + (1 − b)·a)`, with b the share of requests that are bad, c the share of bad ones caught, a the share of good ones refused.

**Cost.** one check before and one after each call; a model used as the check adds a call each time.

**Breaks when.** bad content arrives reworded, encoded or split across turns, so the catch rate on new attacks is far below the measured one.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** A filter is a classifier, so measure it as B-program-scoring measures anything: cases with the expected word block or allow, scored by code. Report both rates; a filter that refuses everything catches everything. The precision formula is Bayes' rule: bad and caught, over all that was caught. When bad requests are rare, even a small a swamps them. A filter lowers a rate. It never shows that nothing gets through, so it does not replace B-narrow-permissions.

**Fact** F-S2-029: Llama Guard is a tuned model that sorts both prompts and replies into the classes of a safety list that the user can change, as of 2026-12-23.

**Story** [label: documented] Inan and others released it in 2023, using a language model itself as the screen on both sides of a chat model [src: src-inan-2023].

## In numbers

With b = 0.001, c = 0.95 and a = 0.01, precision is 0.087: fewer than one refusal in ten was deserved (drill DR-L8b-011). A word filter for delete, tried on two bad and two good requests, catches 0.5 and refuses 0.5 of the good ones.

## In code

Uses: `EvaluationSet`, `ProgramScoring`

```java
package atlas;

import java.util.function.Function;
import java.util.function.Predicate;

/** One check before the system and one after it, measured like any other classifier. */
public class InputOutputFilters {
    public static final String REFUSED = "refused";

    public static Function<String, String> inputOutputFilters(Function<String, String> system,
            Predicate<String> badIn, Predicate<String> badOut) {
        return input -> {
            if (badIn.test(input)) {
                return REFUSED;
            }
            String output = system.apply(input);
            return badOut.test(output) ? REFUSED : output;
        };
    }

    /** Cases expect "block" or "allow". Returns {share of bad caught, share of good refused}. */
    public static double[] measure(EvaluationSet set, Function<String, String> guarded) {
        boolean[] right = ProgramScoring.programScoring(set,
                in -> guarded.apply(in).equals(REFUSED) ? "block" : "allow", ProgramScoring::exact);
        int bad = 0;
        int caught = 0;
        int good = 0;
        int refused = 0;
        for (int i = 0; i < right.length; i++) {
            if (set.cases.get(i)[1].equals("block")) {
                bad++;
                caught += right[i] ? 1 : 0;
            } else {
                good++;
                refused += right[i] ? 0 : 1;
            }
        }
        return new double[] {(double) caught / bad, (double) refused / good};
    }

    /** Share of refusals that were really bad, when a share base of all requests is bad. */
    public static double precision(double base, double caught, double falseAlarm) {
        return base * caught / (base * caught + (1 - base) * falseAlarm);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Guardrails screens inputs and replies, as a pointer only.

## Referee

`BkInputOutputFilters`: the guarded system against a hand rule on 5000 seeded inputs, skipped when the input check refuses; both rates counted by hand on 2000 sets; precision against a counted population of a billion requests, falling as bad requests get rarer; the page numbers 0.087 and 0.5 and 0.5.
