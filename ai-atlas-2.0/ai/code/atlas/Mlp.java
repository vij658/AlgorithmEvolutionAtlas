// V1 · 2026-12-23 15:40 CST
package atlas;

/** Linear layers with a bend between each pair. */
public class Mlp {
    /** Every layer's sums z and outputs h for one input:
     *  {z_1, h_1, z_2, h_2, ...}. The last layer is not bent. */
    public static double[][] forward(String kind,
            double[][][] w, double[][] b, double[] x) {
        double[][] out = new double[2 * w.length][];
        double[] h = x;
        for (int k = 0; k < w.length; k++) {
            double[] z = LinearLayer.linearLayer(w[k], b[k], h);
            boolean last = k == w.length - 1;
            h = new double[z.length];
            for (int i = 0; i < z.length; i++) {
                h[i] = last ? z[i]
                        : ActivationFunctions.apply(kind, z[i]);
            }
            out[2 * k] = z;
            out[2 * k + 1] = h;
        }
        return out;
    }

    /** The output of the whole network for one input. */
    public static double[] mlp(String kind,
            double[][][] w, double[][] b, double[] x) {
        double[][] all = forward(kind, w, b, x);
        return all[all.length - 1];
    }

    /** Knobs of a network with these widths, input first. */
    public static long parameters(long[] widths) {
        long total = 0;
        for (int k = 1; k < widths.length; k++) {
            total += LinearLayer.parameters(widths[k], widths[k - 1]);
        }
        return total;
    }

    /** Multiply-adds of one forward pass for one input. */
    public static long multiplyAdds(long[] widths) {
        long total = 0;
        for (int k = 1; k < widths.length; k++) {
            total += LinearLayer.multiplyAdds(widths[k], widths[k - 1]);
        }
        return total;
    }
}
