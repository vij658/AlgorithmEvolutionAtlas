<!-- V1 · 2026-12-23 15:28 CST -->
# B-best-of-samples · Best of many samples, picked by a checker

Layer 5 · level 12 · keep or derive: DERIVE

## The pressure

A model that solves a problem in 3 tries out of 10 gives a wrong answer 7 times in 10 when asked once, although a right one was within reach.

## The block

**Picture.** Ask for several answers from the same question. A checker, not the writer, looks at each and keeps the one it scores highest.

**Rule.** `a* = argmax over k samples of score(a)`. If samples are independent and right with probability p, at least one is right with probability `1 − (1 − p)^k`.

**Cost.** k answers to write and k checks. The prompt is read once and its cache shared: `n + k·(m − 1)` positions for a prompt of n and answers of m tokens, since a last token is never fed back.

**Breaks when.** the checker passes wrong answers: then more samples stop helping at a ceiling. Or the samples are nearly all alike, so they are not independent tries.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derive the ceiling. Let the checker pass a right answer with probability a and a wrong one with probability b, and take one passed answer at random. With very many samples the passed pile holds right and wrong ones in the ratio p·a to (1 − p)·b, so success tends to `p·a / (p·a + (1 − p)·b)`. An exact checker (b = 0) reaches 1. The class sums this exactly for finite k.

**Fact** F-S1-045: Cobbe and others trained a second model to judge candidate solutions to school maths problems and picked the highest ranked of many, as of 2026-12-23.

**Story** [label: documented] Their 2021 paper tried this on grade school maths problems [src: src-cobbe-2021].

## In numbers

With p = 0.3 and 16 samples, at least one is right with probability 0.9967 (drill DR-L5a-020). A checker with a = 0.8 and b = 0.2 picks a right one with probability 0.5526 at 4 samples and 0.6313 at 16; its ceiling is 0.6316 (drill DR-L5a-021).

## In code

Uses: `TemperatureSampling`, `KvCache`

```java
package atlas;

/** Draw several answers, keep the one a checker scores highest. */
public class BestOfSamples {
    /** p is a distribution over whole answers, score[a] the checker's score of answer a, one u per sample. */
    public static int bestOfSamples(double[] p, double[] score, double temperature, double[] u) {
        int best = -1;
        for (double one : u) {
            int a = TemperatureSampling.temperatureSampling(p, temperature, one);
            if (best < 0 || score[a] > score[best]) {
                best = a;
            }
        }
        return best;
    }

    /** Chance that at least one of k independent samples is right, when each is with chance p. */
    public static double anyRight(double p, int k) {
        return 1 - Math.pow(1 - p, k);
    }

    /**
     * Chance of a right answer when the checker passes a right one with chance a and a wrong one with chance b,
     * and one passed sample is taken at random (any sample if none passed). Summed over every count.
     */
    public static double chosenRight(double p, int k, double a, double b) {
        double total = 0;
        for (int right = 0; right <= k; right++) {
            for (int x = 0; x <= right; x++) {
                for (int y = 0; y <= k - right; y++) {
                    double chance = binomial(k, right, p) * binomial(right, x, a) * binomial(k - right, y, b);
                    total += chance * (x + y > 0 ? (double) x / (x + y) : (double) right / k);
                }
            }
        }
        return total;
    }

    public static double binomial(int n, int k, double p) {
        double c = 1;
        for (int i = 1; i <= k; i++) {
            c = c * (n - k + i) / i;
        }
        return c * Math.pow(p, k) * Math.pow(1 - p, n - k);
    }

    /** Token positions computed: the shared prompt once, then every sample's own tokens. */
    public static long positions(long promptTokens, long answerTokens, int k) {
        return promptTokens + k * KvCache.positionsWith(0, answerTokens);
    }
}
```

## On the shelf

`torch.multinomial` can draw many samples in one call.

## Referee

none: cited
