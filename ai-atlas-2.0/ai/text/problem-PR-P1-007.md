<!-- V1 · 2026-12-23 15:15 CST -->
# PR-P1-007 · How much better than the mean

## The ask

A model is worth something only if it beats the simplest answer. On the layer's four points, fit the best line, score it and the best constant with the same score, report the share of the spread that the line explains, and predict the target at x = 5.

## The walk

- B-best-constant gives the mean of the targets and its error, the variance.
- B-closed-form-line gives the best line.
- B-mean-squared-error scores the line on the same points.
- B-linear-model makes the prediction at a new x.

## The answer

The mean target is 4 and always answering it scores 2.5 (DR-L1-015). The best line, `w = 1.4` and `b = 0.5`, scores 0.05 (DR-L1-025). The share of the spread explained is `1 − 0.05 / 2.5 = 0.98` (DR-P1-013): the line removes 98 percent of the error that the mean leaves. This ratio is what statistics calls R squared.

At x = 5 the line predicts 7.5 (DR-P1-014). That point is outside the four seen, which run from 1 to 4, so the prediction trusts that the straight pattern goes on.

A high share on the points used to fit the line says little about new points: four points and two knobs leave little room for doubt to show. Layer 2 measures error on points held back for that reason.

```java
import atlas.*;

/** PR-P1-007: how much better than always answering the mean. */
public class BeatTheMean {
    public static void main(String[] args) {
        double[] xs = {1, 2, 3, 4};
        double[][] x = {{1}, {2}, {3}, {4}};
        double[] y = {2, 3, 5, 6};
        double c = BestConstant.bestConstant(y);
        double flat = BestConstant.errorOfConstant(c, y);
        double[] line = ClosedFormLine.closedFormLine(xs, y);
        double[] w = {line[0]};
        double fit = MeanSquaredError.meanSquaredError(
                w, line[1], x, y);
        System.out.println("mean " + c + ", its error " + flat);
        System.out.println("line w " + line[0] + ", b " + line[1]
                + ", error " + fit);
        System.out.println("share explained " + (1 - fit / flat));
        double next = LinearModel.linearModel(
                w, line[1], new double[] {5});
        System.out.println("prediction at x = 5: " + next);
    }
}
```

Uses: `BestConstant`, `ClosedFormLine`, `MeanSquaredError`, `LinearModel`.
