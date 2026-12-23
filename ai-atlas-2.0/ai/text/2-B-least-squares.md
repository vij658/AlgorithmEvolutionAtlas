<!-- V2 · 2026-12-23 15:46 CST -->
# B-least-squares · Least squares with many features

Layer 2 · level 5 · keep or derive: DERIVE

## The pressure

B-closed-form-line solves one feature. With two features or ten, the best value of each knob depends on all the others, so they have to be solved together.

## The block

**Picture.** A table with several screws. Turning one changes what the others should do. At the bottom of the bowl no screw wants to turn: every slope is 0 at once, which gives one equation for each screw.

**Rule.** `(Xᵀ X) θ = Xᵀ y`

- `X` (m × p): one row per example, one column per knob, with a column of ones for the shift
- `y`: the m targets
- `θ`: the p knobs

These are the normal equations.

**Cost.** `m p²` multiply-adds to form `Xᵀ X` (A-matmul-cost) and about `p³ / 3` more to solve by elimination.

**Breaks when.** Two columns say the same thing: many θ fit equally well, and elimination finds nothing to divide by. A program can test for that. Nearly the same is worse: see B-ridge-regression.

**Unlocks.** B-overfitting-regularisation, B-ridge-regression, B-low-rank-factorisation, B-newton-step.

## Logic, Fact and Story

**Logic** Derived. Let `L(θ) = (1/m) ‖Xθ − y‖²` and `r = Xθ − y`. Move θ by d:

`L(θ + d) = L(θ) + (2/m) r·(Xd) + (1/m) ‖Xd‖²`

The middle term equals `(2/m) (Xᵀ r)·d`, so the gradient is `(2/m) Xᵀ r` (A-gradient). Setting it to 0 gives the normal equations. There only the last term is left, and it is never negative: no move can lower the error, so this is the bottom and not just a flat spot. With one feature it is the closed-form line.

**Fact** none.

**Story** [label: independent] Legendre printed the method first, in 1805, in a work on the paths of comets. Gauss later said he had used it since 1795, which rests on his word alone and started a quarrel over who was first. [src: src-legendre-1805, src-pulskamp-gauss]

## In numbers

Four rows with two features, `(x1, x2)` = (0,0), (1,0), (0,1), (1,1), and targets 1, 3, 4, 7. The first normal equation reads `2 w1 + w2 + 2 b = 10`; its left side at the answer is 10 (DR-L2a-045). The answer is `w1 = 2.5` (DR-L2a-041), `w2 = 3.5` (DR-L2a-042) and `b = 0.75` (DR-L2a-043). The error left is 0.0625 (DR-L2a-044): the four points do not lie on one plane.

## In code

`leastSquares` forms the equations and `solve` eliminates; `largestSlope` checks that the slopes are near 0 at the answer.

Uses: `MatrixAsMap`, `Gradient`, `MeanSquaredError`

```java
package atlas;

import java.util.Arrays;

/** Many features: the knobs where every slope is zero. */
public class LeastSquares {
    /** The rows of x with a column of ones after them. */
    public static double[][] withOnes(double[][] x) {
        int m = x.length, n = x[0].length;
        double[][] a = new double[m][n + 1];
        for (int i = 0; i < m; i++) {
            System.arraycopy(x[i], 0, a[i], 0, n);
            a[i][n] = 1;
        }
        return a;
    }

    /** Rows become columns. */
    public static double[][] turned(double[][] a) {
        double[][] t = new double[a[0].length][a.length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[0].length; j++) {
                t[j][i] = a[i][j];
            }
        }
        return t;
    }

    /** Solve a·t = c by elimination, dividing each time by the
     *  largest entry left in the column. */
    public static double[] solve(double[][] a, double[] c) {
        int n = c.length;
        double[][] w = new double[n][];
        double big = 0;
        for (int i = 0; i < n; i++) {
            w[i] = Arrays.copyOf(a[i], n + 1);
            w[i][n] = c[i];
            for (int j = 0; j < n; j++) {
                big = Math.max(big, Math.abs(a[i][j]));
            }
        }
        for (int k = 0; k < n; k++) {
            int p = k;
            for (int i = k + 1; i < n; i++) {
                if (Math.abs(w[i][k]) > Math.abs(w[p][k])) {
                    p = i;
                }
            }
            if (Math.abs(w[p][k]) <= 1e-12 * big) {
                throw new IllegalArgumentException(
                        "columns are not independent");
            }
            double[] held = w[p];
            w[p] = w[k];
            w[k] = held;
            for (int i = k + 1; i < n; i++) {
                double f = w[i][k] / w[k][k];
                for (int j = k; j <= n; j++) {
                    w[i][j] -= f * w[k][j];
                }
            }
        }
        double[] t = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double rest = w[i][n];
            for (int j = i + 1; j < n; j++) {
                rest -= w[i][j] * t[j];
            }
            t[i] = rest / w[i][i];
        }
        return t;
    }

    /** {w_1, ..., w_n, b} of least squared error: the answer
     *  of (AᵀA)t = Aᵀy, where A is x with ones. */
    public static double[] leastSquares(
            double[][] x, double[] y) {
        double[][] a = withOnes(x);
        double[][] at = turned(a);
        return solve(MatrixAsMap.compose(at, a),
                MatrixAsMap.matrixAsMap(at, y));
    }

    /** The largest slope of the mean squared error at the
     *  knobs {w, b}: near 0 at the answer. */
    public static double largestSlope(
            double[][] x, double[] y, double[] knobs) {
        int n = x[0].length;
        double[] g = Gradient.gradient(
                k -> MeanSquaredError.meanSquaredError(
                        Arrays.copyOf(k, n), k[n], x, y),
                knobs, 1e-4);
        double big = 0;
        for (double v : g) {
            big = Math.max(big, Math.abs(v));
        }
        return big;
    }
}
```

## On the shelf

PyTorch: `torch.linalg.lstsq`.

## Referee

`BkLeastSquares`: the class against the normal equations solved in exact fractions, within a bound set by the condition number; every slope exactly 0 at the answer; the Logic's expansion in whole numbers, so no move lowers the error; one feature gives the closed-form line; two equal columns are refused; m p² multiply-adds; the worked numbers.
