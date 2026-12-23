<!-- V2 · 2026-12-23 15:36 CST -->
# B-gradient-accumulation · Adding gradients over small batches

Layer 3 · level 12 · keep or derive: DERIVE

## The pressure

A larger batch gives a steadier gradient, but its activations do not fit in the memory of one machine.

## The block

**Picture.** Carry a heap in several trips. Compute one slice, keep only its gradient, free the rest, take the next. Move the weights once, when all slices are in.

**Rule.** `g = Σ_k (n_k / N) · g_k`, `N = Σ_k n_k`, where g_k is the gradient of the mean loss of slice k over its n_k predicted tokens. Then one TrainingStep update.

**Cost.** K passes for one update; memory for one slice plus two gradient vectors here.

**Breaks when.** slices hold different numbers of tokens and their means are simply averaged; or the step, the schedule or the clip is run once per slice.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** The mean loss over N tokens is Σ_k (n_k/N)·L_k, where L_k is the slice mean. A gradient of a sum is the sum of the gradients, so the same weights give g exactly in real arithmetic; floats may differ in the last places. The weights must not change between slices. Anything that looks across the batch, such as a statistic over all rows, is not reproduced by slicing. The noise of g is that of a batch of size N in ai/B-minibatch-sgd, not of one slice.

**Fact** F-S1-115: the PyTorch accumulation example divides each loss by the number of slices and steps the optimiser only after the last one, which gives the mean of equal slices, as of 2026-12-23.

**Story** [label: documented] The PyTorch mixed precision notes show the pattern [src: src-pytorch-amp].

## In numbers

Slices of 3 and 1 tokens have mean gradients 2 and 6. The right joint gradient is (3·2 + 1·6)/4 = 3 (drill DR-L3a-006); averaging the two means would give 4. The class returns 3.

## In code

Uses: `TrainingStep`

```java
package atlas;

/** One update from several slices: their mean gradients are joined in proportion to their token counts. */
public class GradientAccumulation {
    /** slices[k] returns the mean loss and mean gradient over tokens[k] tokens. Returns the mean loss over all. */
    public static double gradientAccumulation(double[] weights, TrainingStep.Objective[] slices, int[] tokens,
            TrainingStep.State state, double rate, double decay) {
        double[] total = new double[weights.length];
        double loss = accumulate(weights, slices, tokens, total);
        TrainingStep.update(weights, total, state, rate, decay);
        return loss;
    }

    /** Adds into total (all zeros at the start) the gradient of the mean loss over every token. */
    public static double accumulate(double[] weights, TrainingStep.Objective[] slices, int[] tokens, double[] total) {
        long n = 0;
        for (int count : tokens) {
            n += count;
        }
        if (n == 0 || slices.length != tokens.length) {
            throw new IllegalArgumentException("need one token count per slice, and at least one token");
        }
        double loss = 0;
        double[] one = new double[weights.length];
        for (int k = 0; k < slices.length; k++) {
            java.util.Arrays.fill(one, 0);
            double share = (double) tokens[k] / n;
            loss += share * slices[k].lossAndGradient(weights, one);
            for (int i = 0; i < total.length; i++) {
                total[i] += share * one[i];
            }
        }
        return loss;
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkGradientAccumulation` (identity): integer least squares sliced unevenly against the whole batch: same loss, gradient and single update; plain averaging of slice means and a step per slice differ; 3 against 4.
