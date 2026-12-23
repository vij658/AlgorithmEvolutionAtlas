<!-- V2 · 2026-12-23 15:38 CST -->
# B-bias-variance · Bias, variance and noise

Layer 2 · level 3 · keep or derive: KEEP

## The pressure

A richer model fits the rows it has seen better and better, yet past some point its error on new rows stops falling and climbs. Why does more capacity stop helping?

## The block

**Picture.** A dart player. Bias is how far the middle of her darts is from the bullseye. Variance is how widely they scatter round that middle. Noise is a board that shakes: no throwing style can fix it.

**Rule.** For one input, `E[(y − ŷ)²] = (f − E[ŷ])² + Var(ŷ) + σ²`

- `y = f + ε`: the target; `f` its mean, `ε` noise with mean 0 and variance `σ²`
- `ŷ`: the guess of a model fitted on a random training set, independent of `ε`
- the three terms: bias², variance, noise

**Cost.** Nothing to compute in use. To measure the first two you refit the model on many training sets.

**Breaks when.** The noise depends on the model: the test row was in the training set, say. A model that memorises its target scores 0 on that row, while the three terms for a fresh target add to `2σ²`. The loss must also be the squared one.

**Unlocks.** B-bagging.

## Logic, Fact and Story

**Logic** Write `y − ŷ = (f − E[ŷ]) + (E[ŷ] − ŷ) + ε` and square. The first part is a fixed number. The second has mean 0, and so does ε, which does not depend on the training set. So every cross term averages to 0 (A-expectation-linear, with independence for the last one), and three squares are left. The identity says only that the parts add. That more capacity lowers bias and raises variance is a common tendency, not a law.

**Fact** none.

**Story** [label: documented] In 1992 Geman, Bienenstock and Doursat treated networks trained by backpropagation as regression estimators and split their expected squared error into a squared bias part and a variance part, to argue what limits such networks have. [src: src-geman-1992]

## In numbers

At one input the truth is `f = 5` and the noise variance is 1. Fit two models on four training sets.

- **Rigid**, guesses 3, 3.5, 2.5, 3: bias² 4 (DR-L2a-013), variance 0.125 (DR-L2a-014), expected error 5.125 (DR-L2a-015).
- **Flexible**, guesses 4, 7, 3, 6: bias² 0 (DR-L2a-016), variance 2.5 (DR-L2a-017), expected error 3.5 (DR-L2a-018).

Each total is its bias², plus its variance, plus the noise of 1. The flexible model wins here. If its guesses scattered much more, it would lose.

## In code

The expected error is computed on its own, so it can be held against the sum of the three parts.

Uses: `MeanSquaredError`, `ExpectationLinear`

```java
package atlas;

/** Expected squared error, split into three parts. */
public class BiasVariance {
    /** The average squared miss of the number c from values. */
    public static double missFrom(double c, double[] values) {
        double[][] noInputs = new double[values.length][0];
        return MeanSquaredError.meanSquaredError(
                new double[0], c, noInputs, values);
    }

    /** guesses[i]: what a model fitted on training set i says
     *  at one input, every set equally likely; truth: the mean
     *  target there; noise: the variance of a target round it.
     *  Returns {bias squared, variance, noise, expected error}.
     *  The last is computed apart, as a check of the others. */
    public static double[] biasVariance(
            double[] guesses, double truth, double noise) {
        int k = guesses.length;
        double[][] chance = new double[1][k];
        double[][] value = new double[1][k];
        for (int i = 0; i < k; i++) {
            chance[0][i] = 1.0 / k;
            value[0][i] = guesses[i];
        }
        double mean = ExpectationLinear.mean(chance, value);
        double bias = mean - truth;
        double variance = missFrom(mean, guesses);
        double expected = missFrom(truth, guesses) + noise;
        return new double[] {
            bias * bias, variance, noise, expected};
    }
}
```

## On the shelf

NumPy: `numpy.var` (for the variance term).

## Referee

`BkBiasVariance`: every training set times a two-point noise, written out; the average squared miss equals bias² plus variance plus noise, exactly in whole numbers; noise that follows the guess breaks the split; a memorised target scores 0 while the parts add to 2σ²; the absolute miss does not split; the worked numbers.
