// V1 · 2026-12-23 15:47 CST
package atlas;

import java.util.Arrays;

/** Of the lines that separate two classes, take the one
 *  farthest from the nearest rows. */
public class MarginClassifier {

    /** The smallest y·(w·x + b) / ‖w‖ over the rows, y being
     *  -1 or +1. Negative: some row is on the wrong side. */
    public static double margin(double[][] x, int[] y,
            double[] w, double b) {
        double length = DotProduct.norm(w);
        if (length == 0) {
            throw new IllegalArgumentException("no line: w = 0");
        }
        double least = Double.POSITIVE_INFINITY;
        for (int i = 0; i < y.length; i++) {
            double score = LinearModel.linearModel(w, b, x[i]);
            least = Math.min(least, y[i] * score / length);
        }
        return least;
    }

    /** {w_1, ..., w_n, b} after walking down the mean hinge
     *  loss plus lambda·‖w‖²/2 with steps 1/(1 + lambda·t).
     *  The shift b carries no penalty. */
    public static double[] marginClassifier(double[][] x,
            int[] y, double lambda, int steps) {
        int n = x[0].length;
        double[] w = new double[n];
        double b = 0;
        for (int t = 1; t <= steps; t++) {
            double eta = 1 / (1 + lambda * t);
            double[] g = new double[n];
            double shift = 0;
            for (int i = 0; i < y.length; i++) {
                double score =
                        LinearModel.linearModel(w, b, x[i]);
                if (y[i] * score < 1) {
                    for (int j = 0; j < n; j++) {
                        g[j] -= y[i] * x[i][j] / y.length;
                    }
                    shift -= (double) y[i] / y.length;
                }
            }
            w = WeightDecay.weightDecay(w, g, eta, lambda);
            b -= eta * shift;
        }
        double[] out = Arrays.copyOf(w, n + 1);
        out[n] = b;
        return out;
    }

    /** The mean hinge loss plus lambda·‖w‖²/2 at {w..., b}:
     *  what the walk makes small. */
    public static double loss(double[][] x, int[] y,
            double[] knobs, double lambda) {
        int n = knobs.length - 1;
        double[] w = Arrays.copyOf(knobs, n);
        double hinge = 0;
        for (int i = 0; i < y.length; i++) {
            double score =
                    LinearModel.linearModel(w, knobs[n], x[i]);
            hinge += Math.max(0, 1 - y[i] * score) / y.length;
        }
        double length = DotProduct.norm(w);
        return hinge + lambda * length * length / 2;
    }
}
