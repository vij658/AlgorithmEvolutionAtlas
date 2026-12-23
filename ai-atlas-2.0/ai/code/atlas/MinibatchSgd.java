// V1 · 2026-12-23 15:21 CST
package atlas;

import java.util.Arrays;

/** A random handful instead of everything: noisy, unbiased. */
public class MinibatchSgd {
    /** The average slope of the loss over the rows given. */
    public interface BatchGradient {
        double[] at(double[] knobs, double[][] x, double[] y);
    }

    /** Row numbers drawn at random, with putting back. */
    public static int[] draw(
            SeededRandomness r, int total, int batch) {
        int[] rows = new int[batch];
        for (int i = 0; i < batch; i++) {
            rows[i] = (int) (r.nextDouble() * total);
        }
        return rows;
    }

    /** One fresh random batch per step, then a step downhill
     *  on its average slope. */
    public static double[] minibatchSgd(
            BatchGradient slope, double[][] x, double[] y,
            double[] start, double eta,
            int batch, int steps, long seed) {
        SeededRandomness r = new SeededRandomness(seed);
        double[] knobs = start.clone();
        for (int t = 0; t < steps; t++) {
            int[] rows = draw(r, y.length, batch);
            double[][] xs = new double[batch][];
            double[] ys = new double[batch];
            for (int i = 0; i < batch; i++) {
                xs[i] = x[rows[i]];
                ys[i] = y[rows[i]];
            }
            double[] g = slope.at(knobs, xs, ys);
            knobs = GradientDescent.step(knobs, g, eta);
        }
        return knobs;
    }

    /** A batch of predictions of a line, as one product. */
    public static double[] predict(
            double[] w, double b, double[][] xs) {
        double[][] out = VectorisedBatch.vectorisedBatch(
                new double[][] {w}, new double[] {b}, xs);
        double[] y = new double[xs.length];
        for (int i = 0; i < xs.length; i++) {
            y[i] = out[i][0];
        }
        return y;
    }

    /** From one knob's slope on every row: {their mean, the
     *  standard error of the average of a batch of them}. */
    public static double[] noise(double[] slopes, int batch) {
        double[] p = new double[slopes.length];
        Arrays.fill(p, 1.0 / slopes.length);
        double[] mv = LargeNumbers.meanAndVariance(slopes, p);
        double se = LargeNumbers.standardError(
                Math.sqrt(mv[1]), batch);
        return new double[] {mv[0], se};
    }
}
