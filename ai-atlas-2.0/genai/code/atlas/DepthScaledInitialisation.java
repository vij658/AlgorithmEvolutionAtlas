// V1 · 2026-12-23 15:26 CST
package atlas;

/** Shrinks the output maps of every residual branch by one over the square root of the number of branches. */
public class DepthScaledInitialisation {
    /** Two branches per block: attention ends in wo, the feed-forward block in w2 and b2. Changes them in place. */
    public static void depthScaledInitialisation(TransformerBlock.Weights[] blocks) {
        double s = scale(2 * blocks.length);
        for (TransformerBlock.Weights w : blocks) {
            for (double[] row : w.wo) {
                times(row, s);
            }
            for (double[] row : w.w2) {
                times(row, s);
            }
            times(w.b2, s);
        }
    }

    public static double scale(int branches) {
        return 1 / Math.sqrt(branches);
    }

    public static void times(double[] row, double s) {
        for (int i = 0; i < row.length; i++) {
            row[i] *= s;
        }
    }

    /** The variance after adding independent zero-mean branches, each scaled by s, to the input. */
    public static double sumVariance(double input, double branch, int branches, double s) {
        return input + branches * s * s * branch;
    }
}
