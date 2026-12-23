<!-- V1 · 2026-12-23 16:20 CST -->
# B-value-iteration · Value iteration

Layer 6 · level 4 · keep or derive: DERIVE

## The pressure

B-value-function prices one policy, but we want the best policy, and there are m^k of them: 2 actions in 30 states is 2^30 policies to price. We need the best values without listing policies.

## The block

**Picture.** Price every state as if you will always pick the best action from now on. Start from all zeros, take the best one-step deal in each state, and repeat; the prices creep up to the best possible ones.

**Rule.** `v_new[s] = max_a backup(s, a)` for every state at once, with backup from B-value-function; stop when no value moves by more than tol. The best policy is then `π[s] = argmax_a backup(s, a)` (the class keeps the lower action on a tie).

**Cost.** One sweep is m · k² multiply-adds. Error shrinks by γ per sweep: ln(ε / E) / ln γ sweeps to go from error E to error ε.

**Breaks when.** γ is close to 1 (the sweeps become many), or the states are too many to sweep.

**Unlocks.** none in this lane.

DERIVE: from the one-step equation with a max in it.

## Logic, Fact and Story

**Logic** Derivation. The best value obeys the value equation with the best action in it, `v*[s] = max_a backup(s, a)`, by A-principle-of-optimality: after the first choice, the rest must be best for where it leads. Taking a max of averages keeps the contraction of B-value-function: if two vectors differ by at most d, their backups differ by at most γ · d for every action, and so do the maxima. So the sweeps from any start reach v*, and the greedy policy of v* is best.

**Fact** none.

**Story** [label: documented] Ronald Howard's 1960 book describes computing values stage by stage, notes that its approach to the best choice is only asymptotic and hard to judge, and keeps it for processes that end soon (F-S2-012). [src: src-howard-1960]

## In numbers

At γ = 0.9, shrinking the error a millionfold takes `ceil(ln(10^−6) / ln 0.9) = 132` sweeps (DR-L6b-004). On the machine of B-markov-decision-process the class settles at v0 = 15.4237 and v1 = 12.8814, the values of DR-L6b-002, and its greedy policy is run when ok, fix when broken.

## In code

Uses: `ValueFunction`

```java
package atlas;

/** Find the best values by applying the best one-step
 *  equation again and again: v[s] = max_a backup(s, a). */
public class ValueIteration {
    /** The action with the largest backup in each state
     *  (the lower number wins a tie). */
    public static int[] greedy(double[][][] p, double[][] r,
            double gamma, double[] v) {
        int[] pi = new int[p.length];
        for (int s = 0; s < p.length; s++) {
            double best = Double.NEGATIVE_INFINITY;
            for (int a = 0; a < r[s].length; a++) {
                double q = ValueFunction.backup(p, r, gamma, v, s, a);
                if (q > best) {
                    best = q;
                    pi[s] = a;
                }
            }
        }
        return pi;
    }

    /** From v = 0, sweep until no value moves by more than
     *  tol. Returns {sweeps, v[0], ..., v[k-1]}; the best
     *  policy is greedy(p, r, gamma, v). */
    public static double[] valueIteration(double[][][] p,
            double[][] r, double gamma, double tol) {
        int k = p.length;
        double[] v = new double[k];
        for (int sweep = 1; sweep <= 100000; sweep++) {
            int[] pi = greedy(p, r, gamma, v);
            double[] w = new double[k];
            double gap = 0;
            for (int s = 0; s < k; s++) {
                w[s] = ValueFunction.backup(p, r, gamma, v, s, pi[s]);
                gap = Math.max(gap, Math.abs(w[s] - v[s]));
            }
            v = w;
            if (gap <= tol) {
                double[] out = new double[k + 1];
                out[0] = sweep;
                System.arraycopy(v, 0, out, 1, k);
                return out;
            }
        }
        throw new IllegalStateException("gamma must be below 1");
    }
}
```

## On the shelf

No single function: with a NumPy array q of shape (k, m) holding every backup, a sweep is `numpy.max(q, axis=1)` and the policy is `numpy.argmax(q, axis=1)`.

## Referee

none: cited
