// V1 · 2026-12-23 15:41 CST
package atlas;

/** One answer drawn from scores: softmax of scores / temperature, then a walk along the running total. */
public class DiscreteSampling {
    /** The chances used for drawing: softmax(s / temp). A temperature below 1 sharpens them, above 1 flattens. */
    public static double[] chances(double[] s, double temp) {
        double[] z = new double[s.length];
        for (int i = 0; i < s.length; i++) z[i] = s[i] / temp;
        return Softmax.softmax(z);
    }

    /** Index i is returned when the running total first passes a uniform u in [0, 1): chance q[i] exactly. */
    public static int discreteSampling(double[] s, double temp, SeededRandomness r) {
        double[] q = chances(s, temp);
        if (!ProbabilityRules.isDistribution(q)) throw new IllegalStateException("not a distribution");
        double u = r.nextDouble(), run = 0;
        for (int i = 0; i < q.length - 1; i++) {
            run += q[i];
            if (u < run) return i;
        }
        return q.length - 1; // the last index takes whatever rounding left over
    }

    /** The share of n seeded draws that land on each index. */
    public static double[] shares(double[] s, double temp, long seed, int n) {
        SeededRandomness r = new SeededRandomness(seed);
        double[] c = new double[s.length];
        for (int k = 0; k < n; k++) c[discreteSampling(s, temp, r)] += 1.0 / n;
        return c;
    }
}
