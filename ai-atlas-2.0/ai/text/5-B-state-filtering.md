<!-- V2 · 2026-12-23 16:27 CST -->
# B-state-filtering · Filtering a moving state

Layer 5 · level 6 · keep or derive: DERIVE

## The pressure

A hidden Markov model tracks a belief over a few named states. A position, a temperature or a price is a real number that drifts, so there are infinitely many states, and each measurement of it is noisy. We need a belief over a number that we can update in a few operations per measurement.

## The block

**Picture.** A ship's navigator with a pencil smudge on the chart. Each hour the smudge spreads, because the ship drifts. Each sighting of a lighthouse shrinks it and pulls it toward the sighting, more strongly when the sighting is sharper than the smudge.

**Rule.** belief = Gaussian (m, v); drift variance q; measurement variance r

- predict: `m⁻ = m`, `v⁻ = v + q`
- correct with measurement z: gain `k = v⁻ / (v⁻ + r)`; `m = m⁻ + k · (z − m⁻)`; `v = (1 − k) · v⁻`
- `−ln p(z)` is that of a Gaussian with centre m⁻ and variance `v⁻ + r`

**Cost.** A few operations per measurement, whatever the length of the run; with a d-number state the same steps use (d × d) matrices.

**Breaks when.** The drift or the noise is not Gaussian (a single outlier drags the mean), the motion is not linear, or q and r are wrong, so the filter is overconfident and stops listening to measurements.

**Unlocks.** none yet in this book.

DERIVE: the hidden Markov model's predict and correct, with Gaussians in place of tables.

## Logic, Fact and Story

**Logic** Derivation. The steps of B-hidden-markov-model carry over. Predict: the value plus independent Gaussian drift is Gaussian, with the same mean and variances that add. Correct: the belief times the measurement's density is, as a function of x, `exp(−(x − m⁻)² / (2v⁻) − (x − z)² / (2r))`, a Gaussian again (B-gaussian). Completing the square gives precision `1/v = 1/v⁻ + 1/r` and mean `v · (m⁻/v⁻ + z/r)`, which rearrange to the gain form of the Rule. The new variance is below both v⁻ and r. With fixed q and r, the predicted variance settles at the root of `P² − q · P − q · r = 0`.

**Fact** none.

**Story** [label: documented] Rudolf Kalman in 1960 recast the problem of estimating a signal seen through noise by modelling it as a linear system driven by white noise, so that one recursive equation for the error covariance gives the optimal filter (F-S1-057). [src: src-kalman-1960]

## In numbers

A belief of mean 10 and variance 4 meets a measurement of 12 with variance 1.

- Gain 0.8 (DR-L5a-016); new mean 11.6 (DR-L5a-017); new variance 0.8 (DR-L5a-018).
- With drift 0.01 and noise 0.25 the predicted variance settles at 0.0552 (DR-L5a-019); 200 steps of `predict` and `correct` reach the same value.

## In code

Uses: `Gaussian`

```java
package atlas;

/**
 * A one-number Kalman filter. The hidden value drifts by Gaussian noise of variance q each step and is measured
 * with Gaussian noise of variance r. The belief stays a Gaussian, so it is kept as {mean, variance}.
 */
public class StateFiltering {
    /** Predict: the mean stays and the variance grows by q. */
    public static double[] predict(double[] b, double q) {
        return new double[] {b[0], b[1] + q};
    }

    /** Correct with measurement z: gain k = v / (v + r); mean m + k (z − m); variance (1 − k) v. */
    public static double[] correct(double[] b, double z, double r) {
        double k = b[1] / (b[1] + r);
        return new double[] {b[0] + k * (z - b[0]), (1 - k) * b[1]};
    }

    /**
     * Filter the measurements zs from the start belief b0 = {mean, variance}. Returns {mean, variance, −ln p(zs)},
     * where each measurement's density is a Gaussian with the predicted mean and variance v + r.
     */
    public static double[] stateFiltering(double[] b0, double[] zs, double q, double r) {
        double[] b = b0.clone();
        double nll = 0;
        for (int t = 0; t < zs.length; t++) {
            if (t > 0) b = predict(b, q);
            nll += Gaussian.negLogDensity(zs[t], b[0], Math.sqrt(b[1] + r));
            b = correct(b, zs[t], r);
        }
        return new double[] {b[0], b[1], nll};
    }
}
```

## On the shelf

No NumPy or PyTorch function: the filter is a short loop of products, with `numpy.linalg` or `torch.linalg` for the matrix form.

## Referee

`BkStateFiltering`: one correct against the exact precision form 1/v = 1/v⁻ + 1/r; the new variance below both; runs of up to 20 steps with errors carried step by step; Bayes rule on a grid gives the same mean, variance and −ln p(z); 20000 seeded runs are calibrated, an overconfident filter is not; the worked 0.8, 11.6 and 0.0552.
