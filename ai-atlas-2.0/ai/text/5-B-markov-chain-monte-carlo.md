<!-- V2 · 2026-12-23 16:21 CST -->
# B-markov-chain-monte-carlo · Markov chain Monte Carlo

Layer 5 · level 2 · keep or derive: DERIVE

## The pressure

Monte Carlo needs draws from the distribution, but a posterior is usually known only as a weight w(x) up to an unknown constant: the total that would turn it into a distribution is the very sum we cannot compute. Without draws there is no average.

## The block

**Picture.** A hiker in fog who can only compare the height of where they stand with one step away. Step up always, step down sometimes, in proportion to the drop. Over a long walk the time spent at each place matches its height.

**Rule.** Metropolis: from state x, propose x′ from a symmetric proposal; accept with chance `min(1, w(x′) / w(x))`, else stay.

- the chain's long run is `w / Σ w`, so the share of time in each state estimates it, and averages along the walk estimate expectations
- only ratios of w appear, so the unknown constant cancels
- the first steps (burn-in) are dropped, because the walk starts far from its long run

**Cost.** One proposal, one weight ratio and one uniform draw per step; neighbouring steps are correlated, so n steps are worth fewer than n independent draws.

**Breaks when.** The proposal is too timid (almost every move accepted but tiny) or too bold (almost none accepted), or w has separate peaks the walk rarely crosses between, so short runs report one peak.

**Unlocks.** none yet in this book.

DERIVE: balance of flows between each pair of states.

## Logic, Fact and Story

**Logic** Derivation. For a chain with stationary π (B-markov-chain), it is enough that the flow from x to x′ equals the flow back: `π(x) · T(x, x′) = π(x′) · T(x′, x)`. With a symmetric proposal g, `T(x, x′) = g · min(1, w(x′) / w(x))`. If `w(x′) ≤ w(x)`, the left side is `π(x) · g · w(x′) / w(x)` and the right side is `π(x′) · g`; with `π ∝ w` both equal `g · w(x′) / Σ w`. Balanced flows mean π does not change under a step, so π is the long run, and the walk's averages are Monte Carlo estimates (B-monte-carlo-estimate). The class builds the exact matrix for a ring and checks its long run against w divided by its total.

**Fact** none.

**Story** [label: independent] William Jorgensen's perspective explains that Metropolis, the Rosenbluths and the Tellers, in 1953, sampled hard-disk configurations by accepting a trial move with chance equal to the smaller of one and the ratio of new to old weights (F-S1-054). W. K. Hastings generalised the method in Biometrika in 1970, using the target only through ratios between two points (F-S1-055). [src: src-jorgensen-2000, src-hastings-1970]

## In numbers

Four states in a ring with weights 1, 2, 3 and 4, never divided by their total.

- The long-run share of the state of weight 4 is 0.4 (DR-L5a-012); from it, a move to the state of weight 1 is accepted with chance 0.25 (DR-L5a-013).
- `markovChainMonteCarlo(w, 1, 1000, 100000)` spends 0.0996, 0.1986, 0.2977 and 0.4040 of its steps in the four states; `longRun` gives 0.1, 0.2, 0.3 and 0.4.

## In code

Uses: `MarkovChain`, `SeededRandomness`

```java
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
```

## On the shelf

No NumPy or PyTorch function: the walk is a loop. Dedicated libraries for probabilistic programming run such samplers.

## Referee

`BkMarkovChainMonteCarlo`: on rings with exact fractions, the matrix and its balanced flows (a lopsided proposal breaks them); longRun within a bound from the contraction of T^2k; the walk replayed step by step with the JDK generator; weights times 1024 change nothing; shares within six long-run deviations of w / Σ w; the worked 0.4, 0.25 and seed-1 shares.
