// V1 · 2026-12-23 15:45 CST
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** New inputs made from old ones: the model stays a line in
 *  its knobs and bends in x. */
public class FeatureMaps {

    /** Every product of the inputs up to the degree, lowest
     *  degree first: x1, x2, x1·x1, x1·x2, x2·x2, ... */
    public static double[] featureMaps(double[] x, int degree) {
        List<Double> out = new ArrayList<>();
        for (int d = 1; d <= degree; d++) {
            products(x, 0, d, 1, out);
        }
        double[] phi = new double[out.size()];
        for (int i = 0; i < phi.length; i++) {
            phi[i] = out.get(i);
        }
        return phi;
    }

    /** How many features that is: C(d + k, k) - 1. */
    public static long count(int d, int degree) {
        long c = 1;
        for (int i = 1; i <= degree; i++) {
            c = c * (d + i) / i;
        }
        return c - 1;
    }

    /** The inputs, then the product of every two different
     *  ones: enough for inputs that are only 0 or 1. */
    public static double[] crosses(double[] x) {
        int n = x.length;
        double[] phi = Arrays.copyOf(x, n + n * (n - 1) / 2);
        int k = n;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                phi[k++] = x[i] * x[j];
            }
        }
        return phi;
    }

    /** featureMaps of every row. */
    public static double[][] lift(double[][] x, int degree) {
        double[][] out = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            out[i] = featureMaps(x[i], degree);
        }
        return out;
    }

    /** {w..., b}: least squares on rows that are lifted
     *  already. */
    public static double[] fit(double[][] lifted, double[] y) {
        return LeastSquares.leastSquares(lifted, y);
    }

    /** What the knobs {w..., b} say for one lifted row. */
    public static double predict(double[] knobs, double[] phi) {
        double[] w = Arrays.copyOf(knobs, phi.length);
        return LinearModel.linearModel(w, knobs[phi.length], phi);
    }

    /** The degree, 1 to deepest, with the smallest error on
     *  the validation rows. */
    public static int bestDegree(double[][] x, double[] y,
            int deepest, int[] train, int[] validation) {
        double[][] e = OverfittingRegularisation.errors(
                lift(x, deepest), y, train, validation);
        int best = 1;
        double least = Double.POSITIVE_INFINITY;
        for (int d = 1; d <= deepest; d++) {
            long columns = count(x[0].length, d);
            if (columns > e.length) {
                break;
            }
            double held = e[(int) columns - 1][1];
            if (held < least) {
                least = held;
                best = d;
            }
        }
        return best;
    }

    private static void products(double[] x, int from,
            int left, double soFar, List<Double> out) {
        if (left == 0) {
            out.add(soFar);
            return;
        }
        for (int i = from; i < x.length; i++) {
            products(x, i, left - 1, soFar * x[i], out);
        }
    }
}
