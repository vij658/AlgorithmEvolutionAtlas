<!-- V2 · 2026-12-23 16:07 CST -->
# B-momentum · Momentum

Layer 3 · level 5 · keep or derive: DERIVE

## The pressure

One step size must suit every direction: on a parabola of curvature c a step multiplies the distance to the bottom by `|1 − ηc|` (B-curvature). In a valley with curvature 100 across and 1 along, a step safe for the steep walls (below 2/100) crawls along the floor, and a larger one bounces from wall to wall.

## The block

**Picture.** A heavy ball rolling down a gutter. The pushes from side to side cancel from one moment to the next, while the push along the gutter keeps adding up, so the ball gathers speed where the slope stays the same.

**Rule.**

- `v ← μ v + g`, then `w ← w − η v`; v starts at 0 and `0 ≤ μ < 1`
- the same thing as `w_{t+1} = w_t − η g_t + μ (w_t − w_{t−1})`: part of the last move is repeated
- under a steady slope g, v settles at `g / (1 − μ)`, a step `1 / (1 − μ)` times longer
- curvatures from m to M, `κ = M / m`: the best plain step shrinks the error by `(κ − 1)/(κ + 1)` a step; momentum with `η = 4 / (√M + √m)²` and `μ = ((√κ − 1)/(√κ + 1))²` shrinks it by `(√κ − 1)/(√κ + 1)`

**Cost.** One more vector as long as the knobs, and n more multiply-adds a step.

**Breaks when.** On a parabola of curvature c the step grows the error once `ηc > 2 (1 + μ)`, so μ near 1 with a large η circles and flies off; a program can test it. A stale velocity also keeps pushing after the valley turns.

**Unlocks.** B-adam, B-accelerated-gradient.

## Logic, Fact and Story

**Logic** On one direction of curvature c, the pair `(w_t, w_{t−1})` moves by a fixed 2 by 2 linear map whose growth factors r solve `r² − (1 + μ − ηc) r + μ = 0`. Their product is μ, so when the two roots are complex both have size `√μ`. Roots are complex while `(1 − √μ)² < ηc < (1 + √μ)²`. Put the gentlest curvature m at the lower edge and the steepest M at the upper: dividing gives `√κ = (1 + √μ)/(1 − √μ)`, which yields the μ and η of the Rule, and every direction shrinks by `√μ`. Plain descent is μ = 0. The velocity is also a fading sum of noisy minibatch slopes, so it averages the noise of minibatch SGD.

**Fact** F-S1-089 (as of 2026-12-23): Sutskever and co-authors credit classical momentum to Polyak in 1964, who showed it can need about the square root of the condition number fewer iterations than steepest descent.

**Story** [label: documented] Sutskever, Martens, Dahl and Hinton, writing in 2013, credit this kind of momentum to Polyak in 1964. They explain that it builds speed along directions that keep lowering the loss, so the slow, gently curved directions get amplified. [src: src-sutskever-2013]

## In numbers

For curvatures from 1 to 100 (κ = 100), the best plain step shrinks the error by 0.980 a step (DR-L3c-010); momentum at its best settings by 0.818 (DR-L3c-011). By the rate alone, a millionfold shrink takes about 691 plain steps (DR-L3c-012) and about 69 with momentum (DR-L3c-013). With μ = 0.9 a steady slope gets a step 10 times longer (DR-L3c-014).

## In code

`momentum` is one step; `average` is the running average that B-adam reuses; `stepsToReach` runs the ball, or the plain step with μ = 0, on any function.

Uses: `GradientDescent`, `DotProduct`, `Gradient`, `Curvature`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Keep a velocity: a running sum of slopes that fades. */
public class Momentum {
    /** One step: v = mu·v + g, then w = w - eta·v.
     *  Returns {new w, new v}. */
    public static double[][] momentum(
            double[] w, double[] v, double[] g,
            double eta, double mu) {
        double[] nv = new double[v.length];
        for (int i = 0; i < v.length; i++) {
            nv[i] = mu * v[i] + g[i];
        }
        return new double[][] {GradientDescent.step(w, nv, eta), nv};
    }

    /** A running average: beta·avg + (1 - beta)·g. */
    public static double[] average(
            double[] avg, double[] g, double beta) {
        double[] out = new double[avg.length];
        for (int i = 0; i < avg.length; i++) {
            out[i] = beta * avg[i] + (1 - beta) * g[i];
        }
        return out;
    }

    /** Steps until the distance to the bottom is at most tol;
     *  mu = 0 is the plain step. -1 if maxSteps is not enough. */
    public static int stepsToReach(
            ToDoubleFunction<double[]> f, double[] start,
            double[] bottom, double eta, double mu, double tol,
            int maxSteps, double h) {
        double[] w = start.clone();
        double[] v = new double[w.length];
        for (int t = 0; t < maxSteps; t++) {
            double[] d = w.clone();
            for (int i = 0; i < d.length; i++) {
                d[i] -= bottom[i];
            }
            if (DotProduct.norm(d) <= tol) {
                return t;
            }
            double[][] wv = momentum(
                    w, v, Gradient.gradient(f, w, h), eta, mu);
            w = wv[0];
            v = wv[1];
        }
        return -1;
    }

    /** For curvatures between m and M: the per-step shrink of
     *  the plain step at its best eta, and of momentum at its
     *  best eta and mu. */
    public static double[] bestRates(double m, double M) {
        double k = M / m;
        double s = Math.sqrt(k);
        return new double[] {(k - 1) / (k + 1), (s - 1) / (s + 1)};
    }

    /** The best eta and mu for curvatures between m and M. */
    public static double[] bestSettings(double m, double M) {
        double s = Math.sqrt(M / m);
        double r = (s - 1) / (s + 1);
        double root = Math.sqrt(M) + Math.sqrt(m);
        return new double[] {4 / (root * root), r * r};
    }

    /** On a parabola, the shrink of the plain step: |1 - eta·c|. */
    public static double plainShrink(double c, double eta) {
        return Curvature.shrink(c, eta);
    }
}
```

## On the shelf

PyTorch: `torch.optim.SGD` with its `momentum` argument. Some texts put the step inside the velocity, `v ← μ v + η g`, `w ← w − v`: the two agree while η is fixed and differ when a schedule changes η.

## Referee

`BkMomentum`: both forms of the step agree exactly; the best settings shrink every curvature by √μ and no random setting beats them; 0.980, 0.818, 691, 69; growth past ηc = 2 (1 + μ).
