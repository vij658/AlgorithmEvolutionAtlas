<!-- V1 · 2026-12-23 16:20 CST -->
# B-convex-function · Convex functions

Layer 8 · level 2 · keep or derive: KEEP

## The pressure

Gradient descent stops where the slope is zero (B-gradient-descent), but a zero slope can sit at the top of a hump or on a shelf between two dips. On `x⁴ − 2x²` the curvature at 0 is −4 (DR-L8-003): that flat point is a hill, and the two valleys either side are only found by luck of the start.

## The block

**Picture.** A bowl with no dents. Lay a ruler against it anywhere as a tangent: the whole bowl stays on or above the ruler. Stretch a string between any two points of the bowl: the string never dips below it.

**Rule.**

- tangent test: `f(y) ≥ f(x) + ∇f(x)·(y − x)` for all x and y
- chord test: `f(t x + (1 − t) y) ≤ t f(x) + (1 − t) f(y)` for every t in [0, 1]
- curvature test: the curvature matrix H (B-curvature) has no negative direction anywhere; with one input, `f″(x) ≥ 0`
- the payoff: where `∇f(x*) = 0`, the tangent is flat, so `f(y) ≥ f(x*)` for every y: a zero slope is a best point

**Cost.** Each tangent test is one slope (`2n` calls of f) and one call; a proof needs every pair, a program can only sample pairs.

**Breaks when.** Some pair has a negative tangent gap, or some point a negative curvature; `convexFunction` returns false as soon as it finds one.

**Unlocks.** B-smoothness-convergence, B-lagrange-multipliers, B-projected-gradient.

## Logic, Fact and Story

**Logic** Put `y = x*` into the tangent test the other way round: if the slope at x* is zero, the right side is just `f(x*)`, so no point is lower. Sums of convex functions are convex, and so is a convex function of a straight-line map, which is why squared error of a linear model (B-mean-squared-error) is a bowl and a deep network's loss is not. The three tests agree for smooth functions: the curvature test makes the tangent gap the integral of a non-negative bend.

**Fact** F-S2-034 (as of 2026-12-23): Jensen proved in 1906, in Acta Mathematica, an inequality for convex functions that holds many classical inequalities as special cases.

**Story** [label: independent] Jensen showed in 1906 that one simple averaging inequality for convex functions covers a whole family of older ones. Who first named convexity is not in the source read, so that origin stays unknown. [src: src-mactutor-jensen]

## In numbers

For `x²`, the tangent at 1 read at 3 lies 4 below the curve (DR-L8-001), which is `(3 − 1)²`. Halfway between 0 and 2 the chord sits 1 above the curve (DR-L8-002). For `x⁴ − 2x²` the curvature at 0 is −4 (DR-L8-003), and `convexFunction` on the points −1, 0, 1 returns false.

## In code

`tangentGap` and `chordGap` are the two tests; `lowestBend` is the curvature test on sample points.

Uses: `Gradient`, `Curvature`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** A bowl with no dents: it lies above every tangent. */
public class ConvexFunction {
    /** f(y) minus the tangent at x, read at y:
     *  f(y) - f(x) - g(x)·(y - x). Never below 0 when f is
     *  convex. */
    public static double tangentGap(
            ToDoubleFunction<double[]> f, double[] x, double[] y,
            double h) {
        double[] g = Gradient.gradient(f, x, h);
        double tangent = f.applyAsDouble(x);
        for (int i = 0; i < x.length; i++) {
            tangent += g[i] * (y[i] - x[i]);
        }
        return f.applyAsDouble(y) - tangent;
    }

    /** The chord minus the curve at the point a share t of the
     *  way from y to x: t·f(x) + (1-t)·f(y) - f(t·x + (1-t)·y).
     *  Never below 0 when f is convex. */
    public static double chordGap(
            ToDoubleFunction<double[]> f, double[] x, double[] y,
            double t) {
        double[] mid = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            mid[i] = t * x[i] + (1 - t) * y[i];
        }
        return t * f.applyAsDouble(x) + (1 - t) * f.applyAsDouble(y)
                - f.applyAsDouble(mid);
    }

    /** One input: the smallest curvature seen at the points
     *  given. Not below 0 means no dent was found there. */
    public static double lowestBend(
            ToDoubleFunction<double[]> f, double[] points, double h) {
        double low = Double.POSITIVE_INFINITY;
        for (double p : points) {
            double c = Curvature.curvature(
                    f, new double[] {p}, h)[0][0];
            low = Math.min(low, c);
        }
        return low;
    }

    /** True if no tangent gap among the pairs of points is
     *  below -tol: a test that can find a dent, never a proof
     *  that there is none. */
    public static boolean convexFunction(
            ToDoubleFunction<double[]> f, double[][] points,
            double h, double tol) {
        for (double[] x : points) {
            for (double[] y : points) {
                if (tangentGap(f, x, y, h) < -tol) {
                    return false;
                }
            }
        }
        return true;
    }
}
```

## On the shelf

No NumPy or PyTorch function tests convexity; it is a property you prove about the loss, or check by sampling as here.

## Referee

none: cited
