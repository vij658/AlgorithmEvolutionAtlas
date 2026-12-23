<!-- V2 · 2026-12-23 16:07 CST -->
# B-batch-norm · Batch normalisation

Layer 3 · level 6 · keep or derive: DERIVE

## The pressure

B-feature-scaling put the inputs on one scale, but only the inputs. Inside a deep network every layer feeds the next, and as the earlier weights change during training, the numbers a layer receives change in size and centre. A step size that suits a layer at the start may not suit it later.

## The block

**Picture.** A sound engineer between every pair of stations, who centres each channel and sets its level using the batch passing through right now, and keeps two dials per channel so the network can ask for a different level if it wants one.

**Rule.** For each column j of the sums z of a layer, over the m rows of one batch:

- `μ_j = mean of z_ij`, `σ²_j = mean of (z_ij − μ_j)²` (dividing by m)
- `x̂_ij = (z_ij − μ_j) / √(σ²_j + ε)`
- `y_ij = γ_j x̂_ij + β_j`, with γ and β learned like any knob

At test time there is no batch: the layer uses running averages of μ and σ² kept during training.

**Cost.** Two passes over the batch per column, `O(m n)`, and two knobs per column.

**Breaks when.** The batch is tiny. With one row, `x̂ = 0` whatever the input, so the output is β and carries no information; a program can feed two different single rows and compare. Training and test also compute different things, so the running averages must suit the data met at test time.

**Unlocks.** B-layer-norm.

## Logic, Fact and Story

**Logic** Derive it from the needs. B-feature-scaling gives `x̂`; B-minibatch-sgd says each step sees one random batch, so the batch's own mean and variance stand in for the whole data's. With γ and β free, setting `γ = √(σ² + ε)` and `β = μ` gives the input back, so the layer never loses anything it could represent. B-backprop must pass slopes through μ and σ² as well, because every row moves them: `dz = (γ / s)(dy − mean(dy) − x̂ · mean(dy ⊙ x̂))`, with `s = √(σ² + ε)`. `backward` does this, and nudging agrees.

**Fact** F-A0-013 and F-S1-085 (as of 2026-12-23): the 2015 paper and the 2018 dispute below.

**Story** [label: documented] Ioffe and Szegedy posted batch normalisation in February 2015, explaining it as a cure for the drift of each layer's inputs, and reported an ImageNet model reaching the same accuracy in 14 times fewer training steps (F-A0-013). In 2018 Santurkar, Tsipras, Ilyas and Madry argued that the drift explanation is largely wrong and that the main benefit is a smoother loss surface (F-S1-085). Why it works is still an open question; that it often speeds training is the reported result. [src: src-batch-norm-2015, src-santurkar-2018]

## In numbers

One column, batch 1, 2, 3, 6. The mean is 3 (DR-L3b-023), the variance 3.5 (DR-L3b-024), and with `ε = 0` the 6 becomes `3 / √3.5 ≈ 1.604` (DR-L3b-025). A batch of one row gives 0 (DR-L3b-026).

## In code

`normalise` and `batchNorm` do the forward pass, `backward` the slopes, `batchOf` draws a batch, and `running` and `atTest` cover test time.

Uses: `FeatureScaling`, `MinibatchSgd`, `SeededRandomness`

```java
package atlas;

/** Feature scaling done inside the network, one batch at a time. */
public class BatchNorm {
    /** The variance of each column about the given means,
     *  dividing by the number of rows. */
    public static double[] variances(double[][] batch, double[] mean) {
        double[] v = new double[mean.length];
        for (double[] row : batch) {
            for (int j = 0; j < mean.length; j++) {
                double gap = row[j] - mean[j];
                v[j] += gap * gap / batch.length;
            }
        }
        return v;
    }

    /** x̂ = (x − μ) / √(σ² + ε), with μ and σ² taken over the
     *  rows of this batch, column by column. */
    public static double[][] normalise(double[][] batch, double eps) {
        double[] mean = FeatureScaling.fit(batch)[0];
        double[] var = variances(batch, mean);
        double[][] out = new double[batch.length][mean.length];
        for (int i = 0; i < batch.length; i++) {
            for (int j = 0; j < mean.length; j++) {
                out[i][j] = (batch[i][j] - mean[j])
                        / Math.sqrt(var[j] + eps);
            }
        }
        return out;
    }

    /** y = γ x̂ + β: two learned knobs per column, so the layer
     *  can undo the scaling where that helps. */
    public static double[][] batchNorm(double[][] batch,
            double[] gamma, double[] beta, double eps) {
        double[][] y = normalise(batch, eps);
        for (double[] row : y) {
            for (int j = 0; j < row.length; j++) {
                row[j] = gamma[j] * row[j] + beta[j];
            }
        }
        return y;
    }

    /** The slope of the loss in every input of the batch, from
     *  the slopes dy in every output. μ and σ² depend on every
     *  row, so each row's slope gets two correction terms:
     *  dx = (γ / s) (dy − mean(dy) − x̂ · mean(dy ⊙ x̂)). */
    public static double[][] backward(double[][] batch,
            double[] gamma, double eps, double[][] dy) {
        int m = batch.length, n = batch[0].length;
        double[][] xh = normalise(batch, eps);
        double[] var = variances(batch, FeatureScaling.fit(batch)[0]);
        double[][] dx = new double[m][n];
        for (int j = 0; j < n; j++) {
            double mean = 0, meanX = 0;
            for (int i = 0; i < m; i++) {
                mean += dy[i][j] / m;
                meanX += dy[i][j] * xh[i][j] / m;
            }
            double s = Math.sqrt(var[j] + eps);
            for (int i = 0; i < m; i++) {
                dx[i][j] = gamma[j] / s
                        * (dy[i][j] - mean - xh[i][j] * meanX);
            }
        }
        return dx;
    }

    /** A random batch of rows, as B-minibatch-sgd draws it. */
    public static double[][] batchOf(SeededRandomness r,
            double[][] x, int size) {
        int[] rows = MinibatchSgd.draw(r, x.length, size);
        double[][] out = new double[size][];
        for (int i = 0; i < size; i++) {
            out[i] = x[rows[i]];
        }
        return out;
    }

    /** At test time there is no batch: use running averages,
     *  each updated as kept ← (1 − m) kept + m seen. */
    public static double[] running(double[] kept,
            double[] seen, double m) {
        double[] out = new double[kept.length];
        for (int j = 0; j < kept.length; j++) {
            out[j] = (1 - m) * kept[j] + m * seen[j];
        }
        return out;
    }

    public static double[] atTest(double[] x, double[] mean,
            double[] var, double[] gamma, double[] beta, double eps) {
        double[] y = new double[x.length];
        for (int j = 0; j < x.length; j++) {
            y[j] = gamma[j] * (x[j] - mean[j])
                    / Math.sqrt(var[j] + eps) + beta[j];
        }
        return y;
    }
}
```

## On the shelf

PyTorch: `torch.nn.BatchNorm1d`.

## Referee

`BkBatchNorm`: scaled values against exact whole-number sums; γ = s and β = μ give the batch back; `backward` against the explicit Jacobian with a derived bound, its columns summing to 0; a one-row batch gives β for any input; running averages close in geometrically; test time matches the batch's own scaling; the worked 3, 3.5 and 1.604.
