// V1 · 2026-12-23 15:22 CST
package atlas;

import java.util.Arrays;

/** Capacity chosen on held-out rows: one cure of three. */
public class OverfittingRegularisation {
    /** For 1, 2, ... columns, given in order of capacity: fit
     *  on the training rows, then {error there, error on the
     *  validation rows}. */
    public static double[][] errors(double[][] x, double[] y,
            int[] train, int[] validation) {
        int most = Math.min(x[0].length, train.length - 1);
        double[][] out = new double[most][];
        for (int k = 1; k <= most; k++) {
            double[][] near = rows(x, train, k);
            double[][] far = rows(x, validation, k);
            double[] yn = pick(y, train);
            double[] knobs = LeastSquares.leastSquares(near, yn);
            out[k - 1] = new double[] {
                error(knobs, near, yn),
                error(knobs, far, pick(y, validation))};
        }
        return out;
    }

    /** The number of columns with the smallest error on rows
     *  held out by the seed. */
    public static int overfittingRegularisation(
            double[][] x, double[] y, int held, long seed) {
        int[][] part = TrainValTest.trainValTest(
                y.length, held, 0, seed);
        double[][] e = errors(x, y, part[0], part[1]);
        int best = 0;
        for (int k = 1; k < e.length; k++) {
            if (e[k][1] < e[best][1]) {
                best = k;
            }
        }
        return best + 1;
    }

    private static double error(
            double[] knobs, double[][] x, double[] y) {
        int n = knobs.length - 1;
        return MeanSquaredError.meanSquaredError(
                Arrays.copyOf(knobs, n), knobs[n], x, y);
    }

    private static double[][] rows(
            double[][] x, int[] which, int k) {
        double[][] out = new double[which.length][];
        for (int i = 0; i < which.length; i++) {
            out[i] = Arrays.copyOf(x[which[i]], k);
        }
        return out;
    }

    private static double[] pick(double[] y, int[] which) {
        double[] out = new double[which.length];
        for (int i = 0; i < which.length; i++) {
            out[i] = y[which[i]];
        }
        return out;
    }
}
