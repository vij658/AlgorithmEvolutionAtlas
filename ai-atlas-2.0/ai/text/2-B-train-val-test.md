<!-- V2 · 2026-12-23 15:37 CST -->
# B-train-val-test · Train, validation and test

Layer 2 · level 1 · keep or derive: KEEP

## The pressure

At the end of layer 1 the line was scored on the very points it learned from. A model that had only stored those four answers would score a perfect zero and know nothing. To see how good a model is, you need rows it has never seen.

## The block

**Picture.** An exam made from the homework says nothing about the student. So split the questions before anyone starts: one pile to learn from, one to choose with, one sealed until the end.

**Rule.** `shuffle the n rows by a seed, then cut: train | validation | test`

- train: the knobs are fitted here
- validation: you choose between models and settings here
- test: scored once, at the very end

No row sits in two piles. A mean, a scale or a word list that you compute from data comes from train only.

**Cost.** `n − 1` swaps. The model learns from `n − v − t` rows, where v and t are the two held-out sizes.

**Breaks when.** A copy or near-copy of a training row sits in a held-out pile; rows from one person or one day are spread over piles; or the future helps predict the past. Exact copies can be counted.

**Unlocks.** B-cross-validation, B-overfitting-regularisation, B-decision-tree, B-early-stopping, B-hyperparameter-search, B-distribution-shift, B-feature-attribution, B-reproducible-experiment.

## Logic, Fact and Story

**Logic** A held-out error estimates the error on new data only if those rows played no part in any choice (A-generalisation-gap). Choosing among many models by their validation score bends that score too, because the winner is partly lucky. So a third pile is kept for one last look. A leak of any kind brings the flattery back.

**Fact** The shuffle rebuilds the formula of `java.util.Random`, so one seed gives one split on every Java machine (F-A0-011, read 2026-12-23).

**Story** [label: independent] In 1931 Larson warned that a method judged on the data that built it looks too good. A 2009 survey of cross-validation traces the habit of holding data out to psychology and to that warning. [src: src-arlot-celisse-2009]

## In numbers

Say a model's true error on new rows is 0.2. On 150 test rows the measured rate wobbles with a standard error of about 0.033 (DR-L2a-001). On 600 rows it is about 0.016 (DR-L2a-002): four times the rows, half the wobble.

Now let 30 of the 150 test rows be copies of training rows that the model has memorised. It never misses them, so its expected score is 0.16 instead of 0.2 (DR-L2a-003). The model is the same; only the leak changed.

## In code

Uses: `SeededRandomness`, `GeneralisationGap`

```java
package atlas;

import java.util.Arrays;

/** Split once, by seed; the test rows shape no choice. */
public class TrainValTest {
    /** The numbers 0 to n-1, shuffled by the seed. */
    public static int[] shuffled(int n, long seed) {
        SeededRandomness r = new SeededRandomness(seed);
        int[] rows = new int[n];
        for (int i = 0; i < n; i++) {
            rows[i] = i;
        }
        for (int i = n - 1; i > 0; i--) {
            int j = (int) (r.nextDouble() * (i + 1));
            int held = rows[i];
            rows[i] = rows[j];
            rows[j] = held;
        }
        return rows;
    }

    /** {train, validation, test}: three lists of row numbers
     *  with no row in two of them. */
    public static int[][] trainValTest(
            int n, int validation, int test, long seed) {
        if (validation < 0 || test < 0
                || validation + test >= n) {
            throw new IllegalArgumentException("no room");
        }
        int[] rows = shuffled(n, seed);
        int train = n - validation - test;
        return new int[][] {
            Arrays.copyOfRange(rows, 0, train),
            Arrays.copyOfRange(rows, train, train + validation),
            Arrays.copyOfRange(rows, train + validation, n)
        };
    }

    /** The leak check: held-out rows that also sit, value for
     *  value, among the training rows. */
    public static int leaked(
            double[][] x, int[] train, int[] held) {
        int found = 0;
        for (int h : held) {
            for (int t : train) {
                if (Arrays.equals(x[h], x[t])) {
                    found++;
                    break;
                }
            }
        }
        return found;
    }

    /** {error rate, its standard error} on a held-out set. */
    public static double[] heldOut(boolean[] wrong) {
        double e = GeneralisationGap.heldOutError(wrong);
        double se = GeneralisationGap.standardError(
                e, wrong.length);
        return new double[] {e, se};
    }
}
```

## On the shelf

PyTorch: `torch.utils.data.random_split`.

## Referee

`BkTrainValTest`: one seed gives the JDK's own split; three piles with no shared row; every order of three rows equally likely, while a broken shuffle fails the same test; the leak count against a hash set; the wobble of 0.033 and 0.016 and the leaked score of 0.16, simulated; a winner chosen on validation is flattered there, not on test.
