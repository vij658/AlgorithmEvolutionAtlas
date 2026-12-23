<!-- V1 · 2026-12-23 15:45 CST -->
# B-hybrid-retrieval · Merging keyword and vector results

Layer 6 · level 10 · keep or derive: DERIVE

## The pressure

A vector search can miss a passage that holds the exact code asked about, and a word search misses one that says the same thing in other words. Their scores cannot be added: a dot product of unit vectors stays between −1 and 1, while a sum of rarity weights has no fixed top.

## The block

**Picture.** Two judges each hand in a ranked list. A passage earns points for its place on each list, more for a higher place. Add the points and sort. The judges' own marks are thrown away.

**Rule.** `fused(d) = Σ over lists that hold d: 1 / (k + rank(d))` where rank starts at 1, k > 0 is a constant, and a list is the first `depth` ids of one search. A passage with no shared word is not on the keyword list.

**Cost.** the two searches, then a sort of at most 2·depth ids that scored.

**Breaks when.** neither list holds the right passage within its first `depth` places: merging adds no new candidate.

**Unlocks.** B-reranking.

## Logic, Fact and Story

**Logic** A sum of raw scores depends on their units: multiply one method's scores by 100 and the order of the sum can change. A rank does not change under any rise-preserving change of the scores, so a sum of rank terms needs no calibration. The term 1/(k + rank) falls as the rank grows, and a larger k makes the first places differ less, so two middling places can beat one first place. The price: a huge lead and a tiny lead count the same.

**Fact** F-S2-056, as of 2026-12-23: the paper on reciprocal rank fusion set k to 60 and reported that it beat Condorcet fusion in each of its seven TREC comparisons.

**Story** [label: documented] In 2009 Cormack, Clarke and Buettcher showed that this very small formula could merge ranked lists better than a voting method built for the job [src: src-cormack-2009].

## In numbers

A passage about error e42 is third on the vector list and first on the keyword list. With k = 60 it gets 1/63 + 1/61 = 0.03227 (drill DR-L6b-001). The passage first on the vector list only gets 1/61 = 0.01639, so the e42 passage now leads.

## In code

Uses: `KeywordScoring`, `BruteForceSearch`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Each list gives a passage 1 / (k + its rank there); the sums are sorted. Raw scores are never compared. */
public class HybridRetrieval {
    /** One sum per passage id 0 .. n-1. Ranks start at 1; a passage absent from a list gets nothing from it. */
    public static double[] fused(int[][] rankings, int n, double k) {
        double[] sum = new double[n];
        for (int[] ranking : rankings) {
            for (int r = 0; r < ranking.length; r++) {
                sum[ranking[r]] += 1.0 / (k + r + 1);
            }
        }
        return sum;
    }

    /** The ids of the passages that share a word with the query, best first. */
    public static int[] keywordRanking(String[] passages, String query, int depth) {
        double[] score = KeywordScoring.keywordScoring(passages, query);
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < score.length; i++) {
            if (score[i] > 0) {
                ids.add(i);
            }
        }
        ids.sort((a, b) -> score[a] != score[b] ? Double.compare(score[b], score[a]) : a - b);
        return ids.stream().limit(depth).mapToInt(Integer::intValue).toArray();
    }

    /** Fuses the first depth of the vector list and of the keyword list; returns at most top ids. */
    public static int[] hybridRetrieval(String[] passages, double[][] vectors, String query, double[] queryVector,
            int depth, double k, int top) {
        int[][] rankings = {
            BruteForceSearch.bruteForceSearch(vectors, queryVector, depth),
            keywordRanking(passages, query, depth)
        };
        double[] sum = fused(rankings, passages.length, k);
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < sum.length; i++) {
            if (sum[i] > 0) {
                ids.add(i);
            }
        }
        ids.sort((a, b) -> sum[a] != sum[b] ? Double.compare(sum[b], sum[a]) : a - b);
        return ids.stream().limit(top).mapToInt(Integer::intValue).toArray();
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Knowledge Bases and Amazon OpenSearch Service; see also aws/B-inverted-index.

## Referee

none: cited
