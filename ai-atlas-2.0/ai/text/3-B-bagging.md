<!-- V4 · 2026-12-23 16:10 CST -->
# B-bagging · Bagging and random forests

Layer 3 · level 4 · keep or derive: DERIVE

## The pressure

A deep tree chooses its questions one after another from a few rows. Change some rows and the first question may change, and everything under it. So its guesses swing a lot from one training set to the next: high variance (B-bias-variance).

## The block

**Picture.** Ask many doctors who each saw a slightly different set of past patients, then take the vote. Each one's odd habits cancel; what all of them saw stays.

**Rule.** `answer(x) = vote of T_1(x), ..., T_B(x)` (for numbers, their average), with

`Var(average) = ρ·σ² + (1 − ρ)·σ² / B`

- `T_b`: a deep tree grown on n rows drawn with replacement
- `σ²`: the variance of one tree's answer at x; `ρ`: the correlation of two trees' answers
- random forest: each question may look at only m of the p features, drawn afresh

**Cost.** B times the training and answering of one tree. The trees do not depend on each other, so they can be grown side by side.

**Breaks when.** The trees are near copies (`ρ` near 1), say because one feature is so strong that every tree asks it first. Or the single tree is wrong on average, as very shallow trees often are: averaging leaves bias as it is. A program can measure how often two trees agree.

**Unlocks.** none.

## Logic, Fact and Story

**Logic** Derived from B-bias-variance and A-large-numbers. Every resample is drawn the same way, so every tree's answer has the same mean, and so does the average: it keeps the bias of one such tree. The variance of the average of B answers of variance `σ²` and pairwise correlation `ρ` is `(1/B²)·(B·σ² + B·(B−1)·ρ·σ²)`, which is the rule above. With `ρ = 0` it is the `σ²/B` of independent samples. Resamples share rows, so their trees tend to agree (`ρ > 0`), and no number of trees removes `ρ·σ²`. Random features push trees apart and lower `ρ`, though each single tree may grow weaker.

**Fact** none.

**Story** [label: documented] In 1996 Breiman introduced bagging: fit the predictor on many bootstrap resamples, then average numbers or let classes vote. He found that it helps most when the method is unstable, so that small changes in the data swing the result. [src: src-breiman-1996]

## In numbers

- One resample of 1000 rows leaves a given row out with chance 0.368 (DR-L3a-020). Those rows can test that tree.
- With `σ² = 1` and `ρ = 0.3`, ten trees give variance 0.37 (DR-L3a-021) and a hundred give 0.307 (DR-L3a-022). The floor is 0.3.
- Three voters, each wrong 3 times in 10: their majority is wrong only when two or three err, with chance 0.216 (DR-L3a-023) if the mistakes are independent. Shared mistakes shrink that gain.

## In code

`bagging` grows the forest with the tree grower of B-decision-tree and `someOf` draws the features of one question. `vote` answers, `disagreement` is the variance of the single trees' answers at one x, `averageVariance` is the rule and `leftOut` the chance a row is missed.

Uses: `DecisionTree`, `SeededRandomness`, `BiasVariance`, `LargeNumbers`

```java
package atlas;

import java.util.Arrays;

/** Many deep trees, each grown on a resample of the rows,
 *  that answer together. */
public class Bagging {

    /** n row numbers drawn at random, with replacement. */
    public static int[] resample(int n, SeededRandomness r) {
        int[] rows = new int[n];
        for (int i = 0; i < n; i++) {
            rows[i] = (int) (r.nextDouble() * n);
        }
        return rows;
    }

    /** m of the features 0 to p-1, no two the same: all that
     *  one question of a random forest may look at. */
    public static int[] someOf(
            int p, int m, SeededRandomness r) {
        int[] all = DecisionTree.all(p);
        for (int i = 0; i < m; i++) {
            int j = i + (int) (r.nextDouble() * (p - i));
            int held = all[i];
            all[i] = all[j];
            all[j] = held;
        }
        return Arrays.copyOf(all, m);
    }

    /** Trees on resamples. Each question sees m features:
     *  m = all of them is plain bagging. */
    public static DecisionTree.Node[] bagging(double[][] x,
            int[] y, int trees, int depth, int m, long seed) {
        SeededRandomness r = new SeededRandomness(seed);
        DecisionTree.Node[] forest =
                new DecisionTree.Node[trees];
        for (int t = 0; t < trees; t++) {
            int[] rows = resample(y.length, r);
            forest[t] = DecisionTree.grow(x, rows, depth,
                    DecisionTree.surprise(y),
                    DecisionTree.majority(y),
                    () -> someOf(x[0].length, m, r));
        }
        return forest;
    }

    /** The label most trees give (a tie goes to the smaller
     *  label). Labels are 0, 1, 2, ... */
    public static int vote(
            DecisionTree.Node[] forest, double[] x) {
        int top = 0;
        double[] said = answers(forest, x);
        for (double a : said) {
            top = Math.max(top, (int) a);
        }
        int[] count = new int[top + 1];
        for (double a : said) {
            count[(int) a]++;
        }
        int best = 0;
        for (int c = 1; c <= top; c++) {
            if (count[c] > count[best]) {
                best = c;
            }
        }
        return best;
    }

    /** The variance of the single trees' answers at x,
     *  for labels 0 and 1. */
    public static double disagreement(
            DecisionTree.Node[] forest, double[] x) {
        double[] said = answers(forest, x);
        double mean = 0;
        for (double a : said) {
            mean += a / said.length;
        }
        return BiasVariance.missFrom(mean, said);
    }

    /** Variance of the average of many trees, each answer of
     *  variance sigma2, any two of correlation rho. */
    public static double averageVariance(
            double sigma2, double rho, int trees) {
        double se = LargeNumbers.standardError(
                Math.sqrt(sigma2), trees);
        return rho * sigma2 + (1 - rho) * se * se;
    }

    /** The chance that one resample of n rows leaves a given
     *  row out: (1 - 1/n)^n. */
    public static double leftOut(int n) {
        return Math.pow(1 - 1.0 / n, n);
    }

    private static double[] answers(
            DecisionTree.Node[] forest, double[] x) {
        double[] said = new double[forest.length];
        for (int t = 0; t < forest.length; t++) {
            said[t] = DecisionTree.predict(forest[t], x);
        }
        return said;
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkBagging`: the variance rule over every answer pattern of small correlated voters; three voters: copying one another hurts, though a rare common error can leave the majority better; resamples miss (1 − 1/n)^n; fully grown trees reveal their samples; each question sees a fresh draw of m features; votes and disagreement; the worked numbers.
