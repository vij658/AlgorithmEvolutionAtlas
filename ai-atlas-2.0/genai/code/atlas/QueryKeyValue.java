// V1 · 2026-12-23 14:59 CST
package atlas;

/** Three linear maps of the same vectors, and a weighted look-up over the values. */
public class QueryKeyValue {
    /** x is (n x d), w is (k x d); row i of the result is w times row i of x. No bias term. */
    public static double[][] linear(double[][] x, double[][] w) {
        double[][] out = new double[x.length][w.length];
        for (int i = 0; i < x.length; i++) {
            for (int r = 0; r < w.length; r++) {
                if (w[r].length != x[i].length) {
                    throw new IllegalArgumentException("shapes do not match");
                }
                for (int c = 0; c < w[r].length; c++) {
                    out[i][r] += w[r][c] * x[i][c];
                }
            }
        }
        return out;
    }

    /** Returns {Q, K, V}. */
    public static double[][][] queryKeyValue(double[][] x, double[][] wq, double[][] wk, double[][] wv) {
        return new double[][][] {linear(x, wq), linear(x, wk), linear(x, wv)};
    }

    /** The values averaged under one weight per key, coordinate by coordinate. */
    public static double[] lookup(double[] weight, double[][] v) {
        double[] out = new double[v[0].length];
        double[] column = new double[v.length];
        for (int c = 0; c < out.length; c++) {
            for (int j = 0; j < v.length; j++) {
                column[j] = v[j][c];
            }
            out[c] = SoftLookup.softLookup(weight, column);
        }
        return out;
    }
}
