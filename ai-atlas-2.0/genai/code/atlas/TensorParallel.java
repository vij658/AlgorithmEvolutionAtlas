// V1 · 2026-12-23 15:34 CST
package atlas;

/** A two-matrix block with its hidden units shared out: one exchange, a sum, at the end. */
public class TensorParallel {
    /** relu(x w1^T) w2^T; x is (n x d), w1 is (h x d), w2 is (d x h). Device k holds some of the h units. */
    public static double[][] tensorParallel(double[][] x, double[][] w1, double[][] w2, int devices) {
        int h = w1.length;
        double[][] sum = new double[x.length][w2.length];
        for (int k = 0; k < devices; k++) {
            int from = h * k / devices;
            int to = h * (k + 1) / devices;
            if (from == to) {
                continue;
            }
            double[][] rows = java.util.Arrays.copyOfRange(w1, from, to);
            double[][] columns = new double[w2.length][];
            for (int r = 0; r < w2.length; r++) {
                columns[r] = java.util.Arrays.copyOfRange(w2[r], from, to);
            }
            double[][] hidden = QueryKeyValue.linear(x, rows);
            for (double[] row : hidden) {
                for (int c = 0; c < row.length; c++) {
                    row[c] = Math.max(0, row[c]);
                }
            }
            double[][] part = QueryKeyValue.linear(hidden, columns);
            for (int i = 0; i < sum.length; i++) {
                for (int c = 0; c < sum[i].length; c++) {
                    sum[i][c] += part[i][c];
                }
            }
        }
        return sum;
    }

    /** Multiply-adds of the busiest device for n rows: two products over its share of the units. */
    public static long multiplyAdds(long n, long d, long h, long devices) {
        return 2 * n * d * ((h + devices - 1) / devices);
    }
}
