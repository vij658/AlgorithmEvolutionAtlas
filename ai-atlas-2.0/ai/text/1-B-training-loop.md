<!-- V2 · 2026-12-23 15:20 CST -->
# B-training-loop · The training loop

Layer 1 · level 4 · keep or derive: DERIVE

## The pressure

You have the pieces: a line, a score, the slopes, a step. One round by hand is slow work. Learning needs many rounds, in the right order, and a rule for when to stop.

## The block

**Picture.** A circle with five stops: guess, score, find the slopes, step, check whether to stop. With a small enough step, the line settles as close to the points as a line can.

**Rule.** Start every knob at 0, then repeat:

1. predict with the knobs
2. score with the mean squared error
3. differentiate: find the slopes of the score
4. step against the slopes
5. stop when the slopes are flat, the rounds run out, or the error rises

**Cost.** About `3 m n` multiply-adds per round, for m examples and n inputs.

**Breaks when.** The step size is too large: the error rises from one round to the next.

**Unlocks.** No block needs it yet. The problem PR-A0-004 builds on it.

## Logic, Fact and Story

**Logic** Each part of a round feeds the next. The knobs give predictions (B-linear-model). Predictions give a score (B-mean-squared-error). The score gives slopes (B-squared-error-gradient). Slopes give the step (B-gradient-descent). Later models swap in a new model, score and slopes, and keep the loop.

**Fact** none.

**Story** [label: documented] In 1986 Rumelhart, Hinton and Williams trained networks by changing the connection strengths again and again, each time to shrink the gap between the network's output and the wanted one. Their networks had hidden units between input and output. The loop around them is the one on this page. [src: src-backprop-1986]

## In numbers

The four points, step `η = 0.05`, all knobs start at 0.

| round | w | b | error L |
|---|---|---|---|
| start | 0 | 0 | 18.5 |
| 1 | 1.175 | 0.4 | 0.552 |
| 2 | 1.36875 | 0.46625 | 0.064 |
| best | 1.4 | 0.5 | 0.05 |

Start: DR-L1-026. Round 1: DR-L1-027, DR-L1-028, DR-L1-029. Round 2: DR-L1-030, DR-L1-031, DR-L1-032. Best: DR-L1-023, DR-L1-024, DR-L1-025.

How big may the step be? The sharpest bend of this error (B-curvature) keeps it under about 0.12 (DR-L1-033). With 0.13 the first step lifts the error from 18.5 to about 25 (DR-L1-034), and the class stops with an error.

## In code

`flat` says how small every slope must be before the loop stops.

Uses: `MeanSquaredError`, `SquaredErrorGradient`, `GradientDescent`

```java
package atlas;

import java.util.Arrays;

/** Predict, score, differentiate, step, stop. */
public class TrainingLoop {
    /** Start all knobs at 0 and train. Returns the weights,
     *  then the shift. */
    public static double[] trainingLoop(
            double[][] x, double[] y,
            double eta, int maxSteps, double flat) {
        int n = x[0].length;
        double[] knobs = new double[n + 1];
        double last = Double.POSITIVE_INFINITY;
        for (int t = 0; t < maxSteps; t++) {
            double[] w = Arrays.copyOf(knobs, n);
            double b = knobs[n];
            // predict and score
            double loss = MeanSquaredError
                    .meanSquaredError(w, b, x, y);
            if (!(loss <= last * (1 + 1e-9) + 1e-12)) {
                throw new ArithmeticException("error rose");
            }
            last = loss;
            // differentiate
            double[] g = SquaredErrorGradient
                    .squaredErrorGradient(w, b, x, y);
            if (largest(g) < flat) {
                break; // stop: the slopes are flat
            }
            knobs = GradientDescent.step(knobs, g, eta);
        }
        return knobs;
    }

    private static double largest(double[] g) {
        double big = 0;
        for (double v : g) {
            big = Math.max(big, Math.abs(v));
        }
        return big;
    }
}
```

## On the shelf

PyTorch: a loop of `optimizer.zero_grad()`, `loss.backward()` and `optimizer.step()`.

## Referee

`BkTrainingLoop`: the class against the same loop written out by hand; the error never rises under the step limit; rounds 0, 1 and 2 and the settled line of the table; the limit from the sharpest bend, with 0.13 lifting the error to about 25; the other stops.
