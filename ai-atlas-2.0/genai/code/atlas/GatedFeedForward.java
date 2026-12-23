// V1 · 2026-12-23 15:16 CST
package atlas;

/** A feed-forward block whose hidden vector is multiplied, entry by entry, by a second linear map. */
public class GatedFeedForward {
    /** x is (n x d), up and gate are (h x d), down is (d x h); no bias terms. */
    public static double[][] gatedFeedForward(double[][] x, double[][] up, double[][] gate, double[][] down) {
        double[][] hidden = QueryKeyValue.linear(x, up);
        double[][] pass = QueryKeyValue.linear(x, gate);
        for (int i = 0; i < hidden.length; i++) {
            for (int c = 0; c < hidden[i].length; c++) {
                hidden[i][c] = silu(hidden[i][c]) * pass[i][c];
            }
        }
        return QueryKeyValue.linear(hidden, down);
    }

    /** z times the logistic function of z. */
    public static double silu(double z) {
        return z / (1 + Math.exp(-z));
    }
}
