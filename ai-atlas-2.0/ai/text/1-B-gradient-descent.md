<!-- V3 · 2026-12-23 15:17 CST -->
# B-gradient-descent · Gradient descent

Layer 1 · level 2 · keep or derive: KEEP

## The pressure

You know which way is downhill only where you stand. One step does not reach the bottom. So you walk, look again, and walk again.

## The block

**Picture.** A hiker in fog. She cannot see the valley, but she can feel the slope under her feet. She steps downhill, feels again, and repeats until the ground is flat.

**Rule.** Repeat `x ← x − η ∇f(x)`

- `x`: the knobs, n numbers
- `∇f(x)`: the slopes there, n numbers
- `η` (eta): the step size

Stop when the slopes are near 0, or when the steps run out.

**Cost.** Each step: one gradient, then n updates.

**Breaks when.** The step is too large: f goes up from one step to the next. On a parabola with curvature c that happens when `η > 2/c`.

**Unlocks.** B-training-loop, B-feature-scaling, B-minibatch-sgd, B-weight-decay, B-l1-sparsity, B-logistic-regression, B-policy-gradient, B-smoothness-convergence, B-projected-gradient.

## Logic, Fact and Story

**Logic** Near x, `f(x + d) ≈ f(x) + ∇f(x)·d` (A-gradient). Put `d = −η ∇f(x)`: f changes by about `−η ‖∇f‖²`, which is below 0 wherever the slopes are not all 0. So a small enough step goes down. How small is small enough is what curvature answers (B-curvature). A flat spot need not be the lowest point: it can be a top, a saddle (down one way, up another) or a dip that is only low nearby.

**Fact** In Java a calculation too large for a `double` gives infinity and raises no error (F-A0-010, read 2026-12-23). A run with too large a step can end in infinity without a word.

**Story** [label: independent] On 18 October 1847 Augustin-Louis Cauchy published a note: step against the gradient to solve the equations of astronomy. He tuned the step size but gave no proof that the walk converges. [src: src-lemarechal-2012]

## In numbers

Walk down `f(x) = 4 (x − 3)²` from x = 0, where the slope is −24.

- Step 0.1: the first step lands at 2.4 (DR-L1-009). After ten steps the distance to 3 is about 0.0000003 (DR-L1-010).
- Step 0.3: after ten steps the distance is about 87 (DR-L1-011). Every step overshoots farther.

## In code

`step` takes a slope you already have. `gradientDescent` measures it. `goodStep` asks curvature for the step.

Uses: `Gradient`, `Curvature`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Walk downhill: step against the slope, again and again. */
public class GradientDescent {
    /** One step: x - eta·g, as a new array. */
    public static double[] step(
            double[] x, double[] g, double eta) {
        double[] next = x.clone();
        for (int i = 0; i < x.length; i++) {
            next[i] -= eta * g[i];
        }
        return next;
    }

    /** Take the given number of steps from x0, measuring the
     *  slope (with nudge h) before each one. */
    public static double[] gradientDescent(
            ToDoubleFunction<double[]> f, double[] x0,
            double eta, int steps, double h) {
        double[] x = x0.clone();
        for (int t = 0; t < steps; t++) {
            x = step(x, Gradient.gradient(f, x, h), eta);
        }
        return x;
    }

    /** For one input: 1 / curvature, the step that lands a
     *  parabola on its bottom at once. */
    public static double goodStep(
            ToDoubleFunction<double[]> f, double x, double h) {
        double c = Curvature.curvature(f, new double[] {x}, h)[0][0];
        if (!(c > 0)) {
            throw new IllegalArgumentException("no bowl here");
        }
        return 1 / c;
    }
}
```

## On the shelf

PyTorch: `torch.optim.SGD` (stochastic gradient descent).

## Referee

`BkGradientDescent`: steps on parabolas against the law |1 − ηc|ᵏ within a carried rounding bound; a small step lowers a wavy function by a proved amount; f rises past 2/c and falls under it; a runaway ends in infinity without an error; the top and the saddle trap the walk; the good step; the worked numbers.
