<!-- V1 · 2026-12-23 16:20 CST -->
# B-value-function · Value functions

Layer 6 · level 3 · keep or derive: KEEP

## The pressure

B-markov-decision-process scores a policy by adding rewards step by step, but the sum never ends, and asking "is this state good?" means adding it again from every state. One policy, five states, a thousand steps each is already five thousand chain steps, and the answer still depends on where we cut the sum.

## The block

**Picture.** Price each state as if you could sell it: the value of standing there and following the policy for ever. A good state is one whose price is high, and every price can be read off the prices one step ahead.

**Rule.** `v[s] = r[s][π[s]] + γ · Σ_j p[s][π[s]][j] · v[j]` for every state s. Here v is a vector of length k, r, p and γ are those of the MDP, and π is the policy. The right side for one state and any action a is the backup `backup(s, a) = r[s][a] + γ · Σ_j p[s][a][j] · v[j]`.

**Cost.** One sweep of the equation over all states: k² multiply-adds. Each sweep shrinks the largest error by γ, so reaching error ε from error E takes about ln(ε / E) / ln γ sweeps.

**Breaks when.** γ = 1 on a process with no end (the sweeps never settle), or the state space is too large for a vector: then the value must be learned, not tabled.

**Unlocks.** B-value-iteration, B-policy-iteration, B-temporal-difference.

KEEP: the one-step equation, and that it is a contraction by γ.

## Logic, Fact and Story

**Logic** Split the discounted sum after its first term: the first reward is `r[s][π[s]]`, and everything after is γ times the same kind of sum, started from the next state. Taking the mean over the next state gives the equation. It is A-principle-of-optimality for a fixed policy: the tail of the plan is valued by the same rule as the whole. Two value vectors that differ by at most d differ by at most γ · d after one sweep, since each new value is γ times an average of old ones; so there is exactly one solution and the sweeps reach it.

**Fact** none.

**Story** [label: documented] In his 1954 address on dynamic programming, Bellman stated that whatever the first decisions were, the rest of an optimal policy must be optimal for the state they lead to, and wrote that as a recursive equation for the best return (F-S2-011). [src: src-bellman-dp-1954]

## In numbers

The machine of B-markov-decision-process with γ = 0.9. Running it and fixing it when broken: `v0 = 2 + 0.9 · (0.8 · v0 + 0.2 · v1)` and `v1 = −1 + 0.9 · v0`, so `v0 = 1.82 / 0.118 = 15.4237` (DR-L6b-002) and v1 = 12.8814. Never fixing it: `v0 = 2 / 0.28 = 7.1429` (DR-L6b-003). Paying 1 to fix more than doubles the value of a working machine. The class reaches both to 12 places.

## In code

Uses: `MarkovDecisionProcess`

```java
package atlas;

/** v[s]: the expected discounted reward from state s on,
 *  forever, when the policy is followed. */
public class ValueFunction {
    /** The one-step equation: take a in s, then be worth v.
     *  r[s][a] + gamma · Σ_j p[s][a][j] · v[j]. */
    public static double backup(double[][][] p, double[][] r,
            double gamma, double[] v, int s, int a) {
        double next = 0;
        for (int j = 0; j < v.length; j++) {
            next += p[s][a][j] * v[j];
        }
        return r[s][a] + gamma * next;
    }

    /** Apply the equation of the policy to every state at
     *  once, from v = 0, until no value moves by more than
     *  tol. Each sweep shrinks the error by gamma. */
    public static double[] valueFunction(double[][][] p,
            double[][] r, int[] pi, double gamma, double tol) {
        MarkovDecisionProcess.chain(p, pi); // rows must add to one
        double[] v = new double[p.length];
        for (int sweep = 0; sweep < 100000; sweep++) {
            double[] w = new double[v.length];
            double gap = 0;
            for (int s = 0; s < v.length; s++) {
                w[s] = backup(p, r, gamma, v, s, pi[s]);
                gap = Math.max(gap, Math.abs(w[s] - v[s]));
            }
            v = w;
            if (gap <= tol) return v;
        }
        throw new IllegalStateException("gamma must be below 1");
    }
}
```

## On the shelf

No single NumPy or PyTorch function: one sweep is `r_pi + gamma * P_pi @ v` with the `@` product of NumPy.

## Referee

none: cited
