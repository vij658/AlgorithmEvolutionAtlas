<!-- V1 · 2026-12-23 16:23 CST -->
# B-condition-number · The condition number

Layer 8 · level 4 · keep or derive: DERIVE

## The pressure

B-smoothness-convergence gives a rate `1 − m/L`, but only the ratio matters. A valley with bends 100 across and 1 along needs 229 steps per digit of accuracy (DR-L8-013); make the ratio 10000 and it needs over 23000 (DR-L8-014).

## The block

**Picture.** A long, narrow gutter. The steep sides force a small step; the flat floor needs a long walk. The gutter's shape, not its size, sets how many steps the walk takes.

**Rule.**

- `κ = L / m`: the largest bend of the curvature matrix H over the smallest, both measured along H's own directions (its eigenvalues)
- plain descent with step 1/L keeps `1 − 1/κ` of the error each step, so one more digit costs `ln 10 / −ln(1 − 1/κ) ≈ κ ln 10` steps
- for a symmetric 2 by 2 matrix `[[p, q], [q, r]]` the two bends are `(p + r)/2 ± √(((p − r)/2)² + q²)`

**Cost.** The bends of an n by n matrix by Jacobi turns: about `n³` operations a sweep, a few sweeps.

**Breaks when.** The smallest bend is 0 or negative: κ is then infinite or meaningless and `conditionNumber` refuses. Also when H changes along the path, so the κ measured at one point says little about the rest.

**Unlocks.** none yet in the tree.

## Logic, Fact and Story

**Logic** Along each own direction of H the bowl is a one-input parabola with its own bend e. One step of 1/L multiplies that part of the error by `1 − e/L`, so the gentlest direction, `e = m`, is the slowest. Put the rate into B-smoothness-convergence with `m/L = 1/κ`. Scaling all of f by a number leaves κ unchanged, which is why it measures shape. Rescaling the inputs changes κ: that is the idea behind B-feature-scaling.

**Fact** F-S2-037 (as of 2026-12-23): Higham traced the term condition number to Turing's 1948 paper on rounding errors, which defined two such numbers; von Neumann and Goldstine had used the ratio of extreme eigenvalues in 1947.

**Story** [label: independent] The ratio came from rounding errors before it came to optimisation. Von Neumann and Goldstine used the ratio of the extreme eigenvalues in 1947, and Turing named it a condition number a year later, as Higham traced in 2019. [src: src-higham-condition-2019]

## In numbers

The matrix `[[2, 1], [1, 2]]` has bends 3 and 1, so `κ = 3` (DR-L8-012). The bowl `(100x² + y²)/2` measures `κ = 100` from its curvature, and each digit then costs about 229 steps (DR-L8-013).

## In code

`bends` finds the eigenvalues of a symmetric matrix by turning one pair at a time; `stepsPerDigit` reuses the rate of B-smoothness-convergence.

Uses: `Curvature`, `SmoothnessConvergence`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** The steepest bend over the gentlest: how slowly plain
 *  descent crawls along a narrow valley. */
public class ConditionNumber {
    /** The bends of a symmetric matrix along its own directions
     *  (its eigenvalues), by Jacobi turns: each turn clears one
     *  off-diagonal pair, until all are below tol. */
    public static double[] bends(double[][] h, double tol) {
        int n = h.length;
        double[][] a = new double[n][];
        for (int i = 0; i < n; i++) {
            a[i] = h[i].clone();
        }
        for (int sweep = 0; sweep < 100; sweep++) {
            double off = 0;
            for (int p = 0; p < n; p++) {
                for (int q = p + 1; q < n; q++) {
                    off = Math.max(off, Math.abs(a[p][q]));
                }
            }
            if (off <= tol) {
                break;
            }
            for (int p = 0; p < n; p++) {
                for (int q = p + 1; q < n; q++) {
                    if (a[p][q] == 0) {
                        continue;
                    }
                    double theta = (a[q][q] - a[p][p]) / (2 * a[p][q]);
                    double t = Math.signum(theta)
                            / (Math.abs(theta)
                            + Math.sqrt(theta * theta + 1));
                    if (theta == 0) {
                        t = 1;
                    }
                    double c = 1 / Math.sqrt(t * t + 1), s = t * c;
                    for (int k = 0; k < n; k++) {
                        double akp = a[k][p], akq = a[k][q];
                        a[k][p] = c * akp - s * akq;
                        a[k][q] = s * akp + c * akq;
                    }
                    for (int k = 0; k < n; k++) {
                        double apk = a[p][k], aqk = a[q][k];
                        a[p][k] = c * apk - s * aqk;
                        a[q][k] = s * apk + c * aqk;
                    }
                }
            }
        }
        double[] e = new double[n];
        for (int i = 0; i < n; i++) {
            e[i] = a[i][i];
        }
        java.util.Arrays.sort(e);
        return e;
    }

    /** kappa = largest bend / smallest bend of a symmetric
     *  matrix whose bends are all above 0. */
    public static double conditionNumber(double[][] h) {
        double[] e = bends(h, 1e-13);
        if (!(e[0] > 0)) {
            throw new IllegalArgumentException("not a bowl");
        }
        return e[e.length - 1] / e[0];
    }

    /** kappa of f at x, from the measured curvature matrix. */
    public static double ofFunction(
            ToDoubleFunction<double[]> f, double[] x, double h) {
        return conditionNumber(Curvature.curvature(f, x, h));
    }

    /** Steps of size 1/L for one more correct digit of the
     *  error: ln 10 / -ln(1 - 1/kappa), about kappa·ln 10. */
    public static double stepsPerDigit(double kappa) {
        return Math.log(10) / -Math.log(
                SmoothnessConvergence.shrink(1, kappa));
    }
}
```

## On the shelf

PyTorch: `torch.linalg.cond`, which by default divides the largest singular value by the smallest; for a symmetric matrix with positive bends that is κ.

## Referee

none: cited
