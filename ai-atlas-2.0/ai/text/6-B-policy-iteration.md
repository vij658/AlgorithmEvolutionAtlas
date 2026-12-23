<!-- V1 · 2026-12-23 16:20 CST -->
# B-policy-iteration · Policy iteration

Layer 6 · level 4 · keep or derive: DERIVE

## The pressure

Value iteration needs 132 sweeps at γ = 0.9 for six places, and more as γ nears 1, though the best action is often clear long before the values are. When the states are few, it is cheaper to solve for a policy's values outright and only ask: is there a better action anywhere?

## The block

**Picture.** A manager who keeps the current plan, works out exactly what it is worth, then lets each state switch to the action that looks better under those prices. When nobody wants to switch, the plan is best.

**Rule.** Repeat: (1) evaluate, solving the k linear equations `(I − γ · T_π) v = r_π`, with `T_π` and `r_π` the chain and rewards of π; (2) improve, `π[s] = argmax_a backup(s, a)`, keeping the old action unless another beats it by more than tol. Stop when π does not change.

**Cost.** Each round: about k³ multiply-adds to solve (the class eliminates every column from every row), m · k² to improve. The number of rounds is usually small, and never more than the m^k policies.

**Breaks when.** k is large (the solve costs k³), or ties flip the policy back and forth (the tolerance stops that).

**Unlocks.** none in this lane.

DERIVE: from B-value-function written as linear equations, plus one greedy step.

## Logic, Fact and Story

**Logic** Derivation. For a fixed π the value equation of B-value-function is linear: `v = r_π + γ · T_π · v`, so `(I − γ · T_π) v = r_π`, which has one solution when γ < 1. If the greedy action is at least as good as π's in every state, following it for one step and then π is worth at least v; applying that argument at every step shows the new policy is worth at least v everywhere. Values never fall, policies are finite, so the loop ends, and it ends only where no action beats the current one, which is the optimality equation.

**Fact** none.

**Story** [label: documented] Howard's 1960 book alternates solving linear equations for the values of the current policy with picking the best action in each state, stopping when the policy no longer changes, usually after few rounds (F-S2-013). [src: src-howard-1960]

## In numbers

The machine of B-markov-decision-process, γ = 0.9, from "always run". Round 1 values: v0 = 7.1429, v1 = 0. Fixing the broken machine is then worth `−1 + 0.9 · 7.1429 = 5.4286` (DR-L6b-005), more than running it (0), so state 1 switches. Round 2 values are those of DR-L6b-002 and nobody switches: the class stops after 2 rounds.

## In code

Uses: `MarkovDecisionProcess`, `ValueFunction`

```java
package atlas;

/** Evaluate a policy exactly, act greedily on the values,
 *  and repeat until the policy stops changing. */
public class PolicyIteration {
    /** Solve (I - gamma·T) v = r for the policy's values, by
     *  Gaussian elimination with the largest pivot. */
    public static double[] evaluate(double[][][] p,
            double[][] r, int[] pi, double gamma) {
        double[][] t = MarkovDecisionProcess.chain(p, pi);
        double[] rew = MarkovDecisionProcess.reward(r, pi);
        int k = t.length;
        double[][] a = new double[k][k + 1];
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                a[i][j] = (i == j ? 1 : 0) - gamma * t[i][j];
            }
            a[i][k] = rew[i];
        }
        for (int c = 0; c < k; c++) {
            int piv = c;
            for (int i = c + 1; i < k; i++) {
                if (Math.abs(a[i][c]) > Math.abs(a[piv][c])) piv = i;
            }
            double[] tmp = a[c]; a[c] = a[piv]; a[piv] = tmp;
            for (int i = 0; i < k; i++) {
                if (i == c) continue;
                double f = a[i][c] / a[c][c];
                for (int j = c; j <= k; j++) a[i][j] -= f * a[c][j];
            }
        }
        double[] v = new double[k];
        for (int i = 0; i < k; i++) v[i] = a[i][k] / a[i][i];
        return v;
    }

    /** In each state, the action with the largest backup;
     *  the old action is kept unless another is better by
     *  more than tol, so the loop cannot flip on a tie. */
    public static int[] improve(double[][][] p, double[][] r,
            double gamma, double[] v, int[] old, double tol) {
        int[] pi = old.clone();
        for (int s = 0; s < p.length; s++) {
            double keep = ValueFunction.backup(p, r, gamma, v, s, old[s]);
            for (int a = 0; a < r[s].length; a++) {
                double q = ValueFunction.backup(p, r, gamma, v, s, a);
                if (q > keep + tol) {
                    keep = q;
                    pi[s] = a;
                }
            }
        }
        return pi;
    }

    /** From pi0: returns {rounds, pi[0], ..., pi[k-1]}, where
     *  a round is one evaluation and one improvement. */
    public static int[] policyIteration(double[][][] p,
            double[][] r, double gamma, int[] pi0) {
        int[] pi = pi0.clone();
        for (int round = 1; round <= 1000; round++) {
            double[] v = evaluate(p, r, pi, gamma);
            int[] next = improve(p, r, gamma, v, pi, 1e-9);
            if (java.util.Arrays.equals(next, pi)) {
                int[] out = new int[pi.length + 1];
                out[0] = round;
                System.arraycopy(pi, 0, out, 1, pi.length);
                return out;
            }
            pi = next;
        }
        throw new IllegalStateException("no fixed policy");
    }
}
```

## On the shelf

The evaluation is `torch.linalg.solve(A, b)` or `numpy.linalg.solve(A, b)`, with `A = I − γ · T_π` and `b = r_π`.

## Referee

none: cited
