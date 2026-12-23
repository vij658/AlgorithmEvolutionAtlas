// V1 · 2026-12-23 15:38 CST
package atlas;

/** The step size as a function of the step number: up a ramp,
 *  then down half a cosine to a floor. */
public class LearningRateSchedule {
    /** The step size for step t, counting from 0. */
    public static double learningRateSchedule(
            int t, int warmup, int total, double peak, double floor) {
        if (t < warmup) {
            return peak * (t + 1) / warmup;
        }
        if (t >= total) {
            return floor;
        }
        double done = (double) (t - warmup) / (total - warmup);
        return floor
                + (peak - floor) * (1 + Math.cos(Math.PI * done)) / 2;
    }

    /** Minibatch SGD whose step follows the schedule. */
    public static double[] train(
            MinibatchSgd.BatchGradient slope, double[][] x,
            double[] y, double[] start, int warmup, int total,
            double peak, double floor, int batch, long seed) {
        SeededRandomness r = new SeededRandomness(seed);
        double[] knobs = start.clone();
        for (int t = 0; t < total; t++) {
            int[] rows = MinibatchSgd.draw(r, y.length, batch);
            double[][] xs = new double[batch][];
            double[] ys = new double[batch];
            for (int i = 0; i < batch; i++) {
                xs[i] = x[rows[i]];
                ys[i] = y[rows[i]];
            }
            double eta = learningRateSchedule(
                    t, warmup, total, peak, floor);
            knobs = GradientDescent.step(
                    knobs, slope.at(knobs, xs, ys), eta);
        }
        return knobs;
    }

    /** On a parabola of curvature c with slope noise of variance
     *  s2, the spread of the knob a fixed step eta settles to. */
    public static double noiseFloor(double c, double s2, double eta) {
        return eta * s2 / (c * (2 - eta * c));
    }
}
