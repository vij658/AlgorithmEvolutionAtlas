// V1 · 2026-12-23 15:20 CST
package atlas;

/** A batch as one matrix: rows in, rows out. */
public class VectorisedBatch {
    /** x is (B × n), one example per row; w is (m × n). The
     *  answer is (B × m) = x·wᵀ, with b added to every row. */
    public static double[][] vectorisedBatch(
            double[][] w, double[] b, double[][] x) {
        int m = w.length, n = w[0].length;
        double[][] turned = new double[n][m];
        for (int k = 0; k < m; k++) {
            for (int j = 0; j < n; j++) {
                turned[j][k] = w[k][j];
            }
        }
        double[][] y = MatrixAsMap.compose(x, turned);
        for (double[] row : y) {
            for (int k = 0; k < m; k++) {
                row[k] += b[k];
            }
        }
        return y;
    }

    /** The loop that the one product replaces. */
    public static double[][] oneByOne(
            double[][] w, double[] b, double[][] x) {
        double[][] y = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            y[i] = LinearLayer.linearLayer(w, b, x[i]);
        }
        return y;
    }

    /** Time floor in ticks, one row at a time, with w fetched
     *  again for every row; 8 bytes a number. */
    public static long loopTicks(long batch, long m, long n,
            long rate, long bandwidth) {
        long work = MatmulCost.matmulCost(batch, n, m);
        long bytes = 8 * batch
                * MatmulCost.numbersTouched(m, n, 1);
        return DataMovement.dataMovement(
                work, bytes, rate, bandwidth);
    }

    /** The same for one matrix product: w fetched once. */
    public static long batchTicks(long batch, long m, long n,
            long rate, long bandwidth) {
        long work = MatmulCost.matmulCost(batch, n, m);
        long bytes = 8 * MatmulCost.numbersTouched(batch, n, m);
        return DataMovement.dataMovement(
                work, bytes, rate, bandwidth);
    }
}
