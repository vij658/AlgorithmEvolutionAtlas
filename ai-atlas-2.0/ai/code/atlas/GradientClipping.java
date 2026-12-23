// V1 · 2026-12-23 15:38 CST
package atlas;

/** Cap the length of the gradient; keep its direction. */
public class GradientClipping {
    /** g unchanged if its length is at most maxNorm; otherwise
     *  g shrunk to length maxNorm, pointing the same way. */
    public static double[] gradientClipping(
            double[] g, double maxNorm) {
        double n = DotProduct.norm(g);
        double[] out = g.clone();
        if (n > maxNorm) {
            double k = maxNorm / n;
            for (int i = 0; i < out.length; i++) {
                out[i] *= k;
            }
        }
        return out;
    }

    /** The same batch slope, clipped: hand it to minibatch SGD
     *  in place of the plain one. */
    public static MinibatchSgd.BatchGradient clipped(
            MinibatchSgd.BatchGradient slope, double maxNorm) {
        return (knobs, x, y) ->
                gradientClipping(slope.at(knobs, x, y), maxNorm);
    }
}
