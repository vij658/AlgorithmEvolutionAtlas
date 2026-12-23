<!-- V1 · 2026-12-23 15:44 CST -->
# PR-P2-005 · One weight under a penalty, by formula and by decay

## The ask

Fit a line held through zero to the four points (1, 2), (2, 3), (3, 5), (4, 6), with a penalty λ w²/2 added to half the summed squared error. Find the weight for λ = 0, 10 and 30 by the ridge formula, show that a walk with weight decay comes to rest at the same weight, and find the largest safe step of that walk.

## The walk

- B-ridge-regression solves (AᵀA + λ I) t = Aᵀy. With one column, AᵀA is the number Σx² and Aᵀy is Σxy.
- B-weight-decay steps on the slope of the data loss plus λ w. The walk rests where that sum is zero, which is the same equation.

## The answer

Here Σxy = 47 (DR-P2-035) and Σx² = 30 (DR-P2-036). The weight is w = Σxy / (Σx² + λ).

- λ = 0: 47/30, about 1.567, the plain fit through zero (DR-P1-001).
- λ = 10: 47/40 = 1.175 (DR-P2-037).
- λ = 30: 47/60, about 0.783 (DR-P2-038). A penalty as large as Σx² halves the weight.

With one feature, ridge multiplies the plain weight by Σx² / (Σx² + λ); for λ = 10 that is 0.75 (DR-P2-039). Features with little spread (small Σx²) are shrunk hardest: the data say little about their weights, so the penalty wins there.

Why the walk agrees: the slope of half the summed squared error is Σx (w x − y) = Σx² w − Σxy. Weight decay adds λ w. The walk stops where (Σx² + λ) w − Σxy = 0, which is the ridge equation. The penalty also adds λ to the curvature, so each step keeps |1 − η (Σx² + λ)| of the distance to the answer. With η = 0.02 and λ = 10 that is 0.2 (DR-P2-040): 200 steps are far more than enough, and the class prints the same three weights both ways. The step must stay under 2 / (Σx² + λ) = 0.05 (DR-P2-041), smaller than without the penalty, because the bowl is steeper.

```java
import atlas.*;
import java.util.Arrays;

/** PR-P2-005: one weight under a penalty, by formula and by decay. */
public class RidgeTwoWays {
    public static void main(String[] args) {
        double[][] a = {{1}, {2}, {3}, {4}};
        double[] y = {2, 3, 5, 6};
        for (double lambda : new double[] {0, 10, 30}) {
            double[] exact = RidgeRegression.ridgeRegression(
                    a, y, lambda);
            double[] walked = RidgeRegression.byDecay(
                    a, y, lambda, 0.02, 200);
            System.out.println("lambda " + lambda + ": formula "
                    + Arrays.toString(exact) + ", decay walk "
                    + Arrays.toString(walked));
        }
    }
}
```

Uses: `RidgeRegression` (and through it `WeightDecay`).
