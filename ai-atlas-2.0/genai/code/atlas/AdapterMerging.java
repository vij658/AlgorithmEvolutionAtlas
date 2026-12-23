// V1 · 2026-12-23 15:34 CST
package atlas;

/** W + B A: one matrix that does what the frozen matrix and its adapter did together. */
public class AdapterMerging {
    /** sign is +1 to fold the adapter in and -1 to take it out again. */
    public static double[][] adapterMerging(double[][] w, double[][] a, double[][] b, int sign) {
        double[][] merged = new double[w.length][];
        for (int j = 0; j < w.length; j++) {
            merged[j] = w[j].clone();
            for (int k = 0; k < a.length; k++) {
                for (int c = 0; c < a[k].length; c++) {
                    merged[j][c] += sign * b[j][k] * a[k][c];
                }
            }
        }
        return merged;
    }

    /** The largest difference, over the rows of x, between the side path and the merged matrix. */
    public static double gap(double[][] x, double[][] w, double[][] a, double[][] b) {
        double[][] two = LowRankAdapter.lowRankAdapter(x, w, a, b);
        double[][] one = QueryKeyValue.linear(x, adapterMerging(w, a, b, 1));
        double worst = 0;
        for (int i = 0; i < two.length; i++) {
            for (int j = 0; j < two[i].length; j++) {
                worst = Math.max(worst, Math.abs(two[i][j] - one[i][j]));
            }
        }
        return worst;
    }
}
