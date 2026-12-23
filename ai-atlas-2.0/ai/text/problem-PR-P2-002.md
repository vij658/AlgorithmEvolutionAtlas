<!-- V1 · 2026-12-23 15:41 CST -->
# PR-P2-002 · Delivery minutes from distance and rain

## The ask

Four past deliveries: 1 km dry took 3 minutes, 2 km in rain 7, 3 km dry 6, 4 km in rain 11. Fit minutes = w₁ · km + w₂ · rain + b, with rain 1 or 0, by solving for all three knobs at once. Check that every slope of the error is zero there, compare with a line on distance alone, and predict 5 km in the rain.

## The walk

- B-least-squares sets every slope of the mean squared error to zero at once. With the data centred (each column minus its mean) the shift drops out and two equations in w₁ and w₂ are left: S₁₁ w₁ + S₁₂ w₂ = S₁y and S₁₂ w₁ + S₂₂ w₂ = S₂y, where S are sums of products of centred columns.
- B-linear-layer, with one output row (w₁, w₂) and shift b, makes the prediction.

## The answer

The mean distance is 2.5 km, the mean rain flag 0.5 and the mean time 6.75 minutes. The sums are S₁₁ = 5 (DR-P2-008), S₁₂ = 1 (DR-P2-009), S₂₂ = 1 (DR-P2-010), S₁y = 11.5 (DR-P2-011) and S₂y = 4.5 (DR-P2-012). The determinant is 5 · 1 − 1² = 4, so

- w₁ = (1 · 11.5 − 1 · 4.5) / 4 = 1.75 minutes per km (DR-P2-013),
- w₂ = (5 · 4.5 − 1 · 11.5) / 4 = 2.75 minutes for rain (DR-P2-014),
- b = 6.75 − 1.75 · 2.5 − 2.75 · 0.5 = 1 minute (DR-P2-015).

Every trip is then missed by a quarter of a minute, so the mean squared error is 0.0625 (DR-P2-016). The class prints a largest slope near 0 at these knobs (the check of B-least-squares), and 5 km in the rain gives 1.75 · 5 + 2.75 + 1 = 12.5 minutes (DR-P2-017).

The best line on distance alone is 2.3 minutes per km plus 1, and its mean squared error is 1.575 (DR-P2-018): more than twenty times worse. That line has to blame the rainy trips' extra time on distance, because it has no other knob. Note also S₁₂ = 1, not 0: the two rainy trips happen to be the 2 and 4 km ones, so solving the two equations together matters. Fitting each feature on its own and adding would give 2.3 minutes per km, the wrong answer.

The prediction at 5 km is outside the distances seen (1 to 4 km): it trusts that the plane goes on.

```java
import atlas.*;

/** PR-P2-002: minutes from distance and rain, all knobs at once. */
public class TwoFeatureDelivery {
    public static void main(String[] args) {
        double[][] x = {{1, 0}, {2, 1}, {3, 0}, {4, 1}};
        double[] y = {3, 7, 6, 11};
        double[] t = LeastSquares.leastSquares(x, y);
        System.out.println("minutes per km " + t[0]
                + ", rain adds " + t[1] + ", shift " + t[2]);
        System.out.println("largest slope left "
                + LeastSquares.largestSlope(x, y, t));
        double[] next = LinearLayer.linearLayer(
                new double[][] {{t[0], t[1]}}, new double[] {t[2]},
                new double[] {5, 1});
        System.out.println("5 km in the rain: " + next[0]);
    }
}
```

Uses: `LeastSquares`, `LinearLayer`.
