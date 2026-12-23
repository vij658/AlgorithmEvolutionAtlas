<!-- V2 · 2026-12-23 15:36 CST -->
# B-corpus-cleaning · Cleaning and deduplicating text

Layer 3 · level 11 · keep or derive: DERIVE

## The pressure

Collected text repeats itself: the same page is copied, lightly edited, many times. The model learns such passages by heart, and test text that sits in the training set makes the scores look better than they are.

## The block

**Picture.** Cut each page into small overlapping word runs. Two pages sharing most of their runs are one page. Keep the first, drop the rest, and drop scraps.

**Rule.** `J(A, B) = |S(A) ∩ S(B)| / |S(A) ∪ S(B)|`, where S is the set of runs of k neighbouring words, lower-cased. Drop a document if it has fewer than m words or if J with a kept one is at least the limit τ.

**Cost.** n documents compared pair by pair take up to n² / 2 set comparisons. That is for small sets; large corpora need short sketches or indexes, which are not built here.

**Breaks when.** the copy is a paraphrase or a translation, so no word runs match; or τ is so low that honest documents which share boilerplate are dropped.

**Unlocks.** B-test-contamination.

## Logic, Fact and Story

**Logic** The objective of B-pretraining-objective sums over tokens, so a passage present c times weighs c times as much. Removing copies changes which distribution is being fitted. A single changed word spoils at most k runs, so J falls only a little for long texts. The result depends on the order of the input, because the first copy is the one kept. Run the same comparison between training and test text.

**Fact** F-S1-027: Lee and others found many near copies in common corpora, and removing them cut verbatim recitation about tenfold, as of 2026-12-23.

**Story** [label: documented] Lee and others measured this in 2021 [src: src-lee-2021].

## In numbers

Ten words make 8 runs of 3. Change the last word and 7 runs are shared: J = 7/9 = 0.7778 (drill DR-L3a-003). Change the sixth word instead and three runs differ, J = 0.4545. With τ = 0.7 the class drops the first edit and keeps the second.

## In code

Uses: none

```java
package atlas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Keeps a document only if it is long enough and not a near copy of one already kept. */
public class CorpusCleaning {
    /** Two documents are near copies when the Jaccard similarity of their k-word runs reaches the limit. */
    public static List<String> corpusCleaning(List<String> documents, int k, double limit, int minWords) {
        if (k < 1 || minWords < 1) {
            throw new IllegalArgumentException("need k >= 1 and minWords >= 1");
        }
        List<String> kept = new ArrayList<>();
        List<Set<String>> seen = new ArrayList<>();
        for (String text : documents) {
            String[] words = words(text);
            if (words.length < minWords) {
                continue;
            }
            Set<String> mine = shingles(words, k);
            boolean copy = false;
            for (Set<String> other : seen) {
                if (similarity(mine, other) >= limit) {
                    copy = true;
                    break;
                }
            }
            if (!copy) {
                kept.add(text);
                seen.add(mine);
            }
        }
        return kept;
    }

    /** Lower case and any run of white space counts as one gap. */
    public static String[] words(String text) {
        String s = text.toLowerCase(Locale.ROOT).trim();
        return s.isEmpty() ? new String[0] : s.split("\\s+");
    }

    /** Every run of k neighbouring words; a shorter text is one run. */
    public static Set<String> shingles(String[] words, int k) {
        Set<String> out = new HashSet<>();
        for (int i = 0; i == 0 || i + k <= words.length; i++) {
            out.add(String.join(" ", java.util.Arrays.copyOfRange(words, i, Math.min(words.length, i + k))));
        }
        return out;
    }

    /** Shared runs over all runs of the two. */
    public static double similarity(Set<String> a, Set<String> b) {
        int shared = 0;
        for (String s : a) {
            if (b.contains(s)) {
                shared++;
            }
        }
        return (double) shared / (a.size() + b.size() - shared);
    }
}
```

## On the shelf

no NumPy or PyTorch name. The same idea for stored content: aws/B-content-dedup.

## Referee

`BkCorpusCleaning` (exhaustive): a second cleaner with exact fractions on random word lists, at most k runs spoiled by one changed word, order deciding which copy stays, and the values 0.7778 and 0.4545.
