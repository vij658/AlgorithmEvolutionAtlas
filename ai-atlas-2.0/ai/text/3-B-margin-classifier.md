<!-- V4 · 2026-12-23 15:52 CST -->
# B-margin-classifier · The widest margin classifier

Layer 3 · level 8 · keep or derive: DERIVE

## The pressure

When a straight line can separate two groups, usually many lines can. Some pass very close to a row, so a slightly different new row can land on the wrong side.

## The block

**Picture.** A road between two villages. Many straight roads keep them apart; build the widest one. Only the houses on its edges decide where it runs.

**Rule.** minimise `(λ/2)·‖w‖² + (1/n)·Σ_i max(0, 1 − y_i·(w·x_i + b))`

- `x_i`: row i; `y_i`: its class, −1 or +1
- `w`, `b`: the line `w·x + b = 0`, which answers +1 where `w·x + b > 0`
- `λ > 0`: how strong the pull toward short w is

When the classes can be separated and λ is small enough, the answer is the line of widest margin: the margin is `1/‖w‖` and every row has `y_i·(w·x_i + b) >= 1`.

**Cost.** Each step reads all n rows of d numbers, about `n·d` multiply-adds, and the walk takes many steps.

**Breaks when.** No straight line separates the classes. The walk then settles on a compromise with some rows on the wrong side, and on XOR the best w is all zeros, so there is no line at all. A program can test whether the smallest `y·(w·x + b)` of the answer is 0 or less. A large λ shrinks w so far that rows fall inside the margin. Distances depend on units, so scale the features first.

**Unlocks.** none.

## Logic, Fact and Story

**Logic** Derived from B-linear-model, A-dot-product and B-weight-decay. Moving a point by t along `w/‖w‖` changes its score by `t·‖w‖`, so its distance to the line is `|w·x + b| / ‖w‖`; with the class as sign it is `y·(w·x + b) / ‖w‖`. Multiplying w and b by one positive number leaves the line alone, so pick it to make the nearest rows score exactly 1. The margin is then `1/‖w‖`: widest means shortest w. The hinge term charges the rows inside the road, and the pull is weight decay. One step is `w ← (1 − η·λ)·w + η·(1/n)·Σ y_i·x_i` and `b ← b + η·(1/n)·Σ y_i`, both sums over the rows with `y·(w·x + b) < 1`.

**Fact** none.

**Story** [label: documented] In 1992 Boser, Guyon and Vapnik gave a training algorithm that picks the boundary with the largest margin, writing the answer as a weighted sum of the patterns nearest to it. In 1995 Cortes and Vapnik extended the method to data that cannot be separated. [src: src-boser-1992, src-svm-1995]

## In numbers

Noes at (0,0), (1,0), (0,1); yeses at (2,2), (3,3), (3,2).

- The line `x1 + x2 = 3.5` separates them with margin 0.354 (DR-L3a-033).
- The line `x1 + x2 = 2.5` has margin 1.061 (DR-L3a-034), halfway between the noes' edge `x1 + x2 = 1` and the nearest yes on `x1 + x2 = 4`.
- Written as `w = (2/3, 2/3)` and `b = −5/3`, its margin is `1/‖w‖ = 1.061` (DR-L3a-035) and the yes at (2,2) scores exactly 1 (DR-L3a-036).

The rows (1,0), (0,1) and (2,2) hold the line. The other three could move a little without moving it.

## In code

`marginClassifier` walks down the hinge loss with weight decay and a shrinking step; `margin` gives the nearest row's distance from a line, negative if a row is on the wrong side, and `loss` is what the walk makes small.

Uses: `LinearModel`, `DotProduct`, `WeightDecay`

```java
package atlas;

import java.util.Arrays;

/** Of the lines that separate two classes, take the one
 *  farthest from the nearest rows. */
public class MarginClassifier {

    /** The smallest y·(w·x + b) / ‖w‖ over the rows, y being
     *  -1 or +1. Negative: some row is on the wrong side. */
    public static double margin(double[][] x, int[] y,
            double[] w, double b) {
        double length = DotProduct.norm(w);
        if (length == 0) {
            throw new IllegalArgumentException("no line: w = 0");
        }
        double least = Double.POSITIVE_INFINITY;
        for (int i = 0; i < y.length; i++) {
            double score = LinearModel.linearModel(w, b, x[i]);
            least = Math.min(least, y[i] * score / length);
        }
        return least;
    }

    /** {w_1, ..., w_n, b} after walking down the mean hinge
     *  loss plus lambda·‖w‖²/2 with steps 1/(1 + lambda·t).
     *  The shift b carries no penalty. */
    public static double[] marginClassifier(double[][] x,
            int[] y, double lambda, int steps) {
        int n = x[0].length;
        double[] w = new double[n];
        double b = 0;
        for (int t = 1; t <= steps; t++) {
            double eta = 1 / (1 + lambda * t);
            double[] g = new double[n];
            double shift = 0;
            for (int i = 0; i < y.length; i++) {
                double score =
                        LinearModel.linearModel(w, b, x[i]);
                if (y[i] * score < 1) {
                    for (int j = 0; j < n; j++) {
                        g[j] -= y[i] * x[i][j] / y.length;
                    }
                    shift -= (double) y[i] / y.length;
                }
            }
            w = WeightDecay.weightDecay(w, g, eta, lambda);
            b -= eta * shift;
        }
        double[] out = Arrays.copyOf(w, n + 1);
        out[n] = b;
        return out;
    }

    /** The mean hinge loss plus lambda·‖w‖²/2 at {w..., b}:
     *  what the walk makes small. */
    public static double loss(double[][] x, int[] y,
            double[] knobs, double lambda) {
        int n = knobs.length - 1;
        double[] w = Arrays.copyOf(knobs, n);
        double hinge = 0;
        for (int i = 0; i < y.length; i++) {
            double score =
                    LinearModel.linearModel(w, knobs[n], x[i]);
            hinge += Math.max(0, 1 - y[i] * score) / y.length;
        }
        double length = DotProduct.norm(w);
        return hinge + lambda * length * length / 2;
    }
}
```

## On the shelf

PyTorch: `torch.nn.MultiMarginLoss`, with `weight_decay` in `torch.optim` for the pull.

## Referee

none: cited
