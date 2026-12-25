<!-- V3 · 2026-12-24 20:28 CST -->
# B-feature-maps · New features let a line bend

Layer 3 · level 7 · keep or derive: DERIVE

## The pressure

XOR wants 0 at (0, 0) and (1, 1), and 1 at (0, 1) and (1, 0). No straight line gets all four, and stacking linear layers gives one line again (B-linear-layer). The best straight fit says 0.5 everywhere, with squared error 0.25 (DR-L3a-025).

## The block

**Picture.** Dots on a table that no straight stroke can separate. Lift each dot by a height worked out from where it lies, and a flat sheet can pass between them.

**Rule.** `ŷ = w·φ(x) + b`

- `φ(x)`: new features computed from x, such as `(x1, x2, x1·x2)` or every product up to degree k
- `w`, `b`: knobs of a linear model on `φ(x)`

The model is still a line in its knobs, so every way of fitting a line still works. In x it bends.

**Cost.** All products of d inputs up to degree k make `C(d + k, k) − 1` features, and the work of fitting and predicting grows with that count.

**Breaks when.** There are about as many knobs as independent training rows: training error can be zero while new points are badly missed. A program can compare the count of features plus one with the rows; choose the degree on validation rows (B-overfitting-regularisation). Also when columns repeat one another: for an input that is only 0 or 1, `x² = x`, and least squares then has no single answer.

**Unlocks.** B-inductive-bias, B-kernel-trick.

## Logic, Fact and Story

**Logic** Derived from B-linear-model: `φ(x)` is just another list of inputs, so all that holds for a line holds for it. For XOR take `φ = (x1, x2, x1·x2)`, four knobs for four points. The point (0,0) gives `b = 0`, (1,0) gives `w1 = 1`, (0,1) gives `w2 = 1`. Then (1,1) needs `w1 + w2 + w3 + b = 0`, so `w3 = −2`. A circle works the same way: `x1² + x2² <= r²` is a straight cut in the squared features. The catch: the features must be chosen before fitting, and their number explodes with d and k.

**Fact** none.

**Story** [label: documented] In a 1964 report Thomas Cover counted how many labellings of a set of points a hyperplane can split. He carried the count to quadric and polynomial surfaces by mapping the points into a feature space where such a surface is linear in its coefficients. [src: src-cover-1964]

## In numbers

- With `(w1, w2, w3, b) = (1, 1, −2, 0)` the squared error on the four XOR points is 0 (DR-L3a-024), against 0.25 without the product (DR-L3a-025).
- Two inputs up to degree 2 give 5 features (DR-L3a-026). A hundred inputs up to degree 3 give 176850 (DR-L3a-027).

## In code

`featureMaps` lists all products up to a degree; `crosses` adds only the products of two different inputs, leaving out squares, which just repeat an input that is 0 or 1. `fit` is least squares on lifted rows, `predict` is the line on them, and `bestDegree` picks the degree on validation rows.

Uses: `LeastSquares`, `LinearModel`, `OverfittingRegularisation`

```java
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** New inputs made from old ones: the model stays a line in
 *  its knobs and bends in x. */
public class FeatureMaps {

    /** Every product of the inputs up to the degree, lowest
     *  degree first: x1, x2, x1·x1, x1·x2, x2·x2, ... */
    public static double[] featureMaps(double[] x, int degree) {
        List<Double> out = new ArrayList<>();
        for (int d = 1; d <= degree; d++) {
            products(x, 0, d, 1, out);
        }
        double[] phi = new double[out.size()];
        for (int i = 0; i < phi.length; i++) {
            phi[i] = out.get(i);
        }
        return phi;
    }

    /** How many features that is: C(d + k, k) - 1. */
    public static long count(int d, int degree) {
        long c = 1;
        for (int i = 1; i <= degree; i++) {
            c = c * (d + i) / i;
        }
        return c - 1;
    }

    /** The inputs, then the product of every two different
     *  ones: enough for inputs that are only 0 or 1. */
    public static double[] crosses(double[] x) {
        int n = x.length;
        double[] phi = Arrays.copyOf(x, n + n * (n - 1) / 2);
        int k = n;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                phi[k++] = x[i] * x[j];
            }
        }
        return phi;
    }

    /** featureMaps of every row. */
    public static double[][] lift(double[][] x, int degree) {
        double[][] out = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            out[i] = featureMaps(x[i], degree);
        }
        return out;
    }

    /** {w..., b}: least squares on rows that are lifted
     *  already. */
    public static double[] fit(double[][] lifted, double[] y) {
        return LeastSquares.leastSquares(lifted, y);
    }

    /** What the knobs {w..., b} say for one lifted row. */
    public static double predict(double[] knobs, double[] phi) {
        double[] w = Arrays.copyOf(knobs, phi.length);
        return LinearModel.linearModel(w, knobs[phi.length], phi);
    }

    /** The degree, 1 to deepest, with the smallest error on
     *  the validation rows. */
    public static int bestDegree(double[][] x, double[] y,
            int deepest, int[] train, int[] validation) {
        double[][] e = OverfittingRegularisation.errors(
                lift(x, deepest), y, train, validation);
        int best = 1;
        double least = Double.POSITIVE_INFINITY;
        for (int d = 1; d <= deepest; d++) {
            long columns = count(x[0].length, d);
            if (columns > e.length) {
                break;
            }
            double held = e[(int) columns - 1][1];
            if (held < least) {
                least = held;
                best = d;
            }
        }
        return best;
    }

    private static void products(double[] x, int from,
            int left, double soFar, List<Double> out) {
        if (left == 0) {
            out.add(soFar);
            return;
        }
        for (int i = from; i < x.length; i++) {
            products(x, i, left - 1, soFar * x[i], out);
        }
    }
}
```

## On the shelf

PyTorch: `torch.stack` of powers and products as new input columns.

## Referee

`BkFeatureMaps`: own list of every product, least squares in exact fractions.
