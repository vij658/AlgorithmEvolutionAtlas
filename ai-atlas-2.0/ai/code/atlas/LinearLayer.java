// V2 · 2026-12-23 15:16 CST
package atlas;

/** Many weighted sums at once: one matrix and one shift. */
public class LinearLayer {
    /** y = W x + b: W is (m × n), x has n numbers, y has m. */
    public static double[] linearLayer(
            double[][] w, double[] b, double[] x) {
        if (w.length != b.length) {
            throw new IllegalArgumentException("sizes differ");
        }
        double[] y = MatrixAsMap.matrixAsMap(w, x);
        for (int i = 0; i < y.length; i++) {
            y[i] += b[i];
        }
        return y;
    }

    /** The same answer, one line with knobs per output. */
    public static double[] oneModelPerOutput(
            double[][] w, double[] b, double[] x) {
        double[] y = new double[w.length];
        for (int i = 0; i < w.length; i++) {
            y[i] = LinearModel.linearModel(w[i], b[i], x);
        }
        return y;
    }

    /** Knobs of a layer to m outputs from n inputs: m·n + m. */
    public static long parameters(long m, long n) {
        return m * n + m;
    }

    /** Multiply-adds for one input: W (m × n) times x. */
    public static long multiplyAdds(long m, long n) {
        return MatmulCost.matmulCost(m, n, 1);
    }
}
