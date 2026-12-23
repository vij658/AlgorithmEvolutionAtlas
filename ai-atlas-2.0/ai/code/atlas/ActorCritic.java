// V1 · 2026-12-23 16:20 CST
package atlas;

/** The policy (the actor) learns from the surprise of a
 *  learned value (the critic) instead of a whole return. */
public class ActorCritic {
    /** One run of the given steps from start. Each step: act
     *  from softmax(theta[s]); the critic's surprise is
     *  delta = reward + gamma · v[s2] − v[s]; the critic
     *  moves v[s] by aV · delta, and the actor moves
     *  theta[s][b] by aPi · delta · (1[b = a] − π_b).
     *  Returns {theta row by row..., then v}. */
    public static double[][] actorCritic(double[][][] p,
            double[][] r, double gamma, double aV, double aPi,
            int steps, int start, long seed) {
        SeededRandomness rng = new SeededRandomness(seed);
        int k = p.length, m = r[0].length;
        double[][] theta = new double[k][m];
        double[] v = new double[k];
        int s = start;
        for (int t = 0; t < steps; t++) {
            double[] pr = PolicyGradient.policy(theta, s);
            int a = TemporalDifference.next(rng, pr);
            int s2 = TemporalDifference.next(rng, p[s][a]);
            double delta = TemporalDifference.update(
                    v, s, r[s][a], s2, gamma, aV);
            for (int b = 0; b < m; b++) {
                theta[s][b] += aPi * delta * ((b == a ? 1 : 0) - pr[b]);
            }
            s = s2;
        }
        double[][] out = new double[k + 1][];
        for (int i = 0; i < k; i++) out[i] = theta[i];
        out[k] = v;
        return out;
    }
}
