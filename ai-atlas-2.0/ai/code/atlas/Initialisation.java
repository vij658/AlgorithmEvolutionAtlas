// V1 · 2026-12-23 15:41 CST
package atlas;

import java.util.Random;

/** Start the weights at a size set by the number of inputs. */
public class Initialisation {
    /** An (out × in) matrix of weights drawn evenly from
     *  [−a, a] with a = √(3 · gain / in), so each weight has
     *  variance gain / in. gain 2 suits ReLU, 1 suits tanh. */
    public static double[][] initialisation(Random r,
            int out, int in, double gain) {
        double a = Math.sqrt(3 * gain / in);
        double[][] w = new double[out][in];
        for (int i = 0; i < out; i++) {
            for (int j = 0; j < in; j++) {
                w[i][j] = (2 * r.nextDouble() - 1) * a;
            }
        }
        return w;
    }

    /** A network of `depth` layers, each (width × width), with
     *  zero shifts. */
    public static double[][][] network(Random r,
            int depth, int width, double gain) {
        double[][][] w = new double[depth][][];
        for (int k = 0; k < depth; k++) {
            w[k] = initialisation(r, width, width, gain);
        }
        return w;
    }

    public static double[][] zeroShifts(int depth, int width) {
        return new double[depth][width];
    }

    /** The mean square of the outputs of each bent layer, for
     *  one input whose entries are −1 or 1 with equal chance. */
    public static double[] spread(String kind, int depth,
            int width, double gain, long seed) {
        Random r = new Random(seed);
        double[][][] w = network(r, depth + 1, width, gain);
        double[] x = new double[width];
        double[] values = {-1, 1};
        double[] half = {0.5, 0.5};
        for (int j = 0; j < width; j++) {
            x[j] = LargeNumbers.draw(r, values, half);
        }
        double[][] all = Mlp.forward(kind, w,
                zeroShifts(depth + 1, width), x);
        double[] out = new double[depth];
        double[] even = new double[width];
        java.util.Arrays.fill(even, 1.0 / width);
        for (int k = 0; k < depth; k++) {
            double[] h = all[2 * k + 1];
            double[] sq = new double[width];
            for (int j = 0; j < width; j++) {
                sq[j] = h[j] * h[j];
            }
            out[k] = LargeNumbers.meanAndVariance(sq, even)[0];
        }
        return out;
    }
}
