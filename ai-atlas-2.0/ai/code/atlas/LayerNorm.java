// V1 · 2026-12-23 15:44 CST
package atlas;

/** Batch normalisation turned sideways: one example, its features. */
public class LayerNorm {
    /** Treat the n features of one example as n rows of a batch
     *  with one column, normalise that, then apply one γ and one
     *  β per feature. */
    public static double[] layerNorm(double[] x,
            double[] gamma, double[] beta, double eps) {
        double[][] column = new double[x.length][1];
        for (int j = 0; j < x.length; j++) {
            column[j][0] = x[j];
        }
        double[][] xh = BatchNorm.normalise(column, eps);
        double[] y = new double[x.length];
        for (int j = 0; j < x.length; j++) {
            y[j] = gamma[j] * xh[j][0] + beta[j];
        }
        return y;
    }
}
