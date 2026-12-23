// V1 · 2026-12-23 15:24 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Step downhill, then pull every weight toward zero by a
 *  fixed amount: small ones land exactly on it. */
public class L1Sparsity {
    /** sign(v)·max(|v| - t, 0): v pulled toward 0 by t. */
    public static double soft(double v, double t) {
        if (v > t) {
            return v - t;
        }
        return v < -t ? v + t : 0;
    }

    /** Steps toward the bottom of loss + lambda·Σ|w_j|. */
    public static double[] l1Sparsity(
            ToDoubleFunction<double[]> loss, double[] w0,
            double eta, double lambda, int steps, double h) {
        double[] w = w0.clone();
        for (int t = 0; t < steps; t++) {
            double[] g = Gradient.gradient(loss, w, h);
            w = GradientDescent.step(w, g, eta);
            for (int i = 0; i < w.length; i++) {
                w[i] = soft(w[i], eta * lambda);
            }
        }
        return w;
    }
}
