// V1 · 2026-12-23 16:15 CST
package atlas;

/** One small set of weights slid over every place of a picture. */
public class Convolution {
    /** Output side for an input side n, kernel side k, step s
     *  and p zeros of padding on each edge: (n + 2p − k) / s + 1. */
    public static int outputSize(int n, int k, int s, int p) {
        if (n + 2 * p < k || s < 1) {
            throw new IllegalArgumentException("kernel larger than input");
        }
        return (n + 2 * p - k) / s + 1;
    }

    /** y[i][j] = b + Σ_u Σ_v k[u][v] · x[s·i + u][s·j + v]:
     *  one channel in, one channel out, no padding. */
    public static double[][] convolution(double[][] x,
            double[][] k, double b, int s) {
        int oh = outputSize(x.length, k.length, s, 0);
        int ow = outputSize(x[0].length, k[0].length, s, 0);
        double[][] y = new double[oh][ow];
        for (int i = 0; i < oh; i++) {
            for (int j = 0; j < ow; j++) {
                double sum = b;
                for (int u = 0; u < k.length; u++) {
                    for (int v = 0; v < k[0].length; v++) {
                        sum += k[u][v] * x[s * i + u][s * j + v];
                    }
                }
                y[i][j] = sum;
            }
        }
        return y;
    }

    /** The same map written as B-linear-layer: a matrix with one
     *  row per output place, mostly zeros, the kernel repeated in
     *  every row. Pictures are read row by row into a vector. */
    public static double[] asLinearLayer(double[][] x,
            double[][] k, double b, int s) {
        int h = x.length, w = x[0].length;
        int oh = outputSize(h, k.length, s, 0);
        int ow = outputSize(w, k[0].length, s, 0);
        double[][] m = new double[oh * ow][h * w];
        double[] shift = new double[oh * ow];
        for (int i = 0; i < oh; i++) {
            for (int j = 0; j < ow; j++) {
                int row = i * ow + j;
                shift[row] = b;
                for (int u = 0; u < k.length; u++) {
                    for (int v = 0; v < k[0].length; v++) {
                        m[row][(s * i + u) * w + s * j + v] = k[u][v];
                    }
                }
            }
        }
        double[] flat = new double[h * w];
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                flat[i * w + j] = x[i][j];
            }
        }
        return LinearLayer.linearLayer(m, shift, flat);
    }

    /** Knobs of c_out kernels of side k over c_in channels,
     *  one shift each: (k·k·c_in + 1)·c_out. */
    public static long parameters(long k, long cIn, long cOut) {
        return (k * k * cIn + 1) * cOut;
    }

    /** Knobs of a dense layer that maps the same input to the
     *  same output: every output number sees every input. */
    public static long denseParameters(long inputs, long outputs) {
        return LinearLayer.parameters(outputs, inputs);
    }

    /** Multiply-adds: one (k·k·c_in) dot product for each of the
     *  places and output channels, a product of A-matmul-cost
     *  shape (places × k·k·c_in) times (k·k·c_in × c_out). */
    public static long multiplyAdds(long places, long k, long cIn,
            long cOut) {
        return MatmulCost.matmulCost(places, k * k * cIn, cOut);
    }
}
