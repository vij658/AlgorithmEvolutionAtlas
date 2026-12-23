<!-- V3 · 2026-12-23 15:49 CST -->
# B-weight-decay · Weight decay

Layer 2 · level 7 · keep or derive: DERIVE

## The pressure

A model that fits noise often does it with large weights that pull against each other. Something must keep the weights small while the walk downhill goes on.

## The block

**Picture.** Each weight hangs on a spring tied to zero. At every step the data pull it where they like, and the spring pulls it a little way back.

**Rule.** `w ← (1 − η λ) w − η g`

- `g`: the slope of the data loss at w
- `η`: the step size
- `λ`: how strong the pull toward zero is

It is one step of plain descent on `L(w) + (λ/2) ‖w‖²`.

**Cost.** One multiplication and one addition per weight more each step.

**Breaks when.** `η λ > 1`: the shrink factor turns negative, so the pull overshoots zero; above 2 the pull alone makes the weights grow. Leave the shift out of the decay, or every prediction is dragged toward zero.

**Unlocks.** B-ridge-regression, B-l1-sparsity, B-margin-classifier, B-maximum-a-posteriori.

## Logic, Fact and Story

**Logic** Derived from B-gradient-descent and B-overfitting-regularisation. The penalty `(λ/2) ‖w‖²` has slope `λ w`, so a descent step on loss plus penalty is `w − η (g + λ w) = (1 − η λ) w − η g`: shrink, then step. For a bowl-shaped loss the settled weights, where `g + λ w = 0`, are never longer than the weights at the bottom of the data loss: otherwise that bottom would win on both terms.

**Fact** Loshchilov and Hutter report that an L2 term and weight decay agree for plain gradient descent once rescaled by the step size, but not for Adam (F-A0-015, read 2026-12-23).

**Story** [label: documented] In 1988 Hanson and Pratt compared penalty terms added to the error of backpropagation to build small networks. In the simplest, every weight shrinks toward zero a little at each step, which they say earlier work already called weight decay. [src: src-hanson-pratt-1988]

## In numbers

With no slope from the data, `η = 0.1` and `λ = 0.01`, a weight keeps 0.37 of itself after 1000 steps (DR-A0-011).

With data, take the loss `2 (w − 2)²`, whose curvature is 4, and `λ = 1`. The walk settles at 1.6 (DR-L2a-052) and not at 2: the penalty has moved the answer toward zero.

## In code

`weightDecay` is one shrinking step; `walk` repeats it down any loss.

Uses: `GradientDescent`, `Gradient`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Shrink every weight a little, then take the usual step. */
public class WeightDecay {
    /** (1 - eta·lambda)·w - eta·g, done as one descent step on
     *  the slope g + lambda·w. */
    public static double[] weightDecay(
            double[] w, double[] g, double eta, double lambda) {
        double[] pulled = g.clone();
        for (int i = 0; i < w.length; i++) {
            pulled[i] += lambda * w[i];
        }
        return GradientDescent.step(w, pulled, eta);
    }

    /** Walk a loss f with decay: the way to the bottom of
     *  f(w) + lambda·‖w‖²/2. */
    public static double[] walk(ToDoubleFunction<double[]> f,
            double[] w0, double eta, double lambda,
            int steps, double h) {
        double[] w = w0.clone();
        for (int t = 0; t < steps; t++) {
            double[] g = Gradient.gradient(f, w, h);
            w = weightDecay(w, g, eta, lambda);
        }
        return w;
    }
}
```

## On the shelf

PyTorch: `torch.optim.SGD` with `weight_decay`; `torch.optim.AdamW` when the optimiser is Adam.

## Referee

`BkWeightDecay`: shrink-then-step equals one descent step on loss plus penalty, exactly in dyadic numbers; decay alone leaves 0.37; the walk settles at 1.6; on random bowls the settled point is (H + λI)⁻¹Ha and never longer than the bottom, while a negative penalty lengthens it; ηλ over 1 flips, over 2 grows; a decayed shift is dragged down.
