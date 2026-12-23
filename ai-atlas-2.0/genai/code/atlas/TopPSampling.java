// V1 · 2026-12-23 14:58 CST
package atlas;

/** Samples from the smallest set of likeliest tokens whose probability reaches the chosen mass. */
public class TopPSampling {
    /** How many of the likeliest tokens are needed for their total to reach mass (within rounding). */
    public static int size(double[] p, double mass) {
        if (!(mass > 0 && mass <= 1)) {
            throw new IllegalArgumentException("mass must be above 0 and at most 1");
        }
        int[] by = TopKSampling.order(p);
        double sum = 0;
        for (int r = 0; r < by.length; r++) {
            sum += p[by[r]];
            if (sum >= mass - 1e-12) {
                return r + 1;
            }
        }
        return p.length;
    }

    /** top-k with k worked out afresh from this distribution. */
    public static int topPSampling(double[] p, double mass, double u) {
        return TopKSampling.topKSampling(p, size(p, mass), 1.0, u);
    }
}
