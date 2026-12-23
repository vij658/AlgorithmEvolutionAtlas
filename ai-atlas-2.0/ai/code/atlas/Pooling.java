// V1 · 2026-12-23 16:15 CST
package atlas;

/** Keep one number per neighbourhood: the largest or the mean. */
public class Pooling {
    /** The largest value of each (size × size) window, windows
     *  started every stride places. */
    public static double[][] pooling(double[][] x, int size,
            int stride) {
        int oh = Convolution.outputSize(x.length, size, stride, 0);
        int ow = Convolution.outputSize(x[0].length, size, stride, 0);
        double[][] y = new double[oh][ow];
        for (int i = 0; i < oh; i++) {
            for (int j = 0; j < ow; j++) {
                double best = Double.NEGATIVE_INFINITY;
                for (int u = 0; u < size; u++) {
                    for (int v = 0; v < size; v++) {
                        best = Math.max(best,
                                x[stride * i + u][stride * j + v]);
                    }
                }
                y[i][j] = best;
            }
        }
        return y;
    }

    /** Average pooling is a convolution whose kernel is fixed:
     *  every weight 1 / size², no shift, step = stride. */
    public static double[][] average(double[][] x, int size,
            int stride) {
        double[][] k = new double[size][size];
        for (double[] row : k) {
            java.util.Arrays.fill(row, 1.0 / (size * size));
        }
        return Convolution.convolution(x, k, 0, stride);
    }

    /** Numbers left of an (n × n) map after one pooling step. */
    public static long kept(int n, int size, int stride) {
        long side = Convolution.outputSize(n, size, stride, 0);
        return side * side;
    }
}
