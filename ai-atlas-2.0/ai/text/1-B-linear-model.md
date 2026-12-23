<!-- V3 · 2026-12-23 15:15 CST -->
# B-linear-model · A line with knobs

Layer 1 · level 1 · keep or derive: KEEP

## The pressure

You must say a number you have not seen: a score, a price, a time. A guess from nowhere cannot get better, because nothing in it can be changed.

## The block

**Picture.** A straight line with two knobs. One knob tilts it, the other lifts it. Turn a knob and every prediction moves. Learning is finding good settings.

**Rule.** `ŷ = w·x + b`

- `x`: the input, n numbers
- `w`: n weights, one per input
- `b`: the shift (also called bias or intercept)
- `ŷ` (say "y hat"): the prediction, one number

With one input this is the line `ŷ = w x + b`.

**Cost.** n multiply-adds for one prediction; n + 1 numbers to store.

**Breaks when.** The data bend. If the points do not lie on one straight line (or flat plane), no setting of the knobs hits them all.

**Unlocks.** B-mean-squared-error, B-linear-layer, B-logistic-regression, B-feature-maps, B-margin-classifier.

## Logic, Fact and Story

**Logic** The weighted sum is a dot product (A-dot-product). The shift lets the line miss the origin: without `b`, the input 0 would always give 0. The model is linear in its knobs: raise one weight by `δ` and the prediction rises by `δ` times that input.

**Fact** none.

**Story** [label: documented] In 1886 Francis Galton set the heights of about 930 children from 205 families against their parents' heights. A child stood about two thirds as far from the average as the parents' middle height did: a straight line, which he read off a smoothed table and called regression. [src: src-galton-1886]

## In numbers

This layer uses four points:

| x | 1 | 2 | 3 | 4 |
|---|---|---|---|---|
| target y | 2 | 3 | 5 | 6 |

Try the guess `w = 1, b = 1`. At x = 4 it says 5 (DR-L1-001). The target is 6, so it misses by 1.

With two inputs the sum just gets longer: weights 2 and −1, shift 3 and input (4, 5) give `2·4 − 1·5 + 3 = 6` (DR-L1-002).

## In code

Uses: `DotProduct`

```java
package atlas;

/** A line with knobs: one weight per input, and a shift. */
public class LinearModel {
    /** w·x + b: the prediction for one example x. */
    public static double linearModel(
            double[] w, double b, double[] x) {
        return DotProduct.dotProduct(w, x) + b;
    }
}
```

## On the shelf

PyTorch: `torch.nn.Linear` with one output.

## Referee

`BkLinearModel`: the prediction against exact whole-number sums; each knob moves the prediction by its nudge times the input; input 0 gives the shift; every bent triple of points is missed by the one line through two of them; the worked numbers.
