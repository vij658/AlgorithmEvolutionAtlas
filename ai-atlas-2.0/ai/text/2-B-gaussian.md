<!-- V1 · 2026-12-23 15:19 CST -->
# B-gaussian · The Gaussian distribution

Layer 2 · level 5 · keep or derive: KEEP

## The pressure

Maximum likelihood needs a model of the noise. A measurement is off by many small causes at once, and we need a shape for that error. Once we have it, layer 1's squared error stops being a habit and becomes a consequence.

## The block

**Picture.** Pour sand through a funnel onto a table. Each grain is knocked a little left or right many times on the way down. The pile is tall in the middle and thins out symmetrically: a bell.

**Rule.** `p(x) = exp(−(x − μ)² / (2σ²)) / (σ · sqrt(2π))`

- μ: the centre (the mean); σ: the spread (the standard deviation); σ² the variance
- `−ln p(x) = (x − μ)² / (2σ²) + ln(σ · sqrt(2π))`

The maximum-likelihood fit of n numbers: μ̂ is their mean, σ̂² the mean of `(x − μ̂)²`, divided by n.

**Cost.** One exp per density; a fit is two passes over the data.

**Breaks when.** The errors have heavy tails (a few huge outliers): the squared term lets one point drag the mean far. σ̂² from very few points is too small, because the n divides distances to a mean fitted to the same points.

**Unlocks.** B-state-filtering, B-maximum-a-posteriori, B-mixture-model, B-variational-autoencoder.

## Logic, Fact and Story

**Logic** Why this shape: a standardised sum of many independent small effects approaches the bell curve (A-central-limit). Why least squares: for independent examples with fixed σ, the average negative log-likelihood (B-maximum-likelihood) is `(1/n) Σ (x[i] − μ)² / (2σ²)` plus a constant, so the most likely μ is the one with the least squared error. Setting its slope to 0 gives μ̂ = the mean. The mean of a sum is the sum of the means (A-expectation-linear), which is how μ and σ² of sums are found. Within one σ of the centre lies `Φ(1) − Φ(−1)` of the chance, which the class computes as 0.6827.

**Fact** none.

**Story** [label: documented] Abraham de Moivre, in a paper dated 12 November 1733 and reprinted in his Doctrine of Chances of 1738, approximated binomial sums for many trials by a curve that falls off as the exponential of minus a square. His scale was the square root of the number of trials, and he found 0.682688 of the chance within half that root of the middle (F-S1-082). [src: src-de-moivre-1733]

## In numbers

- −ln p(3) for centre 1 and spread 2: `4/8 + ln(2 · sqrt(2π))` = 2.1121 nats (DR-L2b-023).
- The data 1, 2, 3, 6: μ̂ = 3 (DR-L2b-024), σ̂² = 3.5 (DR-L2b-025).

## In code

`within` reads the bell's chance from the central limit's `normalCdf`.

Uses: `CentralLimit`

```java
package atlas;

/** The bell curve with centre mu and spread sigma. */
public class Gaussian {
    /** p(x) = exp(−(x − mu)² / (2 sigma²)) / (sigma sqrt(2 pi)). */
    public static double gaussian(double x, double mu, double sigma) {
        double z = (x - mu) / sigma;
        return Math.exp(-z * z / 2) / (sigma * Math.sqrt(2 * Math.PI));
    }

    /** −ln p(x): half a squared error, scaled, plus a constant. */
    public static double negLogDensity(
            double x, double mu, double sigma) {
        double z = (x - mu) / sigma;
        return z * z / 2 + Math.log(sigma * Math.sqrt(2 * Math.PI));
    }

    /** The maximum-likelihood fit {mu, sigma²}: the mean, and the
     *  mean squared distance from it (divided by n, not n − 1). */
    public static double[] fit(double[] xs) {
        double m = 0;
        for (double x : xs) m += x / xs.length;
        double v = 0;
        for (double x : xs) v += (x - m) * (x - m) / xs.length;
        return new double[] {m, v};
    }

    /** The chance of landing within k sigmas of the centre. */
    public static double within(double k) {
        return CentralLimit.normalCdf(k) - CentralLimit.normalCdf(-k);
    }
}
```

## On the shelf

PyTorch: `torch.distributions.Normal`.

## Referee

none: cited
