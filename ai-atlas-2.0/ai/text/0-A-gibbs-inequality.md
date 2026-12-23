<!-- V1 · 2026-12-23 14:20 CST -->
# A-gibbs-inequality · Gibbs inequality

Axiom · family chance · keep or derive: KEEP

## The statement

Let p and q be two distributions on the same outcomes. Then

`D(p ‖ q) = Σ p(x)·ln(p(x)/q(x)) >= 0`

and it is 0 only when p and q are the same distribution. Terms with p(x) = 0 count 0; a q(x) = 0 under a p(x) > 0 makes the sum infinite. The sum is called the Kullback-Leibler divergence: the extra cost, in nats (or in bits with log2), of describing outcomes drawn from p with a code built for q. It is not symmetric: D(p ‖ q) and D(q ‖ p) usually differ.

## Why it needs nothing earlier

It needs two distributions in the sense of A-probability-rules, and one fact about the logarithm: `ln t <= t − 1` for every t > 0, with equality only at t = 1. That fact is a property of the function itself.

## The proof or the check

Put t = q(x)/p(x) in `ln t <= t − 1`: `−D(p ‖ q) = Σ p·ln(q/p) <= Σ p·(q/p − 1) = Σ q − Σ p <= 1 − 1 = 0`. Equality needs t = 1 at every x with p(x) > 0, which forces q = p. The proof uses that q totals at most one: with q doubled the same sum for p = q is −0.693, so the rule really needs q to be a distribution.

The referee takes every pair of distributions whose chances are multiples of 1/6 on two to four outcomes, zeros allowed, and of 1/10 on two or three: 7,889 pairs from the sixths alone. No gap is negative, equal pairs give 0, and every unequal pair clears a floor worked out beforehand from the size of the grid; the smallest gap found is 0.0201. In numbers: for p = (1/2, 1/2) and q = (9/10, 1/10) the class gives 0.511 nats (0.737 bits), and the other way round 0.368 nats.

## Story

[label: folklore] The inequality is usually named after Josiah Willard Gibbs, who met it in the statistical mechanics of gases, long before machine learning used the same sum to compare a model with the data.

## The code

```java
package atlas;

/** The gap Σ p(x)·ln(p(x)/q(x)) between two distributions on the same outcomes (the Kullback-Leibler divergence). */
public class GibbsInequality {
    /** Σ p·ln(p/q) in nats: terms with p = 0 count 0; a q = 0 under a p > 0 makes it infinite. */
    public static double gibbsInequality(double[] p, double[] q) {
        double s = 0;
        for (int k = 0; k < p.length; k++) {
            if (p[k] == 0) continue;
            if (q[k] == 0) return Double.POSITIVE_INFINITY;
            s += p[k] * Math.log(p[k] / q[k]);
        }
        return s;
    }

    /** The same gap in bits. */
    public static double inBits(double[] p, double[] q) {
        return gibbsInequality(p, q) / Math.log(2);
    }
}
```

## Referee

`AxGibbsInequality`: every pair of grid distributions (sixths on up to four outcomes, tenths on up to three), with the gap never negative, zero exactly for equal pairs, above Pinsker's floor otherwise, infinite exactly when q misses p, and equal to a second sum. Broken variant: a doubled q drives the sum negative.
