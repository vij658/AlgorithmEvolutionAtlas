<!-- V2 · 2026-12-23 15:18 CST -->
# B-ngram-model · Next token from the last few

Layer 1 · level 3 · keep or derive: DERIVE

## The pressure

A bigram model sees one token. After the letter t it cannot tell `cat` from `the`, so it spreads its chance over both continuations.

## The block

**Picture.** Look back n − 1 tokens. Each distinct run of that length gets its own row of counts, made only when it first occurs.

**Rule.** `p(b | h) = c(h, b) / Σx c(h, x)` where h is the history of n − 1 tokens just before b. n = 2 is the bigram model; n = 1 has one empty history.

**Cost.** One pass over N tokens; each window copies n − 1 ids. At most N − n + 1 rows of V counts are stored, though V^(n−1) histories are possible.

**Breaks when.** the history in new text was never seen, so its row total is 0.

**Unlocks.** B-add-k-smoothing.

## Logic, Fact and Story

**Logic** Give each distinct history a number. The pairs (history number, next token) are then exactly what B-bigram-model counts, so the same maximum-likelihood ratio holds row by row. A longer history can only make the rows more specific; it also leaves fewer examples in each. With V tokens there are V^(n−1) histories, while N tokens of text give at most N − n + 1 windows. When the first number passes the second, some histories have no data; when it is more than twice the second, most have none.

**Fact** none.

**Story** [label: unknown] The n-gram idea is old and we have not read its origin. Remember it as the dial between too little memory and too little data.

## In numbers

In `the cat sat on the mat` there are 10 distinct characters and one spare id, so V = 11. With n = 5 there are 11^4 = 14641 possible histories (drill DR-L1b-002). The 22 characters give only 18 windows, holding 17 distinct histories.

## In code

Uses: `BigramModel`

```java
package atlas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Counts of the next token after each history of n - 1 tokens. */
public class NgramModel {
    /** n is at least 1; ids are below v. Only histories that occur are stored. */
    public static Map<List<Integer>, long[]> ngramModel(List<Integer> ids, int n, int v) {
        int windows = Math.max(ids.size() - n + 1, 0);
        Map<List<Integer>, Integer> number = new HashMap<>();
        List<List<Integer>> histories = new ArrayList<>();
        int[] before = new int[windows];
        int[] next = new int[windows];
        for (int i = 0; i < windows; i++) {
            List<Integer> h = new ArrayList<>(ids.subList(i, i + n - 1));
            Integer k = number.putIfAbsent(h, histories.size());
            if (k == null) {
                k = histories.size();
                histories.add(h);
            }
            before[i] = k;
            next[i] = ids.get(i + n - 1);
        }
        // With each history numbered, this is the pair count of a bigram model.
        long[][] c = BigramModel.count(before, next, histories.size(), v);
        Map<List<Integer>, long[]> model = new HashMap<>();
        for (int k = 0; k < c.length; k++) {
            model.put(histories.get(k), c[k]);
        }
        return model;
    }

    /** The counts after a history; all zero if the history never occurred. */
    public static long[] row(Map<List<Integer>, long[]> model, List<Integer> history, int v) {
        long[] c = model.get(history);
        return c == null ? new long[v] : c.clone();
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

BkNgramModel: all short strings over 3 tokens for n = 1 to 4 against substring counts, the stored-row bound, the one-history case and the page numbers.
