// V1 · 2026-12-23 16:19 CST
package atlas;

/** Squeeze the input into a short code and learn to rebuild it. */
public class Autoencoder {
    /** Weights {encoder, decoder} and shifts of a network
     *  d → r → d of the given bend, trained by B-backprop to
     *  rebuild each row of x, one row at a time. */
    public static class Net {
        public double[][][] w;
        public double[][] b;
        public String kind;
    }

    public static Net autoencoder(double[][] x, int r, String kind,
            int epochs, double eta, long seed) {
        int d = x[0].length;
        java.util.Random rnd = new java.util.Random(seed);
        Net net = new Net();
        net.kind = kind;
        net.w = new double[][][] {new double[r][d], new double[d][r]};
        net.b = new double[][] {new double[r], new double[d]};
        for (double[][] layer : net.w) {
            for (double[] row : layer) {
                for (int j = 0; j < row.length; j++) {
                    row[j] = 0.5 * (rnd.nextDouble() - 0.5);
                }
            }
        }
        for (int e = 0; e < epochs; e++) {
            for (double[] row : x) {
                Backprop.Slopes s = Backprop.backprop(kind, net.w, net.b, row, row);
                for (int k = 0; k < 2; k++) {
                    for (int i = 0; i < net.w[k].length; i++) {
                        for (int j = 0; j < net.w[k][i].length; j++) {
                            net.w[k][i][j] -= eta * s.w[k][i][j];
                        }
                        net.b[k][i] -= eta * s.b[k][i];
                    }
                }
            }
        }
        return net;
    }

    /** The code of one row: the encoder's output, r numbers. */
    public static double[] code(Net net, double[] row) {
        return Mlp.forward(net.kind, net.w, net.b, row)[1];
    }

    /** Mean over rows of the squared rebuilding error, summed over
     *  the d outputs. For a flat (linear) net the whole thing is
     *  one matrix M = W₂W₁ and shift c = W₂b₁ + b₂, so output j is
     *  a line in the input and B-mean-squared-error scores it. */
    public static double linearError(Net net, double[][] x) {
        int d = x[0].length;
        double[][] m = MatrixAsMap.compose(net.w[1], net.w[0]);
        double[] c = MatrixAsMap.matrixAsMap(net.w[1], net.b[0]);
        double sum = 0;
        for (int j = 0; j < d; j++) {
            double[] target = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                target[i] = x[i][j];
            }
            sum += MeanSquaredError.meanSquaredError(m[j], c[j] + net.b[1][j], x, target);
        }
        return sum;
    }

    /** The floor no flat net with an r-number code can beat:
     *  what the first r principal directions miss. */
    public static double floor(double[][] x, int r) {
        return PrincipalComponents.droppedVariance(x, r, 200);
    }
}
