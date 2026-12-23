// V1 · 2026-12-23 14:58 CST
package atlas;

import java.util.List;
import java.util.Map;

/** Pretends every token was seen k more times after every history. */
public class AddKSmoothing {
    /** k must be above 0. The result sums to 1 and has no zero, even for a history never seen. */
    public static double[] addKSmoothing(Map<List<Integer>, long[]> model, List<Integer> history, int v, double k) {
        if (!(k > 0)) {
            throw new IllegalArgumentException("k must be above 0");
        }
        long[] c = NgramModel.row(model, history, v);
        long total = 0;
        for (long x : c) {
            total += x;
        }
        double[] p = new double[v];
        for (int j = 0; j < v; j++) {
            p[j] = (c[j] + k) / (total + k * v);
        }
        return p;
    }
}
