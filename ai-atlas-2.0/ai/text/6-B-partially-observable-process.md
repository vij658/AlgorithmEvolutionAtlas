<!-- V1 · 2026-12-23 16:23 CST -->
# B-partially-observable-process · Partially observable decision processes

Layer 6 · level 3 · keep or derive: DERIVE

## The pressure

B-markov-decision-process assumes we know the state before we act. A robot, a doctor or a repair crew rarely does: they hear a noise, not "broken". Acting on the most likely state throws away how sure we are, and the cost of being wrong differs from state to state.

## The block

**Picture.** You cannot open the machine; you can only listen. Keep a chance for "ok" and for "broken". Each morning push it forward by what your action does, sharpen it by what you hear, and decide on the whole belief.

**Rule.** Belief b (a distribution over k states). After action a and signal o: `pred[j] = Σ_s b[s] · p[s][a][j]`, then `b'[j] = pred[j] · e[j][o] / Σ_i pred[i] · e[i][o]`, with `e[j][o]` the chance that state j shows signal o. Decide with `argmax_a Σ_s b[s] · q[s][a]` for some action values q.

**Cost.** Per step: k² for the predict, k for the signal; memory k. Planning over all beliefs is far harder than over states, because the beliefs form a continuum.

**Breaks when.** The choice is made from rewards alone (it ignores that information has value), the signal chances e are wrong, or the states are too many to keep a belief over.

**Unlocks.** none in this lane.

DERIVE: one chain step of B-markov-decision-process, then one forward step of B-hidden-markov-model.

## Logic, Fact and Story

**Logic** Derivation. The predict step is B-markov-chain under the chosen action, as in B-markov-decision-process. The correct step is A-probability-rules: `P(j | o) = P(o | j) · P(j) / P(o)`, which is exactly the first step of the forward pass of B-hidden-markov-model started from the prediction. The belief carries everything the history says about the present state, so it is itself the state of a new decision process, whose states are beliefs.

**Fact** none.

**Story** [label: documented] Kaelbling, Littman and Cassandra in 1998 brought partially observable decision processes from operations research into AI, acting on a belief over hidden states, and credit Sondik's 1971 dissertation for the early theory (F-S2-019). [src: src-pomdp-1998]

## In numbers

The machine was ok, it ran (it breaks with chance 0.2), and we hear a noise, which a broken machine makes with chance 0.9 and an ok one with 0.1. The belief in broken is `0.18 / 0.26 = 0.692` (DR-L6b-012). Judged on today's reward alone the class still runs it; judged on the seen-state action values of B-markov-decision-process's machine, it fixes it.

## In code

Uses: `MarkovDecisionProcess`, `MarkovChain`, `HiddenMarkovModel`, `ProbabilityRules`

```java
package atlas;

/** The state is hidden; act on a belief, a chance for
 *  every state. e[s][o] is the chance that state s shows
 *  signal o; p and r are those of the MDP. */
public class PartiallyObservableProcess {
    /** After action a and signal o: move the belief one step
     *  of the chain of a, then weigh it by the signal (one
     *  step of the hidden model's forward pass). Returns
     *  {chance of o, new belief...}. */
    public static double[] update(double[] b, double[][][] p,
            int a, double[][] e, int o) {
        int[] all = new int[p.length];
        java.util.Arrays.fill(all, a);
        double[][] t = MarkovDecisionProcess.chain(p, all);
        double[] pred = MarkovChain.step(b, t);
        double[] f = HiddenMarkovModel.hiddenMarkovModel(
                pred, t, e, new int[] {o});
        f[0] = Math.exp(f[0]);
        return f;
    }

    /** The action whose values, averaged over the belief,
     *  are largest: q[s][a] may be the rewards (a choice for
     *  one step) or action values of the seen-state MDP. */
    public static int choose(double[] b, double[][] q) {
        if (!ProbabilityRules.isDistribution(b)) {
            throw new IllegalArgumentException("not a belief");
        }
        int best = 0;
        double top = Double.NEGATIVE_INFINITY;
        for (int a = 0; a < q[0].length; a++) {
            double m = 0;
            for (int s = 0; s < b.length; s++) m += b[s] * q[s][a];
            if (m > top) {
                top = m;
                best = a;
            }
        }
        return best;
    }

    /** Filter a whole history of actions and signals from
     *  the start belief; returns the final belief. */
    public static double[] partiallyObservableProcess(
            double[] start, double[][][] p, double[][] e,
            int[] actions, int[] signals) {
        double[] b = start.clone();
        for (int i = 0; i < actions.length; i++) {
            double[] f = update(b, p, actions[i], e, signals[i]);
            b = java.util.Arrays.copyOfRange(f, 1, f.length);
        }
        return b;
    }
}
```

## On the shelf

No NumPy or PyTorch function: the update is two small array products and a division.

## Referee

none: cited
