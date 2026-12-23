<!-- V1 · 2026-12-23 16:23 CST -->
# B-stochastic-approximation · Step sizes for noisy gradients

Layer 8 · level 5 · keep or derive: DERIVE

## The pressure

B-minibatch-sgd gives unbiased but noisy slopes. With a fixed step the walk never settles: on samples of spread 0.5, a step of 0.1 keeps wandering with a spread of about 0.115 however long it runs (DR-L8-025).

## The block

**Picture.** Finding the middle of a crowd by asking one random person at a time where they stand, and moving part of the way toward them. If the part stays the same, the last person always pulls you off. If the part shrinks like one over the count, you end up at the average of everyone you asked.

**Rule.**

- `x ← x − η_t · (noisy slope)`
- the steps must shrink, `η_t → 0`, add up to infinity, `Σ η_t = ∞` (so the walk can reach any distance), and have squares that add up to a finite total, `Σ η_t² < ∞` (so the noise dies out)
- `η_t = a/(t + t0)` passes both tests; a fixed η fails the second, `η_t = 1/t²` fails the first
- estimating a mean with `η_t = 1/t` gives exactly the running average, whose spread after n steps is `σ/√n` (A-large-numbers)

**Cost.** The same as one SGD step; only the schedule changes.

**Breaks when.** a is too small for the curvature (with `η_t = a/t` and curvature c, `a c < 1/2` slows the rate below `1/√t`), or the noise has no finite variance.

**Unlocks.** none yet in the tree.

## Logic, Fact and Story

**Logic** With a fixed step on the mean-finding problem, `x' = (1 − η) x + η s`. If the long-run spread is V, then `V = (1 − η)² V + η² σ²`, so `V = η σ² / (2 − η)`: it never shrinks. With `η_t = 1/t`, induction shows `x_n` is the average of the first n samples, so its spread is `σ/√n`, which goes to 0. The two conditions on Σ separate these cases in general: the first keeps the walk moving, the second makes the total injected noise, about `σ² Σ η_t²`, finite.

**Fact** F-S2-043 (as of 2026-12-23): Robbins and Monro in 1951 gave a sequence of experiments that converges in probability to the level where an unknown increasing mean response hits a target. F-S2-044 (as of 2026-12-23): Robbins's 1952 survey says the steps must be positive, with squares adding to a finite total but a sum that grows without bound.

**Story** [label: documented] In 1951 Robbins and Monro asked how to find the dose at which an unknown, noisy response reaches a target, using one experiment at a time. Their answer, steps that shrink but not too fast, is the schedule every stochastic gradient method still obeys. [src: src-robbins-monro-1951, src-robbins-1952]

## In numbers

Samples 0 and 1 with equal chance have spread 0.5. A fixed step 0.1 keeps a spread of 0.115 (DR-L8-025); steps 1/t after 10000 samples leave 0.005 (DR-L8-026), the standard error of the average.

## In code

`stochasticApproximation` uses the shrinking schedule, `fixedStep` the fixed one; `fixedSpread` and `shrinkingSpread` are the two spreads.

Uses: `LargeNumbers`

```java
package atlas;

import java.util.Random;

/** Noisy slopes: steps must shrink so that the noise averages
 *  away, but slowly enough that the walk still arrives. */
public class StochasticApproximation {
    /** Find the mean of a distribution by steps
     *  x ← x - eta_t·(x - sample), eta_t = a/(t + t0).
     *  With a = 1, t0 = 1 this is exactly the running average. */
    public static double stochasticApproximation(
            double[] values, double[] probs, double x0,
            double a, double t0, int steps, long seed) {
        Random r = new Random(seed);
        double x = x0;
        for (int t = 0; t < steps; t++) {
            double s = LargeNumbers.draw(r, values, probs);
            x -= a / (t + t0) * (x - s);
        }
        return x;
    }

    /** The same with a fixed step eta. */
    public static double fixedStep(
            double[] values, double[] probs, double x0,
            double eta, int steps, long seed) {
        Random r = new Random(seed);
        double x = x0;
        for (int t = 0; t < steps; t++) {
            x -= eta * (x - LargeNumbers.draw(r, values, probs));
        }
        return x;
    }

    /** A fixed step never settles: in the long run x keeps a
     *  spread of sqrt(eta·sigma²/(2 - eta)) around the mean. */
    public static double fixedSpread(double eta, double sigma) {
        return Math.sqrt(eta * sigma * sigma / (2 - eta));
    }

    /** With steps 1/t the spread after n steps is that of an
     *  average of n samples: sigma/sqrt(n). */
    public static double shrinkingSpread(double sigma, int n) {
        return LargeNumbers.standardError(sigma, n);
    }
}
```

## On the shelf

PyTorch: a schedule from `torch.optim.lr_scheduler` set to shrink the learning rate like `a/(t + t0)`; most training uses schedules that end at a small fixed step instead.

## Referee

none: cited
