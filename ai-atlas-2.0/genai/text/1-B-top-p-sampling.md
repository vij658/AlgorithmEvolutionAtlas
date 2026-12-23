<!-- V2 · 2026-12-23 15:19 CST -->
# B-top-p-sampling · Sampling the smallest set holding p

Layer 1 · level 4 · keep or derive: KEEP

## The pressure

A fixed k is wrong both ways. When the model is sure, k = 10 lets in nine bad tokens; when twenty tokens are equally good, it throws half away.

## The block

**Picture.** Lay the bars from tallest to shortest and take them until their total reaches the chosen mass. Sample from that set.

**Rule.** `k(p) = the smallest k whose k largest probabilities sum to at least m`, for a mass 0 < m ≤ 1; then top-k with that k. This class draws at T = 1.

**Cost.** A sort of V numbers and a running sum, per token.

**Breaks when.** m is not above 0 or is above 1. m near 0 is greedy; m = 1 cuts only tokens of probability 0, or below the class rounding allowance of 1e-12.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** The largest tokens reach any total with the fewest members, so the first k in sorted order is the smallest set. Unlike k, the set size follows the shape of p. A temperature applied first changes the sums and so may change the set, so the order of the two steps is a choice that changes results. For p = 0.5, 0.3, 0.2 and m = 0.8 two tokens suffice; at T = 2 the top two hold only about 0.737 (drill DR-L1b-014), so three are kept.

**Fact** none.

**Story** [label: documented] Holtzman and others proposed sampling from the smallest set holding most of the probability [src: src-holtzman-2019].

## In numbers

Twenty tokens of 0.05 each, m = 0.9: the set needs 0.9 / 0.05 = 18 tokens (drill DR-L1b-011). For p = 0.95, 0.03, 0.02 the same m keeps 1.

## In code

Uses: `TopKSampling`

```java
package atlas;

/** Samples from the smallest set of likeliest tokens whose probability reaches the chosen mass. */
public class TopPSampling {
    /** How many of the likeliest tokens are needed for their total to reach mass (within rounding). */
    public static int size(double[] p, double mass) {
        if (!(mass > 0 && mass <= 1)) {
            throw new IllegalArgumentException("mass must be above 0 and at most 1");
        }
        int[] by = TopKSampling.order(p);
        double sum = 0;
        for (int r = 0; r < by.length; r++) {
            sum += p[by[r]];
            if (sum >= mass - 1e-12) {
                return r + 1;
            }
        }
        return p.length;
    }

    /** top-k with k worked out afresh from this distribution. */
    public static int topPSampling(double[] p, double mass, double u) {
        return TopKSampling.topKSampling(p, size(p, mass), 1.0, u);
    }
}
```

## On the shelf

`torch.cumsum` over the probabilities sorted from large to small gives the running totals.

## Referee

BkTopPSampling: every small weight vector and twentieth mass against the fewest members over all subsets, draws against an exact integer draw, refused masses and the page numbers.
