<!-- V1 · 2026-12-23 16:27 CST -->
# B-coordinate-descent · Coordinate descent

Layer 8 · level 4 · keep or derive: DERIVE

## The pressure

A full gradient touches every knob at every step. When there are many knobs, but the best value of any single knob, with the others held fixed, takes one division, the full gradient is wasted effort.

## The block

**Picture.** Tuning an old radio with one dial at a time: turn the first dial to the clearest point, then the second, then back to the first. Each turn is easy, and the sound keeps getting clearer.

**Rule.**

- pick knob i, hold the others, and set `x_i ← x_i − (∂f/∂x_i) / (∂²f/∂x_i²)`: the bottom of f along that knob alone (exact for a bowl)
- go round the knobs in order, or pick them at random
- at random, with step `1/L_i` along each knob, `L_i` its own bend and m the smallest bend overall: each move keeps on average at most `1 − m/(n L_max)` of the error

**Cost.** One slope and one bend along a single knob per move; n moves cost about as much as one full gradient.

**Breaks when.** The goal is not smooth: at a kink that runs across the knobs, as in `|x − y|`, single-knob moves can stop at a point that is not best. It also breaks when the bend along a knob is not above 0 (`coordinateDescent` refuses).

**Unlocks.** none yet in the tree.

## Logic, Fact and Story

**Logic** Each move lowers f, because it goes to the bottom along one knob. For the random version, the drop of one move along i is at least `(∂_i f)²/(2L_i)` by B-curvature; averaging over the n knobs gives at least `‖∇f‖²/(2n L_max)`. The bound `‖∇f‖² ≥ 2m (f − f*)` of B-smoothness-convergence then gives the rate. When the bends along single knobs are much smaller than the largest bend L of the whole bowl, n moves can beat one full step of 1/L.

**Fact** none.

**Story** [label: unknown] Settling one unknown at a time is an old habit of hand computation, but no source on who first used it for optimisation was read here.

## In numbers

On `x² + xy + y²` from (1, 1), the first sweep sets x to −0.5 and then y to 0.25; every sweep multiplies both by one quarter, so after three sweeps y is 0.015625 (DR-L8-037). Here `L_i = 2` and `m = 1`: two random moves keep at most 0.5625 of the error (DR-L8-038), while one full gradient step of 1/3 keeps 0.667 (DR-L8-039).

## In code

`along` measures the slope and the bend along one knob; `coordinateDescent` sweeps the knobs in order.

Uses: `SmoothnessConvergence`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Settle one knob at a time, the others held fixed. */
public class CoordinateDescent {
    /** The slope and the bend of f along knob i alone, by
     *  nudging that knob by h: {slope, bend}. */
    public static double[] along(
            ToDoubleFunction<double[]> f, double[] x, int i, double h) {
        double[] up = x.clone(), down = x.clone();
        up[i] += h;
        down[i] -= h;
        double fu = f.applyAsDouble(up), fd = f.applyAsDouble(down);
        double f0 = f.applyAsDouble(x);
        return new double[] {(fu - fd) / (2 * h),
            (fu - 2 * f0 + fd) / (h * h)};
    }

    /** Sweeps over the knobs in order; each move is
     *  x_i ← x_i - slope_i / bend_i, the bottom of the parabola
     *  along that knob (exact when f is a bowl). */
    public static double[] coordinateDescent(
            ToDoubleFunction<double[]> f, double[] x0, int sweeps,
            double h) {
        double[] x = x0.clone();
        for (int s = 0; s < sweeps; s++) {
            for (int i = 0; i < x.length; i++) {
                double[] sb = along(f, x, i, h);
                if (!(sb[1] > 0)) {
                    throw new IllegalArgumentException("no bowl along " + i);
                }
                x[i] -= sb[0] / sb[1];
            }
        }
        return x;
    }

    /** With knobs picked at random, n knobs, step 1/L_i and
     *  curvature at least m: each move keeps on average at most
     *  1 - m/(n·Lmax) of the error; n moves cost about one full
     *  gradient, and keep at most this to the power n. */
    public static double randomShrink(double m, double lMax, int n) {
        return 1 - m / (n * lMax);
    }

    /** The full-gradient rate per step on the same bowl, for
     *  comparison (B-smoothness-convergence). */
    public static double fullShrink(double m, double L) {
        return SmoothnessConvergence.shrink(m, L);
    }
}
```

## On the shelf

No NumPy or PyTorch name; solvers for lasso and other sparse models use it, outside both libraries.

## Referee

none: cited
