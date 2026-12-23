// V1 · 2026-12-23 15:25 CST
package atlas;

/** Draw a straight line from noise (time 0) to data (time 1) and learn the velocity along it. */
public class FlowMatching {
    /** Any network that takes a point and a time in [0, 1] and returns a velocity. */
    public interface Velocity {
        double[] at(double[] x, double time);
    }

    /** The loss of one training pair; the target data - noise is the velocity of the line. */
    public static double flowMatching(double[] data, double[] noise, double time, Velocity model) {
        double[] point = ForwardNoising.mix(noise, 1 - time, data, time);
        double[] target = ForwardNoising.mix(data, 1, noise, -1);
        return DenoisingObjective.squaredError(model.at(point, time), target);
    }

    /** Euler steps of equal size from noise at time 0 to a sample at time 1. */
    public static double[] sample(double[] noise, int steps, Velocity model) {
        double[] x = noise;
        for (int i = 0; i < steps; i++) {
            x = ForwardNoising.mix(x, 1, model.at(x, (double) i / steps), 1.0 / steps);
        }
        return x;
    }

    /** The best velocity when the data are a few equally likely points and the noise is standard normal. */
    public static Velocity bestForPoints(double[][] points) {
        return (x, time) -> {
            double[] score = new double[points.length];
            double top = Double.NEGATIVE_INFINITY;
            for (int p = 0; p < points.length; p++) {
                for (int i = 0; i < x.length; i++) {
                    double e = (x[i] - time * points[p][i]) / (1 - time);
                    score[p] -= e * e / 2;
                }
                top = Math.max(top, score[p]);
            }
            double sum = 0;
            double[] mean = new double[x.length];
            for (int p = 0; p < points.length; p++) {
                double weight = Math.exp(score[p] - top);
                sum += weight;
                for (int i = 0; i < x.length; i++) {
                    mean[i] += weight * points[p][i];
                }
            }
            double[] v = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                v[i] = (mean[i] / sum - x[i]) / (1 - time);
            }
            return v;
        };
    }
}
