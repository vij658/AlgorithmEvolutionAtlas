<!-- V3 · 2026-12-23 15:53 CST -->
# B-loss-scaling · Scaling the loss to keep small gradients

Layer 3 · level 13 · keep or derive: DERIVE

## The pressure

In a short format a gradient of 0.00000001 is stored as zero, so its weight never moves. Many such entries stall the run without any error message.

## The block

**Picture.** Turn the volume up before recording and down on playback. Multiply the loss by S, run backward, divide the gradient by S in wide numbers. If anything overflows, throw the take away and turn S down.

**Rule.** `g = R(S·∇L) / S` since ∇(S·L) = S·∇L. If any entry is infinite or not a number: skip the update and set S ← S/2. After T clean steps: S ← 2·S. R is rounding to the short format.

**Cost.** one multiplication of the loss and one division per weight each step; a skipped step wastes one forward and backward pass.

**Breaks when.** S·g passes the largest number of the format (the step is skipped); S·g is still below the smallest (the entry is still lost); or clipping is applied before dividing by S, so the limit means something else.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** The gradient is linear in the loss, so scaling the loss by S scales every entry by S and changes no direction. Rounding happens while the entries are large; the division happens in wide numbers. Skipping and halving is a search for the largest safe S, and growing it again recovers range when the gradients shrink.

**Fact** F-S1-113: Micikevicius and others multiplied the loss by a factor to keep small 16-bit gradients from turning into zero, and divided it out before updating, as of 2026-12-23.

F-S1-114: PyTorch asks for unscaling before any clipping, and skips a step whose gradients hold infinities or not-a-numbers, as of 2026-12-23.

**Story** [label: documented] The same 2017 paper that kept wide weights also scaled the loss to rescue small gradients [src: src-micikevicius-2017].

## In numbers

With 11 significant bits and smallest exponent −14 (largest 15), the smallest positive number is 2^(−24), about 0.0000000596. A gradient of 0.00000001 rounds to 0. With S = 1024 the product 0.00001024 (drill DR-L3b-003) is held as about 0.00001025 and comes back as about 0.000000010012. A gradient of 100 times 1024 overflows and the step is skipped.

## In code

Uses: `MixedPrecision`, `TrainingStep`

```java
package atlas;

/** Multiply the loss by S before the backward pass, divide the gradient by S before the update. */
public class LossScaling {
    /** S and the count of clean steps since it last changed. */
    public static class Scale {
        public double factor;
        public int clean;

        public Scale(double factor) {
            this.factor = factor;
        }
    }

    /**
     * The gradient as it comes back through the short format, or null if an entry overflowed.
     * A loss times S has a gradient times S, so scaling the gradient here stands for scaling the loss.
     */
    public static double[] lossScaling(double[] gradient, double factor, MixedPrecision.Format f) {
        double[] out = new double[gradient.length];
        for (int i = 0; i < out.length; i++) {
            double held = MixedPrecision.round(gradient[i] * factor, f);
            if (Double.isNaN(held) || Double.isInfinite(held)) {
                return null;
            }
            out[i] = held / factor;
        }
        return out;
    }

    /** Skips the step and halves S on overflow; doubles S after `interval` clean steps. */
    public static boolean step(double[] master, TrainingStep.Objective objective, TrainingStep.State state,
            double rate, double decay, MixedPrecision.Format f, Scale scale, int interval) {
        double[] gradient = new double[master.length];
        objective.lossAndGradient(MixedPrecision.round(master, f), gradient);
        double[] back = lossScaling(gradient, scale.factor, f);
        if (back == null) {
            scale.factor /= 2;
            scale.clean = 0;
            return false;
        }
        TrainingStep.update(master, back, state, rate, decay);
        if (++scale.clean == interval) {
            scale.factor *= 2;
            scale.clean = 0;
        }
        return true;
    }
}
```

## On the shelf

`torch.amp.GradScaler`.

## Referee

`BkLossScaling` (identity): the scaled gradient against an 11-bit rounding built from its binade, skip, halve and double against a second state machine, the page numbers, clipping order.
