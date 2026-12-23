<!-- V2 · 2026-12-23 16:19 CST -->
# B-importance-sampling · Importance sampling

Layer 5 · level 2 · keep or derive: DERIVE

## The pressure

Monte Carlo averages what it draws. When the quantity lives in a rare corner, such as the chance that a loss passes a limit once in twenty thousand cases, plain draws almost never land there. The estimate is then 0, or a single lucky hit, and its error is as large as the answer.

## The block

**Picture.** To count rare deep-sea fish, trawl where they live, not at random. Then count each catch for less, by how much more often you looked there than chance would have.

**Rule.** `E_p[f(X)] = E_q[f(X) · p(X) / q(X)] ≈ (1/n) · Σ f(x[i]) · w(x[i])`, `w = p / q`, with `x[i]` drawn from q

- p: the distribution we care about; q: the one we draw from; q must be positive wherever `f · p` is not 0
- the standard error is that of the weighted values, as in B-monte-carlo-estimate

**Cost.** The same n draws as plain Monte Carlo, plus one weight each.

**Breaks when.** q is near 0 where `f · p` is not, so a few draws carry enormous weights and the variance explodes; a quick test is a few weights holding most of the total.

**Unlocks.** B-distribution-shift.

DERIVE: one line of algebra on an expectation.

## Logic, Fact and Story

**Logic** Derivation. `E_p[f] = Σ_x f(x) · p(x) = Σ_x f(x) · (p(x) / q(x)) · q(x) = E_q[f · p / q]`, valid wherever q(x) > 0 (A-probability-rules; integrals work the same way). So drawing from q and averaging `f · w` is plain Monte Carlo on a new quantity (B-monte-carlo-estimate), unbiased with error `s / √n`. A good q is large where `|f| · p` is large: then the weighted values barely vary.

**Fact** none.

**Story** [label: independent] A 2022 history by Charly Andral traces importance sampling to papers of June 1949 by Herman Kahn and Gerald Goertzel, who called it quota sampling; the name importance sampling seems to start with Kahn and Harris in 1951 (F-S1-052). [src: src-andral-2022]

## In numbers

X is exponential with rate 1; we want P(X > 10).

- The true chance is `exp(−10)` = 0.0000454 (DR-L5a-009).
- 10000 plain draws contain no value above 10 with chance 0.635 (DR-L5a-010); with seed 1 the class saw one hit and reported 0.0001, more than twice the truth.
- Drawing from rate 0.1 instead, a draw at 12 has weight 0.000204 (DR-L5a-011). The class reports 0.0000468 with an error of 0.0000017 from the same 10000 draws.

## In code

Uses: `MonteCarloEstimate`, `SeededRandomness`

```java
package atlas;

import java.util.function.DoubleUnaryOperator;
import java.util.function.ToDoubleFunction;

/** E_p[f(X)] estimated with draws from another distribution q, each weighted by p(x) / q(x). */
public class ImportanceSampling {
    /** drawQ gives one draw from q; returns {estimate, standard error} of the mean of f(x) · p(x) / q(x). */
    public static double[] importanceSampling(DoubleUnaryOperator f, DoubleUnaryOperator p, DoubleUnaryOperator q,
                                              ToDoubleFunction<SeededRandomness> drawQ, long seed, int n) {
        return MonteCarloEstimate.monteCarloEstimate(r -> {
            double x = drawQ.applyAsDouble(r);
            return f.applyAsDouble(x) * p.applyAsDouble(x) / q.applyAsDouble(x);
        }, seed, n);
    }

    /** One draw from the exponential distribution with the given rate: invert its cumulative chance at a uniform u. */
    public static double exponential(SeededRandomness r, double rate) {
        return -Math.log(1 - r.nextDouble()) / rate;
    }

    /** P(X > cut) for X exponential with rate 1, drawn directly (rate 1) or from a wider q (rate qRate). */
    public static double[] tail(double cut, double qRate, long seed, int n) {
        return importanceSampling(x -> x > cut ? 1 : 0, x -> Math.exp(-x), x -> qRate * Math.exp(-qRate * x),
                r -> exponential(r, qRate), seed, n);
    }
}
```

## On the shelf

No single NumPy or PyTorch function: draw from q, compute the weights `p / q` as arrays (in logs, for small chances), and take the mean of `f · w`.

## Referee

`BkImportanceSampling`: on small spaces in exact fractions, the estimate against the same draws, unbiased with spread Var_q/n over 1500 seeded runs; the best q gives no error; a thin q blows up the variance; a q of 0 where f·p is not is biased; 200 tail runs against e^−10; the worked 0.0000454, 0.635, 0.000204, 0.0001 and 0.0000468.
