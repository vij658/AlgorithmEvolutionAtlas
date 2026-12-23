// V1 · 2026-12-23 16:15 CST
package atlas;

/** How alike two vectors point, whatever their lengths. */
public class CosineSimilarity {
    /** cos = x·y / (‖x‖ ‖y‖), from 1 (same way) through 0
     *  (at right angles) to −1 (opposite). Clipped to [−1, 1],
     *  because rounding can step just past the end. */
    public static double cosineSimilarity(double[] x, double[] y) {
        double lengths = DotProduct.norm(x) * DotProduct.norm(y);
        if (lengths == 0) {
            throw new IllegalArgumentException("a zero vector has no direction");
        }
        double c = DotProduct.dotProduct(x, y) / lengths;
        return Math.max(-1, Math.min(1, c));
    }

    /** x divided by its length: a vector of length 1. */
    public static double[] unit(double[] x) {
        double n = DotProduct.norm(x);
        if (n == 0) {
            throw new IllegalArgumentException("a zero vector has no direction");
        }
        double[] u = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            u[i] = x[i] / n;
        }
        return u;
    }

    /** The same number another way: the dot product of the two
     *  unit vectors. Store unit rows once and every later
     *  comparison is a plain dot product. */
    public static double byUnitVectors(double[] x, double[] y) {
        return DotProduct.dotProduct(unit(x), unit(y));
    }
}
