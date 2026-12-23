<!-- V1 · 2026-12-23 15:45 CST -->
# B-retrieval-measures · Recall and rank of the search

Layer 6 · level 10 · keep or derive: KEEP

## The pressure

The system gives a wrong answer. Was the right passage never found, or was it found and misread? Looking only at the answer cannot say, and the two faults have different repairs.

## The block

**Picture.** Write down questions and, for each, the passages that hold the answer. Run only the search. Count how many of those passages came back, and how high the first one stood.

**Rule.** `recall@k = |first k found ∩ relevant| / |relevant|`; `RR@k = 1 / rank of the first relevant id`, or 0 if none is within k. Average each over all questions; the mean RR is called MRR.

**Cost.** one search per question; marking which passages are relevant is the costly part, done by people.

**Breaks when.** a passage that does answer was never marked: it counts as a miss and the measure reads too low.

**Unlocks.** none.

## Logic, Fact and Story

**Logic** These are the recall and precision ideas of ai/B-evaluation-metrics applied to a ranked list. Recall at k bounds what the next step can use: a passage outside the first k never enters the input. Recall ignores order inside the k, and RR ignores every relevant passage after the first, so report both. A second use: with the exact search's ids as the relevant set, recall measures what a faster index loses.

**Fact** F-S2-008, as of 2026-12-23: the BEIR benchmark tested 10 retrieval systems on 18 datasets without tuning; BM25 stayed a robust baseline.

**Story** [label: documented] Thakur and others built BEIR in 2021 because a search system that looked strong on one dataset could be weak on the next; the old word-counting method proved hard to dismiss [src: src-thakur-2021].

## In numbers

Question one has 2 relevant passages; the top 3 hold one of them, at rank 2: recall 0.5, RR 0.5. Question two has 1, found at rank 1: recall 1, RR 1. Mean recall is 0.75 and MRR is (1/2 + 1) / 2 = 0.75 (drill DR-L6b-005).

## In code

Uses: `BruteForceSearch`

```java
package atlas;

import java.util.Set;

/** Judge the ranked ids alone, against the ids a person marked as holding the answer. No model is involved. */
public class RetrievalMeasures {
    /** Relevant ids among the first k, over all relevant ids. */
    public static double recall(int[] found, Set<Integer> relevant, int k) {
        if (relevant.isEmpty()) {
            throw new IllegalArgumentException("recall needs at least one relevant id");
        }
        int hit = 0;
        for (int r = 0; r < Math.min(k, found.length); r++) {
            hit += relevant.contains(found[r]) ? 1 : 0;
        }
        return (double) hit / relevant.size();
    }

    /** One over the rank of the first relevant id within k, or 0 if there is none. */
    public static double reciprocalRank(int[] found, Set<Integer> relevant, int k) {
        for (int r = 0; r < Math.min(k, found.length); r++) {
            if (relevant.contains(found[r])) {
                return 1.0 / (r + 1);
            }
        }
        return 0;
    }

    /** Returns {mean recall at k, mean reciprocal rank at k} of the exact search over all queries. */
    public static double[] retrievalMeasures(double[][] passages, double[][] queries,
            Set<Integer>[] relevant, int k) {
        double[] mean = new double[2];
        for (int q = 0; q < queries.length; q++) {
            int[] found = BruteForceSearch.bruteForceSearch(passages, queries[q], k);
            mean[0] += recall(found, relevant[q], k) / queries.length;
            mean[1] += reciprocalRank(found, relevant[q], k) / queries.length;
        }
        return mean;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Evaluations, as a pointer.

## Referee

none: cited
