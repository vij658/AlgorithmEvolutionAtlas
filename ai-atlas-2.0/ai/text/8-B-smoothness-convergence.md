<!-- V1 · 2026-12-23 16:20 CST -->
# B-smoothness-convergence · Convergence rates from curvature bounds

Layer 8 · level 3 · keep or derive: DERIVE

## The pressure

B-gradient-descent says a step under `2/c` gets closer, but not how many steps are enough. A training run needs a budget: will a millionfold drop take a hundred steps or a million?

## The block

**Picture.** A bowl whose walls are never steeper than L and never flatter than m. The steep limit sets how big a safe step can be; the flat limit sets how much ground each safe step must gain.

**Rule.** Curvature between m and L everywhere, step `η = 1/L`, best value f*:

- `f(x_{k+1}) − f* ≤ (1 − m/L) (f(x_k) − f*)`: a fixed share of the error goes each step
- so a drop by a factor r takes `k = ⌈ln r / ln(1 − m/L)⌉` steps
- convex only (m = 0): `f(x_k) − f* ≤ L d0² / (2k)`, with d0 the start's distance to a best point

**Cost.** The rate costs nothing to compute; the steps themselves cost one slope each.

**Breaks when.** The curvature is larger than L somewhere (the step 1/L then overshoots there), or m ≤ 0 and the linear rate is claimed; `bendRange` measures both on sample points.

**Unlocks.** B-condition-number, B-accelerated-gradient.

## Logic, Fact and Story

**Logic** Curvature at most L gives the descent step: `f(x − ∇f/L) ≤ f(x) − ‖∇f‖² / (2L)`, by the bound of B-curvature with c replaced by L. Curvature at least m gives, from the tangent test of B-convex-function sharpened by m, `‖∇f‖² ≥ 2m (f(x) − f*)`. Put the second into the first: `f(x_{k+1}) − f* ≤ (1 − m/L)(f(x_k) − f*)`. Without m, the same descent step and the tangent test give the slower `L d0²/(2k)`.

**Fact** F-S2-035 (as of 2026-12-23): Bertsekas wrote in 1976 that Goldstein, and a year later Levitin and Polyak, proved convergence of projected gradient steps when the gradient changes at a bounded rate.

**Story** [label: independent] The step size 1/L and its guarantee go back to the 1960s, when Goldstein, then Levitin and Polyak, proved that steps converge if the slope cannot change faster than a fixed rate, as Bertsekas recorded in 1976. [src: src-gradient-projection-1976]

## In numbers

With curvature from 1 to 10, each step keeps at most 0.9 of the error, and a millionfold drop needs 132 steps (DR-L8-009). On `(x² + 10y²)/2` with step 1/10, the program sees each step keep 0.81 of the error (DR-L8-011), inside the bound. With no lower bound and `L = 10`, `d0 = 1`, 100 steps guarantee an error of 0.05 (DR-L8-010).

## In code

`smoothnessConvergence` runs the steps and records the error; `stepsFor` and `convexBound` are the two rates.

Uses: `Gradient`, `GradientDescent`, `Curvature`, `ConvexFunction`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Curvature between m and L, step 1/L: how fast the error
 *  of gradient descent must fall. */
public class SmoothnessConvergence {
    /** With curvature between m > 0 and L, each step of size
     *  1/L multiplies f(x) - f* by at most 1 - m/L. */
    public static double shrink(double m, double L) {
        return 1 - m / L;
    }

    /** Steps that make the factor (1 - m/L)^k reach ratio
     *  (0 < ratio < 1). */
    public static int stepsFor(double m, double L, double ratio) {
        return (int) Math.ceil(Math.log(ratio) / Math.log(shrink(m, L)));
    }

    /** Convex only (m may be 0): after k steps of size 1/L,
     *  f(x_k) - f* ≤ L·d0²/(2k), with d0 the start's distance
     *  to a best point. */
    public static double convexBound(double L, double d0, int k) {
        return L * d0 * d0 / (2.0 * k);
    }

    /** Run gradient descent with step eta and return
     *  f(x_t) - fStar for t = 0..steps. */
    public static double[] smoothnessConvergence(
            ToDoubleFunction<double[]> f, double[] x0, double fStar,
            double eta, int steps, double h) {
        double[] gaps = new double[steps + 1];
        double[] x = x0.clone();
        for (int t = 0; t <= steps; t++) {
            gaps[t] = f.applyAsDouble(x) - fStar;
            if (t < steps) {
                x = GradientDescent.step(
                        x, Gradient.gradient(f, x, h), eta);
            }
        }
        return gaps;
    }

    /** One input: the largest and smallest curvature seen at
     *  the points given, {m, L}; m below 0 means no bowl. */
    public static double[] bendRange(
            ToDoubleFunction<double[]> f, double[] points, double h) {
        double hi = Double.NEGATIVE_INFINITY;
        for (double p : points) {
            hi = Math.max(hi, Curvature.curvature(
                    f, new double[] {p}, h)[0][0]);
        }
        return new double[] {
            ConvexFunction.lowestBend(f, points, h), hi};
    }
}
```

## On the shelf

No NumPy or PyTorch name: the rate is used to choose the learning rate and the number of steps, not called.

## Referee

none: cited
