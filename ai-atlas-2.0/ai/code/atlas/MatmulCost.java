// V2 · 2026-12-23 14:29 CST
package atlas;

/** The cost of multiplying two matrices the direct way. */
public class MatmulCost {
    /** Multiply-adds for (m × n) times (n × p): m n p. */
    public static long matmulCost(long m, long n, long p) {
        return Math.multiplyExact(Math.multiplyExact(m, n), p);
    }

    /** Numbers touched: m n in A, n p in B, m p in C. */
    public static long numbersTouched(long m, long n, long p) {
        long a = Math.multiplyExact(m, n);
        long b = Math.multiplyExact(n, p);
        long c = Math.multiplyExact(m, p);
        return Math.addExact(a, Math.addExact(b, c));
    }

    /** The direct triple loop; count[0] counts multiply-adds. */
    public static double[][] multiply(double[][] a, double[][] b,
            long[] count) {
        int m = a.length, n = b.length, p = b[0].length;
        double[][] c = new double[m][p];
        for (double[] row : a) {
            if (row.length != n) {
                throw new IllegalArgumentException("sizes differ");
            }
        }
        for (double[] row : b) {
            if (row.length != p) {
                throw new IllegalArgumentException("uneven B");
            }
        }
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < p; j++) {
                for (int k = 0; k < n; k++) {
                    c[i][j] += a[i][k] * b[k][j];
                    count[0]++;
                }
            }
        }
        return c;
    }
}
