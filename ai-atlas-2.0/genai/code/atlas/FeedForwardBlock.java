// V1 · 2026-12-23 15:16 CST
package atlas;

/** The same two-layer network, applied to every position on its own. */
public class FeedForwardBlock {
    /** x is (n x d), w1 is (dff x d), w2 is (d x dff); the result is (n x d). */
    public static double[][] feedForwardBlock(double[][] x, double[][] w1, double[] b1, double[][] w2, double[] b2) {
        double[][] hidden = QueryKeyValue.linear(x, w1);
        for (double[] row : hidden) {
            for (int c = 0; c < row.length; c++) {
                row[c] = Math.max(0, row[c] + b1[c]);
            }
        }
        double[][] out = QueryKeyValue.linear(hidden, w2);
        for (double[] row : out) {
            for (int c = 0; c < row.length; c++) {
                row[c] += b2[c];
            }
        }
        return out;
    }
}
