// V1 · 2026-12-23 14:48 CST
package atlas;

import java.util.List;

/** A table with one vector per id; the vectors of a text are rows copied out of it. */
public class TokenEmbedding {
    /** table has one row per id; the result has one row per token of the text. */
    public static double[][] tokenEmbedding(double[][] table, List<int[]> merges, String text) {
        List<Integer> ids = SubwordEncoding.subwordEncoding(merges, text);
        double[][] out = new double[ids.size()][];
        for (int i = 0; i < ids.size(); i++) {
            out[i] = table[ids.get(i)].clone();
        }
        return out;
    }
}
