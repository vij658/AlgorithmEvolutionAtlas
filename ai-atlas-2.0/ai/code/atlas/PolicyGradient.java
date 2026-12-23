// V1 · 2026-12-23 16:20 CST
package atlas;

/** A policy with its own knobs: theta[s] are scores, and
 *  softmax(theta[s]) the chances of the actions in s. Learn
 *  them by raising the chance of what paid off. */
public class PolicyGradient {
    public static double[] policy(double[][] theta, int s) {
        return Softmax.softmax(theta[s]);
    }

    static int draw(SeededRandomness rng, double[] dist) {
        double u = rng.nextDouble(), c = 0;
        for (int j = 0; j < dist.length; j++) {
            c += dist[j];
            if (u < c) return j;
        }
        return dist.length - 1;
    }

    /** One run of the given length from start. Returns the
     *  sample slope, flattened as s·m + a: the sum over steps
     *  of gamma^t · (reward from t on) · ∂ ln π(a_t | s_t),
     *  where ∂ ln π(a | s) / ∂ theta[s][b] = 1[b = a] − π_b. */
    public static double[] episode(double[][][] p, double[][] r,
            double[][] theta, double gamma, int start,
            int length, SeededRandomness rng) {
        int m = theta[0].length;
        int[] ss = new int[length], as = new int[length];
        double[] rs = new double[length];
        int s = start;
        for (int t = 0; t < length; t++) {
            ss[t] = s;
            as[t] = draw(rng, policy(theta, s));
            rs[t] = r[s][as[t]];
            s = draw(rng, p[s][as[t]]);
        }
        double[] g = new double[theta.length * m];
        double togo = 0;
        for (int t = length - 1; t >= 0; t--) {
            togo = rs[t] + gamma * togo;
            double w = Math.pow(gamma, t) * togo;
            double[] pr = policy(theta, ss[t]);
            for (int b = 0; b < m; b++) {
                g[ss[t] * m + b] += w * ((b == as[t] ? 1 : 0) - pr[b]);
            }
        }
        return g;
    }

    /** Each update averages the slopes of batch runs and
     *  steps uphill: descent on the negated slope. */
    public static double[][] policyGradient(double[][][] p,
            double[][] r, double gamma, double eta, int updates,
            int batch, int length, int start, long seed) {
        SeededRandomness rng = new SeededRandomness(seed);
        int k = p.length, m = r[0].length;
        double[] flat = new double[k * m];
        for (int u = 0; u < updates; u++) {
            double[][] theta = unflatten(flat, k, m);
            double[] down = new double[k * m];
            for (int e = 0; e < batch; e++) {
                double[] g = episode(p, r, theta, gamma, start, length, rng);
                for (int i = 0; i < g.length; i++) down[i] -= g[i] / batch;
            }
            flat = GradientDescent.step(flat, down, eta);
        }
        return unflatten(flat, k, m);
    }

    static double[][] unflatten(double[] f, int k, int m) {
        double[][] th = new double[k][m];
        for (int s = 0; s < k; s++)
            System.arraycopy(f, s * m, th[s], 0, m);
        return th;
    }

    /** The expected discounted reward of the policy, by
     *  averaging n seeded runs: {mean, standard error}. */
    public static double[] score(double[][][] p, double[][] r,
            double[][] theta, double gamma, int start,
            int length, int n, long seed) {
        return MonteCarloEstimate.monteCarloEstimate(rng -> {
            double g = 0, w = 1;
            int s = start;
            for (int t = 0; t < length; t++) {
                int a = draw(rng, policy(theta, s));
                g += w * r[s][a];
                w *= gamma;
                s = draw(rng, p[s][a]);
            }
            return g;
        }, seed, n);
    }
}
