// V1 · 2026-12-23 15:44 CST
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
