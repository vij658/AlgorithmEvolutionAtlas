<!-- V1 · 2026-12-23 16:20 CST -->
# B-gated-recurrence · Gates and long memory

Layer 4 · level 8 · keep or derive: DERIVE

## The pressure

B-recurrent-network rewrites its whole state at every step through W and a squashing bend. After 50 steps with a factor of 0.9 per step the slope from the first input is about 0.0052, so a fact read at the start of a paragraph is lost by its end. The network needs a way to carry something unchanged for many steps.

## The block

**Picture.** Next to the notepad of the plain cell, keep a ledger. Three clerks guard it, each a little B-linear-layer with a sigmoid: one decides how much of each line to keep, one how much of the new note to write in, one how much of the ledger to show. A line the keeper never strikes survives any number of steps.

**Rule.** With `z = [h_(t−1); x_t]`: `f = σ(W_f z + b_f)` keeps, `i = σ(W_i z + b_i)` writes, `o = σ(W_o z + b_o)` reads, `g = tanh(W_g z + b_g)` is the new note. Then `c_t = f ⊙ c_(t−1) + i ⊙ g` and `h_t = o ⊙ tanh(c_t)`, where ⊙ multiplies number by number and every gate has the shape of h.

**Cost.** Four blocks of the size of a plain cell: knobs `4·(h·(h + n) + h)`, and four times the work per step.

**Breaks when.** The keep gate sits well below 1 for many steps: along the ledger the slope is the product of the keep gates, so a program can show it falling as fast as a plain cell's. Steps still run one after another.

**Unlocks.** B-encoder-decoder.

## Logic, Fact and Story

**Logic** Derive it from the needs. From B-residual-connection: `c_t = f ⊙ c_(t−1) + i ⊙ g` adds the new note to the old memory instead of replacing it, so with f = 1 the step is the skip `c + F`, and the slope from c_t back to c_(t−1) is f, number by number, with no weight matrix and no squashing slope in between. Through T steps it is the product of the T keep gates, which the network itself can hold near 1. From B-activation-functions: σ gives a share between 0 and 1, the right shape for a gate; tanh keeps the new note and the shown state between −1 and 1.

**Fact** F-S1-047 (as of 2026-12-23): the 1997 paper below.

**Story** [label: documented] In 1997 Hochreiter and Schmidhuber proposed long short-term memory: special units keep the error flow constant so that learning can bridge more than 1,000 steps, and multiplicative gates learn when to open and close access to the stored signal (F-S1-047). The keep gate itself came later, in 2000, as that Fact's note records. [src: src-lstm-1997]

## In numbers

A cell of 128 states over 64 inputs has `4 · 24,704 = 98,816` knobs (DR-L4a-019). With a keep gate of 0.99 the slope along the ledger after 50 steps is `0.99⁵⁰ ≈ 0.605` (DR-L4a-021), against about 0.0052 for the plain cell's factor of 0.9 (DR-L4a-020).

## In code

`gatedRecurrence` is one step; `run` goes through a sequence; `memorySlope` is the product of keep gates; `parameters` is the count above.

Uses: `RecurrentNetwork`, `ActivationFunctions`, `VanishingGradient`

```java
package atlas;

/** A recurrent cell with a memory line that gates guard. */
public class GatedRecurrence {
    /** The state of a long short-term memory cell: h is what it
     *  shows, c what it keeps. */
    public static class State {
        public double[] h;
        public double[] c;
    }

    /** One step. Each of wf, wi, wo, wg is (h × (h + n)) and acts
     *  on z = [h_(t−1); x_t]:
     *  f = σ(W_f z + b_f) keeps, i = σ(W_i z + b_i) writes,
     *  o = σ(W_o z + b_o) reads, g = tanh(W_g z + b_g) is new;
     *  c_t = f ⊙ c_(t−1) + i ⊙ g and h_t = o ⊙ tanh(c_t). */
    public static State gatedRecurrence(double[][][] w, double[][] b,
            State s, double[] x) {
        double[] z = RecurrentNetwork.join(s.h, x);
        double[] f = ActivationFunctions.activationFunctions("sigmoid", w[0], b[0], z);
        double[] in = ActivationFunctions.activationFunctions("sigmoid", w[1], b[1], z);
        double[] o = ActivationFunctions.activationFunctions("sigmoid", w[2], b[2], z);
        double[] g = ActivationFunctions.activationFunctions("tanh", w[3], b[3], z);
        State next = new State();
        next.c = new double[f.length];
        next.h = new double[f.length];
        for (int k = 0; k < f.length; k++) {
            next.c[k] = f[k] * s.c[k] + in[k] * g[k];
            next.h[k] = o[k] * Math.tanh(next.c[k]);
        }
        return next;
    }

    /** Every step from h = 0, c = 0; returns the last state. */
    public static State run(double[][][] w, double[][] b,
            double[][] xs) {
        State s = new State();
        s.h = new double[w[0].length];
        s.c = new double[w[0].length];
        for (double[] x : xs) {
            s = gatedRecurrence(w, b, s, x);
        }
        return s;
    }

    /** Along the memory line alone, ∂c_T / ∂c_0 is the product of
     *  the keep gates f_t, number by number: no weight matrix and
     *  no squashing slope between steps, so a keep gate near 1
     *  carries the slope far. */
    public static double memorySlope(double keep, int steps) {
        return VanishingGradient.chain(keep, steps);
    }

    /** Knobs: four blocks of the size of a plain cell. */
    public static long parameters(long h, long n) {
        return 4 * RecurrentNetwork.parameters(h, n);
    }
}
```

## On the shelf

`torch.nn.LSTM`; `torch.nn.GRU` is a lighter gated cell with two gates and no separate memory line.

## Referee

none: cited
