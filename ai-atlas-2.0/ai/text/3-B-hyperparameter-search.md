<!-- V2 · 2026-12-23 16:03 CST -->
# B-hyperparameter-search · Searching the hyperparameters

Layer 3 · level 2 · keep or derive: DERIVE

## The pressure

The step size η, the penalty λ of weight decay and the batch size B have no slope the training loop can follow: they are fixed before the loss is even computed. Choose them by training error and you pick the setting that memorises best. Choose them by test error and the test rows stop being honest.

## The block

**Picture.** Before a race you try several pairs of shoes on the practice track, keep the pair that ran fastest, and only then run the real race, once. The practice track is the validation pile; the race is the test pile.

**Rule.**

- draw each knob at random: `s_k = lo_k + u (hi_k − lo_k)`, or on a log scale `s_k = exp(ln lo_k + u (ln hi_k − ln lo_k))`, with u uniform in [0, 1)
- train on the train rows with the setting s; score it on the validation rows: `e(s)`
- after T trials keep `s* = argmin e(s)`; score s* once on the test rows
- a full grid with v values for each of d knobs needs `v^d` trials (A-counting-sequences)

**Cost.** T complete trainings. A grid costs `v^d`, which grows by a factor v with every knob added.

**Breaks when.** The winner lies at the edge of the range searched, so the best setting may be outside it; or the validation pile is reused for so many trials that the winner's validation error sits clearly below its test error. Both can be checked by a program.

**Unlocks.** none yet in this tree.

## Logic, Fact and Story

**Logic** A grid of `T = v^d` trials tries only v different values of each knob. T random trials try T different values of each knob. When one knob matters and the rest do nothing, a 3 by 3 grid tries 3 values of the knob that matters, and 9 random trials try 9. If the good settings fill a fraction q of the box, each independent trial misses with chance `1 − q`, so all T miss with chance `(1 − q)^T` and at least one hits with `1 − (1 − q)^T`, whatever d is. A seed makes the draws repeatable (A-seeded-randomness). Step sizes and penalties matter by their ratio, so 0.001 to 0.01 is as big a move as 0.01 to 0.1: draw their logarithms. The validation score of the winner is the best of T lucky draws and flatters it, which is why the test pile is opened only once (B-train-val-test).

**Fact** F-A0-019 (as of 2026-12-23): Bergstra and Bengio reported in 2012 that random search matched or beat grid search in a fraction of the time.

**Story** [label: documented] In 2012 Bergstra and Bengio showed that on each data set only a few hyperparameters matter much, but which ones changes from set to set, so a grid spends most of its trials varying knobs that do nothing. They offered random search as the baseline any cleverer method has to beat. [src: src-random-search-2012]

## In numbers

Three knobs with five values each make a grid of 125 trials (DR-L3c-001), and each knob still sees only five values. Sixty random trials land at least once in the best 5 percent of the box with chance about 0.954 (DR-L3c-002), however many knobs there are.

## In code

You bring a `Score` that trains on the train rows and returns the validation error; the search draws the settings and keeps the best. `splits` makes the three piles, and `hitChance` is the formula of the Logic.

Uses: `CountingSequences`, `SeededRandomness`, `TrainValTest`

```java
package atlas;

import java.math.BigInteger;
import java.util.Arrays;

/** Knobs the slope cannot turn: try settings at random, keep
 *  the one that does best on the validation rows. */
public class HyperparameterSearch {
    /** The validation error of one setting of the knobs. */
    public interface Score {
        double validationError(double[] setting);
    }

    /** Trials a full grid needs: values per knob, to the power
     *  of the number of knobs. */
    public static BigInteger gridTrials(int values, int knobs) {
        return CountingSequences.countingSequences(values, knobs);
    }

    /** One draw between lo and hi. On a log scale, 0.001 to 0.01
     *  gets as many draws as 0.01 to 0.1. */
    public static double draw(
            SeededRandomness r, double lo, double hi, boolean log) {
        double u = r.nextDouble();
        if (log) {
            double a = Math.log(lo);
            return Math.exp(a + u * (Math.log(hi) - a));
        }
        return lo + u * (hi - lo);
    }

    /** Random search: the best setting of the trials drawn by
     *  the seed, with its validation error added at the end. */
    public static double[] hyperparameterSearch(
            Score score, double[] lo, double[] hi, boolean[] log,
            int trials, long seed) {
        if (trials < 1) {
            throw new IllegalArgumentException("no trials");
        }
        SeededRandomness r = new SeededRandomness(seed);
        double[] best = null;
        double bestError = Double.POSITIVE_INFINITY;
        for (int t = 0; t < trials; t++) {
            double[] s = new double[lo.length];
            for (int k = 0; k < lo.length; k++) {
                s[k] = draw(r, lo[k], hi[k], log[k]);
            }
            double e = score.validationError(s);
            if (best == null || e < bestError) {
                best = s;
                bestError = e;
            }
        }
        double[] out = Arrays.copyOf(best, best.length + 1);
        out[best.length] = bestError;
        return out;
    }

    /** {train, validation, test}: search on validation, and
     *  score only the winner, once, on test. */
    public static int[][] splits(
            int n, int validation, int test, long seed) {
        return TrainValTest.trainValTest(n, validation, test, seed);
    }

    /** The chance that at least one of n random trials lands in
     *  a region that holds the fraction q of the space. */
    public static double hitChance(double q, int n) {
        return 1 - Math.pow(1 - q, n);
    }
}
```

## On the shelf

`numpy.random.Generator` for the draws: its `uniform` method on lo and hi, or on their logarithms for a log scale.

## Referee

`BkHyperparameterSearch`: grid counts multiplied out (125, 216); the search replayed by hand from its seed; log draws put half of 0.001 to 0.1 below 0.01, plain ones an eleventh; 60 trials hit 5 percent of the box at 0.954 in 1, 3 and 6 knobs; a winner over useless knobs flattered on validation but not on test.
