// V2 · 2026-12-23 14:29 CST
package atlas;

/** An (m × n) matrix turns n numbers into m numbers. */
public class MatrixAsMap {
    /** y = A x: entry i of y is row i of A times x, summed. */
    public static double[] matrixAsMap(double[][] a, double[] x) {
        double[] y = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            if (a[i].length != x.length) {
                throw new IllegalArgumentException("sizes differ");
            }
            for (int j = 0; j < x.length; j++) {
                y[i] += a[i][j] * x[j];
            }
        }
        return y;
    }

    /** C = AB, the one matrix that does B first and then A. */
    public static double[][] compose(double[][] a, double[][] b) {
        int p = b[0].length;
        double[][] c = new double[a.length][p];
        for (int j = 0; j < p; j++) {
            double[] column = new double[b.length];
            for (int k = 0; k < b.length; k++) {
                if (b[k].length != p) {
                    throw new IllegalArgumentException("uneven B");
                }
                column[k] = b[k][j];
            }
            // column j of AB is A applied to column j of B
            double[] image = matrixAsMap(a, column);
            for (int i = 0; i < a.length; i++) {
                c[i][j] = image[i];
            }
        }
        return c;
    }
}
