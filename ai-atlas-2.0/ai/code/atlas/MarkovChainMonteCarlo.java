// V1 · 2026-12-23 15:39 CST
package atlas;

/**
 * Metropolis on states 0..k-1 in a ring: w[i] is a weight known only up to a constant (all positive).
 * Propose a neighbour, left or right with chance one half each, and accept it with chance min(1, w[new] / w[old]).
 */
public class MarkovChainMonteCarlo {
    /** The exact transition matrix of that walk: its long run is w divided by its total. */
    public static double[][] transitions(double[] w) {
        int k = w.length;
        double[][] t = new double[k][k];
        for (int i = 0; i < k; i++) {
            for (int d : new int[] {k - 1, 1}) {
                int j = (i + d) % k;
                double move = 0.5 * Math.min(1, w[j] / w[i]);
                t[i][j] += move;
                t[i][i] += 0.5 - move;
            }
        }
        return t;
    }

    /** Run the walk for burn + n steps from state 0 and return the share of the last n steps spent in each state. */
    public static double[] markovChainMonteCarlo(double[] w, long seed, int burn, int n) {
        int k = w.length, state = 0;
        double[] share = new double[k];
        SeededRandomness r = new SeededRandomness(seed);
        for (int s = 0; s < burn + n; s++) {
            int next = (state + (r.nextDouble() < 0.5 ? k - 1 : 1)) % k;
            // only a ratio of weights is needed, so the unknown constant cancels
            if (r.nextDouble() < Math.min(1, w[next] / w[state])) state = next;
            if (s >= burn) share[state] += 1.0 / n;
        }
        return share;
    }

    /** The long run of the exact matrix, for comparison with the walk's shares. */
    public static double[] longRun(double[] w) {
        return MarkovChain.stationary(transitions(w), 1e-13, 100000);
    }
}
