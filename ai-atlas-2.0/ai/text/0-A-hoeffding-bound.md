<!-- V1 · 2026-12-23 14:18 CST -->
# A-hoeffding-bound · Hoeffding bound

Axiom · family chance · keep or derive: KEEP

## The statement

Let X1, ..., Xn be independent values, each somewhere in [0, 1], and let A be their average with mean μ = E[A]. For any ε > 0:

`P(|A − μ| >= ε) <= 2·exp(−2·n·ε²)`

and for one side only, `P(A − μ >= ε) <= exp(−2·n·ε²)`. Nothing about the shape of the distribution is needed, only the range [0, 1]. Turned round, `n = ceil(ln(2/δ) / (2·ε²))` samples are enough for the average to miss by ε or more with chance at most δ.

## Why it needs nothing earlier

It is a statement about independent bounded values and the chance of a deviation, so it stands on A-probability-rules and A-expectation-linear only. It is stronger than A-large-numbers: that one says the typical miss shrinks like 1/√n, this one says the chance of a miss of a fixed size falls exponentially in n.

## The proof or the check

The short proof: for any t > 0, `P(A − μ >= ε) <= exp(−tε)·E[exp(t(A − μ))]`; independence splits the expectation into a product, and a value confined to [0, 1] has `E[exp(s(X − EX))] <= exp(s²/8)`. Choosing t = 4nε gives exp(−2nε²). The other side is the same, hence the factor 2.

The referee does not trust the proof: it works out the exact tails, in whole numbers, for coins of 19 biases with up to 150 throws and for five three-valued distributions with up to 80 draws, at every distance the average can reach. No tail passes the bound. In numbers: for a fair coin thrown 100 times, the exact chance of an average off by 0.1 or more is 0.0569, while the bound allows 0.271. For ε = 0.05 and δ = 0.05 the class asks for 738 samples; for ε = 0.01 it asks for 18,445.

## Story

[label: documented] Wassily Hoeffding published the inequality in 1963, in a paper on sums of bounded random variables. [src: src-hoeffding-1963]

## The code

```java
package atlas;

/** Hoeffding's bound for the average of n independent values in [0, 1]. */
public class HoeffdingBound {
    /** An upper limit on P(|average − mean| >= eps): 2·exp(−2·n·eps²). Above 1 it says nothing. */
    public static double hoeffdingBound(int n, double eps) {
        return 2 * Math.exp(-2.0 * n * eps * eps);
    }

    /** The one-sided limit on P(average − mean >= eps): exp(−2·n·eps²). */
    public static double oneSided(int n, double eps) {
        return Math.exp(-2.0 * n * eps * eps);
    }

    /** The fewest samples n with 2·exp(−2·n·eps²) <= delta: n = ceil(ln(2 / delta) / (2·eps²)). */
    public static int samplesFor(double eps, double delta) {
        return (int) Math.ceil(Math.log(2 / delta) / (2 * eps * eps));
    }
}
```

## Referee

`AxHoeffdingBound`: exact whole-number tails of coins (19 biases, n up to 150) and of three-valued sums (n up to 80) at every reachable distance, two-sided and one-sided, never above the class's bound; `samplesFor` gives the fewest samples. Broken variant: the stronger 2·exp(−4nε²) is beaten.
