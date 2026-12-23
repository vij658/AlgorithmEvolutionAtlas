<!-- V3 · 2026-12-23 16:09 CST -->
# B-boosting · Gradient boosting

Layer 3 · level 3 · keep or derive: DERIVE

## The pressure

A tree with one question gives only two answers. On the four points `x = 1, 2, 3, 4` with `y = 2, 3, 5, 6`, the best such tree still has a mean squared error of 0.25 (DR-L3a-018). One deep tree can copy every row, but then its answers jump with the sample. So keep each tree small and use many.

## The block

**Picture.** A first guess, then a line of correctors. Each one looks only at what is still wrong, makes one rough fix, and passes the work on. Many rough fixes add up to a fine shape.

**Rule.** `F_m(x) = F_(m−1)(x) + η·h_m(x)`

- `F_0(x)`: the mean of y, the first guess
- `r_i = y_i − F_(m−1)(x_i)`: what is still wrong on row i
- `h_m`: a small tree fitted to r; a leaf answers with the mean r of its rows
- `η`: the step, between 0 and 1; `M`: the number of trees

**Cost.** M small trees to grow, one after another. One answer takes M trees of a few questions each.

**Breaks when.** Validation error turns up while training error keeps falling: M is too large. Beyond the largest x every tree answers as at its edge, so the sum is flat: a program can compare the two answers. A sum of one-question trees is a sum of one-feature effects, so `f(0,0) + f(1,1) = f(0,1) + f(1,0)`, which XOR breaks.

**Unlocks.** none.

## Logic, Fact and Story

**Logic** Derived from B-decision-tree, B-mean-squared-error and A-gradient. Treat the guesses `F(x_i)` as n numbers to turn. The loss `½·Σ (F_i − y_i)²` has slope `F_i − y_i` in `F_i`, so downhill is `y_i − F_i`, the residual. Setting each guess to `y_i` would end the walk at once and answer nothing new. So each step goes through a tree, which gives one number to all rows of a leaf; in squared error the best number is their mean. Adding η times that tree changes the sum of squared residuals by `−(2η − η²)·Σ h_i²`, which is never positive when `0 < η < 2`: training error cannot rise. Another loss changes the residual, and may call for another number in each leaf.

**Fact** none.

**Story** [label: documented] In 2001 Friedman recast boosting as steepest descent in the space of functions: each stage fits the slope of whichever loss is chosen, with squared error, absolute error and Huber loss among his cases. [src: src-friedman-2001]

## In numbers

Stumps with `η = 0.5` on the four points:

- `F_0` is 4 for every x: error 2.5 (DR-L3a-013).
- Residuals are −2, −1, 1, 2. The best cut is `x <= 2.5`, with leaves −1.5 and 1.5, so `F_1(1) = 3.25` (DR-L3a-014) and the error is 0.81 (DR-L3a-015).
- The second stump cuts at the same place: 0.39 (DR-L3a-016).
- The third, where two cuts tie and `x <= 1.5` is taken: 0.199 (DR-L3a-017), below the 0.25 no single stump can beat.
- At `x = 10` the model still says 5.27, as at `x = 4` (DR-L3a-019).

## In code

`boosting` is the loop, `residuals` takes the slope with A-gradient, `regressionTree` is the grower of B-decision-tree with squared error in place of entropy, and `errors` lists the training error after each tree.

Uses: `DecisionTree`, `Gradient`, `MeanSquaredError`

```java
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Small trees added one by one, each fitted to what the ones
 *  before it still get wrong. */
public class Boosting {

    /** A first guess, then trees, each shrunk by rate. */
    public static class Model {
        public double start;
        public double rate;
        public final List<DecisionTree.Node> trees =
                new ArrayList<>();
    }

    /** Gradient boosting for squared error. */
    public static Model boosting(double[][] x, double[] y,
            int stages, int depth, double rate) {
        Model m = new Model();
        m.rate = rate;
        m.start = mean(y, DecisionTree.all(y.length));
        double[] guess = new double[y.length];
        Arrays.fill(guess, m.start);
        for (int s = 0; s < stages; s++) {
            double[] left = residuals(guess, y);
            DecisionTree.Node tree =
                    regressionTree(x, left, depth);
            m.trees.add(tree);
            for (int i = 0; i < y.length; i++) {
                guess[i] += rate
                        * DecisionTree.predict(tree, x[i]);
            }
        }
        return m;
    }

    /** Minus the slope of (guess - y)²/2 at each row's guess:
     *  y - guess, what is still wrong. For a squared loss any
     *  nudge measures the slope exactly, up to rounding. */
    public static double[] residuals(
            double[] guess, double[] y) {
        double[] left = new double[y.length];
        for (int i = 0; i < y.length; i++) {
            double target = y[i];
            left[i] = -Gradient.gradient(
                    g -> (g[0] - target) * (g[0] - target) / 2,
                    new double[] {guess[i]}, 0.5)[0];
        }
        return left;
    }

    /** A tree for numbers: a leaf answers with the mean of
     *  its rows, a question cuts the squared error most. */
    public static DecisionTree.Node regressionTree(
            double[][] x, double[] t, int depth) {
        return DecisionTree.grow(x, DecisionTree.all(t.length),
                depth, rows -> spread(t, rows),
                rows -> mean(t, rows),
                DecisionTree.every(x[0].length));
    }

    /** The first guess plus every tree, shrunk. */
    public static double predict(Model m, double[] x) {
        double out = m.start;
        for (DecisionTree.Node tree : m.trees) {
            out += m.rate * DecisionTree.predict(tree, x);
        }
        return out;
    }

    /** Mean squared error on the rows after 0, 1, ... all
     *  the trees. */
    public static double[] errors(
            Model m, double[][] x, double[] y) {
        double[][] guess = new double[y.length][1];
        for (double[] g : guess) {
            g[0] = m.start;
        }
        double[] out = new double[m.trees.size() + 1];
        for (int s = 0; s <= m.trees.size(); s++) {
            out[s] = MeanSquaredError.meanSquaredError(
                    new double[] {1}, 0, guess, y);
            if (s < m.trees.size()) {
                for (int i = 0; i < y.length; i++) {
                    guess[i][0] += m.rate * DecisionTree
                            .predict(m.trees.get(s), x[i]);
                }
            }
        }
        return out;
    }

    private static double mean(double[] t, int[] rows) {
        double sum = 0;
        for (int r : rows) {
            sum += t[r];
        }
        return sum / rows.length;
    }

    /** The mean squared error of the rows round their mean:
     *  the impurity a question should lower. */
    private static double spread(double[] t, int[] rows) {
        double[] value = new double[rows.length];
        for (int i = 0; i < rows.length; i++) {
            value[i] = t[rows[i]];
        }
        return MeanSquaredError.meanSquaredError(
                new double[0], mean(t, rows),
                new double[rows.length][0], value);
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkBoosting`: in exact fractions, each tree is a best greedy fit to the residuals (where they are all equal, rounding may add a question that changes nothing); predictions agree; error never rises for η in (0, 2), rises at 2.5; flat beyond the data; one-question trees add up; on pure noise more trees do worse; the worked numbers.
