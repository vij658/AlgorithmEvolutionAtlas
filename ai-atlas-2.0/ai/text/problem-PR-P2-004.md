<!-- V1 · 2026-12-23 15:41 CST -->
# PR-P2-004 · Steps on two trips at a time

## The ask

Fit the delivery model of PR-P2-002 by minibatch stochastic gradient descent: each step looks at two of the four trips, drawn at random with putting back. Say how noisy one step's slope is at the start and at the answer, and what that noise does to a walk with a fixed step size.

## The walk

- B-minibatch-sgd averages the slope over a random batch. The average is right on average, and its standard error is the spread of the one-row slopes divided by the square root of the batch size.
- B-least-squares gives the exact answer to measure the walk against, w₁ = 1.75, w₂ = 2.75, b = 1 (DR-P2-013, DR-P2-014, DR-P2-015).

## The answer

At the start, with every knob at 0, the slope of one trip's squared error along w₁ is 2 · (0 − minutes) · km. For the four trips that is −6, −28, −36 and −88. Their mean, −39.5, is the full slope (DR-P2-028); their variance is 904.75 (DR-P2-029). A batch of two has a standard error of about 21.3 (DR-P2-030), half the size of the slope itself: steps point downhill, but wobble. A batch of sixteen draws cuts the error to about 7.5 (DR-P2-031). Eight times the work buys a noise only √8 times smaller.

At the answer the full slope is 0 (DR-P2-032), but each trip is still missed by a quarter of a minute, so the one-trip slopes along w₁ are −0.5, 1, 1.5 and −2. Their variance is 1.875 (DR-P2-033), and a batch of two still pushes with a standard error of about 0.97 (DR-P2-034). The noise does not vanish at the bottom, as it would for the full slope. A fixed step therefore never settles: it keeps jumping around the answer, the more so the larger the step.

The class runs 20,000 steps from zero three times, each time with a quarter of the step size, and prints the largest gap from the exact knobs. The gap shrinks as the step shrinks. That is why training with minibatches lowers the step over time, or averages the last knobs, once the walk is near the bottom.

```java
import atlas.*;
import java.util.Arrays;

/** PR-P2-004: minibatch steps on the four trips, against the exact fit. */
public class NoisySteps {
    public static void main(String[] args) {
        double[][] x = {{1, 0}, {2, 1}, {3, 0}, {4, 1}};
        double[] y = {3, 7, 6, 11};
        MinibatchSgd.BatchGradient slope = (k, xs, ys) -> {
            double[] w = {k[0], k[1]};
            double[] guess = MinibatchSgd.predict(w, k[2], xs);
            double[] g = new double[3];
            for (int i = 0; i < ys.length; i++) {
                double miss = guess[i] - ys[i];
                g[0] += 2 * miss * xs[i][0] / ys.length;
                g[1] += 2 * miss * xs[i][1] / ys.length;
                g[2] += 2 * miss / ys.length;
            }
            return g;
        };
        double[] exact = LeastSquares.leastSquares(x, y);
        System.out.println("exact " + Arrays.toString(exact));
        double eta = 0.04;
        for (int round = 0; round < 3; round++) {
            double[] k = MinibatchSgd.minibatchSgd(slope, x, y,
                    new double[3], eta, 2, 20000, 7);
            double gap = 0;
            for (int j = 0; j < 3; j++) {
                gap = Math.max(gap, Math.abs(k[j] - exact[j]));
            }
            System.out.println("step " + eta + ": largest gap " + gap);
            eta /= 4;
        }
        double[] wSlopes = {-6, -28, -36, -88};
        System.out.println("at zero, {mean, error of a batch of 2}: "
                + Arrays.toString(MinibatchSgd.noise(wSlopes, 2)));
    }
}
```

Uses: `MinibatchSgd`, `LeastSquares`.
