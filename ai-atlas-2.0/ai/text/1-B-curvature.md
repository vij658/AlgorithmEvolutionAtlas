<!-- V3 · 2026-12-23 15:12 CST -->
# B-curvature · Curvature sets the step

Layer 1 · level 1 · keep or derive: KEEP

## The pressure

The gradient says which way is downhill, but not how far to go. Step too far and you land higher up, on the other side.

## The block

**Picture.** A ball in a bowl. The slope says which way the ball leans. The curvature says how sharply the bowl bends. A sharp bowl needs small steps; a flat bowl takes big ones.

**Rule.** The curvature `c` is the second derivative: how fast the slope `f′(x)` changes. Near x, `f(x + d) ≈ f(x) + f′(x) d + c d² / 2`. On a parabola with `c > 0`, one step `x − η f′(x)` multiplies the distance to the bottom by `|1 − η c|`. The step size is `η` (eta).

- `η = 1/c` lands on the bottom in one step.
- `0 < η < 2/c` gets closer every step.
- `η > 2/c` gets farther every step.

With n inputs, `H[i][j]` says how fast slope i changes as input j moves. The sharpest bend in any direction then sets the limit.

**Cost.** Measured by nudging: `4 n²` calls of f, and `n²` numbers to store.

**Breaks when.** `c ≤ 0`: there is no bottom to step to. Or the nudge is so small that the change of the slope rounds away.

**Unlocks.** B-gradient-descent, B-feature-scaling, B-momentum, B-convex-function, B-condition-number, B-newton-step.

## Logic, Fact and Story

**Logic** Take the parabola `f(x) = c (x − m)² / 2`, with its bottom at m. Its slope is `c (x − m)`. After one step the distance is `x − m − η c (x − m) = (1 − η c)(x − m)`. Every step multiplies the distance by the same factor, and that gives all three cases. Near the bottom of any smooth bowl with `c > 0` the parabola is a good copy, so the same limits hold there.

**Fact** none.

**Story** [label: independent] Joseph Raphson published a method for solving equations in 1690, now called Newton-Raphson. Newton had written it down in 1671, but that work appeared only in 1736. Use it to find where the slope is 0, and each step divides by the curvature: the curvature sets the step. [src: src-raphson-mactutor]

## In numbers

Take `f(x) = 4 (x − 3)²`. Its curvature is 8, so the step must stay under `2/8 = 0.25` (DR-A0-003).

- Step 0.1: the distance to the bottom shrinks to 0.2 of itself (DR-L1-003).
- Step 0.3: the distance grows to 1.4 times itself (DR-L1-004).

## In code

Uses: `Gradient`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** How fast the slope changes, and what that says of a step. */
public class Curvature {
    /** H[i][j]: how fast slope i changes as input j moves. */
    public static double[][] curvature(
            ToDoubleFunction<double[]> f, double[] x, double h) {
        double[][] bend = new double[x.length][x.length];
        for (int j = 0; j < x.length; j++) {
            double[] up = x.clone();
            double[] down = x.clone();
            up[j] += h;
            down[j] -= h;
            double[] after = Gradient.gradient(f, up, h);
            double[] before = Gradient.gradient(f, down, h);
            for (int i = 0; i < x.length; i++) {
                bend[i][j] = (after[i] - before[i]) / (2 * h);
            }
        }
        return bend;
    }

    /** One step of size eta on a parabola of curvature c
     *  multiplies the distance to the bottom by this. */
    public static double shrink(double c, double eta) {
        return Math.abs(1 - eta * c);
    }
}
```

## On the shelf

PyTorch: `torch.autograd.functional.hessian`. The full table `H` is called the Hessian.

## Referee

`BkCurvature`: hand-derived tables of quadratics and a cubic, matched exactly; real steps on parabolas for every case of the step size; the tilted bowl whose sharpest bend sets the limit; the count of calls; a nudge that rounds away; the worked numbers.
