<!-- V1 · 2026-12-23 16:20 CST -->
# B-projected-gradient · Projected gradient descent

Layer 8 · level 3 · keep or derive: DERIVE

## The pressure

Some knobs must stay in a range: a probability between 0 and 1, a weight no longer than r. On `(x − 3)²` over [0, 1], one plain step of 0.25 from 0.5 lands at 1.75, outside the allowed range (DR-L8-007).

## The block

**Picture.** A goat on a rope. It walks downhill as usual; when the rope goes tight, it ends up at the nearest spot the rope allows.

**Rule.**

- `x ← P(x − η ∇f(x))`, where P gives the nearest allowed point
- a box `lo ≤ x ≤ hi`: clip each input on its own, `P(x)_i = min(hi_i, max(lo_i, x_i))`
- a ball `‖x‖ ≤ r`: if `‖x‖ > r`, scale x by `r / ‖x‖`
- at a best point of a convex f over a convex set, one more step and its projection give the same point

**Cost.** One slope per step plus the projection: n operations for a box or a ball; for other sets the projection can be a problem of its own.

**Breaks when.** The allowed set is not convex: then "the nearest allowed point" can jump between two candidates, and `fixedPointGap` can be zero at a point that is not best.

**Unlocks.** B-online-learning-regret.

## Logic, Fact and Story

**Logic** For a convex set C and any point z, the nearest point p of C has `(z − p)·(y − p) ≤ 0` for every y in C: otherwise moving from p toward y would come closer to z. Two facts follow. Projection never increases a distance: `‖P(u) − P(v)‖ ≤ ‖u − v‖`. And if `x = P(x − η∇f(x))`, then `∇f(x)·(y − x) ≥ 0` for all allowed y, so by the tangent test of B-convex-function no allowed point is lower. The step therefore keeps every rate of B-gradient-descent, because the projection can only bring points closer.

**Fact** F-S2-036 (as of 2026-12-23): Bertsekas credits Goldstein with the step-then-project method in 1964, and Levitin and Polyak with finding it on their own about a year later.

**Story** [label: independent] In a 1976 note, Bertsekas traces the step-and-project method to Goldstein in 1964 and to Levitin and Polyak a year after. Goldstein's own paper was not read here. [src: src-gradient-projection-1976]

## In numbers

On `(x − 3)²` over [0, 1], the step from 0.5 lands at 1.75 and the clip brings it to 1, the best allowed point (DR-L8-007); `fixedPointGap` there is 0. The point (3, 4) put back onto the unit ball becomes (0.6, 0.8) (DR-L8-008).

## In code

`box` and `ball` are the two projections; `projectedGradient` is the loop.

Uses: `Gradient`, `GradientDescent`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Step downhill, then put the point back into the allowed
 *  set: the nearest allowed point. */
public class ProjectedGradient {
    /** The nearest point of the box lo ≤ x ≤ hi: clip each
     *  input on its own. */
    public static double[] box(double[] x, double[] lo, double[] hi) {
        double[] p = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            p[i] = Math.min(hi[i], Math.max(lo[i], x[i]));
        }
        return p;
    }

    /** The nearest point of the ball ‖x‖ ≤ r: shrink x toward
     *  0 if it is outside. */
    public static double[] ball(double[] x, double r) {
        double s = 0;
        for (double v : x) {
            s += v * v;
        }
        double n = Math.sqrt(s);
        double[] p = x.clone();
        if (n > r) {
            for (int i = 0; i < p.length; i++) {
                p[i] *= r / n;
            }
        }
        return p;
    }

    /** Steps of x ← box(x - eta·g(x)), the slope measured with
     *  nudge h before each step. */
    public static double[] projectedGradient(
            ToDoubleFunction<double[]> f, double[] x0,
            double[] lo, double[] hi, double eta, int steps,
            double h) {
        double[] x = box(x0, lo, hi);
        for (int t = 0; t < steps; t++) {
            double[] g = Gradient.gradient(f, x, h);
            x = box(GradientDescent.step(x, g, eta), lo, hi);
        }
        return x;
    }

    /** At a best point of a convex f on the box, one more
     *  step and its clip give the same point back. Returns the
     *  largest change; near 0 at the answer. */
    public static double fixedPointGap(
            ToDoubleFunction<double[]> f, double[] x,
            double[] lo, double[] hi, double eta, double h) {
        double[] g = Gradient.gradient(f, x, h);
        double[] y = box(GradientDescent.step(x, g, eta), lo, hi);
        double big = 0;
        for (int i = 0; i < x.length; i++) {
            big = Math.max(big, Math.abs(y[i] - x[i]));
        }
        return big;
    }
}
```

## On the shelf

PyTorch: `torch.clamp` is the box projection, applied to a tensor after an optimiser step; a ball projection is a rescale by the norm.

## Referee

none: cited
