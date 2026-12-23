<!-- V3 · 2026-12-23 15:42 CST -->
# B-cross-validation · Cross-validation

Layer 2 · level 2 · keep or derive: DERIVE

## The pressure

With little data one held-out set is too small to trust: its score jumps with which rows happened to fall into it.

## The block

**Picture.** Every row takes a turn as the exam. Cut the rows into k piles, train on all but one, score the pile left out, and go round until each pile has been the exam once. Then average.

**Rule.** `CV = (1/k) Σ_f (error on fold f of the model fitted on the other k − 1 folds)`

- `k`: the number of folds, from 2 to n
- `k = n` is called leave-one-out

**Cost.** k fits, each on about `(k − 1)/k` of the rows, and every row scored once. Choosing among m settings costs `k · m` fits.

**Breaks when.** The rows are tied to each other: one person or document lands in two folds, or a random cut lets the future help predict the past. A program can look for a group id that appears in more than one fold.

**Unlocks.** nothing yet in this book.

## Logic, Fact and Story

**Logic** Derived from B-train-val-test. One held-out part gives an honest error for one model. Rotating the part uses every row as held-out data exactly once, so all n rows are scored, and no single held-out set decides the answer. Three cautions follow. The k training sets overlap, so the k scores are not independent, and the error bar `√(p(1 − p)/n)` of A-generalisation-gap is only a rough guide here. The models scored were trained on fewer rows than the model you will finally fit. And a setting chosen for its low CV score has a flattering score (A-generalisation-gap), so keep a test set outside the whole loop.

**Fact** none.

**Story** [label: documented] In 1974 Stone used the method both to choose predictors and to assess them, holding out one case at a time. He credited Mosteller and Tukey with the first clear general statement of the idea. [src: src-stone-1974]

## In numbers

Take the four targets 2, 3, 5, 6 and the simplest model: answer the mean of the rows you trained on. On its own training rows it scores 2.5 (DR-L1-015). Hold out one row at a time instead (k = 4). Holding out the 2 costs 7.11 (DR-L2a-005), holding out the 3 costs 1.78 (DR-L2a-006): one row alone says almost anything. The average over all four turns is 4.44 (DR-L2a-004). Report that figure: 2.5 only says how well the mean fits rows it has already seen.

With 100 rows and 5 folds each model trains on 80 (DR-L2a-007), and trying 10 settings takes 50 fits (DR-L2a-008).

## In code

The score is any function of the training rows and the held-out rows, so any model fits.

Uses: `TrainValTest`

```java
package atlas;

import java.util.Arrays;
import java.util.function.ToDoubleBiFunction;

/** Rotate the held-out part and average the scores. */
public class CrossValidation {
    /** k folds of the rows 0 to n-1, sizes within one of each
     *  other, in a seeded random order. */
    public static int[][] folds(int n, int k, long seed) {
        if (k < 2 || k > n) {
            throw new IllegalArgumentException("need 2 to n");
        }
        int[] rows = TrainValTest.shuffled(n, seed);
        int[][] out = new int[k][];
        int from = 0;
        for (int f = 0; f < k; f++) {
            int size = n / k + (f < n % k ? 1 : 0);
            out[f] = Arrays.copyOfRange(rows, from, from + size);
            from += size;
        }
        return out;
    }

    /** The mean of the k held-out scores. Each turn hands the
     *  score its training rows and its held-out rows. */
    public static double crossValidation(
            int n, int k, long seed,
            ToDoubleBiFunction<int[], int[]> score) {
        int[][] fold = folds(n, k, seed);
        double total = 0;
        for (int f = 0; f < k; f++) {
            int[] train = new int[n - fold[f].length];
            int at = 0;
            for (int g = 0; g < k; g++) {
                if (g != f) {
                    System.arraycopy(
                            fold[g], 0, train, at, fold[g].length);
                    at += fold[g].length;
                }
            }
            total += score.applyAsDouble(train, fold[f]);
        }
        return total / k;
    }
}
```

## On the shelf

NumPy: `numpy.array_split` (for the folds).

## Referee

`BkCrossValidation`: folds cut from the seeded shuffle, every row held out once; leave-one-out of the mean model against its closed form, (n/(n−1))² times the training error, with no refitting; the worked numbers 2.5, 7.11, 1.78 and 4.44; 80 rows a fit and 50 fits; training sets overlap; a group id scan finds a split group.
