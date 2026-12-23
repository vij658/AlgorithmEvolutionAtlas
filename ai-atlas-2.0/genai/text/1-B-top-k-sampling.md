<!-- V2 · 2026-12-23 15:18 CST -->
# B-top-k-sampling · Sampling among the k likeliest

Layer 1 · level 3 · keep or derive: DERIVE

## The pressure

Each unlikely token is rare, but there are very many of them. Over a long text one of them is almost sure to be drawn.

## The block

**Picture.** Keep the k tallest bars, wipe the rest, and sample from what is left.

**Rule.** `q_t = p_t / Σ(kept) p` if t is among the k likeliest, else 0. Then apply the temperature and draw.

**Cost.** A sort of V numbers, V·log V steps (a partial selection can do less), then the sampling cost.

**Breaks when.** k is at least the number of tokens with p above 0 (nothing is cut), or k = 1 (it is greedy, whatever T).

**Unlocks.** B-top-p-sampling.

## Logic, Fact and Story

**Logic** Zeroing a token gives it log probability minus infinity, so it keeps probability 0 through A-temperature, and the step rescales the rest to sum to 1. Raising to the power 1/T keeps the order, so cutting before or after the temperature keeps the same tokens.

**Fact** none.

**Story** [label: documented] Fan and others drew each next word of a story from the 10 likeliest, saying beam search gave common and repetitive text and full sampling could pick damaging rare words [src: src-fan-2018].

## In numbers

Three tokens hold 0.5, 0.3 and 0.1; ten more hold 0.01 each. One draw lands in that tail with chance 0.1, so in 20 draws from this same distribution at least one tail token appears with chance 1 − 0.9^20 ≈ 0.878 (drill DR-L1b-010). With k = 3 that chance is 0.

## In code

Uses: `TemperatureSampling`

```java
package atlas;

/** Zeroes all but the k likeliest tokens, then samples with temperature. */
public class TopKSampling {
    /** The indices from likeliest to least likely; equal ones keep index order. */
    public static int[] order(double[] p) {
        Integer[] idx = new Integer[p.length];
        for (int i = 0; i < p.length; i++) {
            idx[i] = i;
        }
        java.util.Arrays.sort(idx, (a, b) -> Double.compare(p[b], p[a]));
        int[] out = new int[p.length];
        for (int i = 0; i < p.length; i++) {
            out[i] = idx[i];
        }
        return out;
    }

    /** p with everything outside the k likeliest set to 0, not yet rescaled. */
    public static double[] keep(double[] p, int k) {
        if (k < 1) {
            throw new IllegalArgumentException("k must be at least 1");
        }
        int[] by = order(p);
        double[] kept = new double[p.length];
        for (int r = 0; r < Math.min(k, p.length); r++) {
            kept[by[r]] = p[by[r]];
        }
        return kept;
    }

    /** The temperature step rescales the kept values to sum to 1. */
    public static int topKSampling(double[] p, int k, double t, double u) {
        return TemperatureSampling.temperatureSampling(keep(p, k), t, u);
    }
}
```

## On the shelf

`torch.topk` returns the k largest values and their places.

## Referee

BkTopKSampling: every small weight vector slot by slot against an exact integer draw at two temperatures, k = 1 as greedy, a large k cutting nothing, and the page numbers.
