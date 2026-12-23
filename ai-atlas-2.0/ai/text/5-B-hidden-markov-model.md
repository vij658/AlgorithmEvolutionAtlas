<!-- V2 · 2026-12-23 16:23 CST -->
# B-hidden-markov-model · Hidden Markov models

Layer 5 · level 2 · keep or derive: DERIVE

## The pressure

A Markov chain assumes we see the state. Usually we do not: we hear sounds, not the words; we see umbrellas, not the weather. Each signal is a noisy hint of a hidden state, and the honest answer to "which state now?" is a distribution. Summing over every hidden path that could explain the signals costs `k^T`, far too many.

## The block

**Picture.** A friend in a windowless room learns the weather only from whether you carry an umbrella. Each morning they move yesterday's belief one day forward, then sharpen it by today's umbrella.

**Rule.** belief after each signal, for t = 1..T:

- predict: `pred = belief · T` (the chain moves; at t = 1 use the start chances)
- correct: `joint[i] = pred[i] · e[i][o_t]`; `total_t = Σ_i joint[i]`; `belief[i] = joint[i] / total_t`
- `ln P(o_1..o_T) = Σ_t ln total_t`, with `ln total_t` computed as LSE of `ln pred[i] + ln e[i][o_t]`
- T: (k × k) transitions; e: (k × m), `e[i][o]` the chance that state i shows signal o

**Cost.** k² per signal for the predict step, so `k² · T` in all, against `k^T` paths for the brute-force sum.

**Breaks when.** The hidden process needs memory beyond its present state, the signals depend on each other given the state, or the products are formed without logs, so a long run underflows to 0.

**Unlocks.** B-state-filtering, B-viterbi-decoding, B-partially-observable-process.

DERIVE: from the chain step, the product rule and one division per signal.

## Logic, Fact and Story

**Logic** Derivation. The chance of the signals is a sum over hidden paths of `init[s1] · e[s1][o1] · T[s1][s2] · e[s2][o2] · …`. Group the paths by the state at time t: every term ending in state j at t shares the same past, so the sum splits into a past part times a future part, and the past part for t + 1 is built from the one for t by one chain step (B-markov-chain) and one emission. Solving the whole from its stages is the same move as A-principle-of-optimality, with a sum in place of a minimum. Dividing by each step's total keeps the belief a distribution and turns the product of totals into the likelihood. Each total can be tiny, so its log comes from B-log-sum-exp: over 2000 signals the class keeps ln P = −1544.78, where the plain product is exactly 0.

**Fact** none.

**Story** [label: independent] Lawrence Rabiner's 1989 review dates hidden Markov models to papers by Leonard Baum and colleagues in the late 1960s and early 1970s, and shows that the forward procedure costs about N² · T steps instead of one per hidden path (F-S1-056). [src: src-rabiner-1989]

## In numbers

Start 0.5 and 0.5; the weather stays with chance 0.7; rain shows the umbrella with chance 0.9, a dry day with 0.2. Two umbrellas in a row:

- P(both) = 0.3515 (DR-L5a-005), equal to the brute-force sum over all four paths.
- P(rain on day 2 | both) = 0.8834 (DR-L5a-006).
- For 5 states and 20 signals the brute force lists 95367431640625 paths (DR-L5a-007); the forward pass needs 500 products (DR-L5a-008).

## In code

Uses: `MarkovChain`, `LogSumExp`

```java
package atlas;

/**
 * A hidden chain with start chances init, transitions t (rows add to one) and emissions e: e[i][o] is the chance
 * that hidden state i shows signal o. Only the signals obs[0..T-1] are seen.
 */
public class HiddenMarkovModel {
    /**
     * The forward pass, kept normalised: after each signal, belief[i] = P(state i now | signals so far).
     * Returns {ln P(all signals), belief after the last signal...}. The log of each step's total comes from
     * log-sum-exp over ln(predicted chance) + ln(emission chance), so tiny chances never underflow.
     */
    public static double[] hiddenMarkovModel(double[] init, double[][] t, double[][] e, int[] obs) {
        int k = init.length;
        double logLik = 0;
        double[] belief = init.clone();
        for (int step = 0; step < obs.length; step++) {
            // predict: the chain moves one step (for the first signal, the start chances stand as they are)
            double[] pred = step == 0 ? belief : MarkovChain.step(belief, t);
            double[] logJoint = new double[k];
            for (int i = 0; i < k; i++) logJoint[i] = Math.log(pred[i]) + Math.log(e[i][obs[step]]);
            double logTotal = LogSumExp.logSumExp(logJoint);
            logLik += logTotal;
            // correct: weigh by how well each state explains the signal, then divide by the total
            for (int i = 0; i < k; i++) belief[i] = Math.exp(logJoint[i] - logTotal);
        }
        double[] out = new double[k + 1];
        out[0] = logLik;
        System.arraycopy(belief, 0, out, 1, k);
        return out;
    }

    /** The same likelihood by brute force: the sum over all k^T hidden paths (for checking small cases only). */
    public static double bruteForce(double[] init, double[][] t, double[][] e, int[] obs) {
        int k = init.length, n = obs.length;
        long paths = 1;
        for (int s = 0; s < n; s++) paths *= k;
        double total = 0;
        for (long code = 0; code < paths; code++) {
            long c = code;
            int prev = -1;
            double pr = 1;
            for (int s = 0; s < n; s++) {
                int st = (int) (c % k);
                c /= k;
                pr *= (prev < 0 ? init[st] : t[prev][st]) * e[st][obs[s]];
                prev = st;
            }
            total += pr;
        }
        return total;
    }
}
```

## On the shelf

No NumPy or PyTorch function: the forward pass is a loop of matrix-vector products, with `torch.logsumexp` for each total.

## Referee

`BkHiddenMarkovModel`: ln P and the last belief against the exact sum over every hidden path, in fractions; bruteForce too; a pass without the predict step fails; over 2000 signals (no umbrella every third day) the plain product is exactly 0 while the class matches a 40-digit forward pass at −1544.78; the worked 0.3515, 0.8834, 5^20 paths and 500 products.
