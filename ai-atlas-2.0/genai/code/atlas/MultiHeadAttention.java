// V1 · 2026-12-23 14:59 CST
package atlas;

/** Several self-attentions with their own weights, joined side by side and mixed by one more map. */
public class MultiHeadAttention {
    /** wq[h], wk[h], wv[h] belong to head h; wo is (dout x heads*dv). */
    public static double[][] multiHeadAttention(double[][] x, double[][][] wq, double[][][] wk, double[][][] wv,
            double[][] wo) {
        double[][][] heads = new double[wq.length][][];
        for (int h = 0; h < wq.length; h++) {
            heads[h] = SelfAttention.selfAttention(x, wq[h], wk[h], wv[h]);
        }
        return QueryKeyValue.linear(concat(heads), wo);
    }

    /** heads[h] is (n x dv); row i of the result is row i of every head, one after another. */
    public static double[][] concat(double[][][] heads) {
        int n = heads[0].length;
        int dv = heads[0][0].length;
        double[][] out = new double[n][heads.length * dv];
        for (int h = 0; h < heads.length; h++) {
            for (int i = 0; i < n; i++) {
                System.arraycopy(heads[h][i], 0, out[i], h * dv, dv);
            }
        }
        return out;
    }
}
