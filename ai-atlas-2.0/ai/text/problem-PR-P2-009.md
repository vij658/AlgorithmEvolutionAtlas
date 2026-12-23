<!-- V1 · 2026-12-23 15:44 CST -->
# PR-P2-009 · Shrink an average: a little bias for less variance

## The ask

A sensor reads a true value μ = 2 plus noise of variance 4. From four readings we estimate μ by c times their mean. Split the expected squared error into bias squared and variance as a function of c, find the best c, and say why the best c can rarely be computed and must be chosen instead.

## The walk

- B-bias-variance: expected squared error = bias squared + variance (+ the noise of a new reading, when the target is a new reading).

## The answer

The mean of four readings has variance 4 / 4 = 1 (DR-P2-065) and no bias. c times it has bias (c − 1) μ and variance c² · 1, so

error(c) = (1 − c)² μ² + c² σ²/n.

Its slope in c is −2 (1 − c) μ² + 2 c σ²/n. Setting it to zero gives c = μ² / (μ² + σ²/n) = 4 / 5 = 0.8 (DR-P2-066). There the error is 0.16 + 0.64 = 0.8 (DR-P2-067), a fifth less than the plain mean's 1. Shrinking too far hurts: c = 0.5 gives 1 + 0.25 = 1.25 (DR-P2-068).

If the target is the next reading rather than μ, its own noise of 4 is added and no estimate removes it: 4.8 at the best c (DR-P2-070).

The best c depends on μ, which is what we are trying to estimate. With a weak signal, μ = 0.5, it is only 0.2 (DR-P2-069): the smaller the signal against the noise, the more shrinking pays. That is why shrinkage is a knob, like λ in B-ridge-regression, chosen on held-out data rather than computed. A penalty on the weights is the same trade: a little bias for a large cut in variance.

The class lists all 16 cases of four readings that are each 2 above or 2 below μ (variance 4, all equally likely) and computes bias squared and variance exactly for c = 1, 0.8 and 0.5.

```java
import atlas.*;

/** PR-P2-009: c times the mean of four readings, every case listed. */
public class ShrinkTheAverage {
    public static void main(String[] args) {
        double mu = 2, noise = 4;
        for (double c : new double[] {1, 0.8, 0.5}) {
            double[] guesses = new double[16];
            for (int s = 0; s < 16; s++) {
                double sum = 0;
                for (int r = 0; r < 4; r++) {
                    sum += mu + (((s >> r) & 1) == 1 ? 2 : -2);
                }
                guesses[s] = c * sum / 4;
            }
            double[] parts = BiasVariance.biasVariance(guesses, mu, noise);
            System.out.println("c " + c + ": bias^2 " + parts[0]
                    + ", variance " + parts[1] + ", error on a new reading "
                    + parts[3]);
        }
    }
}
```

Uses: `BiasVariance`.
