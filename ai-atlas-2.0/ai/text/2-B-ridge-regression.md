<!-- V3 · 2026-12-23 15:49 CST -->
# B-ridge-regression · Ridge regression

Layer 2 · level 8 · keep or derive: DERIVE

## The pressure

When two features say nearly the same thing, least squares can answer with large weights of opposite sign. The answer is there, but a small change in one label can throw it far away.

## The block

**Picture.** A long, nearly flat valley: along its floor, very different weight pairs fit about equally well. The penalty adds a round bowl centred at zero. Now the floor curves, there is one clear lowest point, and noise in the labels cannot push it far.

**Rule.** `(Xᵀ X + λ I) θ = Xᵀ y`

- `X` (m × p), `y` and `θ`: as in B-least-squares
- `λ > 0`: how strong the penalty is
- `I`: the (p × p) matrix with ones on the diagonal and zeros elsewhere

This θ makes `‖Xθ − y‖² + λ ‖θ‖²` smallest.

**Cost.** That of least squares and `p` more additions. Descent with weight decay heads to the same θ at about `2 m p` multiply-adds a step.

**Breaks when.** `λ` is tiny: the solve is about as shaky as before. `λ` is large: the weights are squeezed toward zero and miss the signal. The penalty depends on the units of each column, so put the features on a common scale first, and keep the shift out of it.

**Unlocks.** B-kernel-trick.

## Logic, Fact and Story

**Logic** Derived from B-least-squares and B-weight-decay. Setting the slope of `(‖Xθ − y‖² + λ‖θ‖²) / 2` to zero gives `Xᵀ (Xθ − y) + λθ = 0`, which is the rule. For any `d ≠ 0`, `dᵀ (XᵀX + λI) d = ‖Xd‖² + λ‖d‖² > 0`. No such d is sent to zero, so there is exactly one θ, and moving from it by d adds half that amount to the loss. This holds even when columns repeat; two equal columns get equal weights.

If the labels change by `δ`, the answer moves by `d` with `‖Xd‖² + λ‖d‖² = (Xd)·δ`. With `t = ‖Xd‖` this gives `λ‖d‖² ≤ t‖δ‖ − t² ≤ ‖δ‖² / 4`, so `‖d‖ ≤ ‖δ‖ / (2 √λ)`.

**Fact** none.

**Story** [label: documented] In 1970 Hoerl and Kennard showed that predictors far from orthogonal can leave least squares estimates badly off. Their proposal was to add small positive amounts to the diagonal of `XᵀX`: the estimates then carry a bias, yet their mean square error can be smaller. They introduced the ridge trace to show what happens. [src: src-hoerl-kennard-1970]

## In numbers

Take two rows, `X = [[1, 1], [1, 1.001]]`, so the two features are nearly equal.

With labels (2, 2), plain least squares answers (2, 0). Raise the second label by 0.01: the second weight becomes 10 (DR-L2a-057) and the first −8 (DR-L2a-058).

With `λ = 0.01` the second weight is 0.997 for the old labels (DR-L2a-059) and 1.000 for the new ones (DR-L2a-060). The same nudge now hardly moves it.

## In code

`ridgeRegression` solves the rule for the columns as given. `withShift` adds the column of ones and puts no penalty on the shift. `byDecay` walks to the answer of `ridgeRegression` by descent with weight decay, if the step is small enough.

Uses: `LeastSquares`, `MatrixAsMap`, `WeightDecay`

```java
package atlas;

/** Least squares with a penalty that keeps the knobs small. */
public class RidgeRegression {
    /** The t of (AᵀA + lambda·I)t = Aᵀy: every column of A
     *  is penalised. */
    public static double[] ridgeRegression(
            double[][] a, double[] y, double lambda) {
        double[][] at = LeastSquares.turned(a);
        double[][] m = MatrixAsMap.compose(at, a);
        for (int j = 0; j < m.length; j++) {
            m[j][j] += lambda;
        }
        return LeastSquares.solve(
                m, MatrixAsMap.matrixAsMap(at, y));
    }

    /** {w_1, ..., w_n, b}: the shift b carries no penalty. */
    public static double[] withShift(
            double[][] x, double[] y, double lambda) {
        double[][] a = LeastSquares.withOnes(x);
        double[][] at = LeastSquares.turned(a);
        double[][] m = MatrixAsMap.compose(at, a);
        for (int j = 0; j < m.length - 1; j++) {
            m[j][j] += lambda;
        }
        return LeastSquares.solve(
                m, MatrixAsMap.matrixAsMap(at, y));
    }

    /** The answer of ridgeRegression reached by descent with
     *  weight decay, starting at zero. */
    public static double[] byDecay(double[][] a, double[] y,
            double lambda, double eta, int steps) {
        double[][] at = LeastSquares.turned(a);
        double[] t = new double[a[0].length];
        for (int s = 0; s < steps; s++) {
            double[] miss = MatrixAsMap.matrixAsMap(a, t);
            for (int i = 0; i < y.length; i++) {
                miss[i] -= y[i];
            }
            double[] g = MatrixAsMap.matrixAsMap(at, miss);
            t = WeightDecay.weightDecay(t, g, eta, lambda);
        }
        return t;
    }
}
```

## On the shelf

PyTorch: `torch.linalg.solve` on `Xᵀ X + λ I`.

## Referee

`BkRidgeRegression`: the class against the penalised normal equations in exact fractions; dᵀ(XᵀX + λI)d = ‖Xd‖² + λ‖d‖² > 0, so equal columns get equal weights; a label change moves the answer at most ‖δ‖/(2√λ), a bound plain least squares breaks; the unpenalised shift follows the labels; descent with decay reaches the same answer; the worked numbers.
