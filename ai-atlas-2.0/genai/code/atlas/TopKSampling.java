// V1 · 2026-12-23 14:58 CST
package atlas;

/** Zeroes all but the k likeliest tokens, then samples with temperature. */
public class TopKSampling {
    /** The indices from likeliest to least likely; equal ones keep index order. */
    public static int[] order(double[] p) {
        Integer[] idx = new Integer[p.length];
        for (int i = 0; i < p.length; i++) {
            idx[i] = i;
        }
        java.util.Arrays.sort(idx, (a, b) -> Double.compare(p[b], p[a]));
        int[] out = new int[p.length];
        for (int i = 0; i < p.length; i++) {
            out[i] = idx[i];
        }
        return out;
    }

    /** p with everything outside the k likeliest set to 0, not yet rescaled. */
    public static double[] keep(double[] p, int k) {
        if (k < 1) {
            throw new IllegalArgumentException("k must be at least 1");
        }
        int[] by = order(p);
        double[] kept = new double[p.length];
        for (int r = 0; r < Math.min(k, p.length); r++) {
            kept[by[r]] = p[by[r]];
        }
        return kept;
    }

    /** The temperature step rescales the kept values to sum to 1. */
    public static int topKSampling(double[] p, int k, double t, double u) {
        return TemperatureSampling.temperatureSampling(keep(p, k), t, u);
    }
}
