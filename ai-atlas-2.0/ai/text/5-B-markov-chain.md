<!-- V2 · 2026-12-23 16:15 CST -->
# B-markov-chain · Markov chains

Layer 5 · level 1 · keep or derive: KEEP

## The pressure

Layer 4 gave sequences a model that remembers, but a model that remembers everything is hard to reason about: the chance of the next state can hang on the whole past. We need a sequence model simple enough to compute with exactly, and to say where it ends up in the long run.

## The block

**Picture.** A frog on lily pads. Where it jumps next depends only on the pad it sits on now, never on how it got there. Watch long enough and the share of time on each pad stops changing.

**Rule.** `q = p · T`, that is `q[j] = Σ_i p[i] · T[i][j]`

- T: (k × k), the transition matrix; `T[i][j]` is the chance of going from state i to state j; each row adds to one
- p: today's chances of the k states; q: tomorrow's
- after n steps: `p · T^n`; a stationary distribution π obeys `π = π · T`

**Cost.** One step is k² multiplications; n steps from one start are n · k².

**Breaks when.** The next state truly depends on more than the present (then widen the state, as an n-gram does), or the chain is split into parts that never reach each other, or it cycles with a fixed period, so the long run never settles.

**Unlocks.** B-hidden-markov-model, B-markov-chain-monte-carlo, B-markov-decision-process, B-n-gram-model.

KEEP: the row-times-matrix step and the balance equation `π = π · T`.

## Logic, Fact and Story

**Logic** By the sum rule over where the chain is now (A-probability-rules), `P(next = j) = Σ_i P(now = i) · P(next = j | now = i)`, which is the Rule. Written as a map (A-matrix-as-map) it is the transpose of T applied to p, so n steps are the transpose of `T^n`. Each row is a distribution, so q is one too. For two states with leaving chances a and b, the flow out of state 0, `π0 · a`, must equal the flow in, `π1 · b`, so `π0 = b / (a + b)`; the distance to π shrinks by the factor `1 − a − b` each step.

**Fact** none.

**Story** [label: independent] Brian Hayes recounts that Andrei Markov, arguing against a claim that averages settle only for independent events, showed in 1906 that a two-state chain's frequencies settle too, and in 1913 counted letter pairs in Eugene Onegin with a chain (F-S1-053). [src: src-hayes-2013]

## In numbers

A chain leaves state 0 with chance 0.1 and state 1 with chance 0.5.

- Long run: `0.5 / 0.6` = 0.8333 of the time in state 0 (DR-L5a-001); `stationary` finds the same.
- From state 0, three steps later the chance of state 0 is `0.8333 + 0.1667 · 0.4³` = 0.844 (DR-L5a-002), which `markovChain` gives too.

## In code

Uses: `ProbabilityRules`, `MatrixAsMap`

```java
package atlas;

/** A chain on states 0..k-1: t[i][j] is the chance of moving from i to j, and each row is a distribution. */
public class MarkovChain {
    /** The distribution one step later: q[j] = Σ_i p[i] · t[i][j], which is the transpose of t applied to p. */
    public static double[] step(double[] p, double[][] t) {
        int k = t.length;
        double[][] tt = new double[k][k];
        for (int i = 0; i < k; i++) {
            if (!ProbabilityRules.isDistribution(t[i])) {
                throw new IllegalArgumentException("row " + i + " is not a distribution");
            }
            for (int j = 0; j < k; j++) tt[j][i] = t[i][j];
        }
        return MatrixAsMap.matrixAsMap(tt, p);
    }

    /** The distribution after n steps from p: only the present state decides the next one. */
    public static double[] markovChain(double[] p, double[][] t, int n) {
        double[] q = p.clone();
        for (int s = 0; s < n; s++) q = step(q, t);
        return q;
    }

    /** The long run: step from the uniform start until no entry moves by more than tol (at most maxSteps). */
    public static double[] stationary(double[][] t, double tol, int maxSteps) {
        double[] q = new double[t.length];
        java.util.Arrays.fill(q, 1.0 / t.length);
        for (int s = 0; s < maxSteps; s++) {
            double[] r = step(q, t);
            double gap = 0;
            for (int i = 0; i < q.length; i++) gap = Math.max(gap, Math.abs(r[i] - q[i]));
            q = r;
            if (gap <= tol) return q;
        }
        throw new IllegalStateException("did not settle in " + maxSteps + " steps");
    }
}
```

## On the shelf

PyTorch: `torch.linalg.matrix_power(T, n)` gives `T^n`; NumPy has `numpy.linalg.matrix_power`. Multiply the start row by it.

## Referee

`BkMarkovChain`: one step and n steps against exact fractions of p · T^n; the result stays a distribution; bad rows are refused; the stationary distribution against exact elimination, within a bound from the contraction factor; a period-2 chain never settles; two states close the gap by 1 − a − b; 200000 seeded walks; the worked 0.8333 and 0.844.
