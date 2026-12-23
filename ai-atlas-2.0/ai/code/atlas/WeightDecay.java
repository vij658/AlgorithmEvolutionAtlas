// V1 · 2026-12-23 15:23 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Shrink every weight a little, then take the usual step. */
public class WeightDecay {
    /** (1 - eta·lambda)·w - eta·g, done as one descent step on
     *  the slope g + lambda·w. */
    public static double[] weightDecay(
            double[] w, double[] g, double eta, double lambda) {
        double[] pulled = g.clone();
        for (int i = 0; i < w.length; i++) {
            pulled[i] += lambda * w[i];
        }
        return GradientDescent.step(w, pulled, eta);
    }

    /** Walk a loss f with decay: the way to the bottom of
     *  f(w) + lambda·‖w‖²/2. */
    public static double[] walk(ToDoubleFunction<double[]> f,
            double[] w0, double eta, double lambda,
            int steps, double h) {
        double[] w = w0.clone();
        for (int t = 0; t < steps; t++) {
            double[] g = Gradient.gradient(f, w, h);
            w = weightDecay(w, g, eta, lambda);
        }
        return w;
    }
}
