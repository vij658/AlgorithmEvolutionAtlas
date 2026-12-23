<!-- V1 · 2026-12-23 16:27 CST -->
# B-frank-wolfe · Frank-Wolfe steps

Layer 8 · level 6 · keep or derive: DERIVE

## The pressure

B-projected-gradient needs the nearest allowed point after every step. For a box or a ball that is cheap, but for many sets, such as the matrices whose singular values add up to at most 1, finding the nearest point is as hard as the problem itself.

## The block

**Picture.** Instead of stepping and then being pulled back, look at the slope, ask which corner of the allowed set lies furthest downhill in a straight line, and walk part of the way toward that corner. Every point you reach is a mix of corners, so it is always allowed.

**Rule.** With slope g at x and step `γ_k = 2/(k + 2)`:

- `s = the point of the allowed set that minimises g·s`: a linear problem, best at a corner (B-linear-programming)
- `x ← (1 − γ_k) x + γ_k s`
- on the simplex (`x ≥ 0`, `Σ x = 1`) the best corner is `e_i` with the smallest `g_i`
- with curvature at most L on a set of width D: `f(x_k) − f* ≤ 2 L D² / (k + 2)`

**Cost.** One slope and one linear problem per step; on the simplex that is n comparisons, and the iterate after k steps mixes at most `k + 1` corners.

**Breaks when.** The best point lies on a face, not a corner: the steps then zig-zag between corners and the error falls only like `1/k`, never faster, as `onPolygon` shows near the edge of a polygon.

**Unlocks.** none yet in the tree.

## Logic, Fact and Story

**Logic** The curvature bound of B-smoothness-convergence gives `f(x + γ(s − x)) ≤ f(x) + γ g·(s − x) + γ² L D²/2`. Because s is the best corner, `g·(s − x) ≤ g·(x* − x) ≤ f* − f(x)` by the tangent test of B-convex-function. So the error e obeys `e' ≤ (1 − γ) e + γ² L D²/2`, and with `γ = 2/(k + 2)` induction gives `e_k ≤ 2 L D²/(k + 2)`. No projection appears anywhere.

**Fact** none.

**Story** [label: unknown] The method carries the names of Frank and Wolfe, but no source on its origin was read for this page, so its history is left open here.

## In numbers

Minimise the squared distance to `p = (0.2, 0.5, 0.3)` on the simplex, starting at the corner (1, 0, 0). The smallest slope points to the corner (0, 1, 0), and the first step of size 1 lands there with error 0.38 (DR-L8-036). With `L = 2` and squared width 2 the guarantee after 100 steps is 0.078 (DR-L8-035); the program's error after 100 steps is far below it.

## In code

`frankWolfe` works on the simplex; `onPolygon` asks B-linear-programming for the best corner of a polygon.

Uses: `Gradient`, `LinearProgramming`, `SmoothnessConvergence`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** No projection: find the best corner for the current slope,
 *  and move part of the way toward it. */
public class FrankWolfe {
    /** On the simplex (x ≥ 0, Σ x = 1) the best corner for a
     *  straight goal g·s is the corner e_i with the smallest
     *  g_i. Steps x ← x + gamma·(e_i - x), gamma = 2/(k + 2),
     *  for k = 0..steps-1. Every x stays a mix of corners. */
    public static double[] frankWolfe(
            ToDoubleFunction<double[]> f, double[] x0, int steps,
            double h) {
        double[] x = x0.clone();
        for (int k = 0; k < steps; k++) {
            double[] g = Gradient.gradient(f, x, h);
            int best = 0;
            for (int i = 1; i < g.length; i++) {
                if (g[i] < g[best]) {
                    best = i;
                }
            }
            double gamma = 2.0 / (k + 2);
            for (int i = 0; i < x.length; i++) {
                x[i] = (1 - gamma) * x[i] + (i == best ? gamma : 0);
            }
        }
        return x;
    }

    /** Two knobs on the polygon a·x ≤ b, x ≥ 0: the best corner
     *  for the slope g is the linear program that maximises
     *  -g·s. Steps as above. */
    public static double[] onPolygon(
            ToDoubleFunction<double[]> f, double[][] a, double[] b,
            double[] x0, int steps, double h) {
        double[] x = x0.clone();
        for (int k = 0; k < steps; k++) {
            double[] g = Gradient.gradient(f, x, h);
            double[] s = LinearProgramming.linearProgramming(
                    a, b, new double[] {-g[0], -g[1]});
            double gamma = 2.0 / (k + 2);
            for (int i = 0; i < 2; i++) {
                x[i] = (1 - gamma) * x[i] + gamma * s[i];
            }
        }
        return x;
    }

    /** The guarantee with curvature at most L on a set of
     *  width D: f(x_k) - f* ≤ 2·L·D²/(k + 2). */
    public static double bound(double L, double d, int k) {
        return 2 * L * d * d / (k + 2.0);
    }

    /** For comparison, projected steps of size 1/L keep the
     *  convex rate L·D²/(2k) of B-smoothness-convergence. */
    public static double projectedBound(double L, double d, int k) {
        return SmoothnessConvergence.convexBound(L, d, k);
    }
}
```

## On the shelf

No NumPy or PyTorch name; it is written by hand in a few lines, as here.

## Referee

none: cited
