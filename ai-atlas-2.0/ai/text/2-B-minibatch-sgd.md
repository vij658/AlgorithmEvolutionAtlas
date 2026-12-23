<!-- V2 · 2026-12-23 15:46 CST -->
# B-minibatch-sgd · Minibatch stochastic gradient descent

Layer 2 · level 4 · keep or derive: KEEP

## The pressure

One honest step needs the slope of the error over every row. With millions of rows, one step costs millions of gradients, and you need many steps.

## The block

**Picture.** Instead of asking the whole town before every step, ask a random handful. Their average points roughly the right way, sometimes a little off. Step, ask a new handful, step again.

**Rule.**

- `g = (1/B) Σ_(i in batch) ∇ℓ_i(w)`, then `w ← w − η g`
- the batch: `B` of the `N` rows, each drawn at random with putting back
- `ℓ_i`: the loss on row i; `L = (1/N) Σ ℓ_i`
- `E[g] = ∇L` and `Var(g) = Var(∇ℓ_i) / B`, for each knob

**Cost.** About `B` gradients a step instead of `N`.

**Breaks when.** The step stays fixed. At the bottom the single-row slopes are not all 0, so the noise keeps pushing the knobs about. A program can measure their spread there.

**Unlocks.** B-batch-norm, B-momentum, B-learning-rate-schedule, B-gradient-clipping, B-early-stopping, B-deep-q-network, B-stochastic-approximation, B-robust-training.

## Logic, Fact and Story

**Logic** A row drawn at random has each of the `N` slopes with chance `1/N`, so its expected slope is their plain average, `∇L`: no bias (A-expectation-linear). Draws are independent, so averaging `B` of them divides the variance by `B`, and the typical miss shrinks as `1/√B` (A-large-numbers). Without putting back the variance is smaller by the factor `(N − B)/(N − 1)`, which is 0 when `B = N`.

**Fact** none.

**Story** [label: independent] A 2016 review by Bottou, Curtis and Nocedal traces the method to Robbins and Monro, who first cast it as a Markov chain rather than as a way down a slope. [src: src-bottou-curtis-nocedal-2016]

## In numbers

Four points, both knobs at 0. One point alone says the slope in `w` is −4 (DR-L2a-034); another says −48 (DR-L2a-035). The true slope is −23.5 (DR-L1-019), and the variance between points is 288.75 (DR-L2a-036).

- A batch of 2: standard error about 12.0 (DR-L2a-037); without putting back, 9.8 (DR-L2a-038).
- A batch of 100 draws: about 1.7 (DR-L2a-039).

At the best line the second point still pulls with slope 1.2 (DR-L2a-040): the noise never stops.

## In code

You bring the slope of one batch; the method draws rows, hands them over and steps. `predict` shows the batch done as one matrix product, and `noise` gives the mean and standard error of one knob.

Uses: `SeededRandomness`, `GradientDescent`, `VectorisedBatch`, `LargeNumbers`

```java
package atlas;

import java.util.Arrays;

/** A random handful instead of everything: noisy, unbiased. */
public class MinibatchSgd {
    /** The average slope of the loss over the rows given. */
    public interface BatchGradient {
        double[] at(double[] knobs, double[][] x, double[] y);
    }

    /** Row numbers drawn at random, with putting back. */
    public static int[] draw(
            SeededRandomness r, int total, int batch) {
        int[] rows = new int[batch];
        for (int i = 0; i < batch; i++) {
            rows[i] = (int) (r.nextDouble() * total);
        }
        return rows;
    }

    /** One fresh random batch per step, then a step downhill
     *  on its average slope. */
    public static double[] minibatchSgd(
            BatchGradient slope, double[][] x, double[] y,
            double[] start, double eta,
            int batch, int steps, long seed) {
        SeededRandomness r = new SeededRandomness(seed);
        double[] knobs = start.clone();
        for (int t = 0; t < steps; t++) {
            int[] rows = draw(r, y.length, batch);
            double[][] xs = new double[batch][];
            double[] ys = new double[batch];
            for (int i = 0; i < batch; i++) {
                xs[i] = x[rows[i]];
                ys[i] = y[rows[i]];
            }
            double[] g = slope.at(knobs, xs, ys);
            knobs = GradientDescent.step(knobs, g, eta);
        }
        return knobs;
    }

    /** A batch of predictions of a line, as one product. */
    public static double[] predict(
            double[] w, double b, double[][] xs) {
        double[][] out = VectorisedBatch.vectorisedBatch(
                new double[][] {w}, new double[] {b}, xs);
        double[] y = new double[xs.length];
        for (int i = 0; i < xs.length; i++) {
            y[i] = out[i][0];
        }
        return y;
    }

    /** From one knob's slope on every row: {their mean, the
     *  standard error of the average of a batch of them}. */
    public static double[] noise(double[] slopes, int batch) {
        double[] p = new double[slopes.length];
        Arrays.fill(p, 1.0 / slopes.length);
        double[] mv = LargeNumbers.meanAndVariance(slopes, p);
        double se = LargeNumbers.standardError(
                Math.sqrt(mv[1]), batch);
        return new double[] {mv[0], se};
    }
}
```

## On the shelf

PyTorch: `torch.utils.data.DataLoader` with `torch.optim.SGD`.

## Referee

`BkMinibatchSgd`: every possible batch of the four points written out, exactly: no bias, variance 288.75 / B, and the factor (N − B)/(N − 1) without putting back; uniform seeded draws; the walk replayed by hand; with a fixed step the knobs keep moving at the bottom while full-batch descent settles; the numbers −4, −48, 12.0, 9.8, 1.7 and 1.2.
