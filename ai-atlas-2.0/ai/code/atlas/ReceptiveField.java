// V1 · 2026-12-23 16:17 CST
package atlas;

import java.util.Arrays;

/** How much of the input one unit of a stack can see. */
public class ReceptiveField {
    /** Side of the window of the input seen by one unit at the
     *  top, for layers of kernel sides k and steps s, bottom
     *  first: r grows by (k − 1)·j, where j, the distance in input
     *  places between two neighbouring units, is the product of
     *  the steps below. */
    public static long receptiveField(int[] kernels, int[] steps) {
        long r = 1, j = 1;
        for (int l = 0; l < kernels.length; l++) {
            r += (kernels[l] - 1) * j;
            j *= steps[l];
        }
        return r;
    }

    /** The same side found by experiment on an (n × n) input.
     *  Kind "c" is a convolution with every weight 1, kind "p" a
     *  max pooling. Each row of the input in turn is raised; the
     *  answer is the span of rows that change the top-left unit. */
    public static int measured(String[] kinds, int[] kernels,
            int[] steps, int n) {
        double before = stack(flat(n), kinds, kernels, steps)[0][0];
        int lo = n, hi = -1;
        for (int i = 0; i < n; i++) {
            double[][] x = flat(n);
            Arrays.fill(x[i], 1.5);
            if (stack(x, kinds, kernels, steps)[0][0] != before) {
                lo = Math.min(lo, i);
                hi = Math.max(hi, i);
            }
        }
        return hi < 0 ? 0 : hi - lo + 1;
    }

    private static double[][] flat(int n) {
        double[][] x = new double[n][n];
        for (double[] row : x) {
            Arrays.fill(row, 0.5);
        }
        return x;
    }

    private static double[][] stack(double[][] x, String[] kinds,
            int[] kernels, int[] steps) {
        for (int l = 0; l < kinds.length; l++) {
            if (kinds[l].equals("p")) {
                x = Pooling.pooling(x, kernels[l], steps[l]);
            } else {
                double[][] k = new double[kernels[l]][kernels[l]];
                for (double[] row : k) {
                    Arrays.fill(row, 1.0);
                }
                x = Convolution.convolution(x, k, 0, steps[l]);
            }
        }
        return x;
    }

    /** Weights per pair of channels: a stack of this many kernels
     *  of side 3, against one kernel that sees the same window. */
    public static long[] weights(int layers) {
        int[] k = new int[layers];
        int[] s = new int[layers];
        Arrays.fill(k, 3);
        Arrays.fill(s, 1);
        long side = receptiveField(k, s);
        return new long[] {9L * layers, side * side};
    }
}
