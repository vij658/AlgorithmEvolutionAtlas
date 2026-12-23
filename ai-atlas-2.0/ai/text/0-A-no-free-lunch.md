<!-- V1 · 2026-12-23 14:18 CST -->
# A-no-free-lunch · No free lunch

Axiom · family machine · keep or derive: KEEP

## The statement

A learner sees the labels of some inputs and must guess the labels of inputs it has not seen. If every way of labelling the unseen inputs is counted as equally likely, then every learner, clever or foolish, is right on exactly half of its guesses on average. Data about the seen inputs says nothing about the unseen ones unless you assume the world ties them together.

```
m inputs, labels 0 or 1, the first t seen
over all 2^m labellings:  correct guesses on the m − t unseen inputs = (m − t) · 2^m / 2
for every learner whatsoever
```

A learner beats another only on worlds that fit its assumptions, and loses by the same total on the rest.

## Why it needs nothing earlier

It is counting. Fix what the learner saw; its guesses are then fixed. The unseen labels still run over all 2^(m − t) patterns, and in exactly half of them each guess is right. No probability theory or model is needed beyond that count.

## The proof or the check

The counting above is the proof. The referee checks it exhaustively. With 3 inputs and 1 seen, there are only 16 deterministic learners; all 16 score exactly half. With 8 inputs and 4 seen, over all 256 labellings and 1024 guesses, majority vote, its opposite, always 0, copy the last label and 50 seeded random lookup tables each score exactly 512.

Assumptions change this. If the world only allows labellings that are all 0 or all 1, majority vote is right on 8 of 8 guesses and its opposite on 0 of 8. That is the whole game of machine learning: choose assumptions that match the world.

The check could fail. If guesses on the seen inputs were counted too, a learner that repeats what it saw would score 1536 of 2048, well above half: the theorem is about unseen inputs only.

## Story

[label: documented] David Wolpert and William Macready gave the result its name in 1997, for search and optimisation: averaged over every possible problem, no algorithm finds good answers faster than any other. [src: src-nfl-1997]

## The code

```java
package atlas;

import java.util.function.Function;

/**
 * A-no-free-lunch: on m inputs with yes-or-no labels, a learner sees the labels of the first t inputs and
 * predicts the other m - t. Averaged over all 2^m labellings, every learner is right on exactly half of them.
 */
public class NoFreeLunch {

    /** The labels of labelling number code: bit i is the label of input i. */
    public static int[] labels(int m, long code) {
        int[] y = new int[m];
        for (int i = 0; i < m; i++) {
            y[i] = (int) ((code >>> i) & 1L);
        }
        return y;
    }

    /**
     * Correct off-training predictions summed over the given labellings, and how many predictions were made.
     * The learner gets the t training labels and returns m - t predictions.
     */
    public static long[] score(int m, int t, Function<int[], int[]> learner, long[] targets) {
        long correct = 0, total = 0;
        for (long code : targets) {
            int[] y = labels(m, code);
            int[] train = java.util.Arrays.copyOf(y, t);
            int[] guess = learner.apply(train);
            for (int i = t; i < m; i++) {
                if (guess[i - t] == y[i]) {
                    correct++;
                }
                total++;
            }
        }
        return new long[] { correct, total };
    }

    /** The same score over every one of the 2^m labellings. */
    public static long[] noFreeLunch(int m, int t, Function<int[], int[]> learner) {
        long[] all = new long[1 << m];
        for (int c = 0; c < all.length; c++) {
            all[c] = c;
        }
        return score(m, t, learner, all);
    }
}
```

## Referee

`AxNoFreeLunch`: exhaustive over all labellings. It checks that all 16 learners of the 3-input world and 54 learners of the 8-input world score exactly half on unseen inputs, that majority vote beats its opposite on constant worlds, and that counting seen inputs would break the law.
