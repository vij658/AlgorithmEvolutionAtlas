<!-- V1 · 2026-12-23 14:17 CST -->
# A-large-numbers · Averages settle

Axiom · family chance · keep or derive: KEEP

## The statement

Take n independent samples X1, ..., Xn from one distribution with mean μ and variance σ², and let A = (X1 + ... + Xn) / n be their average. Then:

- `E[A] = μ`: the average is aimed at the right place.
- `Var(A) = σ²/n`, so the standard error, the typical miss, is `σ/√n`.

As n grows the typical miss shrinks to zero, so the average settles on μ. Four times the samples halve the miss; a hundred times the samples cut it tenfold.

## Why it needs nothing earlier

Both lines come straight from A-expectation-linear: means add for any samples, and variances add for independent ones. Dividing by n scales the mean by 1/n and the variance by 1/n².

## The proof or the check

`E[A] = (μ + ... + μ) / n = μ`. Independence gives `Var(X1 + ... + Xn) = n·σ²`, and dividing the sum by n divides its variance by n², which leaves σ²/n.

In numbers, for a fair die (μ = 3.5, σ² = 35/12), the referee prints a standard error of 0.540 for n = 10, 0.171 for n = 100 and 0.054 for n = 1000. With a fixed seed it draws 4,000 averages for each n through the class and measures their spread at 0.538, 0.173 and 0.054, with the mean of the averages at 3.504, 3.500 and 3.501.

The referee first proves the claim exactly for 1 to 12 dice: it builds the whole distribution of the sum by whole-number counts and finds the mean 7n/2 and the variance 35n/12 with no rounding. The simulation must then land within six standard deviations, worked out before the run from the exact fourth moment of the die. A wrong claim, a standard error of σ/n, is tested on the same runs and caught.

## Story

[label: folklore] The usual telling credits Jacob Bernoulli with the first proof, for repeated trials that each succeed or fail, in a book on the art of guessing that came out after his death.

## The code

```java
package atlas;

import java.util.Random;

/** Averages of independent samples from a finite distribution: values[k] turns up with chance probs[k]. */
public class LargeNumbers {
    /** One sample: walk the running total of the chances until it passes a uniform number in [0, 1). */
    public static double draw(Random rng, double[] values, double[] probs) {
        double u = rng.nextDouble(), run = 0;
        for (int k = 0; k < values.length - 1; k++) {
            run += probs[k];
            if (u < run) return values[k];
        }
        return values[values.length - 1];
    }

    /** The mean μ = Σ p·v and the variance σ² = Σ p·(v − μ)² of the distribution. */
    public static double[] meanAndVariance(double[] values, double[] probs) {
        double mu = 0, var = 0;
        for (int k = 0; k < values.length; k++) mu += probs[k] * values[k];
        for (int k = 0; k < values.length; k++) var += probs[k] * (values[k] - mu) * (values[k] - mu);
        return new double[] {mu, var};
    }

    /** The standard error of an average of n samples: σ / √n. */
    public static double standardError(double sigma, int n) {
        return sigma / Math.sqrt(n);
    }

    /** The average of n independent samples. */
    public static double largeNumbers(Random rng, double[] values, double[] probs, int n) {
        double s = 0;
        for (int i = 0; i < n; i++) s += draw(rng, values, probs);
        return s / n;
    }
}
```

## Referee

`AxLargeNumbers`: exact dice sums for n = 1 to 12 (mean 7n/2, variance 35n/12, in whole numbers), then seeded runs of the class for n = 10, 100 and 1000 inside six-standard-deviation bands derived beforehand. Broken variant: a standard error of σ/n is far outside its own band.
