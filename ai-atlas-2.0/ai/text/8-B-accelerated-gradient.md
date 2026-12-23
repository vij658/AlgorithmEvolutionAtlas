<!-- V1 · 2026-12-23 16:25 CST -->
# B-accelerated-gradient · Nesterov acceleration

Layer 8 · level 6 · keep or derive: DERIVE

## The pressure

On a convex bowl with `L = 10` and a start at distance 1, the guarantee of plain steps (B-smoothness-convergence) needs 5 000 000 steps for an error of one millionth (DR-L8-028). Plain descent wastes most of them retracing ground across a narrow valley (B-condition-number).

## The block

**Picture.** A skier who, before pushing off, glides a little further along the line she was already moving on, then looks at the slope where she will be, not where she is.

**Rule.** With step `η = 1/L`:

- `y_k = x_k + μ_k (x_k − x_{k−1})`, then `x_{k+1} = y_k − η ∇f(y_k)`
- convex bowl, `μ_k = (k − 1)/(k + 2)`: `f(x_k) − f* ≤ 2 L d0² / (k + 1)²`, against `L d0² / (2k)` for plain steps
- curvature from m to L, `κ = L/m`, fixed `μ = (√κ − 1)/(√κ + 1)`: each step keeps `1 − 1/√κ` of the error, against `1 − 1/κ`
- the only change from B-momentum is where the slope is measured: at the look-ahead point y, not at x

**Cost.** The same as plain descent: one slope per step and one more stored vector.

**Breaks when.** The slope is noisy (the look-ahead then amplifies the noise) or the function is not convex; the error need not fall every step even when it is, so a program should test the bound, not each step.

**Unlocks.** none yet in the tree.

## Logic, Fact and Story

**Logic** The proof keeps a running estimate of the bowl built from the tangents seen so far, and shows that the look-ahead weight `(k − 1)/(k + 2)` keeps the error below the estimate, which itself shrinks like `1/k²`. The square root in the strong case has the same source as in B-momentum: the pair `(x_k, x_{k−1})` evolves by a 2 by 2 map whose growth factor is about `1 − 1/√κ`. No method that only combines slopes can beat `1/k²` in general, so this rate is the best of its kind.

**Fact** F-S2-038 (as of 2026-12-23): Nesterov's 1983 paper in Doklady Akademii Nauk SSSR, volume 269, gave a method for convex programming whose error falls as one over the square of the step count. F-S1-090 (as of 2026-12-23): Sutskever and co-authors in 2013 describe it as momentum with the slope taken at a look-ahead point.

**Story** [label: documented] In 1983 Nesterov published, in a short Russian paper, a method whose error falls like one over the square of the step count, against one over the count for plain descent. Thirty years later Sutskever and co-authors recast it for deep learning as momentum that looks ahead. [src: src-nesterov-1983, src-sutskever-2013]

## In numbers

With `L = 10` and `d0 = 1`, after 100 steps the accelerated guarantee is 0.00196 (DR-L8-027), against 0.05 for plain steps (DR-L8-010). An error of one millionth needs 4472 accelerated steps (DR-L8-029) instead of 5 000 000. With `κ = 100`, a digit takes about 22 steps (DR-L8-030) instead of 229 (DR-L8-013).

## In code

`step` is the look-ahead step; `acceleratedGradient` runs it with the growing weight and records the error, so it can be held against `bounds`.

Uses: `Gradient`, `GradientDescent`, `SmoothnessConvergence`, `Momentum`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Look ahead along the last move, take the slope there, and
 *  step from the look-ahead point. */
public class AcceleratedGradient {
    /** One step: y = x + mu·(x - xPrev), then y - eta·g(y).
     *  Returns the new x. */
    public static double[] step(
            ToDoubleFunction<double[]> f, double[] x, double[] xPrev,
            double eta, double mu, double h) {
        double[] y = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            y[i] = x[i] + mu * (x[i] - xPrev[i]);
        }
        return GradientDescent.step(y, Gradient.gradient(f, y, h), eta);
    }

    /** Steps of size eta with the look-ahead weight
     *  (k - 1)/(k + 2) at step k = 1, 2, ...; returns
     *  f(x_k) - fStar for k = 0..steps. */
    public static double[] acceleratedGradient(
            ToDoubleFunction<double[]> f, double[] x0, double fStar,
            double eta, int steps, double h) {
        double[] gaps = new double[steps + 1];
        double[] x = x0.clone(), prev = x0.clone();
        gaps[0] = f.applyAsDouble(x) - fStar;
        for (int k = 1; k <= steps; k++) {
            double mu = (k - 1) / (k + 2.0);
            double[] next = step(f, x, prev, eta, mu, h);
            prev = x;
            x = next;
            gaps[k] = f.applyAsDouble(x) - fStar;
        }
        return gaps;
    }

    /** The guarantee with eta = 1/L on a convex bowl:
     *  f(x_k) - f* ≤ 2·L·d0²/(k + 1)², against L·d0²/(2k) for
     *  plain steps. Returns {plain, accelerated}. */
    public static double[] bounds(double L, double d0, int k) {
        return new double[] {
            SmoothnessConvergence.convexBound(L, d0, k),
            2 * L * d0 * d0 / ((k + 1.0) * (k + 1.0))};
    }

    /** With curvature from 1 to kappa: the share of the error
     *  kept per step, {plain 1 - 1/kappa, accelerated
     *  1 - 1/sqrt(kappa)}; the second uses the fixed weight
     *  mu = (sqrt(kappa) - 1)/(sqrt(kappa) + 1). */
    public static double[] strongRates(double kappa) {
        return new double[] {
            SmoothnessConvergence.shrink(1, kappa),
            1 - 1 / Math.sqrt(kappa)};
    }

    /** Heavy-ball momentum on the same bowl, for comparison:
     *  its best rate on a pure parabola (B-momentum). */
    public static double heavyBallRate(double kappa) {
        return Momentum.bestRates(1, kappa)[1];
    }
}
```

## On the shelf

PyTorch: `torch.optim.SGD` with `momentum` above 0 and `nesterov=True`; it keeps a fixed weight rather than the growing `(k − 1)/(k + 2)`.

## Referee

none: cited
