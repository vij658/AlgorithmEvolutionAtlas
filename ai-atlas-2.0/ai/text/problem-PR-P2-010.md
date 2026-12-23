<!-- V1 · 2026-12-23 15:44 CST -->
# PR-P2-010 · Why least squares is maximum likelihood under bell-shaped noise

## The ask

Treat the misses of the delivery fit of PR-P2-002 as draws from a Gaussian with centre 0. Show that the knobs that maximise the likelihood of the data are the least-squares knobs, find the maximum-likelihood variance, and compute the average negative log density per trip.

## The walk

- B-gaussian: −ln p(x) = (x − μ)² / (2σ²) + ln(σ √(2π)).
- B-maximum-likelihood: choose the knobs that make the data most probable, which is the same as the smallest average −ln p.
- B-least-squares gives the knobs and the misses.

## The answer

Summed over n rows with misses m_i, the average −ln p is

Σ m_i² / (2 n σ²) + ln(σ √(2π)).

For any fixed σ, the knobs enter only through Σ m_i², so the knobs of least squared error give the most likely data, whatever σ is. Then setting the slope in σ to zero gives σ² = Σ m_i² / n: the mean squared error. Every miss of the fit is a quarter of a minute (DR-P2-016), so the fitted variance is 0.0625 (DR-P2-071) and σ = 0.25 minutes.

The average −ln p per trip is then ½ ln(2π · 0.0625) + ½, about 0.033 nats (DR-P2-072). Holding σ at 1 minute instead gives ½ ln(2π) plus half the mean squared error, about 0.950 (DR-P2-073): the same knobs win, the model just admits less confidence.

So "minimise the mean squared error" is not an arbitrary choice: it is maximum likelihood when the errors are bell-shaped with one spread. If the errors have heavy tails, as with a mistyped target (PR-P1-005), the Gaussian is the wrong story, and squared error lets one row outvote the rest.

```java
import atlas.*;
import java.util.Arrays;

/** PR-P2-010: the misses of the delivery fit read as bell-shaped noise. */
public class LikelihoodOfTheFit {
    public static void main(String[] args) {
        double[][] x = {{1, 0}, {2, 1}, {3, 0}, {4, 1}};
        double[] y = {3, 7, 6, 11};
        double[] t = LeastSquares.leastSquares(x, y);
        double[] miss = new double[y.length];
        for (int i = 0; i < y.length; i++) {
            miss[i] = y[i] - (t[0] * x[i][0] + t[1] * x[i][1] + t[2]);
        }
        double[] fit = Gaussian.fit(miss);
        System.out.println("misses " + Arrays.toString(miss));
        System.out.println("fitted centre " + fit[0]
                + ", variance " + fit[1]);
        double sigma = Math.sqrt(fit[1]);
        double total = 0;
        for (double m : miss) {
            total += Gaussian.negLogDensity(m, 0, sigma);
        }
        System.out.println("average -ln p per trip " + total / y.length);
    }
}
```

Uses: `LeastSquares`, `Gaussian`.
