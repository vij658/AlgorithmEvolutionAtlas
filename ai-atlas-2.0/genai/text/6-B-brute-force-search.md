<!-- V2 · 2026-12-23 15:35 CST -->
# B-brute-force-search · Score every passage

Layer 6 · level 9 · keep or derive: KEEP

## The pressure

Passages are now vectors, and a question is one too. Something must say which passages are closest, and every faster method needs a right answer to be judged against.

## The block

**Picture.** Lay the query against every stored vector, one by one. Keep the few with the highest scores. Nothing is skipped, so nothing is missed.

**Rule.** `search(q, k) = the k ids i with the largest q · x(i)`, ties to the lower id; for unit vectors this is the same order as the smallest distance, since ‖q − x‖² = 2 − 2 q·x.

**Cost.** N·d multiply-adds for N vectors of length d, plus the sort; N·d numbers kept in memory.

**Breaks when.** N·d multiply-adds take longer than the waiting time allowed for one query.

**Unlocks.** B-cluster-probe-index, B-graph-search-index, B-hybrid-retrieval, B-retrieval-measures.

## Logic, Fact and Story

**Logic** ai/B-nearest-neighbour states the problem; checking every vector solves it exactly. It is the yardstick: the recall of a faster index is the share of this list that the index also returns. Its work grows in a straight line with N, and many queries can be scored together as one matrix product. The class sorts all N scores for clarity; a heap of size k does less work.

**Fact** none.

**Story** [label: documented] Johnson, Douze and Jégou built exact, approximate and compressed vector search for GPUs [src: src-johnson-2017].

## In numbers

One million passages with vectors of length 768, a width assumed for the sum: one query costs 768,000,000 multiply-adds (drill DR-L6a-003), before any sorting.

## In code

Uses: `PassageEmbedding`

```java
package atlas;

import java.util.Arrays;

/** Score every passage against the query and keep the k best; a tie goes to the lower id. */
public class BruteForceSearch {
    public static int[] bruteForceSearch(double[][] passages, double[] query, int k) {
        if (k < 0) {
            throw new IllegalArgumentException("need k >= 0");
        }
        double[] score = new double[passages.length];
        Integer[] order = new Integer[passages.length];
        for (int i = 0; i < passages.length; i++) {
            score[i] = PassageEmbedding.dot(query, passages[i]);
            order[i] = i;
        }
        Arrays.sort(order, (a, b) -> score[a] != score[b] ? Double.compare(score[b], score[a]) : a - b);
        int[] ids = new int[Math.min(k, order.length)];
        for (int r = 0; r < ids.length; r++) {
            ids[r] = order[r];
        }
        return ids;
    }
}
```

## On the shelf

`torch.topk` of a matrix product.

## Referee

`referee/BkBruteForceSearch.java` picks the best k again by repeated selection on 2000 random integer libraries, ties to the lower id, checks that equal-length vectors give the same order by distance, that a variant breaking ties upward differs, that each vector is scored once, and 768,000,000 multiply-adds.
