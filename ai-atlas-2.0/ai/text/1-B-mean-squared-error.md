<!-- V3 · 2026-12-23 15:16 CST -->
# B-mean-squared-error · Mean squared error

Layer 1 · level 2 · keep or derive: KEEP

## The pressure

You have a line with knobs and several points. "It looks closer" cannot say which setting is better. Turning knobs needs one number that says how wrong the line is.

## The block

**Picture.** For each point, measure the up-and-down gap to the line and build a square on it. The average area of those squares is the score. Smaller is better; zero means every point is on the line.

**Rule.** `L = (1/m) Σ (ŷ_i − y_i)²`

- `m`: the number of examples
- `ŷ_i = w·x_i + b`: the prediction for example i
- `y_i`: its target
- `L`: the loss, one number

**Cost.** About `m n` multiply-adds for n inputs.

**Breaks when.** A few points are far off: squaring lets one of them decide almost the whole score.

**Unlocks.** B-best-constant, B-squared-error-gradient, B-closed-form-line, B-bias-variance, B-boosting, B-autoencoder.

## Logic, Fact and Story

**Logic** Why square? A square is never negative, so misses above and below cannot cancel. A miss twice as big costs four times as much, so next to adding up plain distances, a far-off point gets much more say. And a square has a slope everywhere, which the size of a miss does not have at 0. The average over the examples is an expectation that gives each one the chance 1/m (A-expectation-linear).

**Fact** none.

**Story** [label: documented] In 1805 Adrien-Marie Legendre proposed judging a fit by making the sum of the squared errors as small as possible. He argued that it balances the errors, so that the extreme ones cannot rule alone. [src: src-legendre-1805]

## In numbers

The guess `y = x + 1` misses the four targets 2, 3, 5, 6 by 0, 0, 1 and 1. So `L = 0.5` (DR-L1-012).

Now type the last target as 16 instead of 6. `L` jumps to 30.5 (DR-L1-013), and that one point makes about 99% of it (DR-L1-014).

## In code

Uses: `LinearModel`, `ExpectationLinear`

```java
package atlas;

/** How wrong the model is, in one number. */
public class MeanSquaredError {
    /** The average of (prediction - target)² over the
     *  examples: x[i] is one input, y[i] its target. */
    public static double meanSquaredError(
            double[] w, double b, double[][] x, double[] y) {
        int m = y.length;
        if (m == 0 || x.length != m) {
            throw new IllegalArgumentException("need examples");
        }
        double[][] chance = new double[1][m];
        double[][] square = new double[1][m];
        for (int i = 0; i < m; i++) {
            double guess = LinearModel.linearModel(w, b, x[i]);
            double miss = guess - y[i];
            chance[0][i] = 1.0 / m;
            square[0][i] = miss * miss;
        }
        return ExpectationLinear.mean(chance, square);
    }
}
```

## On the shelf

PyTorch: `torch.nn.MSELoss`.

## Referee

`BkMeanSquaredError`: the score against exact whole-number sums of squared misses; zero on the line; a miss twice as big costs four times as much; misses above and below do not cancel; the worked numbers, including the one mistyped point that makes about 99% of the score.
