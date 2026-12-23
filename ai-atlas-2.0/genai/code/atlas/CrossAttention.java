// V1 · 2026-12-23 14:59 CST
package atlas;

/** Queries from one sequence, keys and values from another, with nothing hidden. */
public class CrossAttention {
    /** x is (m x d), source is (n x e); the result is (m x dv). */
    public static double[][] crossAttention(double[][] x, double[][] source,
            double[][] wq, double[][] wk, double[][] wv) {
        double[][] q = QueryKeyValue.linear(x, wq);
        double[][] k = QueryKeyValue.linear(source, wk);
        double[][] v = QueryKeyValue.linear(source, wv);
        return ScaledDotProduct.scaledDotProduct(q, k, v, null);
    }
}
