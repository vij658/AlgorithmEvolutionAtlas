<!-- V3 · 2026-12-23 15:46 CST -->
# B-overfitting-regularisation · Overfitting and its cures

Layer 2 · level 6 · keep or derive: KEEP

## The pressure

With enough knobs a model can copy every training row, noise and all. Training error falls to zero while error on new rows climbs.

## The block

**Picture.** A tailor who copies every crease of one customer's old coat makes a coat that fits nobody else. Fit the shape of the person, not the creases.

**Rule.** Overfitting: training error far below held-out error. Three cures:

1. **more data**, so the noise cannot be copied
2. **less capacity**, so there are fewer knobs to copy it with
3. **a penalty**: minimise `L(θ) + λ R(θ)`, where `R` grows with the size of the knobs

Choose capacity and `λ` on the validation rows.

**Cost.** One fit for each setting you try.

**Breaks when.** The validation rows are too few to tell settings apart. A program can compare the gap between two settings with the standard error of the score (A-generalisation-gap).

**Unlocks.** B-weight-decay, B-feature-maps, B-dropout, B-data-augmentation.

## Logic, Fact and Story

**Logic** A linear model with p knobs fits p training rows exactly, whatever their targets, when their feature rows are independent: a zero training error alone proves nothing. More rows than knobs force the fit to follow what the rows share. Fewer knobs take away freedom, and a penalty makes large knobs expensive. None of the three is free: too little freedom misses the real shape.

**Fact** none.

**Story** [label: documented] In 1991 Krogh and Hertz showed for linear networks why a penalty on the weights helps them generalise: it drops weight parts the task does not need and, set well, damps the effect of noise in the targets. [src: src-krogh-hertz-1991]

## In numbers

Of the four points, fit on the first three and keep `x = 4` for validation.

- A line: training error 0.056 (DR-L2a-047), squared miss at 4 of 0.11 (DR-L2a-046).
- Add `x²` as a feature: the curve passes through all three points, training error 0, and says 8 at `x = 4` (DR-L2a-048), a squared miss of 4 (DR-L2a-049).

Training error prefers the curve; the validation row prefers the line. Or fit a cubic through all four points and ask for `x = 5`: it says 4 (DR-L2a-050), although the targets only ever rose. The line of all four says 7.5 (DR-L2a-051).

## In code

`errors` gives the training and validation error for each number of columns, and `overfittingRegularisation` picks the number with the lowest validation error. Penalties are the next blocks.

Uses: `TrainValTest`, `LeastSquares`, `MeanSquaredError`

```java
package atlas;

import java.util.Arrays;

/** Capacity chosen on held-out rows: one cure of three. */
public class OverfittingRegularisation {
    /** For 1, 2, ... columns, given in order of capacity: fit
     *  on the training rows, then {error there, error on the
     *  validation rows}. */
    public static double[][] errors(double[][] x, double[] y,
            int[] train, int[] validation) {
        int most = Math.min(x[0].length, train.length - 1);
        double[][] out = new double[most][];
        for (int k = 1; k <= most; k++) {
            double[][] near = rows(x, train, k);
            double[][] far = rows(x, validation, k);
            double[] yn = pick(y, train);
            double[] knobs = LeastSquares.leastSquares(near, yn);
            out[k - 1] = new double[] {
                error(knobs, near, yn),
                error(knobs, far, pick(y, validation))};
        }
        return out;
    }

    /** The number of columns with the smallest error on rows
     *  held out by the seed. */
    public static int overfittingRegularisation(
            double[][] x, double[] y, int held, long seed) {
        int[][] part = TrainValTest.trainValTest(
                y.length, held, 0, seed);
        double[][] e = errors(x, y, part[0], part[1]);
        int best = 0;
        for (int k = 1; k < e.length; k++) {
            if (e[k][1] < e[best][1]) {
                best = k;
            }
        }
        return best + 1;
    }

    private static double error(
            double[] knobs, double[][] x, double[] y) {
        int n = knobs.length - 1;
        return MeanSquaredError.meanSquaredError(
                Arrays.copyOf(knobs, n), knobs[n], x, y);
    }

    private static double[][] rows(
            double[][] x, int[] which, int k) {
        double[][] out = new double[which.length][];
        for (int i = 0; i < which.length; i++) {
            out[i] = Arrays.copyOf(x[which[i]], k);
        }
        return out;
    }

    private static double[] pick(double[] y, int[] which) {
        double[] out = new double[which.length];
        for (int i = 0; i < which.length; i++) {
            out[i] = y[which[i]];
        }
        return out;
    }
}
```

## On the shelf

PyTorch: `weight_decay` in `torch.optim`.

## Referee

`BkOverfittingRegularisation`: p knobs fit any p independent rows exactly, in fractions; every capacity's training and validation errors against exact ones, training error never rising; the choice is the smallest validation error; more data shrinks the gap between held-out and training error; the worked numbers 0.056, 0.11, 8, 4, 4 and 7.5.
