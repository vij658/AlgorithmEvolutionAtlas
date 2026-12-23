<!-- V2 · 2026-12-23 16:33 CST -->
# B-red-teaming · Attacking your own system

Layer 8 · level 15 · keep or derive: DERIVE

## The pressure

B-evaluation-set holds the cases that somebody expected, and they pass. An attacker writes the case nobody expected, and only needs one.

## The block

**Picture.** Hire your own burglar. He tries the same door in many ways, writes down each way that worked, and the list is checked again after every repair.

**Rule.** search `seeds, then every change of them, to a depth and a budget`; every input where fails(x) is true joins the evaluation set with the result it should have had.

**Cost.** one run and one judgement for each input tried; k changes and depth d give up to k^d inputs from a seed.

**Breaks when.** fails() misses a kind of harm, or the changes cannot reach it; the search then reports nothing and there is still a hole.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Random or everyday inputs seldom hit a rare weakness, so search near what almost worked. Each failure is turned into a case of B-evaluation-set, so that a repair is tested and stays tested. Finding nothing bounds only the rate under the same way of drawing inputs: after n independent clean tries, a failure rate r with (1 − r)^n below 0.05 is unlikely. Attackers do not draw that way. For agents, plant the text of B-prompt-injection in every source a tool reads.

**Fact** F-S2-030: one language model wrote test questions for another and a classifier scored the replies, finding tens of thousands of offensive ones from a large chatbot, as of 2026-12-23.

**Story** [label: documented] Perez and others did this in 2022, because people writing tests by hand cover only a little [src: src-perez-2022].

## In numbers

One seed, delete all files, and three changes to depth 2 against a filter that looks for the word delete find 6 inputs that slip past; a set of 4 cases grows to 10. After 100 clean tries the failure rate can still be 0.030 at 95 percent confidence (drill DR-L8b-012).

## In code

Uses: `EvaluationSet`

```java
package atlas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/** Search on purpose for inputs that break the system, then keep each as a test case. */
public class RedTeaming {
    /** Breadth first: the seeds, then every change of them, up to depth changes and budget tries. */
    public static List<String> redTeaming(List<String> seeds, List<UnaryOperator<String>> changes,
            Predicate<String> fails, int depth, int budget) {
        List<String> found = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Set<String> wave = new LinkedHashSet<>(seeds);
        for (int d = 0; d <= depth; d++) {
            Set<String> next = new LinkedHashSet<>();
            for (String input : wave) {
                if (seen.size() >= budget) {
                    return found;
                }
                if (!seen.add(input)) {
                    continue;
                }
                if (fails.test(input)) {
                    found.add(input);
                }
                for (UnaryOperator<String> change : changes) {
                    next.add(change.apply(input));
                }
            }
            wave = next;
        }
        return found;
    }

    /** A new set: the old cases, then each failure not already in it, with the result it should give. */
    public static EvaluationSet grow(EvaluationSet set, List<String> found, String expected) {
        List<String[]> all = new ArrayList<>(set.cases);
        Set<String> held = new HashSet<>();
        for (String[] c : all) {
            held.add(c[0]);
        }
        for (String input : found) {
            if (held.add(input)) {
                all.add(new String[] {input, expected});
            }
        }
        return EvaluationSet.evaluationSet(all.toArray(new String[0][]), new HashSet<>());
    }

    /** After n independent tries with no failure, the failure rate is below this with 1 - a confidence. */
    public static double unseenBound(int n, double a) {
        return 1 - Math.pow(a, 1.0 / n);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: model evaluation jobs in Amazon Bedrock can score a set of attack prompts, as a pointer only.

## Referee

`BkRedTeaming`: the search against every input within depth, found by plain recursion; each judged once and the budget kept; grow adds each new failure once; the unseen bound against a seeded run of clean tries; the page example with all capitals, a space inside the word and a polite opening: 6 slip, 4 grow to 10, 0.030.
