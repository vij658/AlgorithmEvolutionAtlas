// V1 · 2026-12-23 15:40 CST
package atlas;

/** A bend between two linear layers, one number at a time. */
public class ActivationFunctions {
    /** kind is "relu", "sigmoid", "tanh" or "linear". */
    public static double apply(String kind, double z) {
        switch (kind) {
            case "relu": return Math.max(0, z);
            case "sigmoid": return 1 / (1 + Math.exp(-z));
            case "tanh": return Math.tanh(z);
            case "linear": return z;
            default: throw new IllegalArgumentException(kind);
        }
    }

    /** The slope of the bend at z. ReLU takes slope 0 at 0. */
    public static double slope(String kind, double z) {
        switch (kind) {
            case "relu": return z > 0 ? 1 : 0;
            case "sigmoid":
                double s = apply("sigmoid", z);
                return s * (1 - s);
            case "tanh":
                double t = Math.tanh(z);
                return 1 - t * t;
            case "linear": return 1;
            default: throw new IllegalArgumentException(kind);
        }
    }

    /** One bent layer: the bend applied to W x + b. */
    public static double[] activationFunctions(String kind,
            double[][] w, double[] b, double[] x) {
        double[] z = LinearLayer.linearLayer(w, b, x);
        for (int i = 0; i < z.length; i++) {
            z[i] = apply(kind, z[i]);
        }
        return z;
    }

    /** Two linear maps with no bend between are one map:
     *  W2 (W1 x) = (W2 W1) x. */
    public static double[][] collapse(
            double[][] w2, double[][] w1) {
        return MatrixAsMap.compose(w2, w1);
    }
}
