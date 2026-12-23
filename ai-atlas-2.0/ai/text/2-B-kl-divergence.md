<!-- V2 · 2026-12-23 15:40 CST -->
# B-kl-divergence · Kullback-Leibler divergence

Layer 2 · level 1 · keep or derive: KEEP

## The pressure

A model is a belief about how likely each outcome is. When the belief is wrong, every message coded with it is longer than it needs to be. We need one number for how much a wrong belief costs, so that learning can push it down.

## The block

**Picture.** You pack for a trip using a weather forecast. If the forecast is right you carry just what you need. If it is wrong you carry the wrong things, and the extra weight is the price of believing it. KL is that extra weight, averaged over what really happens.

**Rule.** `KL(p ‖ q) = Σ p(x) · ln(p(x) / q(x))`

- p: the true chances of the outcomes; q: the believed ones, on the same outcomes
- in nats with ln; divide by ln 2 for bits
- a term with p(x) = 0 counts 0; a q(x) = 0 where p(x) > 0 makes it infinite

In bits it equals `−Σ p · log2 q` (the average length of a code built for q) minus `H(p)` (the shortest possible, A-entropy).

**Cost.** One pass over the k outcomes: k logs.

**Breaks when.** The belief gives zero chance to something that happens: the value is infinite. Swapping p and q gives a different number, so it is not a distance.

**Unlocks.** B-cross-entropy, B-variational-bound, B-distribution-shift.

## Logic, Fact and Story

**Logic** The sum is exactly the gap of A-gibbs-inequality, so it is never below 0, and it is 0 only when q equals p wherever p is above 0. Written in bits, a code built for q has average length `−Σ p · log2 q`; the best code for p has average length H(p) (A-entropy); the difference is KL. So KL counts the wasted bits per outcome. Nothing in the formula treats p and q alike: p weighs the terms, q sits under the log. That is why the two directions differ.

**Fact** none.

**Story** [label: independent] A 2015 overview credits Solomon Kullback and Richard Leibler with bringing information theory into statistics in a paper of 1951, carried further in Kullback's book of 1959. It states that the divergence is never negative and is zero only when the two densities agree. [src: src-commenges-2015]

## In numbers

A fair coin p = (0.5, 0.5) and a belief q = (0.9, 0.1).

- `KL(p ‖ q)` = 0.5108 nats (DR-L2b-004).
- `KL(q ‖ p)` = 0.3681 nats (DR-L2b-005).

Two different numbers for the same pair: the direction matters.

## In code

`klDivergence` is the Gibbs gap; `extraBits` gets the same number another way, as wasted code length in bits, from the entropy.

Uses: `GibbsInequality`, `Entropy`

```java
package atlas;

/** The extra surprise of believing q when the world is p. */
public class KlDivergence {
    /** KL(p || q) = Σ p·ln(p/q) in nats: 0 when q = p,
     *  above 0 otherwise, infinite when q misses an outcome
     *  that p allows. */
    public static double klDivergence(double[] p, double[] q) {
        return GibbsInequality.gibbsInequality(p, q);
    }

    /** The same gap in bits, read as a cost of coding:
     *  −Σ p·log2 q (the average length of a code built for q)
     *  minus H(p) (the best possible for p). */
    public static double extraBits(double[] p, double[] q) {
        double cross = 0;
        for (int k = 0; k < p.length; k++) {
            if (p[k] == 0) continue;
            cross -= p[k] * Math.log(q[k]) / Math.log(2);
        }
        return cross - Entropy.entropy(p);
    }

    /** KL(p || q) − KL(q || p): not zero in general. */
    public static double asymmetry(double[] p, double[] q) {
        return klDivergence(p, q) - klDivergence(q, p);
    }
}
```

## On the shelf

PyTorch: `torch.nn.functional.kl_div`. Check its argument order before use: see its documentation.

## Referee

`BkKlDivergence`: the class against the same sum worked in 80-digit decimals, within a bound derived from the roundings; never below 0, and 0 when q equals p; the value in bits; for chances that are powers of one half, the extra length of a real Huffman code; the two directions differ; zero chances; the worked coin numbers.
