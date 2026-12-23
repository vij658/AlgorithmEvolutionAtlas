<!-- V1 · 2026-12-23 16:25 CST -->
# B-newton-step · Newton step

Layer 8 · level 6 · keep or derive: DERIVE

## The pressure

Every method so far uses slopes only, so its speed depends on the shape of the bowl through κ (B-condition-number). On a bowl with bends 100 and 1, plain steps need hundreds of steps per digit; a step that knew the bends could land on the bottom at once.

## The block

**Picture.** Fit a bowl to the ground under your feet, matching its height, slope and bend. Jump straight to the bottom of that bowl, then fit again.

**Rule.**

- `x ← x − H⁻¹ ∇f(x)`: solve `H d = ∇f(x)` with the curvature matrix H (B-curvature), then step by d
- one input: `x ← x − f′(x) / f″(x)`
- on a bowl `f(x) = (x − m)ᵀ A (x − m)/2` one step lands exactly on m, whatever κ is
- near a best point with H above 0, the distance is roughly squared each step: the number of correct digits doubles

**Cost.** One curvature matrix (`n²` numbers) and one solve of an n by n system, about `n³/3` operations; for millions of knobs this is the obstacle.

**Breaks when.** H is not above 0 (a saddle or a hill: the step can go uphill, and `path1d` refuses), or the start is far away, where the fitted bowl is a poor copy and the jump can overshoot.

**Unlocks.** none yet in the tree.

## Logic, Fact and Story

**Logic** Near x, `f(x + d) ≈ f(x) + ∇f·d + dᵀ H d / 2` (B-curvature). The slope of that copy is `∇f + H d`; setting it to zero gives `H d = −∇f`, the system of B-least-squares with H in place of `AᵀA`. On a true bowl the copy is exact, so one step is enough. Near a best point x*, the error after a step is the part of f that the copy misses, which shrinks like the square of the distance: with one input, `e_{k+1} ≈ (f‴ / 2f″) e_k²`. Because the step uses H, rescaling the inputs changes nothing: κ does not appear.

**Fact** F-S2-039 (as of 2026-12-23): Ypma's 1995 history says Newton's correction method was purely algebraic, Raphson gave the repeated formula in 1690, and Simpson in 1740 first stated the general form with derivatives and used it for optimisation.

**Story** [label: independent] Newton's own method fixed polynomials by algebra, and Raphson in 1690 turned it into a repeated formula. The form with derivatives, and its use to find a best point, came from Simpson in 1740, as Ypma's 1995 history explains. [src: src-newton-raphson-1995]

## In numbers

Minimise `eˣ − 2x`, whose best point is ln 2. From 0, Newton goes to 1 (DR-L8-031), then 0.736 (DR-L8-032). The distance to ln 2 is then 0.00090 after the third step (DR-L8-033) and 0.0000004 after the fourth (DR-L8-034): each distance is about half the square of the one before. On `(100(x − 1)² + (y + 2)²)/2`, `newton` from (5, 5) lands on (1, −2) in one step.

## In code

`newtonStep` measures the slope and the curvature matrix and solves with the elimination of B-least-squares.

Uses: `Gradient`, `Curvature`, `LeastSquares`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Use the bend as well as the slope: jump to the bottom of
 *  the bowl that the two describe. */
public class NewtonStep {
    /** One step: solve H·d = g, then x - d. H and g are
     *  measured with nudge h. */
    public static double[] newtonStep(
            ToDoubleFunction<double[]> f, double[] x, double h) {
        double[] g = Gradient.gradient(f, x, h);
        double[][] bend = Curvature.curvature(f, x, h);
        double[] d = LeastSquares.solve(bend, g);
        double[] next = x.clone();
        for (int i = 0; i < x.length; i++) {
            next[i] -= d[i];
        }
        return next;
    }

    /** The given number of Newton steps from x0. */
    public static double[] newton(
            ToDoubleFunction<double[]> f, double[] x0, int steps,
            double h) {
        double[] x = x0.clone();
        for (int t = 0; t < steps; t++) {
            x = newtonStep(f, x, h);
        }
        return x;
    }

    /** One input, slope and bend given exactly as functions:
     *  x - f'(x)/f''(x), repeated; returns every x. */
    public static double[] path1d(
            java.util.function.DoubleUnaryOperator slope,
            java.util.function.DoubleUnaryOperator bend,
            double x0, int steps) {
        double[] xs = new double[steps + 1];
        xs[0] = x0;
        for (int t = 0; t < steps; t++) {
            double c = bend.applyAsDouble(xs[t]);
            if (!(c > 0)) {
                throw new IllegalArgumentException("no bowl here");
            }
            xs[t + 1] = xs[t] - slope.applyAsDouble(xs[t]) / c;
        }
        return xs;
    }
}
```

## On the shelf

PyTorch: `torch.autograd.functional.hessian` gives H and `torch.linalg.solve` solves `H d = g`; `torch.optim.LBFGS` builds an estimate of H from past slopes instead.

## Referee

none: cited
