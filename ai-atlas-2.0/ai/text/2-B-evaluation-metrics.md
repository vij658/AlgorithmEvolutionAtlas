<!-- V2 · 2026-12-23 15:38 CST -->
# B-evaluation-metrics · Accuracy, precision, recall and ROC

Layer 2 · level 1 · keep or derive: KEEP

## The pressure

Layer 1 scored a model by one number, its average error. For a yes-or-no question about a rare event that number lies: a model that always says no is right almost every time and finds nothing. The two kinds of mistake have to be counted apart.

## The block

**Picture.** A smoke alarm. A false alarm wakes you for nothing; a missed fire is far worse. "Right 99 times in 100" tells you neither. You want two numbers: how often it rings for real, and how many real fires it catches.

**Rule.** Sort every held-out example into one of four boxes:

- TP: really yes, said yes. FP: really no, said yes (a false alarm).
- FN: really yes, said no (a miss). TN: really no, said no.

Then, with n = TP + FP + FN + TN:

- accuracy `(TP + TN) / n`
- precision `TP / (TP + FP)`: of the yeses said, the share that were right
- recall `TP / (TP + FN)`: of the real yeses, the share found
- false positive rate `FP / (FP + TN)`

A model that outputs a score instead of a yes traces a curve as the cut moves: recall against false positive rate. That is the ROC curve. The area under it is the chance that a random real yes scores above a random real no.

**Cost.** One pass to fill the four boxes. The area by counting pairs: P·N comparisons for P real yeses and N real noes (sorting does it in n log n).

**Breaks when.** The model never says yes: precision is 0 / 0. Few real yeses: the error bar on recall is wide. The boxes are filled from the training data: the numbers flatter the model (A-generalisation-gap).

**Unlocks.** B-decision-threshold, B-translation-overlap-score, B-calibration.

## Logic, Fact and Story

**Logic** Each box is a count of an event, so each rate is a conditional chance read off the counts (A-probability-rules): precision estimates P(really yes | said yes), recall estimates P(said yes | really yes). They condition on different things, which is why one can be high while the other is low. Accuracy mixes both and weights them by how common each class is, so a rare class barely moves it. Every rate is measured on a sample, so it carries the error bar `sqrt(p(1 − p) / n)` of A-generalisation-gap.

**Fact** none.

**Story** [label: independent] A history of search engines says that in 1955 Kent, Berry, Luehrs and Perry proposed recall as a measure for judging how well a document search worked. By the end of that decade precision and recall were both in use. Where the ROC curve came from has not been confirmed here. [src: src-white-2022]

## In numbers

1000 cases, 10 of them real yeses.

- Always say no: accuracy 0.99 (DR-L2b-001), recall 0.
- A model with 8 right yeses, 40 false alarms and 2 misses: precision 1 in 6, about 0.167 (DR-L2b-002), recall 0.8 (DR-L2b-003). Its accuracy is lower than the do-nothing model's, and it is the only one of the two that is any use.

## In code

`evaluationMetrics` fills the four boxes; the other methods read the rates. `accuracyError` asks the generalisation gap for the error bar.

Uses: `GeneralisationGap`

```java
package atlas;

/** Count the two kinds of error apart, then read the rates. */
public class EvaluationMetrics {
    /** {TP, FP, FN, TN}: truth[i] is the real answer,
     *  said[i] the model's yes or no. */
    public static int[] evaluationMetrics(
            boolean[] truth, boolean[] said) {
        int[] c = new int[4];
        for (int i = 0; i < truth.length; i++) {
            if (said[i]) c[truth[i] ? 0 : 1]++;
            else c[truth[i] ? 2 : 3]++;
        }
        return c;
    }

    /** (TP + TN) / n: the share of answers that were right. */
    public static double accuracy(int[] c) {
        return (double) (c[0] + c[3])
            / (c[0] + c[1] + c[2] + c[3]);
    }

    /** TP / (TP + FP): of the yeses, how many were right.
     *  NaN when the model never says yes. */
    public static double precision(int[] c) {
        return (double) c[0] / (c[0] + c[1]);
    }

    /** TP / (TP + FN): of the real yeses, how many were found. */
    public static double recall(int[] c) {
        return (double) c[0] / (c[0] + c[2]);
    }

    /** FP / (FP + TN): of the real noes, how many were
     *  called yes by mistake. */
    public static double falsePositiveRate(int[] c) {
        return (double) c[1] / (c[1] + c[3]);
    }

    /** Area under the ROC curve: the chance that a random real
     *  yes scores above a random real no (a tie counts half). */
    public static double rocArea(
            boolean[] truth, double[] score) {
        double wins = 0;
        long pairs = 0;
        for (int i = 0; i < truth.length; i++) {
            if (!truth[i]) continue;
            for (int j = 0; j < truth.length; j++) {
                if (truth[j]) continue;
                pairs++;
                if (score[i] > score[j]) wins += 1;
                else if (score[i] == score[j]) wins += 0.5;
            }
        }
        return wins / pairs;
    }

    /** The error bar on accuracy measured on n held-out
     *  examples (A-generalisation-gap). */
    public static double accuracyError(int[] c) {
        int n = c[0] + c[1] + c[2] + c[3];
        return GeneralisationGap.standardError(accuracy(c), n);
    }
}
```

## On the shelf

No NumPy or PyTorch name: in NumPy the four boxes are sums of boolean masks.

## Referee

`BkEvaluationMetrics`: the four boxes add up; each rate equals its conditional chance worked through the probability rules; accuracy is the share of yeses times recall plus the rest times one minus the false positive rate; the ROC area equals the trapezoid under the swept curve; a simulated error bar; precision 0 / 0; the worked numbers.
