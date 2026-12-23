// V1 · 2026-12-23 14:18 CST
package atlas;

/** The dot product of two vectors, and the length and angle it gives. */
public class DotProduct {
    /** x·y: multiply the entries that share a place, then add up. */
    public static double dotProduct(double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double sum = 0;
        for (int i = 0; i < x.length; i++) {
            sum += x[i] * y[i];
        }
        return sum;
    }

    /** The length of x: the square root of x·x. */
    public static double norm(double[] x) {
        return Math.sqrt(dotProduct(x, x));
    }

    /** cos θ = x·y / (‖x‖ ‖y‖), clipped because rounding can pass 1. */
    public static double cosine(double[] x, double[] y) {
        double lengths = norm(x) * norm(y);
        if (lengths == 0) {
            throw new IllegalArgumentException("zero vector: no angle");
        }
        double c = dotProduct(x, y) / lengths;
        return Math.max(-1, Math.min(1, c));
    }
}
