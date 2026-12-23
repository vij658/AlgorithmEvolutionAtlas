// V1 · 2026-12-23 14:59 CST
package atlas;

/** Attention: score each key by a dot product, divide by sqrt(dk), softmax, average the values. */
public class ScaledDotProduct {
    /** One row of weights per query. allowed may be null (all keys); a false entry gets weight 0. */
    public static double[][] weights(double[][] q, double[][] k, boolean[][] allowed) {
        double[][] w = new double[q.length][k.length];
        for (int i = 0; i < q.length; i++) {
            double[] score = new double[k.length];
            double top = Double.NEGATIVE_INFINITY;
            for (int j = 0; j < k.length; j++) {
                if (allowed != null && !allowed[i][j]) {
                    continue;
                }
                if (q[i].length != k[j].length) {
                    throw new IllegalArgumentException("a query and a key differ in length");
                }
                for (int c = 0; c < q[i].length; c++) {
                    score[j] += q[i][c] * k[j][c];
                }
                score[j] /= Math.sqrt(q[i].length);
                top = Math.max(top, score[j]);
            }
            if (top == Double.NEGATIVE_INFINITY) {
                throw new IllegalArgumentException("a query may see no key");
            }
            double sum = 0;
            for (int j = 0; j < k.length; j++) {
                if (allowed == null || allowed[i][j]) {
                    w[i][j] = Math.exp(score[j] - top);
                    sum += w[i][j];
                }
            }
            for (int j = 0; j < k.length; j++) {
                w[i][j] /= sum;
            }
        }
        return w;
    }

    public static double[][] scaledDotProduct(double[][] q, double[][] k, double[][] v, boolean[][] allowed) {
        double[][] w = weights(q, k, allowed);
        double[][] out = new double[q.length][];
        for (int i = 0; i < q.length; i++) {
            out[i] = QueryKeyValue.lookup(w[i], v);
        }
        return out;
    }
}
