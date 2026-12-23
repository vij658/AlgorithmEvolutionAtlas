<!-- V2 · 2026-12-23 15:17 CST -->
# B-bigram-model · Next token from the one before

Layer 1 · level 2 · keep or derive: DERIVE

## The pressure

A-sequence-factorisation says a text's probability is a product of next-token chances, each given the whole past. Almost every long past occurs once or never, so those chances cannot be counted.

## The block

**Picture.** Keep a square table. Its row is the token just seen, its column the token that follows. Walk the text once and add one to a cell for every neighbouring pair. Divide each row by its total.

**Rule.** `p(b | a) = c(a, b) / Σx c(a, x)` where c(a, b) is how often token b came right after token a, and p is (V × V) for a vocabulary of V tokens. A row with total 0 stays all zero.

**Cost.** One pass over n tokens to count, then V × V divisions; V × V numbers of memory.

**Breaks when.** a row of the table has total 0, or a pair in new text has count 0: the product for that text is then 0.

**Unlocks.** B-ngram-model.

## Logic, Fact and Story

**Logic** Cut the memory of the factorisation to one token: P(x1 … xn) ≈ P(x1) · Π p(xi | x(i−1)). Now ai/B-maximum-likelihood asks for the table that makes the seen pairs most probable. The log of that probability is Σ c(a, b) · ln p(b | a), and each row must sum to 1. Each row is a separate problem, and its largest value is reached when p(b | a) equals the share of b in the row: that is the count ratio. The approximation is the cut memory; the dividing is exact.

**Fact** none.

**Story** [label: unknown] Counting which letter or word follows which is far older than neural networks. We have not read a source for who did it first.

## In numbers

Take `the cat sat on the mat`, one token per character. The token t is followed four times: by h twice (both times in `the`) and by a space twice (after `cat` and `sat`). So p(h | t) = 2 / 4 = 0.5 (drill DR-L1b-001). The last t has nothing after it and counts nowhere.

## In code

Uses: `CharacterTokens`

```java
package atlas;

import java.util.List;

/** Next-token shares counted from pairs: row = the token before, column = the token after. */
public class BigramModel {
    /** c[before[i]][next[i]] counts the pairs; rows is the number of contexts, v the vocabulary size. */
    public static long[][] count(int[] before, int[] next, int rows, int v) {
        long[][] c = new long[rows][v];
        for (int i = 0; i < next.length; i++) {
            c[before[i]][next[i]]++;
        }
        return c;
    }

    /** Each count over its row total. A row that was never seen stays all zero. */
    public static double[] shares(long[] row) {
        long total = 0;
        for (long x : row) {
            total += x;
        }
        double[] p = new double[row.length];
        for (int j = 0; j < row.length && total > 0; j++) {
            p[j] = (double) row[j] / total;
        }
        return p;
    }

    /** p[a][b] is the share of b among the tokens that followed a; id vocab.length means unknown. */
    public static double[][] bigramModel(String[] vocab, String text) {
        List<Integer> ids = CharacterTokens.characterTokens(vocab, text);
        int n = Math.max(ids.size() - 1, 0);
        int[] before = new int[n];
        int[] next = new int[n];
        for (int i = 0; i < n; i++) {
            before[i] = ids.get(i);
            next[i] = ids.get(i + 1);
        }
        long[][] c = count(before, next, vocab.length + 1, vocab.length + 1);
        double[][] p = new double[c.length][];
        for (int a = 0; a < c.length; a++) {
            p[a] = shares(c[a]);
        }
        return p;
    }
}
```

## On the shelf

`torch.bincount` counts how often each integer occurs; a pair (a, b) can be counted as the single integer a·V + b.

## Referee

BkBigramModel: every short string cell by cell against a direct pair count, unseen rows zero, the shares against a grid for maximum likelihood, a zero product and the page number.
