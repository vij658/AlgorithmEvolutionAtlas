<!-- V1 · 2026-12-23 16:20 CST -->
# B-lagrange-multipliers · Lagrange multipliers

Layer 8 · level 3 · keep or derive: DERIVE

## The pressure

A budget, a probability that must add to one or a fixed total weight is a limit the answer must obey. Plain descent ignores it: the best point of `x² + y²` alone is (0, 0), which breaks the limit `x + y = 1`.

## The block

**Picture.** Walk along a fence that marks the limit. At the best spot on the fence, the downhill direction of the goal points straight into the fence: any step along the fence would go uphill. The multiplier is how hard the goal pushes against the fence.

**Rule.**

- best point on `a·x = b`: `∇f(x) = λ a` and `a·x = b`, solved together; λ (lambda) is the multiplier
- for `f(x) = Σ c_i x_i² / 2` with every `c_i > 0`: `x_i = λ a_i / c_i` and `λ = b / Σ a_i² / c_i`
- λ is the price of the limit: the best value rises by about `λ · db` when b moves by db

**Cost.** One equation per input plus one per limit; for the quadratic goal, n multiply-adds.

**Breaks when.** The goal is not convex (`goalIsConvex` false): then `∇f = λ a` also holds at a worst point or a saddle of the fence. It also breaks when the slope of the limit is zero at the answer.

**Unlocks.** B-duality.

## Logic, Fact and Story

**Logic** Any small step d that keeps the limit has `a·d = 0`. If the best point is on the fence, every such step must leave the goal unchanged to first order, so `∇f·d = 0` for every d with `a·d = 0`. The only vectors at right angles to all those d are multiples of a, which gives `∇f = λ a`. With the quadratic goal the slope is `c_i x_i`, so `x_i = λ a_i / c_i`; putting this into `a·x = b` gives λ. The best value is `b² / (2 Σ a_i²/c_i)`, whose slope in b is exactly λ: the price.

**Fact** F-S2-040 (as of 2026-12-23): Lagrange's Mécanique analytique, first printed in 1788, used multipliers in statics and dynamics to find the forces of constraint.

**Story** [label: independent] Lagrange's multipliers began in mechanics: in his 1788 book a multiplier is the force a rod or a surface must supply to keep a body on its path. The price of a limit in optimisation is the same idea. [src: src-mactutor-lagrange-mechanics]

## In numbers

Minimise `x² + y²` with `x + y = 1`, so `c = 2`: the multiplier is 1 (DR-L8-004), the best point is (0.5, 0.5) and the best value 0.5 (DR-L8-005). Moving the limit from 1 to 1.1 raises the best value by 1.05 per unit (DR-L8-006), close to the price 1.

## In code

`lagrangeMultipliers` solves the quadratic case; `stationarityGap` tests `∇f = λ a` for any goal; `measuredPrice` checks that λ is the price.

Uses: `Gradient`, `ConvexFunction`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** A limit with a price: at the best allowed point the slope
 *  of the goal is a multiple of the slope of the limit. */
public class LagrangeMultipliers {
    /** Minimise the sum of c[i]·x[i]²/2 (every c[i] > 0) with
     *  a·x = b. Setting the slope of the goal equal to lambda·a
     *  gives x[i] = lambda·a[i]/c[i]; putting that into the limit
     *  gives lambda = b / Σ a[i]²/c[i]. Returns {x..., lambda}. */
    public static double[] lagrangeMultipliers(
            double[] c, double[] a, double b) {
        double s = 0;
        for (int i = 0; i < c.length; i++) {
            if (!(c[i] > 0)) {
                throw new IllegalArgumentException("c must be > 0");
            }
            s += a[i] * a[i] / c[i];
        }
        double lambda = b / s;
        double[] out = new double[c.length + 1];
        for (int i = 0; i < c.length; i++) {
            out[i] = lambda * a[i] / c[i];
        }
        out[c.length] = lambda;
        return out;
    }

    /** The goal: Σ c[i]·x[i]²/2. */
    public static double goal(double[] c, double[] x) {
        double v = 0;
        for (int i = 0; i < c.length; i++) {
            v += c[i] * x[i] * x[i] / 2;
        }
        return v;
    }

    /** For any smooth f: the largest part of the slope of f at x
     *  that is not lambda·a. Near 0 at a best point on a·x = b. */
    public static double stationarityGap(
            ToDoubleFunction<double[]> f, double[] x, double[] a,
            double lambda, double h) {
        double[] g = Gradient.gradient(f, x, h);
        double big = 0;
        for (int i = 0; i < x.length; i++) {
            big = Math.max(big, Math.abs(g[i] - lambda * a[i]));
        }
        return big;
    }

    /** The price, measured: how much the best value rises when
     *  the limit b moves by db, divided by db. Close to lambda. */
    public static double measuredPrice(
            double[] c, double[] a, double b, double db) {
        double[] lo = lagrangeMultipliers(c, a, b);
        double[] hi = lagrangeMultipliers(c, a, b + db);
        double[] xl = java.util.Arrays.copyOf(lo, c.length);
        double[] xh = java.util.Arrays.copyOf(hi, c.length);
        return (goal(c, xh) - goal(c, xl)) / db;
    }

    /** True when the tangent test of the goal finds no dent
     *  between the two points: the price then marks a best
     *  point, not a saddle. */
    public static boolean goalIsConvex(
            double[] c, double[] p, double[] q, double h) {
        ToDoubleFunction<double[]> f = x -> goal(c, x);
        return ConvexFunction.tangentGap(f, p, q, h) >= -1e-9
                && ConvexFunction.tangentGap(f, q, p, h) >= -1e-9;
    }
}
```

## On the shelf

NumPy and PyTorch have no solver with limits; a penalty term added to the loss is the usual stand-in, and a multiplier tells how large that penalty must be.

## Referee

none: cited
