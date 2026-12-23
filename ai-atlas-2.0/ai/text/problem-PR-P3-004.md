<!-- V1 · 2026-12-23 16:10 CST -->
# PR-P3-004 · A fixed step that never settles

## The ask

Fit one knob w to 400 rows where x is 1 and −1 in turn and y is 2x plus a coin flip of +1 or −1, by minibatch steps on four rows at a time, for 2000 steps. Compare a fixed step of 0.1, a fixed step of 0.01, and a schedule that warms up for 10 steps to 0.1 and then falls along half a cosine to 0. Measure how far each ends from the least-squares answer, averaged over 200 runs.

## The walk

- B-minibatch-sgd takes the steps; its slope from four rows is noisy even at the answer.
- B-learning-rate-schedule gives the step size as a function of the step number, its `train` method runs minibatch steps that follow it, and `noiseFloor` gives the spread a fixed step settles to.

## The answer

Every x² is 1, so the loss per row has curvature c = 2 in w. At the answer the slope of one row is still off by twice the coin flip, a variance of 4, and the average over four rows has variance 1 (DR-P3-017).

A fixed step settles where the pull back toward the answer balances the kicks from the noise. With step 0.1 that spread is 0.1 · 1 / (2 · (2 − 0.2)), about 0.0278 (DR-P3-018); the class measures a mean square distance very close to it. More steps do not help: the walk has arrived and keeps jittering.

A step ten times smaller lowers the floor to about 0.00253 (DR-P3-019), and the class agrees again. The price is the start. Each step closes a fraction ηc of the gap, so a thousandfold shrink of the starting gap takes about 342 steps at 0.01 (DR-P3-020) against 31 at 0.1 (DR-P3-021). On a loss with millions of knobs and a budget of steps, that slow start is real money.

The schedule gets both. It travels with large steps while the gap is large, then shrinks the step as it nears the answer, so the floor it sits on falls with it. The class measures a mean square distance about a third of even the small fixed step's floor. The warm-up matters on real networks rather than on this bowl: the first slopes of a fresh network can be large and wrong, and a full-size step on them can throw the knobs somewhere that takes long to leave.

Keep in memory: a fixed step stops at a floor proportional to the step; shrink the step to go lower.

```java
import atlas.*;

/** PR-P3-004: a fixed step keeps jittering; a shrinking step settles. */
public class SettleTheNoise {
    public static void main(String[] args) {
        int n = 400;
        double[][] x = new double[n][1];
        double[] y = new double[n];
        SeededRandomness r = new SeededRandomness(11);
        double sxy = 0;
        for (int i = 0; i < n; i++) {
            x[i][0] = i % 2 == 0 ? 1 : -1;
            y[i] = 2 * x[i][0] + (r.nextDouble() < 0.5 ? 1 : -1);
            sxy += x[i][0] * y[i];
        }
        double best = sxy / n; // the least-squares knob, since every x² is 1
        MinibatchSgd.BatchGradient slope = (k, xs, ys) -> {
            double g = 0;
            for (int i = 0; i < ys.length; i++) {
                g += 2 * (k[0] * xs[i][0] - ys[i]) * xs[i][0];
            }
            return new double[] {g / ys.length};
        };
        double[] start = {0};
        int runs = 200;
        double fixedBig = 0, fixedSmall = 0, scheduled = 0;
        for (int s = 0; s < runs; s++) {
            double a = MinibatchSgd.minibatchSgd(slope, x, y, start, 0.1, 4, 2000, s)[0] - best;
            double b = MinibatchSgd.minibatchSgd(slope, x, y, start, 0.01, 4, 2000, s)[0] - best;
            double c = LearningRateSchedule.train(slope, x, y, start, 10, 2000, 0.1, 0, 4, s)[0] - best;
            fixedBig += a * a / runs;
            fixedSmall += b * b / runs;
            scheduled += c * c / runs;
        }
        System.out.println("mean square distance after 2000 steps, 200 runs");
        System.out.println("fixed 0.1:  " + fixedBig
                + "  (floor " + LearningRateSchedule.noiseFloor(2, 1, 0.1) + ")");
        System.out.println("fixed 0.01: " + fixedSmall
                + "  (floor " + LearningRateSchedule.noiseFloor(2, 1, 0.01) + ")");
        System.out.println("warm-up then cosine from 0.1 to 0: " + scheduled);
    }
}
```

Uses: `MinibatchSgd`, `LearningRateSchedule`.
