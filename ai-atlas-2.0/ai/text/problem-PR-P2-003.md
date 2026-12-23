<!-- V1 · 2026-12-23 15:41 CST -->
# PR-P2-003 · The walk stalls once distance is logged in metres

## The ask

The four deliveries of PR-P2-002 are now logged with distance in metres (1000 to 4000) and rain as 0 or 1. Gradient descent with one step size for every knob either runs away or barely moves the rain weight. Explain why with numbers, cure it, and turn the knobs learned after the cure back into minutes per metre.

## The walk

- B-curvature: on a bowl a step η multiplies the distance to the bottom along a weight by |1 − η c|, and η must stay under 2/c.
- B-feature-scaling: along each weight the curvature is twice the average square of its feature. Centring and dividing by the standard deviation makes it 2 for every column, and `unscale` rewrites the knobs for the raw columns.
- B-gradient-descent takes the steps.

## The answer

Along the metres weight the curvature is 2 · (1000² + 2000² + 3000² + 4000²) / 4 = 15,000,000 (DR-P2-019); along the rain weight it is 2 · (0 + 1 + 0 + 1) / 4 = 1 (DR-P2-020). One step must suit both. To keep the metres weight from running away it must be under 2 / 15,000,000, about 1.33 × 10⁻⁷ (DR-P2-021). With a step just under that, 10⁻⁷, the rain weight closes its gap by a factor of 1 − 10⁻⁷ per step, and after a million steps about 0.905 of the gap is still there (DR-P2-022). That is the stall.

The cure is to give every column the same curvature. The distances have mean 2500 and standard deviation about 1118 metres (DR-P2-023); the rain flags have mean 0.5 and deviation 0.5 (DR-P2-024). After subtracting the mean and dividing by the deviation, every column has variance 1, so the curvature along every weight is 2 (DR-P2-025) and a step of 0.5 would remove the whole gap along each weight in one step (DR-P2-026). The class uses the step 0.2, a margin under the safe limit of 1, and 200 steps.

Scaling changes what the knobs mean, not the fitted line. The weight learned on the scaled distance is minutes per standard deviation of distance. The 1.75 minutes per km of PR-P2-002 is 0.00175 per metre, which is about 1.96 per deviation of 1118 metres (DR-P2-027). The method `unscale` divides by the deviation and moves the means into the shift, and the class prints the knobs of PR-P2-002 again in metres: the same fit, reached in a few hundred steps instead of never.

A curvature measured along one weight at a time ignores that distance and rain move together a little (S₁₂ = 1 in PR-P2-002), so after scaling the bowl is close to round, not perfectly round. That is why a margin under the limit is kept.

```java
import atlas.*;
import java.util.Arrays;

/** PR-P2-003: distance in metres stalls the walk; scaling cures it. */
public class ScaleBeforeWalking {
    public static void main(String[] args) {
        double[][] x = {{1000, 0}, {2000, 1}, {3000, 0}, {4000, 1}};
        double[] y = {3, 7, 6, 11};
        System.out.println("raw curvatures "
                + Arrays.toString(FeatureScaling.curvatures(x)));
        double[][] fitted = FeatureScaling.fit(x);
        double[][] z = FeatureScaling.featureScaling(x, fitted);
        System.out.println("scaled curvatures "
                + Arrays.toString(FeatureScaling.curvatures(z)));
        double[] knobs = {0, 0, 0};
        for (int s = 0; s < 200; s++) {
            double[] g = new double[3];
            for (int i = 0; i < y.length; i++) {
                double miss = knobs[0] * z[i][0] + knobs[1] * z[i][1]
                        + knobs[2] - y[i];
                g[0] += 2 * miss * z[i][0] / y.length;
                g[1] += 2 * miss * z[i][1] / y.length;
                g[2] += 2 * miss / y.length;
            }
            knobs = GradientDescent.step(knobs, g, 0.2);
        }
        double[] raw = FeatureScaling.unscale(knobs, fitted);
        System.out.println("per metre " + raw[0] + ", rain "
                + raw[1] + ", shift " + raw[2]);
    }
}
```

Uses: `FeatureScaling`, `GradientDescent`.
