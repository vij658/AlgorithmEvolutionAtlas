// V1 · 2026-12-23 16:18 CST
package atlas;

/** Keep the lower layers of a trained network; train the top. */
public class TransferLearning {
    /** The weights and shifts of a network of B-mlp. */
    public static class Net {
        public double[][][] w;
        public double[][] b;
    }

    /** Plain gradient steps on the squared error of B-backprop,
     *  one example at a time, that change only the layers from
     *  index `frozen` up. Layers below `frozen` are copied as they
     *  came: their slopes are found but never used. */
    public static Net transferLearning(String kind, Net start,
            double[][] xs, double[][] ts, int frozen, double eta,
            int epochs) {
        Net n = copy(start);
        for (int e = 0; e < epochs; e++) {
            for (int i = 0; i < xs.length; i++) {
                Backprop.Slopes s = Backprop.backprop(kind, n.w, n.b,
                        xs[i], ts[i]);
                for (int k = frozen; k < n.w.length; k++) {
                    for (int r = 0; r < n.w[k].length; r++) {
                        for (int c = 0; c < n.w[k][r].length; c++) {
                            n.w[k][r][c] -= eta * s.w[k][r][c];
                        }
                        n.b[k][r] -= eta * s.b[k][r];
                    }
                }
            }
        }
        return n;
    }

    /** The mean squared error of the network over the examples. */
    public static double loss(String kind, Net n, double[][] xs,
            double[][] ts) {
        double sum = 0;
        for (int i = 0; i < xs.length; i++) {
            double[] y = Mlp.mlp(kind, n.w, n.b, xs[i]);
            for (int j = 0; j < y.length; j++) {
                sum += (y[j] - ts[i][j]) * (y[j] - ts[i][j]);
            }
        }
        return sum / xs.length;
    }

    /** {frozen knobs, trained knobs}: convolutions of side k[l]
     *  from c[l] to c[l + 1] channels are kept, and one new linear
     *  layer from c[last] numbers to `classes` outputs is trained. */
    public static long[] knobs(int[] k, int[] c, int classes) {
        long frozen = 0;
        for (int l = 0; l < k.length; l++) {
            frozen += Convolution.parameters(k[l], c[l], c[l + 1]);
        }
        long head = Convolution.denseParameters(c[k.length], classes);
        return new long[] {frozen, head};
    }

    private static Net copy(Net a) {
        Net n = new Net();
        n.w = new double[a.w.length][][];
        n.b = new double[a.b.length][];
        for (int k = 0; k < a.w.length; k++) {
            n.w[k] = new double[a.w[k].length][];
            for (int r = 0; r < a.w[k].length; r++) {
                n.w[k][r] = a.w[k][r].clone();
            }
            n.b[k] = a.b[k].clone();
        }
        return n;
    }
}
