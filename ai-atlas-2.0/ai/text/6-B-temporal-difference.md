<!-- V1 · 2026-12-23 16:21 CST -->
# B-temporal-difference · Temporal difference learning

Layer 6 · level 4 · keep or derive: DERIVE

## The pressure

B-value-function needs p, the chances of every next state, and in most real problems nobody can write them down: a robot only sees what happened. Waiting for the end of each run to average whole returns (B-monte-carlo-estimate) works, but a run may never end and its returns are noisy.

## The block

**Picture.** A weather forecaster who updates Monday's forecast on Tuesday, when Tuesday's own forecast is in, instead of waiting for Friday to see what really happened.

**Rule.** After each step s → s2 with reward r: `δ = r + γ · v[s2] − v[s]`, then `v[s] ← v[s] + α · δ`. Here v is the value vector, γ the discount and α in (0, 1] the step size; δ is the surprise, the gap between what was expected and what one step of experience says.

**Cost.** One step: two reads, one write, a few multiply-adds; memory k values. No model and no waiting for the end of a run.

**Breaks when.** α stays too large (values jitter around the truth) or goes to 0 too fast (they stop short), some state is never visited (its value never moves), or the table has too many states to hold.

**Unlocks.** B-q-learning, B-actor-critic.

DERIVE: the value equation, read as a target to step toward.

## Logic, Fact and Story

**Logic** Derivation. The value equation of B-value-function says `v[s] = E[r + γ · v[s2]]`, a mean over the next state. B-monte-carlo-estimate estimates a mean by averaging samples; a running average moves a fraction α toward each new sample. Each step gives one sample of `r + γ · v[s2]`, drawn from the true chances without knowing them, so stepping toward it is a running average of the right side of the equation. The target uses the current guess v[s2], which is why it is called bootstrapping.

**Fact** none.

**Story** [label: documented] Richard Sutton's 1988 paper named temporal difference methods, which learn from the gap between successive predictions instead of the final outcome, and traced the idea to Samuel's checkers program (F-S2-010). [src: src-td-1988]

## In numbers

A value of 10, a reward of 2, a next value of 12, γ = 0.9 and α = 0.1: the target is 2 + 10.8 = 12.8, the surprise 2.8, and the new value 10.28 (DR-L6b-006). On the machine of B-markov-decision-process, 200000 steps at α = 0.01 give v0 = 15.36 from the class, near the 15.4237 of DR-L6b-002, without ever reading p.

## In code

Uses: `MonteCarloEstimate`, `SeededRandomness`

```java
package atlas;

/** Learn a policy's values from experience alone: after
 *  each step, nudge v[s] toward reward + gamma · v[next]. */
public class TemporalDifference {
    /** A state drawn with the chances in dist. */
    public static int next(SeededRandomness rng, double[] dist) {
        double u = rng.nextDouble(), c = 0;
        for (int j = 0; j < dist.length; j++) {
            c += dist[j];
            if (u < c) return j;
        }
        return dist.length - 1;
    }

    /** One update in place; returns the surprise
     *  delta = reward + gamma · v[s2] − v[s]. */
    public static double update(double[] v, int s, double reward,
            int s2, double gamma, double alpha) {
        double delta = reward + gamma * v[s2] - v[s];
        v[s] += alpha * delta;
        return delta;
    }

    /** Follow pi for the given number of steps from start,
     *  updating after every step. p is used only to draw
     *  the next state, never to compute a value. */
    public static double[] temporalDifference(double[][][] p,
            double[][] r, int[] pi, double gamma, double alpha,
            int steps, int start, long seed) {
        SeededRandomness rng = new SeededRandomness(seed);
        double[] v = new double[p.length];
        int s = start;
        for (int t = 0; t < steps; t++) {
            int s2 = next(rng, p[s][pi[s]]);
            update(v, s, r[s][pi[s]], s2, gamma, alpha);
            s = s2;
        }
        return v;
    }

    /** The other way: average whole returns of n runs of
     *  the given length from start. Returns {mean, error}. */
    public static double[] monteCarlo(double[][][] p,
            double[][] r, int[] pi, double gamma, int start,
            int length, int n, long seed) {
        return MonteCarloEstimate.monteCarloEstimate(rng -> {
            double g = 0, w = 1;
            int s = start;
            for (int t = 0; t < length; t++) {
                g += w * r[s][pi[s]];
                w *= gamma;
                s = next(rng, p[s][pi[s]]);
            }
            return g;
        }, seed, n);
    }
}
```

## On the shelf

No NumPy or PyTorch function: the update is one line on an array.

## Referee

none: cited
