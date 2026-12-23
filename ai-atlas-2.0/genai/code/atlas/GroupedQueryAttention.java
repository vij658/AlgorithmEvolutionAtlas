// V1 · 2026-12-23 14:59 CST
package atlas;

/** Many query heads, fewer key and value heads: neighbouring query heads share one. */
public class GroupedQueryAttention {
    /** wq has one matrix per query head; wk and wv have one per group; heads must divide evenly. */
    public static double[][] groupedQueryAttention(double[][] x, double[][][] wq, double[][][] wk, double[][][] wv,
            double[][] wo) {
        int heads = wq.length;
        int groups = wk.length;
        if (heads % groups != 0 || wv.length != groups) {
            throw new IllegalArgumentException("heads must split evenly into groups");
        }
        double[][][] out = new double[heads][][];
        for (int g = 0; g < groups; g++) {
            double[][] k = QueryKeyValue.linear(x, wk[g]);
            double[][] v = QueryKeyValue.linear(x, wv[g]);
            for (int h = g * (heads / groups); h < (g + 1) * (heads / groups); h++) {
                out[h] = CausalMask.causalAttention(QueryKeyValue.linear(x, wq[h]), k, v);
            }
        }
        return QueryKeyValue.linear(MultiHeadAttention.concat(out), wo);
    }
}
