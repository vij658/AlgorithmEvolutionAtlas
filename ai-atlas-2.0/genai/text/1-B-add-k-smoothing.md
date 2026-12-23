<!-- V2 · 2026-12-23 15:18 CST -->
# B-add-k-smoothing · Smoothing unseen continuations

Layer 1 · level 4 · keep or derive: DERIVE

## The pressure

One unseen continuation gets probability 0. The product for the whole text is then 0 and its loss is infinite.

## The block

**Picture.** Before dividing, pretend that every token followed every history k extra times. Nothing is impossible any more, and a little chance moves from seen tokens to unseen ones.

**Rule.** `p(b | h) = (c(h, b) + k) / (C(h) + k·V)` where C(h) = Σx c(h, x), V is the vocabulary size and k > 0. A history never seen gives 1/V for every token.

**Cost.** V additions and divisions per row asked for; nothing extra is stored.

**Breaks when.** k·V is large next to C(h): then it outweighs the real counts and every row looks nearly flat.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Add k to each of the V counts of a row. The new total is C(h) + k·V, so the shares still sum to 1. The result is a blend: with w = C(h) / (C(h) + k·V), p = w · (seen share) + (1 − w) · (1/V). More data for a history raises w towards 1. It does not use what shorter histories know; stronger methods do.

**Fact** none.

**Story** [label: documented] Chen and Goodman compared smoothing methods for n-gram models by the cross-entropy of test text and reported two new methods that beat the earlier ones [src: src-chen-goodman-1996].

## In numbers

After t in `the cat sat on the mat` the counts are h 2 and space 2, total 4, with V = 11. With k = 1 an unseen next token gets (0 + 1) / (4 + 11) = 1/15, about 0.067 (drill DR-L1b-003). The seen ones drop from 0.5 to 3/15 = 0.2.

## In code

Uses: `NgramModel`

```java
package atlas;

import java.util.List;
import java.util.Map;

/** Pretends every token was seen k more times after every history. */
public class AddKSmoothing {
    /** k must be above 0. The result sums to 1 and has no zero, even for a history never seen. */
    public static double[] addKSmoothing(Map<List<Integer>, long[]> model, List<Integer> history, int v, double k) {
        if (!(k > 0)) {
            throw new IllegalArgumentException("k must be above 0");
        }
        long[] c = NgramModel.row(model, history, v);
        long total = 0;
        for (long x : c) {
            total += x;
        }
        double[] p = new double[v];
        for (int j = 0; j < v; j++) {
            p[j] = (c[j] + k) / (total + k * v);
        }
        return p;
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

BkAddKSmoothing: every small row against exact mark counts and the blend formula, unseen histories uniform, small k with large V not flat, k not above 0 refused, and the page numbers.
