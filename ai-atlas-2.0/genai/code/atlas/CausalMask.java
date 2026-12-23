// V1 · 2026-12-23 14:59 CST
package atlas;

/** Position i may look at positions 0 to i, never later ones. */
public class CausalMask {
    public static boolean[][] causalMask(int n) {
        boolean[][] allowed = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j <= i; j++) {
                allowed[i][j] = true;
            }
        }
        return allowed;
    }

    public static double[][] causalAttention(double[][] q, double[][] k, double[][] v) {
        return ScaledDotProduct.scaledDotProduct(q, k, v, causalMask(q.length));
    }
}
