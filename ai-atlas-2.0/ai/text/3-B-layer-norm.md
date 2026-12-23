<!-- V2 · 2026-12-23 16:11 CST -->
# B-layer-norm · Layer normalisation

Layer 3 · level 7 · keep or derive: DERIVE

## The pressure

B-batch-norm needs a batch. With one example at a time its output is fixed, with small batches its mean and variance are noisy, and in a network that reads a sequence step by step each step would need statistics of its own. Training and test also compute different things.

## The block

**Picture.** The same sound engineer, but working on one song at a time: they centre and level all the channels of that one song against each other, and never look at the other songs in the batch.

**Rule.** For one example with n features `x_1 … x_n`:

- `μ = mean of x_j`, `σ² = mean of (x_j − μ)²` over its own features
- `x̂_j = (x_j − μ) / √(σ² + ε)`
- `y_j = γ_j x̂_j + β_j`

**Cost.** Two passes over the n features of each example, `O(n)`; two knobs per feature.

**Breaks when.** The layer has very few features: with one, `x̂ = 0` and the output is β. It also erases the overall size of an example, so a feature whose meaning is its absolute size against the others' (one loud input among quiet ones) is rescaled with the rest; a program can scale an example by 10 and see the same output.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Derive it from B-batch-norm by turning the table: lay the n features of one example out as n rows of a batch with one column, normalise that column, and give each feature its own γ and β. `layerNorm` does exactly this with `BatchNorm.normalise`. Because nothing depends on other examples, training and test compute the same thing, and the batch size does not matter.

**Fact** F-S1-086 (as of 2026-12-23): the 2016 paper below.

**Story** [label: documented] Ba, Kiros and Hinton posted layer normalisation in July 2016, noting that batch normalisation depends on the batch size and is hard to use in recurrent networks; they took the mean and variance over one example's summed inputs in a layer, so training and test do the same computation (F-S1-086). [src: src-layer-norm-2016]

## In numbers

One example with features 2, 4, 6: mean 4, variance 8/3, and with `ε = 0` the 6 becomes `2 / √(8/3) ≈ 1.225` (DR-L3b-027). The 2 becomes −1.225 and the 4 becomes 0. Scale the example to 20, 40, 60 and the three outputs are the same.

## In code

`layerNorm` turns one example into a one-column batch and reuses B-batch-norm.

Uses: `BatchNorm`

```java
package atlas;

/** Batch normalisation turned sideways: one example, its features. */
public class LayerNorm {
    /** Treat the n features of one example as n rows of a batch
     *  with one column, normalise that, then apply one γ and one
     *  β per feature. */
    public static double[] layerNorm(double[] x,
            double[] gamma, double[] beta, double eps) {
        double[][] column = new double[x.length][1];
        for (int j = 0; j < x.length; j++) {
            column[j][0] = x[j];
        }
        double[][] xh = BatchNorm.normalise(column, eps);
        double[] y = new double[x.length];
        for (int j = 0; j < x.length; j++) {
            y[j] = gamma[j] * xh[j][0] + beta[j];
        }
        return y;
    }
}
```

## On the shelf

PyTorch: `torch.nn.LayerNorm`.

## Referee

`BkLayerNorm`: each example's scaled features against exact whole-number sums over its own features; γ and β applied; with ε = 0 scaling by 10 or shifting changes nothing, while ε = 1 shows the difference; other examples never matter; one feature gives β; the worked 1.225, −1.225 and 0.
