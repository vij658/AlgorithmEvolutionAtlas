// V1 · 2026-12-23 16:20 CST
package atlas;

/** Learn the value of every action in every state with no
 *  model, and act on the best of them most of the time. */
public class QLearning {
    /** The best action of each row (the lower on a tie). */
    public static int[] greedy(double[][] q) {
        int[] pi = new int[q.length];
        for (int s = 0; s < q.length; s++) {
            for (int a = 1; a < q[s].length; a++) {
                if (q[s][a] > q[s][pi[s]]) pi[s] = a;
            }
        }
        return pi;
    }

    /** One step: q[s][a] moves alpha of the way toward
     *  reward + gamma · max_b q[s2][b]. */
    public static void update(double[][] q, int s, int a,
            double reward, int s2, double gamma, double alpha) {
        double best = q[s2][greedy(new double[][] {q[s2]})[0]];
        q[s][a] += alpha * (reward + gamma * best - q[s][a]);
    }

    /** From q = 0: with chance eps take a random action,
     *  else the greedy one, draw the next state from p,
     *  update. The table is learned for the greedy policy
     *  whatever the behaviour was. */
    public static double[][] qLearning(double[][][] p,
            double[][] r, double gamma, double alpha, double eps,
            int steps, int start, long seed) {
        SeededRandomness rng = new SeededRandomness(seed);
        double[][] q = new double[p.length][r[0].length];
        int s = start;
        for (int t = 0; t < steps; t++) {
            int m = q[s].length;
            int a = rng.nextDouble() < eps
                    ? (int) (rng.nextDouble() * m)
                    : greedy(new double[][] {q[s]})[0];
            int s2 = TemporalDifference.next(rng, p[s][a]);
            update(q, s, a, r[s][a], s2, gamma, alpha);
            s = s2;
        }
        return q;
    }
}
