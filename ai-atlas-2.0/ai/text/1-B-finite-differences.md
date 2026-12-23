<!-- V3 · 2026-12-23 15:14 CST -->
# B-finite-differences · Slope by finite differences

Layer 1 · level 1 · keep or derive: DERIVE

## The pressure

A slope worked out by hand can be wrong: one sign slips, one term is lost. Every step built on it then goes the wrong way. You need a second road to the slope that does not use your algebra.

## The block

**Picture.** Stand at x. Step a tiny way forward and a tiny way back. How much did f change for each unit walked? That is the slope, measured instead of derived.

**Rule.** `f′(x) ≈ (f(x + h) − f(x − h)) / (2h)`, one input at a time. Choose the nudge `h = ∛u · max(1, |x|)`, where `u` is the gap between 1 and the next double.

**Cost.** `2n` calls of f for n inputs.

**Breaks when.** `x + h == x` (the nudge vanishes), f has a kink within h of x, or f carries a large constant that swamps the change.

**Unlocks.** B-autodiff.

## Logic, Fact and Story

**Logic** For a smooth f, calculus carries the guess of A-gradient to more terms: `f(x ± h) = f(x) ± h f′ + h² f″/2 ± h³ f‴/6 + ...`. Subtract the minus version from the plus version and divide by `2h`: the result is `f′ + h² f‴/6`, so the formula error shrinks like `h²`. But each value of f is rounded (A-float-precision), with an error near `u |f|`, and dividing by `h` blows that up to about `u |f| / h`. When x and f are near size 1, the two together are smallest near `h = ∛u`.

**Fact** A Java `double` carries 53 bits of precision and rounds to the nearest value it can hold, a tie going to the even one (F-A0-008, F-A0-009, read 2026-12-23).

**Story** [label: independent] Brook Taylor's 1715 book brought the calculus of finite differences into mathematics. The same book holds what is now called the Taylor series, the very expansion used above. [src: src-taylor-mactutor]

## In numbers

Take `f(x) = x³` at x = 1. The true slope is 3.

| nudge h | measured slope | drill |
|---|---|---|
| 0.001 | 3.000001 | DR-L1-005 |
| 1e-13 | 2.99927 | DR-L1-006 |
| 1e-17 | 0 | DR-L1-007 |

The first miss comes from the formula. The second comes from rounding. In the third, `1 ± 1e-17` is still 1, so nothing moved. (`1e-17` means 10 to the power −17.) The class below uses `∛u`, about 0.000006 (DR-L1-008).

## In code

The class returns the worst gap between your slopes and the measured ones. A small gap means they agree.

Uses: `Gradient`, `FloatPrecision`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Test a slope made by hand against one that is measured. */
public class FiniteDifferences {
    /** The nudge for sizes near 1: the cube root of the gap
     *  between 1 and the next double. */
    public static double nudge() {
        return Math.cbrt(FloatPrecision.floatPrecision(1.0));
    }

    /** The worst gap between the hand-made slopes and the
     *  measured ones; large slopes are compared in ratio. */
    public static double finiteDifferences(
            ToDoubleFunction<double[]> f,
            double[] x, double[] hand) {
        if (hand.length != x.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double size = 1;
        for (double v : x) {
            size = Math.max(size, Math.abs(v));
        }
        double[] seen = Gradient.gradient(f, x, nudge() * size);
        double worst = 0;
        for (int i = 0; i < x.length; i++) {
            double scale = Math.max(1, Math.abs(hand[i]));
            double gap = Math.abs(seen[i] - hand[i]) / scale;
            worst = Math.max(worst, gap);
        }
        return worst;
    }
}
```

## On the shelf

PyTorch: `torch.autograd.gradcheck`.

## Referee

`BkFiniteDifferences`: the exact error of the central difference on cubics, where a one-sided difference fails; the cube-root nudge against one 100 times larger; the three worked slopes of x³; right slopes pass and a slope off by one millionth is caught; the count of calls; the vanished nudge, the kink and the swamping constant.
