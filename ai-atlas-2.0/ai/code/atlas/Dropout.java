// V1 · 2026-12-23 15:44 CST
package atlas;

/** Silence units at random while training; scale the rest up. */
public class Dropout {
    /** Training: each unit is kept with chance 1 − p and then
     *  divided by 1 − p; dropped units give 0. Test: no change. */
    public static double[] dropout(double[] h, double p,
            SeededRandomness r, boolean training) {
        double[] out = h.clone();
        if (!training || p == 0) {
            return out;
        }
        for (int i = 0; i < h.length; i++) {
            out[i] = r.nextDouble() < p ? 0 : h[i] / (1 - p);
        }
        return out;
    }

    /** The exact mean of each unit over the two outcomes,
     *  dropped (chance p) and kept and scaled (chance 1 − p). */
    public static double[] meanOverMasks(double[] h, double p) {
        double[] out = new double[h.length];
        double[][] chance = {{p, 1 - p}};
        for (int i = 0; i < h.length; i++) {
            double[][] value = {{0, h[i] / (1 - p)}};
            out[i] = ExpectationLinear.mean(chance, value);
        }
        return out;
    }

    /** A network of B-mlp with dropout on the output of every
     *  bent layer. */
    public static double[] forward(String kind, double[][][] w,
            double[][] b, double[] x, double p,
            SeededRandomness r, boolean training) {
        double[] h = x;
        for (int k = 0; k < w.length; k++) {
            double[] z = LinearLayer.linearLayer(w[k], b[k], h);
            if (k == w.length - 1) {
                return z;
            }
            for (int i = 0; i < z.length; i++) {
                z[i] = ActivationFunctions.apply(kind, z[i]);
            }
            h = dropout(z, p, r, training);
        }
        return h;
    }

    /** At test time the full network: B-mlp unchanged. */
    public static double[] atTest(String kind, double[][][] w,
            double[][] b, double[] x) {
        return Mlp.mlp(kind, w, b, x);
    }
}
