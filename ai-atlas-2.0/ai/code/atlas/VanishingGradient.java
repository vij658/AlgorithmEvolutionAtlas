// V1 · 2026-12-23 15:41 CST
package atlas;

import java.util.Random;

/** The slope reaching layer k is a product of one factor per
 *  layer above it. */
public class VanishingGradient {
    /** The length of the loss's slope in the shifts of each
     *  layer, first layer first, for a deep network of equal
     *  widths and one random input. The target is the output
     *  plus random ±1 entries, so the slope that starts the walk
     *  back does not depend on the weights. */
    public static double[] vanishingGradient(String kind,
            int depth, int width, double gain, long seed) {
        Random r = new Random(seed);
        double[][][] w = Initialisation.network(r, depth, width, gain);
        double[][] b = Initialisation.zeroShifts(depth, width);
        double[] x = new double[width];
        for (int j = 0; j < width; j++) {
            x[j] = 2 * r.nextDouble() - 1;
        }
        double[] t = Mlp.mlp(kind, w, b, x);
        for (int i = 0; i < width; i++) {
            t[i] += r.nextBoolean() ? 1 : -1;
        }
        Backprop.Slopes s = Backprop.backprop(kind, w, b, x, t);
        double[] norms = new double[depth];
        for (int k = 0; k < depth; k++) {
            double sum = 0;
            for (double v : s.b[k]) {
                sum += v * v;
            }
            norms[k] = Math.sqrt(sum);
        }
        return norms;
    }

    /** One number per layer: a chain of `depth` layers that
     *  each scale the slope by `factor`. */
    public static double chain(double factor, int depth) {
        double g = 1;
        for (int k = 0; k < depth; k++) {
            g *= factor;
        }
        return g;
    }
}
