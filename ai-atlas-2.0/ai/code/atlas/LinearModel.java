// V1 · 2026-12-23 14:51 CST
package atlas;

/** A line with knobs: one weight per input, and a shift. */
public class LinearModel {
    /** w·x + b: the prediction for one example x. */
    public static double linearModel(
            double[] w, double b, double[] x) {
        return DotProduct.dotProduct(w, x) + b;
    }
}
