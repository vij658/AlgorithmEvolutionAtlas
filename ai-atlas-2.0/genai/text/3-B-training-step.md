<!-- V4 · 2026-12-23 15:53 CST -->
# B-training-step · One optimiser step

Layer 3 · level 11 · keep or derive: KEEP

## The pressure

There is now a number to lower and millions of weights that could move. Trying them one at a time would take two passes per weight.

## The block

**Picture.** Read a batch, score it, ask every weight which way is downhill, move each a little, and repeat. The optimiser remembers past slopes and also pulls weights gently towards zero. This optimiser is Adam: m is a running mean of the slope g, v of its square.

**Rule.** `g = ∇L(w)`; `m ← 0.9·m + 0.1·g`; `v ← 0.999·v + 0.001·g²`; `m̂ = m/(1 − 0.9^t)`, `v̂ = v/(1 − 0.999^t)`; `w ← w − η·λ·w − η·m̂/(√v̂ + 1e−8)`. Here t counts steps from 1, η is the step size, λ the decay; all acts entry by entry.

**Cost.** one forward and one backward pass, then work proportional to the number of weights P; the state m and v adds 2·P numbers.

**Breaks when.** the loss or a gradient entry is not finite, which then stays in m and v; or η is so large that the loss rises.

**Unlocks.** B-gradient-accumulation, B-gradient-clipping, B-warmup-and-decay, B-training-memory, B-mixed-precision, B-data-parallel-training, B-run-checkpointing, B-supervised-tuning.

## Logic, Fact and Story

**Logic** ai/B-backprop gives all of g for about the cost of a few forward passes. ai/B-adam divides each mean slope by the root of its mean square, so the size of a move depends little on the size of the gradient: on the first step m̂ = g and v̂ = g², and every weight with a non-zero slope moves by almost η. ai/B-weight-decay is applied here apart from g, so it is not rescaled by v. The class takes the gradient from a supplied function; for toy models it offers central differences, which also serve to check a backward pass.

**Fact** F-S1-121: Kingma and Ba proposed Adam, which steps using running estimates of the mean and uncentred variance of the gradient, as of 2026-12-23. F-S1-026: both averages start at zero, so Adam divides each by a correction, as of 2026-12-23.

**Story** [label: documented] Kingma and Ba published Adam in 2014 [src: src-kingma-ba-2014].

## In numbers

One weight at 1 with g = 0.002, η = 0.001 and λ = 0.1 becomes 0.998900005 (drill DR-L3a-005). With g = 200 it ends in almost the same place. In a run of the class on a toy decoder, training only its token table, 50 steps lower the pretraining loss from 2.07 to 0.94, the value the 50th step reads. Setup: 2 blocks of width 8 (2 heads, inner 16), 5 tokens, documents 01234, 432101234 and 2, weights normal with deviation 0.3 (seed 1), rate 0.02, decay 0.01.

## In code

Uses: `PretrainingObjective`, `TransformerBlock`

```java
package atlas;

import java.util.List;
import java.util.function.ToDoubleFunction;

/** Loss and gradient, then one Adam update with weight decay applied apart from the gradient. */
public class TrainingStep {
    /** Fills gradient (same length as the weights) and returns the loss. */
    public interface Objective {
        double lossAndGradient(double[] weights, double[] gradient);
    }

    /** What the optimiser remembers between steps. */
    public static class State {
        public final double[] m;
        public final double[] v;
        public int steps;

        public State(int size) {
            m = new double[size];
            v = new double[size];
        }
    }

    /** Changes the weights in place and returns the loss they had before the change. */
    public static double trainingStep(double[] weights, Objective objective, State state, double rate, double decay) {
        double[] gradient = new double[weights.length];
        double loss = objective.lossAndGradient(weights, gradient);
        update(weights, gradient, state, rate, decay);
        return loss;
    }

    public static void update(double[] weights, double[] gradient, State state, double rate, double decay) {
        double b1 = 0.9;
        double b2 = 0.999;
        state.steps++;
        for (int i = 0; i < weights.length; i++) {
            state.m[i] = b1 * state.m[i] + (1 - b1) * gradient[i];
            state.v[i] = b2 * state.v[i] + (1 - b2) * gradient[i] * gradient[i];
            double m = state.m[i] / (1 - Math.pow(b1, state.steps));
            double v = state.v[i] / (1 - Math.pow(b2, state.steps));
            weights[i] -= rate * decay * weights[i] + rate * m / (Math.sqrt(v) + 1e-8);
        }
    }

    /** A slow stand-in for backprop on toy models: central differences, two losses per weight. */
    public static Objective differences(ToDoubleFunction<double[]> loss, double h) {
        return (w, g) -> {
            for (int i = 0; i < w.length; i++) {
                double keep = w[i];
                w[i] = keep + h;
                double up = loss.applyAsDouble(w);
                w[i] = keep - h;
                double down = loss.applyAsDouble(w);
                w[i] = keep;
                g[i] = (up - down) / (2 * h);
            }
            return loss.applyAsDouble(w);
        };
    }

    /** The pretraining loss of the decoder model as a function of its token table, laid out row by row. */
    public static ToDoubleFunction<double[]> tableLoss(List<int[]> documents, int width,
            TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        return w -> {
            double[][] table = new double[w.length / width][];
            for (int t = 0; t < table.length; t++) {
                table[t] = java.util.Arrays.copyOfRange(w, t * width, (t + 1) * width);
            }
            return PretrainingObjective.pretrainingObjective(documents, table, blocks, gain, shift);
        };
    }
}
```

## On the shelf

`torch.optim.AdamW`.

## Referee

`BkTrainingStep` (identity): Adam in closed form against the class over 40 steps, a first move of almost η, 0.998900005, a not-a-number that stays, central differences, a toy loss that falls, and the seeded run.
