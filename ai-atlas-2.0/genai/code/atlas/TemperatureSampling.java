// V1 · 2026-12-23 14:58 CST
package atlas;

/** Draws a token from the distribution after temperature; temperature 0 means greedy. */
public class TemperatureSampling {
    /** u is a uniform number in [0, 1) that the caller draws, so a run can be repeated. */
    public static int temperatureSampling(double[] p, double t, double u) {
        if (t == 0) {
            return GreedyDecoding.greedyDecoding(p);
        }
        double[] logp = new double[p.length];
        for (int i = 0; i < p.length; i++) {
            logp[i] = Math.log(p[i]);
        }
        return draw(Temperature.temperature(logp, t), u);
    }

    /** Inverse of the cumulative sum: the first index whose running total passes u. */
    public static int draw(double[] q, double u) {
        double sum = 0;
        int last = 0;
        for (int i = 0; i < q.length; i++) {
            if (q[i] > 0) {
                sum += q[i];
                last = i;
                if (u < sum) {
                    return i;
                }
            }
        }
        return last;
    }
}
