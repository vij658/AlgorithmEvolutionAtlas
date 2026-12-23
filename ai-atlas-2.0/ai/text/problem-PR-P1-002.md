<!-- V1 · 2026-12-23 15:15 CST -->
# PR-P1-002 · Check a hand slope with nudges

## The ask

The slopes of the squared error come from a formula derived by hand, and a formula derived by hand can be wrong. Compute the slopes of the error on the layer's four points at w = 0 and b = 0 by the formula, check them by nudging each knob, then plant a known mistake in the formula and show that the check catches it.

## The walk

- B-mean-squared-error is the function being differentiated: the knobs in, one score out.
- B-squared-error-gradient is the hand formula: `(2/m) Σ (guess − y_i) x_i` for w and `(2/m) Σ (guess − y_i)` for b.
- B-finite-differences nudges each knob up and down by a small amount, measures the change of the score, and reports the worst relative gap to the hand slopes.

## The answer

At w = 0 and b = 0 the formula gives −23.5 for w (DR-L1-019) and −8 for b (DR-L1-020). Both are negative: raising either knob lowers the error. The nudge uses a step near the cube root of the gap between 1 and the next double, about 6e−6 (DR-L1-008), so the measured slopes agree with the formula and the reported gap is tiny.

Now plant a mistake that is easy to make: forget the 2 that comes down from the square. The faulty hand slope for w is −11.75, half the true one. The check measures the gap against the hand slope, so it reports a gap of 1 (DR-P1-003): the hand formula is off by its own size. No rounding comes close to that, so the mistake cannot hide.

This is the check that every later layer leans on. When a model has a million knobs, the slopes come from a program, and nudging a few of them at random is how you trust it.

```java
import atlas.*;
import java.util.function.ToDoubleFunction;

/** PR-P1-002: check the hand slopes of the squared error by nudging. */
public class CheckHandSlope {
    public static void main(String[] args) {
        double[][] x = {{1}, {2}, {3}, {4}};
        double[] y = {2, 3, 5, 6};
        // the knobs as one array: the weight, then the shift
        ToDoubleFunction<double[]> error = k -> MeanSquaredError
                .meanSquaredError(new double[] {k[0]}, k[1], x, y);
        double[] at = {0, 0};
        double[] hand = SquaredErrorGradient.squaredErrorGradient(
                new double[] {at[0]}, at[1], x, y);
        double gap = FiniteDifferences.finiteDifferences(error, at, hand);
        System.out.println("hand slopes " + hand[0] + " and " + hand[1]);
        System.out.println("worst gap " + gap);
        // plant a mistake: forget the factor 2 of the square
        double[] wrong = {hand[0] / 2, hand[1] / 2};
        double bad = FiniteDifferences.finiteDifferences(error, at, wrong);
        System.out.println("planted mistake, worst gap " + bad);
        if (!(gap < 1e-6) || !(bad > 0.1)) {
            throw new AssertionError("the check did not separate them");
        }
    }
}
```

Uses: `MeanSquaredError`, `SquaredErrorGradient`, `FiniteDifferences`.
