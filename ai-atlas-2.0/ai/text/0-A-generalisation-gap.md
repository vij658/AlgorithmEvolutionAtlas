<!-- V1 · 2026-12-23 14:17 CST -->
# A-generalisation-gap · Seen data flatters

Axiom · family machine · keep or derive: KEEP

## The statement

If you measure a model's error on the same examples that were used to fit it, or to choose it among several, the number is too good. Its error on new examples from the same source is, on average, higher. The cure is to keep a held-out sample that played no part in fitting or choosing. Its error is an honest estimate, and its standard error shrinks like 1/√n.

```
E[ error on the seen data of the chosen model ] ≤ E[ its error on new data ]
held-out error ê on n examples:   E[ê] = true error p,   SE(ê) = √( p(1 − p) / n )
```

Four times the held-out data halves the standard error; it does not remove it.

## Why it needs nothing earlier

It is a statement about selection, true for any model and any way of fitting: choosing the smallest of several noisy numbers favours the ones that got lucky. The held-out part is counting independent right-or-wrong outcomes.

## The proof or the check

The referee makes the gap as plain as possible. Labels are fair coin flips and each of 100 models guesses at random, so every model's true error is exactly 1/2: there is nothing to learn. Pick the model with the fewest mistakes on 50 seen examples, then test it on 50 new ones. Over 4000 runs:

- its error on the seen data averaged 0.3245; the exact value, worked out from the distribution of the smallest of 100 binomial counts, is 0.3244;
- its error on the new data averaged 0.4995, against the true 1/2.

A model picked without looking at the data showed no gap: 0.4999 on seen data and 0.5004 on new. Every comparison is inside six standard deviations derived before the run, and the gap is far outside its own six.

For the held-out part, a model with true error 0.3 was tested 20000 times on fresh samples. The spread of its held-out error was:

| n | measured | √(0.3 · 0.7 / n) |
|---|---|---|
| 25 | 0.0924 | 0.0917 |
| 100 | 0.0454 | 0.0458 |
| 400 | 0.0229 | 0.0229 |
| 1600 | 0.0115 | 0.0115 |

## Story

[label: folklore] Data science contests show it every season: a team climbs a public leaderboard by tuning against the scored part of the test data, then falls many places when the hidden part is scored at the end. The usual name is overfitting the leaderboard.

## The code

```java
package atlas;

import java.util.Random;

/** A-generalisation-gap: error measured on the data that chose a model flatters it; held-out error does not. */
public class GeneralisationGap {

    /**
     * The labels are fair coin flips and each of K models guesses at random, so every model's true error is 1/2.
     * Pick the model with the fewest mistakes on nSeen examples; return its error there and on nNew fresh ones.
     */
    public static double[] generalisationGap(int models, int nSeen, int nNew, Random r) {
        int best = Integer.MAX_VALUE;
        for (int k = 0; k < models; k++) {
            int wrong = 0;
            for (int i = 0; i < nSeen; i++) {
                if (r.nextBoolean() != r.nextBoolean()) {
                    wrong++;
                }
            }
            best = Math.min(best, wrong);
        }
        int wrongNew = 0;
        for (int i = 0; i < nNew; i++) {
            if (r.nextBoolean() != r.nextBoolean()) {
                wrongNew++;
            }
        }
        return new double[] { (double) best / nSeen, (double) wrongNew / nNew };
    }

    /** The error rate on a held-out sample, given which of its examples the model got wrong. */
    public static double heldOutError(boolean[] wrong) {
        int c = 0;
        for (boolean w : wrong) {
            if (w) {
                c++;
            }
        }
        return (double) c / wrong.length;
    }

    /** The standard error of a held-out error rate p measured on n examples: sqrt(p(1 - p) / n). */
    public static double standardError(double p, int n) {
        return Math.sqrt(p * (1 - p) / n);
    }
}
```

## Referee

`AxGeneralisationGap`: a simulation with bounds derived first. It checks the seen error of the best of 100 coin-flip models against the exact mean of a minimum of binomials, its new-data error against 1/2, that a blind pick shows no gap, and that the held-out variance equals p(1 − p)/n for four sample sizes.
