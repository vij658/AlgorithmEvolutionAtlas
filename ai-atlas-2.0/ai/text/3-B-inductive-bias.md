<!-- V2 · 2026-12-23 15:52 CST -->
# B-inductive-bias · Every learner assumes something

Layer 3 · level 8 · keep or derive: DERIVE

## The pressure

A straight line, a curve and a tree learn the same four points of layer 1 and agree closely on them. Asked about x = 10, they answer 14.5, −121 and 6. Which one is right? The four points cannot say.

## The block

**Picture.** Three pupils copy the same four answers, then meet a fifth question. One carries the trend on, one repeats the last answer, one draws a wiggly curve through every point. Only the world knows who was right.

**Rule.** `(1/|W|)·Σ_(w in W) accuracy(learner, w) = 1/2`

- `W`: every way of giving yes-or-no labels to the inputs not seen
- accuracy: the share of those unseen labels the learner gets right in world w

So over all worlds no learner beats another. A learner wins only in worlds that match what it assumes. A straight line assumes the change goes on evenly. A tree assumes a few boxes with sides along the axes, flat beyond the rows. A polynomial of degree k assumes a smooth shape of that degree.

**Cost.** Nothing extra: the assumption is built into the model. Testing it costs held-out rows.

**Breaks when.** The assumption does not fit the world. A program can test it on held-out rows, above all rows from where the model will be used, here beyond the training range.

**Unlocks.** none.

## Logic, Fact and Story

**Logic** Derived from A-no-free-lunch. Fix the training labels: the learner's guesses are then fixed, while the unseen labels run over every pattern, so each guess is right in half of them. The rows alone never prefer one learner. What breaks the tie is an assumption about the world: B-feature-maps assumes that some chosen products carry the pattern, B-decision-tree that it is a few boxes. Choose the learner whose habit matches what you know, then check it on held-out rows.

**Fact** none.

**Story** [label: independent] In 1982 Utgoff and Mitchell used the word bias for anything that steers a concept learner's guesses beyond its training instances. Citing Mitchell's 1980 report on why biases are needed, they said that a learner without bias classifies unseen cases no better than random guessing. [src: src-utgoff-mitchell-1982]

## In numbers

Rows `x = 1, 2, 3, 4` with `y = 2, 3, 5, 6`, asked at x = 10:

- the straight line says 14.5 (DR-L3a-028), with a training error of 0.05 (DR-L3a-030)
- the cubic through all four says −121 (DR-L3a-029)
- a tree with one leaf per row says 6, the value of the last row

Now yes-or-no labels on 8 inputs, the first 4 seen. Over all labellings a tree makes 1024 guesses and gets exactly 512 right (DR-L3a-032), as any learner does. Over the worlds where the labels step from 0 to 1 once, it gets 0.72 of its guesses right (DR-L3a-031).

## In code

`inductiveBias` returns the line, the degree-k fit and the tree at one new input. `treeScore` runs the tree as the learner of A-no-free-lunch on any set of labellings, and `steps` builds the step worlds.

Uses: `FeatureMaps`, `DecisionTree`, `MeanSquaredError`, `NoFreeLunch`

```java
package atlas;

import java.util.function.Function;

/** The same rows, different habits, different answers where
 *  there are no rows. The rows cannot choose between them. */
public class InductiveBias {

    /** {straight line, polynomial of the degree, tree} at one
     *  new input, all learned from the same rows. */
    public static double[] inductiveBias(double[][] x,
            double[] y, int degree, double[] at) {
        return new double[] {
            polynomial(x, y, 1, at),
            polynomial(x, y, degree, at),
            DecisionTree.predict(tree(x, y), at)};
    }

    /** Least squares on all products up to the degree. */
    public static double polynomial(double[][] x, double[] y,
            int degree, double[] at) {
        double[] knobs = FeatureMaps.fit(
                FeatureMaps.lift(x, degree), y);
        return FeatureMaps.predict(
                knobs, FeatureMaps.featureMaps(at, degree));
    }

    /** A tree for numbers, grown as deep as the rows go. */
    public static DecisionTree.Node tree(
            double[][] x, double[] y) {
        return DecisionTree.grow(x, DecisionTree.all(y.length),
                y.length, rows -> spread(y, rows),
                rows -> mean(y, rows),
                DecisionTree.every(x[0].length));
    }

    /** The tree as a learner of A-no-free-lunch: shown the
     *  labels of inputs 0..t-1, it labels t..m-1. */
    public static Function<int[], int[]> treeLearner(int m) {
        return seen -> {
            double[][] x = new double[seen.length][];
            for (int i = 0; i < seen.length; i++) {
                x[i] = new double[] {i};
            }
            DecisionTree.Node tree = DecisionTree.decisionTree(
                    x, seen, seen.length);
            int[] guess = new int[m - seen.length];
            for (int i = 0; i < guess.length; i++) {
                double[] next = {seen.length + i};
                guess[i] = (int) DecisionTree.predict(tree, next);
            }
            return guess;
        };
    }

    /** {right guesses, guesses made} of the tree on unseen
     *  inputs, over the given labellings of m inputs. */
    public static long[] treeScore(int m, int t, long[] worlds) {
        return NoFreeLunch.score(m, t, treeLearner(m), worlds);
    }

    /** Labellings that step from 0 to 1 once, at any place
     *  from 0 to m: a world that suits the tree. Bit i of a
     *  labelling is the label of input i. */
    public static long[] steps(int m) {
        long[] out = new long[m + 1];
        for (int c = 0; c <= m; c++) {
            for (int i = c; i < m; i++) {
                out[c] |= 1L << i;
            }
        }
        return out;
    }

    private static double mean(double[] y, int[] rows) {
        double sum = 0;
        for (int r : rows) {
            sum += y[r];
        }
        return sum / rows.length;
    }

    private static double spread(double[] y, int[] rows) {
        double[] value = new double[rows.length];
        for (int i = 0; i < rows.length; i++) {
            value[i] = y[rows[i]];
        }
        return MeanSquaredError.meanSquaredError(
                new double[0], mean(y, rows),
                new double[rows.length][0], value);
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

none: cited
