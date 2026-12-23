<!-- V1 · 2026-12-23 15:15 CST -->
# PR-A0-004 · Fit a line two ways

## The ask

Fit a line to the layer's four points, (1, 2), (2, 3), (3, 5) and (4, 6), twice: once by walking downhill with the training loop and once by the formula. Do the two agree, and what happens when the step is too large?

## The walk

- B-training-loop starts both knobs at 0 and repeats predict, score, slope, step. Each step is B-gradient-descent.
- B-closed-form-line writes the best knobs down at once from the averages.
- Both are scored by the mean squared error, which the training loop already stands on.

## The answer

The formula gives `w = 1.4` (DR-L1-023) and `b = 0.5` (DR-L1-024), with error 0.05 (DR-L1-025). The walk with step 0.05 reaches the same line: after one step the weight is 1.175 (DR-L1-027), after two 1.36875 (DR-L1-030), and it stops once every slope is flatter than one billionth. The program below prints the two pairs of knobs and their largest gap, which is tiny.

The step has a ceiling. For these points it is about 0.12 (DR-L1-033). A step of 0.13 lifts the error after the first step from 18.5 to about 25 (DR-L1-034), and the loop stops with "error rose".

Why keep both ways? The formula exists only for a line under squared error. The walk works for every model in later layers, so this is the check that it finds the right answer where the answer is known.

```java
import atlas.*;

/** PR-A0-004: fit a line by walking downhill and by the formula. */
public class FitTwoWays {
    public static void main(String[] args) {
        double[][] x = {{1}, {2}, {3}, {4}};
        double[] xs = {1, 2, 3, 4};
        double[] y = {2, 3, 5, 6};
        // way 1: the training loop, step 0.05, stop when flat
        double[] walked = TrainingLoop.trainingLoop(
                x, y, 0.05, 100000, 1e-9);
        // way 2: the closed form
        double[] solved = ClosedFormLine.closedFormLine(xs, y);
        double e1 = MeanSquaredError.meanSquaredError(
                new double[] {walked[0]}, walked[1], x, y);
        double e2 = MeanSquaredError.meanSquaredError(
                new double[] {solved[0]}, solved[1], x, y);
        System.out.println("walked: w " + walked[0]
                + ", b " + walked[1] + ", error " + e1);
        System.out.println("solved: w " + solved[0]
                + ", b " + solved[1] + ", error " + e2);
        double gap = Math.max(Math.abs(walked[0] - solved[0]),
                Math.abs(walked[1] - solved[1]));
        System.out.println("largest knob gap " + gap);
        // a step above the limit makes the loop stop with an error
        try {
            TrainingLoop.trainingLoop(x, y, 0.13, 100, 1e-9);
            System.out.println("step 0.13 trained");
        } catch (ArithmeticException e) {
            System.out.println("step 0.13: " + e.getMessage());
        }
    }
}
```

Uses: `TrainingLoop`, `ClosedFormLine`, `MeanSquaredError`.
