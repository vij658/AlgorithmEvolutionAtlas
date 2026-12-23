<!-- V1 · 2026-12-23 16:19 CST -->
# B-markov-decision-process · Markov decision processes

Layer 6 · level 2 · keep or derive: KEEP

## The pressure

Layer 5 could predict: a Markov chain says where the state goes next, a hidden model says where it probably is. Neither can choose. Here an action changes the next state, and the pay for a good action may arrive many steps later, so judging each step by its own reward picks wrong.

## The block

**Picture.** A machine that earns 2 a day while it runs, but breaks one day in five. A broken machine earns nothing until you pay 1 to fix it. Each morning you pick run or fix, and today's pick decides tomorrow's machine.

**Rule.** An MDP is five things: states s = 0..k−1; actions a = 0..m−1; `p[s][a][j]`, the chance that a in s leads to j (each `p[s][a]` adds to one); `r[s][a]`, the reward paid; and a discount γ in [0, 1), the weight of a reward one step later. A policy `π[s]` picks one action per state; then `t[s][j] = p[s][π[s]][j]` is a Markov chain, and the score of π from a start is `Σ_t γ^t · E[r at step t]`.

**Cost.** Memory k² · m for p and k · m for r. Scoring n steps of one policy costs n chain steps, k² each: n · k².

**Breaks when.** A row of p does not add to one (the class refuses it), the reward depends on more than the present state and action, or γ = 1 on a process that never ends, so the sum has no limit.

**Unlocks.** B-value-function, B-policy-gradient, B-imitation-learning, B-partially-observable-process.

KEEP: the five parts and the sentence that a fixed policy turns the process into a chain.

## Logic, Fact and Story

**Logic** Fix a policy and the actions are gone: each row `p[s][π[s]]` is a distribution, so B-markov-chain moves the state chances one step at a time. The reward at step t is a quantity of the state, so its mean is a sum of chances times rewards, and by A-expectation-linear the mean of the discounted total is the discounted total of the means. The discount does two jobs: a reward t steps away counts γ^t, and with γ below 1 and rewards bounded by R the whole sum is at most R / (1 − γ), so it is finite.

**Fact** none.

**Story** [label: documented] Richard Bellman's 1957 RAND paper, titled A Markovian decision process, studied the long-run behaviour of a recurrence that came from deciding when to replace equipment (F-S2-009). [src: src-bellman-mdp-1957]

## In numbers

The machine with γ = 0.9, starting ok, under "run when ok, fix when broken". Step 0 pays 2. Step 1 is ok with chance 0.8 and broken with 0.2: 0.9 · (0.8 · 2 + 0.2 · (−1)) = 1.26. Step 2 is ok with chance 0.84: 0.81 · (0.84 · 2 + 0.16 · (−1)) = 1.2312. The three steps are worth 4.4912 (DR-L6b-001), and the class gives the same.

## In code

Uses: `MarkovChain`, `ProbabilityRules`, `ExpectationLinear`

```java
package atlas;

/** States 0..k-1 and actions 0..m-1: p[s][a][j] is the
 *  chance that action a in state s leads to j, r[s][a] the
 *  reward paid for taking it, and gamma (0 to 1) the
 *  weight of a reward one step later. */
public class MarkovDecisionProcess {
    /** A policy fixes one action per state; what is left is
     *  a Markov chain: t[s][j] = p[s][pi[s]][j]. */
    public static double[][] chain(double[][][] p, int[] pi) {
        double[][] t = new double[p.length][];
        for (int s = 0; s < p.length; s++) {
            t[s] = p[s][pi[s]].clone();
            if (!ProbabilityRules.isDistribution(t[s])) {
                throw new IllegalArgumentException(
                    "p[" + s + "][" + pi[s] + "] is not a distribution");
            }
        }
        return t;
    }

    /** The reward of each state under the policy. */
    public static double[] reward(double[][] r, int[] pi) {
        double[] out = new double[r.length];
        for (int s = 0; s < r.length; s++) out[s] = r[s][pi[s]];
        return out;
    }

    /** Σ_s q[s]·x[s]: the mean of A-expectation-linear,
     *  read through a joint table with one column. */
    static double mean(double[] q, double[] x) {
        double[][] pq = new double[q.length][1];
        double[][] f = new double[q.length][1];
        for (int s = 0; s < q.length; s++) {
            pq[s][0] = q[s];
            f[s][0] = x[s];
        }
        return ExpectationLinear.mean(pq, f);
    }

    /** Expected discounted reward of the first n steps from
     *  the start chances: Σ_t gamma^t · E[reward at t], the
     *  state chances moved one chain step at a time. */
    public static double markovDecisionProcess(double[][][] p,
            double[][] r, int[] pi, double[] start,
            double gamma, int n) {
        double[][] t = chain(p, pi);
        double[] rew = reward(r, pi);
        double[] q = start.clone();
        double total = 0, w = 1;
        for (int step = 0; step < n; step++) {
            total += w * mean(q, rew);
            q = MarkovChain.step(q, t);
            w *= gamma;
        }
        return total;
    }
}
```

## On the shelf

No NumPy or PyTorch function: p and r are plain arrays, `numpy.ndarray` of shapes (k, m, k) and (k, m).

## Referee

none: cited
