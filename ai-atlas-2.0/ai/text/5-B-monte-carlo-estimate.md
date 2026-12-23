<!-- V2 · 2026-12-23 16:16 CST -->
# B-monte-carlo-estimate · Monte Carlo estimation

Layer 5 · level 1 · keep or derive: KEEP

## The pressure

An uncertain model is full of expectations: the average loss over all inputs, the chance of a rare event, the mean of a quantity under a posterior. Most of them are sums or integrals with no closed form, and over many dimensions a grid of points grows too fast to compute.

## The block

**Picture.** Throw darts blindly at a square that holds a quarter circle. The share of darts that land inside is close to the share of the area inside. More darts, closer answer, whatever the shape.

**Rule.** `E[f(X)] ≈ (1/n) · Σ f(x[i])`, with `x[1..n]` independent draws of X

- standard error `≈ s / √n`, s the standard deviation of the n values f(x[i])
- the error does not depend on the number of dimensions of X, only on n and on the spread of f

**Cost.** n draws and n evaluations of f; halving the error costs four times the draws.

**Breaks when.** f has a huge or infinite variance (a rare value carries most of the mean), the draws are not independent or not from the stated distribution, or the event of interest is so rare that n draws contain none of it.

**Unlocks.** B-importance-sampling, B-markov-chain-monte-carlo, B-variational-autoencoder, B-monte-carlo-tree-search, B-temporal-difference, B-policy-gradient, B-bootstrap-interval.

KEEP: average the samples; the error falls like one over root n.

## Logic, Fact and Story

**Logic** Each f(x[i]) has mean E[f(X)], so their average does too (A-expectation-linear): the estimate is unbiased. Independent terms add their variances, so the average has variance `σ² / n` and standard error `σ / √n` (A-large-numbers), and the average settles on the mean as n grows. The seed fixes the draws (A-seeded-randomness), so a run can be repeated exactly. For a 0 or 1 quantity with chance p, `σ² = p · (1 − p)`.

**Fact** none.

**Story** [label: documented] Nicholas Metropolis and Stanislaw Ulam named the Monte Carlo method in a 1949 paper: when a problem such as neutron diffusion is too tangled for exact analysis, simulate many random cases on a computing machine and treat them as a statistical sample (F-S1-051). [src: src-metropolis-ulam-1949]

## In numbers

Darts at the unit square; a dart scores 1 when `x² + y² < 1`, and the true mean is π/4, about 0.7854.

- With 10000 darts the standard error is `sqrt(0.7854 · 0.2146 / 10000)` = 0.0041 (DR-L5a-003).
- With 40000 it is 0.0021 (DR-L5a-004): four times the darts, half the error.
- `quarterCircle(1, 10000)` returns 0.7845 with an estimated error of 0.0041, so 4 · 0.7845 = 3.138 for π.

## In code

Uses: `SeededRandomness`, `LargeNumbers`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** An expectation estimated by an average of seeded random samples, with its standard error. */
public class MonteCarloEstimate {
    /**
     * f draws one sample from rng and returns the quantity whose mean is wanted. Returns {mean, standard error},
     * where the error is s / √n and s is the sample standard deviation (divided by n − 1).
     */
    public static double[] monteCarloEstimate(ToDoubleFunction<SeededRandomness> f, long seed, int n) {
        SeededRandomness rng = new SeededRandomness(seed);
        double sum = 0, sumSq = 0;
        for (int i = 0; i < n; i++) {
            double v = f.applyAsDouble(rng);
            sum += v;
            sumSq += v * v;
        }
        double mean = sum / n;
        double var = Math.max(0, (sumSq - n * mean * mean) / (n - 1));
        return new double[] {mean, LargeNumbers.standardError(Math.sqrt(var), n)};
    }

    /** The share of the unit square under the quarter circle x² + y² < 1; its true value is π/4. */
    public static double[] quarterCircle(long seed, int n) {
        return monteCarloEstimate(r -> {
            double x = r.nextDouble(), y = r.nextDouble();
            return x * x + y * y < 1 ? 1 : 0;
        }, seed, n);
    }
}
```

## On the shelf

NumPy: draw with `numpy.random.default_rng(seed)` and average with `numpy.mean`; in PyTorch, draw with `torch.randn` or `torch.rand` and take `.mean()`.

## Referee

`BkMonteCarloEstimate`: the mean and error against the same darts counted exactly with the JDK generator; one seed, one answer; 4000 seeded die estimates are unbiased, spread as σ²/n and report the right error on average, where an error of s/n fails; the spread is the same in 1 to 50 dimensions; the worked 0.0041, 0.0021, 0.7845 and 3.138.
