<!-- V2 · 2026-12-23 15:36 CST -->
# B-gradient-clipping · Capping the size of a step

Layer 3 · level 12 · keep or derive: KEEP

## The pressure

One strange batch can give a gradient far larger than usual. It throws the weights away from where they were and lingers in the optimiser state.

## The block

**Picture.** A leash on the whole arrow: if it is too long, shorten it to the limit and keep its direction. Short arrows are left alone.

**Rule.** `if ‖g‖ > c: g ← g · c/‖g‖`, where ‖g‖ is the root of the sum of squares over all entries of all weight arrays together and c is the limit.

**Cost.** one pass over the P entries of g; no extra memory.

**Breaks when.** g holds an infinity or a not-a-number, which no factor repairs; or each array is clipped on its own, which turns the direction.

**Unlocks.** B-divergence-recovery.

## Logic, Fact and Story

**Logic** After the rule ‖g‖ is at most c, and every entry has the same factor, so the direction is unchanged. With plain gradient descent this bounds the step by η·c. With Adam the size of a move is already normalised, but a spike still enters v with its square and then holds later moves down for a long time, and it enters m and pushes on. Clipping keeps the spike out of both. Sum slices first, then clip the total.

**Fact** F-S1-029: Pascanu and others proposed rescaling the gradient when its norm is too large, against exploding gradients in recurrent networks, as of 2026-12-23. F-S1-114: PyTorch asks for scaled gradients to be unscaled before clipping, as of 2026-12-23.

**Story** [label: documented] Pascanu, Mikolov and Bengio proposed it for recurrent networks in 2012 [src: src-pascanu-2012].

## In numbers

g = (3, 4, 12) has length 13. With c = 1 the factor is 1/13 = 0.076923 (drill DR-L3a-007) and the class leaves a vector of length 1. An entry of v fed by one spike, with nothing after it, needs about 692.8 steps to fall to half (drill DR-L3a-008).

## In code

Uses: `TrainingStep`

```java
package atlas;

/** If the length of the whole gradient passes the limit, shrinks every entry by one common factor. */
public class GradientClipping {
    /** Clips the gradient in place and returns the length it had before. */
    public static double gradientClipping(double[] gradient, double limit) {
        double norm = norm(gradient);
        if (Double.isNaN(norm) || Double.isInfinite(norm)) {
            throw new ArithmeticException("the gradient is not finite");
        }
        if (norm > limit) {
            for (int i = 0; i < gradient.length; i++) {
                gradient[i] *= limit / norm;
            }
        }
        return norm;
    }

    public static double norm(double[] x) {
        double sum = 0;
        for (double value : x) {
            sum += value * value;
        }
        return Math.sqrt(sum);
    }

    /** A training step with the clip between the gradient and the update. */
    public static double step(double[] weights, TrainingStep.Objective objective, TrainingStep.State state,
            double rate, double decay, double limit) {
        double[] gradient = new double[weights.length];
        double loss = objective.lossAndGradient(weights, gradient);
        gradientClipping(gradient, limit);
        TrainingStep.update(weights, gradient, state, rate, decay);
        return loss;
    }
}
```

## On the shelf

`torch.nn.utils.clip_grad_norm_`.

## Referee

`BkGradientClipping` (identity): one common factor and length at most c on random arrows, clipping parts apart turns the arrow, step is clip then update, not-finite refused, factor 1/13, a spike in v halving after 693 steps.
