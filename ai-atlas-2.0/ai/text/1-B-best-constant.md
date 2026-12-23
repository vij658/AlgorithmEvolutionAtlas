<!-- V3 · 2026-12-23 15:16 CST -->
# B-best-constant · The mean is the best constant

Layer 1 · level 3 · keep or derive: DERIVE

## The pressure

Is a loss of 0.5 good? A model has to beat the simplest answer there is: ignore the input and always say the same number. Which number is that, and how wrong is it?

## The block

**Picture.** A flat line through the points. Slide it up and down. The squared error is smallest when the line sits at the average height of the points.

**Rule.** With `μ = (1/m) Σ y_i` (the mean), answering the constant c costs `L(c) = Var(y) + (c − μ)²`. So `c = μ` is best, and its error is the variance `Var(y) = (1/m) Σ (y_i − μ)²`.

**Cost.** About m additions.

**Breaks when.** The loss is not squared error. Under absolute error the middle value (the median) is the best constant.

**Unlocks.** B-closed-form-line.

## Logic, Fact and Story

**Logic** Write `c − y = (c − μ) + (μ − y)`, square it, and average over the examples, written `E[...]`: `L(c) = (c − μ)² + 2 (c − μ) E[μ − y] + E[(μ − y)²]`. Expectation is linear (A-expectation-linear), so `E[μ − y] = μ − μ = 0` and the middle part vanishes. The last part is `Var(y)` by definition. What is left to choose is `(c − μ)²`, smallest at `c = μ`. A model whose error is not below `Var(y)` does no better than this flat line.

**Fact** none.

**Story** [label: documented] Legendre's 1805 appendix shows that for repeated measurements of one quantity, the smallest sum of squared errors sits at their plain average. So the old habit of taking the mean drops out of his method. [src: src-legendre-1805]

## In numbers

The targets 2, 3, 5, 6 have mean 4. Always answering 4 gives `L = 2.5` (DR-L1-015): that is the score to beat. Answering 5 gives 3.5 (DR-L1-016), which is 2.5 plus (5 − 4)².

Now use absolute error on the numbers 1, 1, 1, 9. Answering the mean, 3, costs 3 on average (DR-L1-018). Answering the median, 1, costs only 2 (DR-L1-017).

## In code

A constant is a line with no inputs, only the shift, so B-mean-squared-error can score it.

Uses: `ExpectationLinear`, `MeanSquaredError`

```java
package atlas;

/** The answer to beat: one number for every example. */
public class BestConstant {
    /** The constant with the smallest squared error: the mean. */
    public static double bestConstant(double[] y) {
        int m = y.length;
        if (m == 0) {
            throw new IllegalArgumentException("need examples");
        }
        double[][] chance = new double[1][m];
        double[][] value = new double[1][m];
        for (int i = 0; i < m; i++) {
            chance[0][i] = 1.0 / m;
            value[0][i] = y[i];
        }
        return ExpectationLinear.mean(chance, value);
    }

    /** The error of always answering c: a model with no
     *  inputs, only the shift. */
    public static double errorOfConstant(double c, double[] y) {
        double[][] noInputs = new double[y.length][0];
        return MeanSquaredError.meanSquaredError(
                new double[0], c, noInputs, y);
    }
}
```

## On the shelf

NumPy: `numpy.mean`.

## Referee

`BkBestConstant`: the mean, and the identity L(c) = Var(y) + (c − μ)² in exact fractions for many targets and constants; no constant on a grid beats the mean; under absolute error the median wins on 1, 1, 1, 9; the worked numbers.
