<!-- V1 · 2026-12-23 16:23 CST -->
# B-imitation-learning · Imitation learning

Layer 6 · level 5 · keep or derive: DERIVE

## The pressure

Every learner so far needs a reward, and for driving or folding laundry nobody can write one down that does not reward something silly. What exists instead is an expert who can show the task. But a copy that is right 99 times in 100 still leaves the road: after its first slip it sees situations the expert never showed.

## The block

**Picture.** A learner driver who has only ever sat beside a perfect driver. In the middle of the lane they steer well. Once they drift to the edge they have never seen anyone recover from there, so they drift further.

**Rule.** Behaviour cloning: from expert pairs (situation x, action a), fit a classifier `π(a | x)` as in B-logistic-regression, and act with `a = 1 if P(a = 1 | x) ≥ 0.5`. If the copy slips with chance ε per step and never recovers, `P(still on the path after T steps) = (1 − ε)^T`.

**Cost.** The cost of fitting the classifier on the demonstrations; no reward and no trial runs.

**Breaks when.** The copy reaches states the expert never visited (errors compound, growing faster than the number of steps), the expert's choices depend on something the copy cannot see, or the demonstrations disagree with each other.

**Unlocks.** none in this lane.

DERIVE: a classifier, plus the chain of B-markov-decision-process for the drift.

## Logic, Fact and Story

**Logic** Derivation. Cloning treats each step as one example of B-logistic-regression, which is right only if the copy sees the same situations as the expert. Model the drift as a two-state chain of B-markov-decision-process: on the path, the copy slips off with chance ε; off it, it stays off. The chance of still being on the path after T steps is then `(1 − ε)^T`, and a slip costs every step after it: the expected steps lost are `Σ_t (1 − (1 − ε)^t)`, about `ε · T² / 2` when ε · T is small, not ε · T. The copy is judged on situations it caused itself.

**Fact** none.

**Story** [label: documented] Pomerleau's ALVINN, shown at NIPS in 1988, was a three-layer network trained by back-propagation on simulated road images to output the direction a vehicle should steer (F-S2-018). [src: src-alvinn-1988]

## In numbers

A copy that slips once in a hundred steps keeps a hundred-step run clean with chance `0.99^100 = 0.366` (DR-L6b-011); the class's chain gives the same, and 63.4 expected steps on the path out of 100. A copy fitted on six expert offsets between −0.5 and 0.5 steers right at 0.2 and at −2, though −2 was never shown: on this easy line it generalises; a curve would not.

## In code

Uses: `LogisticRegression`, `MarkovChain`, `MarkovDecisionProcess`

```java
package atlas;

/** No reward, only an expert's choices: fit a classifier
 *  from what the expert saw to what the expert did. */
public class ImitationLearning {
    /** Behaviour cloning: logistic regression on the
     *  expert's (situation, did yes) pairs. Returns the
     *  knobs {w[0..n−1], b}. */
    public static double[] imitationLearning(double[][] seen,
            boolean[] did, double eta, int steps) {
        return LogisticRegression.logisticRegression(
                seen, did, eta, steps);
    }

    /** The copy's choice: yes when P(yes | x) ≥ 0.5. */
    public static boolean act(double[] knobs, double[] x) {
        int n = x.length;
        double[] w = java.util.Arrays.copyOf(knobs, n);
        return LogisticRegression.probability(w, knobs[n], x) >= 0.5;
    }

    /** Why copies drift: state 0 is on the expert's path,
     *  state 1 off it, where the copy has never seen the
     *  expert and stays lost. Slipping off costs eps a step.
     *  Returns {chance still on the path after n steps,
     *  expected steps on the path out of n}. */
    public static double[] offPath(double eps, int n) {
        double[][][] p = {{{1 - eps, eps}}, {{0, 1}}};
        double[][] r = {{1}, {0}};
        int[] pi = {0, 0};
        double[] start = {1, 0};
        double[] end = MarkovChain.markovChain(start,
                MarkovDecisionProcess.chain(p, pi), n);
        double on = MarkovDecisionProcess.markovDecisionProcess(
                p, r, pi, start, 1.0, n);
        return new double[] {end[0], on};
    }
}
```

## On the shelf

A plain classifier loss on the expert's actions, such as `torch.nn.CrossEntropyLoss`.

## Referee

none: cited
