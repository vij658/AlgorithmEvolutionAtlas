// V1 · 2026-12-23 16:20 CST
package atlas;

/** Learn a policy's values from experience alone: after
 *  each step, nudge v[s] toward reward + gamma · v[next]. */
public class TemporalDifference {
    /** A state drawn with the chances in dist. */
    public static int next(SeededRandomness rng, double[] dist) {
        double u = rng.nextDouble(), c = 0;
        for (int j = 0; j < dist.length; j++) {
            c += dist[j];
            if (u < c) return j;
        }
        return dist.length - 1;
    }

    /** One update in place; returns the surprise
     *  delta = reward + gamma · v[s2] − v[s]. */
    public static double update(double[] v, int s, double reward,
            int s2, double gamma, double alpha) {
        double delta = reward + gamma * v[s2] - v[s];
        v[s] += alpha * delta;
        return delta;
    }

    /** Follow pi for the given number of steps from start,
     *  updating after every step. p is used only to draw
     *  the next state, never to compute a value. */
    public static double[] temporalDifference(double[][][] p,
            double[][] r, int[] pi, double gamma, double alpha,
            int steps, int start, long seed) {
        SeededRandomness rng = new SeededRandomness(seed);
        double[] v = new double[p.length];
        int s = start;
        for (int t = 0; t < steps; t++) {
            int s2 = next(rng, p[s][pi[s]]);
            update(v, s, r[s][pi[s]], s2, gamma, alpha);
            s = s2;
        }
        return v;
    }

    /** The other way: average whole returns of n runs of
     *  the given length from start. Returns {mean, error}. */
    public static double[] monteCarlo(double[][][] p,
            double[][] r, int[] pi, double gamma, int start,
            int length, int n, long seed) {
        return MonteCarloEstimate.monteCarloEstimate(rng -> {
            double g = 0, w = 1;
            int s = start;
            for (int t = 0; t < length; t++) {
                g += w * r[s][pi[s]];
                w *= gamma;
                s = next(rng, p[s][pi[s]]);
            }
            return g;
        }, seed, n);
    }
}
