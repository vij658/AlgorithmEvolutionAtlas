<!-- V2 · 2026-12-23 15:42 CST -->
# B-feature-scaling · Put features on one scale

Layer 2 · level 3 · keep or derive: DERIVE

## The pressure

One feature is a floor area in the hundreds, another counts rooms, 1 or 2. Gradient descent has one step size for both: small enough for the first, it is hopeless for the second.

## The block

**Picture.** A canyon with a steep wall and an almost flat floor. A step short enough for the wall barely moves you along the floor, and you zig-zag. Stretch the map until the canyon is a round bowl and one straight step reaches the bottom.

**Rule.** `z_j = (x_j − μ_j) / σ_j`

- `x_j`: feature j of one row
- `μ_j`, `σ_j`: mean and standard deviation of column j, taken from the training rows only
- `z_j`: the scaled feature, fed to the model instead

**Cost.** One pass for the two numbers of each column, one more to apply them: `O(m n)` for m rows and n columns.

**Breaks when.** A column never changes, so `σ = 0` and there is nothing to divide by. Or two columns move together (correlation near ±1): dividing cannot undo the slant. Both can be computed.

**Unlocks.** B-batch-norm, B-principal-components.

## Logic, Fact and Story

**Logic** For `L = (1/m) Σ (w·x + b − y)²` the curvature along `w_j` is `2 E[x_j²]`; between `w_j` and `b` it is `2 E[x_j]`, and between `w_j` and `w_k` it is `2 E[x_j x_k]`. B-curvature says each step must stay under `2/c`, so the steepest direction sets the step and the flattest one crawls. Subtracting the mean makes `E[x_j] = 0`: weight and shift no longer pull on each other, and `c` drops to twice the variance. Dividing by `σ_j` makes every variance 1 (A-expectation-linear), so every curvature is 2. If the columns are also uncorrelated, one step of 0.5 lands on the bottom.

**Fact** none.

**Story** [label: documented] In 1990 LeCun, Kanter and Solla showed for a linear unit that inputs with a mean other than zero create one very large curvature that slows gradient descent, and that subtracting the means removes it. [src: src-lecun-kanter-solla-1990]

## In numbers

Four rows: areas 100, 200, 100, 200 and rooms 1, 1, 2, 2.

- **Raw.** The curvatures are 50000 (DR-L2a-019) and 5 (DR-L2a-020). The step must stay under 0.00004 (DR-L2a-026).
- **Centred.** 5000 (DR-L2a-023) and 0.5 (DR-L2a-024). With a step of 0.0002, right for the steep weight, the flat weight still has 90% of its way to go after 1000 steps (DR-L2a-025).
- **Scaled**, dividing by the deviations 50 (DR-L2a-021) and 0.5 (DR-L2a-022): both curvatures are 2 (DR-L2a-027), and one step of 0.5 lands on the answer.

## In code

`fit` learns the two numbers per column, `featureScaling` applies them, and `unscale` turns knobs learned on scaled features back into raw ones.

Uses: `ExpectationLinear`

```java
package atlas;

import java.util.Arrays;

/** Put every feature on one scale before walking downhill. */
public class FeatureScaling {
    /** {means, deviations}, one of each per column. A column
     *  that never changes gets deviation 1. */
    public static double[][] fit(double[][] x) {
        int m = x.length, n = x[0].length;
        double[] mean = new double[n];
        double[] dev = new double[n];
        double[][] chance = new double[1][m];
        Arrays.fill(chance[0], 1.0 / m);
        for (int j = 0; j < n; j++) {
            double[][] value = new double[1][m];
            boolean flat = true;
            for (int i = 0; i < m; i++) {
                value[0][i] = x[i][j];
                flat &= x[i][j] == x[0][j];
            }
            mean[j] = ExpectationLinear.mean(chance, value);
            double[][] square = new double[1][m];
            for (int i = 0; i < m; i++) {
                double gap = x[i][j] - mean[j];
                square[0][i] = gap * gap;
            }
            double var = ExpectationLinear.mean(chance, square);
            dev[j] = flat ? 1 : Math.sqrt(var);
        }
        return new double[][] {mean, dev};
    }

    /** z = (x - mean) / deviation, column by column. */
    public static double[][] featureScaling(
            double[][] x, double[][] fitted) {
        double[][] z = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            z[i] = new double[x[i].length];
            for (int j = 0; j < x[i].length; j++) {
                double gap = x[i][j] - fitted[0][j];
                z[i][j] = gap / fitted[1][j];
            }
        }
        return z;
    }

    /** The curvature of squared error along each weight: twice
     *  the average of the squared feature. */
    public static double[] curvatures(double[][] x) {
        int m = x.length, n = x[0].length;
        double[][] chance = new double[1][m];
        Arrays.fill(chance[0], 1.0 / m);
        double[] c = new double[n];
        for (int j = 0; j < n; j++) {
            double[][] square = new double[1][m];
            for (int i = 0; i < m; i++) {
                square[0][i] = x[i][j] * x[i][j];
            }
            c[j] = 2 * ExpectationLinear.mean(chance, square);
        }
        return c;
    }

    /** Knobs {w, b} learned on scaled features, rewritten so
     *  that they act on the raw ones. */
    public static double[] unscale(
            double[] knobs, double[][] fitted) {
        int n = fitted[0].length;
        double[] raw = new double[n + 1];
        raw[n] = knobs[n];
        for (int j = 0; j < n; j++) {
            raw[j] = knobs[j] / fitted[1][j];
            raw[n] -= raw[j] * fitted[0][j];
        }
        return raw;
    }
}
```

## On the shelf

NumPy: `numpy.mean` and `numpy.std`, taken column by column.

## Referee

`BkFeatureScaling`: means and deviations against exact whole-number sums; scaled columns have mean 0 and variance 1; the loss's own second differences give every curvature of the Logic; the worked numbers, with real descent: a raw step of 0.00004 runs away, 90% left on centred data, one step of 0.5 lands; columns that move together keep their slant.
