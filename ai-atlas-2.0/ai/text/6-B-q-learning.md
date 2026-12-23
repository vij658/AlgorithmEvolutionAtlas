<!-- V1 · 2026-12-23 16:21 CST -->
# B-q-learning · Q-learning

Layer 6 · level 5 · keep or derive: KEEP

## The pressure

B-temporal-difference learns how good the states are under one policy, but choosing an action from v[s] still needs the model: which state does each action lead to? With no model, values of states cannot pick an action.

## The block

**Picture.** Keep a score card per pair (state, action): what this move is worth here if I play well afterwards. To choose, look up the row and take the best score; now and then try a random move, so that every score keeps being tested.

**Rule.** After taking a in s, getting r and landing in s2: `q[s][a] ← q[s][a] + α · (r + γ · max_b q[s2][b] − q[s][a])`. Act ε-greedily: with chance ε a random action, else `argmax_a q[s][a]`. q is a (k × m) table.

**Cost.** One step: m reads for the max and one write; memory k · m.

**Breaks when.** ε = 0 too early (a better action is never tried), α is too large, or the state-action table is too big to hold or to visit (B-deep-q-network).

**Unlocks.** B-deep-q-network.

KEEP: the update with the max inside, and that it learns the greedy policy while behaving otherwise.

## Logic, Fact and Story

**Logic** The best action values obey `q*[s][a] = r[s][a] + γ · Σ_j p[s][a][j] · max_b q*[j][b]`, the optimality equation of B-value-iteration written per action. One step of experience gives a sample of the right side with the true chances, so the update of B-temporal-difference applies: step toward it. Because the target takes the max, not the action the explorer will take next, the table learns the values of the greedy policy whatever the behaviour was. The random tries come from A-seeded-randomness, so a run is repeatable.

**Fact** F-A0-020 (2026-12-23): Watkins and Dayan proved in 1992 that the table converges to the best action values when every action keeps being tried in every state.

**Story** [label: documented] Watkins and Dayan's 1992 paper proved that Q-learning reaches the best action values when every action keeps being tried in every state and the values sit in a table (F-A0-020). [src: src-q-learning-1992]

## In numbers

An action value of 5, a reward of −1, a best next value of 15, γ = 0.9 and α = 0.5: the target is −1 + 13.5 = 12.5 and the value moves halfway, to 8.75 (DR-L6b-007). On the machine of B-markov-decision-process, 200000 steps at ε = 0.1 give the greedy policy run when ok, fix when broken, never having read p.

## In code

Uses: `TemporalDifference`, `SeededRandomness`

```java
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
```

## On the shelf

No NumPy or PyTorch function: the table is a `numpy.ndarray` of shape (k, m).

## Referee

none: cited
