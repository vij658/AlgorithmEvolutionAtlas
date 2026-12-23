// V1 · 2026-12-23 14:59 CST
package atlas;

import java.util.List;

/** Queries, keys and values all come from one sequence, and no position sees a later one. */
public class SelfAttention {
    /** x is (n x d); the result is (n x dv). */
    public static double[][] selfAttention(double[][] x, double[][] wq, double[][] wk, double[][] wv) {
        double[][][] qkv = QueryKeyValue.queryKeyValue(x, wq, wk, wv);
        return CausalMask.causalAttention(qkv[0], qkv[1], qkv[2]);
    }

    /** The same, starting from text: look up one vector per token first. */
    public static double[][] ofText(double[][] table, List<int[]> merges, String text,
            double[][] wq, double[][] wk, double[][] wv) {
        return selfAttention(TokenEmbedding.tokenEmbedding(table, merges, text), wq, wk, wv);
    }
}
