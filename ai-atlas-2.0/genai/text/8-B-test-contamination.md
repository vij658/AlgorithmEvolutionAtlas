<!-- V1 · 2026-12-23 15:56 CST -->
# B-test-contamination · When the test was in the training data

Layer 8 · level 14 · keep or derive: KEEP

## The pressure

A model scores high on a public set and then fails on fresh questions of the same kind. The public questions, or their answers, were in the text it learned from.

## The block

**Picture.** A student who saw the exam paper last week. The mark is real, but it measures memory of that paper and not the subject.

**Rule.** `overlap(case) = max over documents of |runs(case) ∩ runs(document)| / |runs(case)|`, runs being all k neighbouring words. Mark the case seen when overlap ≥ limit, and report the score on seen and clean cases apart.

**Cost.** about n·D comparisons for n cases and D documents when done as written; an index from run to document avoids the pairs.

**Breaks when.** the copy is paraphrased or translated, so no run is shared, or the training text is not available to search.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** The share is taken over the runs of the case alone. A long document that holds a short question has low Jaccard similarity to it, the measure of B-corpus-cleaning, yet holds all of it. A clean result is weak evidence: it says no long run was found. Cases written after the training data was collected, or never published, are safer.

**Fact** F-S2-021: Oren and others test without the training data, from whether a model prefers the published order of the examples, as of 2026-12-23.

**Story** [label: documented] Oren and others reported this test in 2023, for models whose training text outsiders cannot read [src: src-oren-2023].

## In numbers

Suppose 30 of 100 cases were seen, with a pass rate of 0.95 on them and 0.6 on the rest. The reported score is 0.705, not 0.6 (drill DR-L8a-004). These rates are made up to show the arithmetic.

## In code

Uses: `EvaluationSet`, `CorpusCleaning`

```java
package atlas;

import java.util.List;
import java.util.Set;

/** Marks test cases whose text is already in the training documents. */
public class TestContamination {
    /** Share of the case's k-word runs that one training document holds. */
    public static double overlap(String testCase, String document, int k) {
        Set<String> mine = CorpusCleaning.shingles(CorpusCleaning.words(testCase), k);
        Set<String> theirs = CorpusCleaning.shingles(CorpusCleaning.words(document), k);
        int found = 0;
        for (String run : mine) {
            found += theirs.contains(run) ? 1 : 0;
        }
        return (double) found / mine.size();
    }

    /** true for each case that some training document covers to at least limit. */
    public static boolean[] testContamination(EvaluationSet set, List<String> training, int k, double limit) {
        boolean[] seen = new boolean[set.cases.size()];
        for (int i = 0; i < seen.length; i++) {
            for (String document : training) {
                seen[i] |= overlap(set.cases.get(i)[0], document, k) >= limit;
            }
        }
        return seen;
    }

    /** The score on the cases whose mark equals wanted; NaN if there are none. */
    public static double scoreWhere(boolean[] passed, boolean[] seen, boolean wanted) {
        int n = 0;
        int right = 0;
        for (int i = 0; i < passed.length; i++) {
            if (seen[i] == wanted) {
                n++;
                right += passed[i] ? 1 : 0;
            }
        }
        return (double) right / n;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Athena or AWS Glue can search stored training text; this is your own job, not a switch.

## Referee

none: cited
