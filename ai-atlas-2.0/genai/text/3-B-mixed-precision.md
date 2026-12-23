<!-- V3 · 2026-12-23 15:53 CST -->
# B-mixed-precision · Computing in short floats

Layer 3 · level 12 · keep or derive: KEEP

## The pressure

Full-width numbers take memory and time in every matrix product. Cutting all of them to a short format breaks training in another way: a small update added to a weight near one rounds back to the old weight.

## The block

**Picture.** Work on a rough copy, keep a fine ledger. The forward and backward passes read short numbers. The optimiser writes into wide weights, where small changes add up.

**Rule.** `g = R(∇L(R(W)))`, `W ← update(W, g)`: W the wide master weights, R rounding to the nearest number of the short format (ties to even), ∇L the gradient, update one TrainingStep in wide arithmetic.

**Cost.** one wide copy of W on top of the short one; the matrix products run at the short width.

**Breaks when.** the update is stored in the short format, so a change below half the spacing is lost; or a value passes the largest number of the format and becomes infinite; or a gradient falls below the smallest and becomes zero (see B-loss-scaling).

**Unlocks.** B-loss-scaling.

## Logic, Fact and Story

**Logic** A format with p significant bits has spacing 2^(1−p) just above 1. Adding less than half of that to 1 and rounding gives 1 again, however many times it is done, while wide numbers keep the sum (ai/A-float-precision). The class rounds only the weights going in and the gradient coming out; it does not imitate rounding inside each product.

**Fact** F-S1-112: Micikevicius and others did the arithmetic in 16 bits and applied updates to a master copy of the weights in 32 bits, as of 2026-12-23.

**Story** [label: documented] A 2017 paper set out to train with 16-bit arithmetic and kept a 32-bit copy of the weights so that small updates survived [src: src-micikevicius-2017].

## In numbers

Take a short format that keeps 11 significant binary digits (bits): the spacing above 1 is 0.0009765625 (drill DR-L3b-002). Add 0.0001 to a weight of 1, a hundred times, rounding each time: it is still 1.0. The wide copy reaches 1.01.

## In code

Uses: `TrainingStep`

```java
package atlas;

/** Gradients and the forward copy in a short format; the weights that are updated stay wide. */
public class MixedPrecision {
    /** A binary format: significant bits, and the lowest and highest exponent of a normal number. */
    public static class Format {
        public final int precision;
        public final int minExponent;
        public final int maxExponent;

        public Format(int precision, int minExponent, int maxExponent) {
            this.precision = precision;
            this.minExponent = minExponent;
            this.maxExponent = maxExponent;
        }
    }

    /** The nearest number of the format, ties to even; too large becomes infinite, too small zero. */
    public static double round(double x, Format f) {
        if (x == 0 || Double.isNaN(x) || Double.isInfinite(x)) {
            return x;
        }
        double step = Math.scalb(1.0, Math.max(Math.getExponent(x), f.minExponent) - f.precision + 1);
        double r = Math.rint(x / step) * step;
        return Math.abs(r) >= Math.scalb(1.0, f.maxExponent + 1) ? Math.copySign(Double.POSITIVE_INFINITY, x) : r;
    }

    public static double[] round(double[] x, Format f) {
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = round(x[i], f);
        }
        return out;
    }

    /** One step: forward and backward on a short copy, the update on the wide weights. Returns the loss. */
    public static double mixedPrecision(double[] master, TrainingStep.Objective objective,
            TrainingStep.State state, double rate, double decay, Format f) {
        double[] gradient = new double[master.length];
        double loss = objective.lossAndGradient(round(master, f), gradient);
        TrainingStep.update(master, round(gradient, f), state, rate, decay);
        return loss;
    }
}
```

## On the shelf

`torch.autocast` chooses the width operation by operation.

## Referee

`BkMixedPrecision` (exhaustive): rounding against a search of every 11-bit number and against float, one step on wide weights in closed form, 1 + 0.0001 lost short and kept wide, overflow and underflow.
