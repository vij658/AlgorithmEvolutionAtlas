// V1 · 2026-12-23 15:41 CST
package atlas;

/**
 * A one-number Kalman filter. The hidden value drifts by Gaussian noise of variance q each step and is measured
 * with Gaussian noise of variance r. The belief stays a Gaussian, so it is kept as {mean, variance}.
 */
public class StateFiltering {
    /** Predict: the mean stays and the variance grows by q. */
    public static double[] predict(double[] b, double q) {
        return new double[] {b[0], b[1] + q};
    }

    /** Correct with measurement z: gain k = v / (v + r); mean m + k (z − m); variance (1 − k) v. */
    public static double[] correct(double[] b, double z, double r) {
        double k = b[1] / (b[1] + r);
        return new double[] {b[0] + k * (z - b[0]), (1 - k) * b[1]};
    }

    /**
     * Filter the measurements zs from the start belief b0 = {mean, variance}. Returns {mean, variance, −ln p(zs)},
     * where each measurement's density is a Gaussian with the predicted mean and variance v + r.
     */
    public static double[] stateFiltering(double[] b0, double[] zs, double q, double r) {
        double[] b = b0.clone();
        double nll = 0;
        for (int t = 0; t < zs.length; t++) {
            if (t > 0) b = predict(b, q);
            nll += Gaussian.negLogDensity(zs[t], b[0], Math.sqrt(b[1] + r));
            b = correct(b, zs[t], r);
        }
        return new double[] {b[0], b[1], nll};
    }
}
