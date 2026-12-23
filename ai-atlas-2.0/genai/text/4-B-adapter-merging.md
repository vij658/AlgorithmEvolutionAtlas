<!-- V2 · 2026-12-23 15:45 CST -->
# B-adapter-merging · Folding an adapter into the weights

Layer 4 · level 14 · keep or derive: DERIVE

## The pressure

The side path is two more matrix products at every layer for every token written, for as long as the model is served.

## The block

**Picture.** Once the side pipe is tuned, weld it into the machine: one part with the same behaviour.

**Rule.** `W' = W + B A`, so that `W' x = W x + B (A x)`. To take it out again: `W = W' − B A`.

**Cost.** `out · in · r` multiply-adds once; afterwards `r (in + out)` fewer per token.

**Breaks when.** one frozen model must serve several adapters at once; or the weights are stored in low precision, so that the sum is rounded and differs from the two paths.

**Unlocks.** none yet (a problem of this layer may use it).

## Logic, Fact and Story

**Logic** Derivation from B-low-rank-adapter: matrix products group freely, so B (A x) = (B A) x. Sums distribute, so W x + (B A) x = (W + B A) x. B A has the shape of W, (out × in). Hence one matrix gives the same output for every input, with no retraining. The equality is exact for real numbers; with floats the two sides differ by rounding.

**Fact** F-S1-051: The PEFT library offers a call that folds a LoRA adapter into the base weights to remove the added latency, as of 2026-12-23.

**Story** [label: documented] The LoRA paper notes the product can be added into the frozen weight, so serving carries no extra delay [src: src-hu-2021].

## In numbers

Input (1, 2), W the identity, A = (1, 1), B = (2, −1)ᵀ: both ways give (7, −1), and W' has rows (3, 2) and (−1, 0). At width 4096 and rank 8, merging costs as much as about 2048 tokens' worth of side path (drill DR-L4a-006).

## In code

Uses: `LowRankAdapter`, `QueryKeyValue`

```java
package atlas;

/** W + B A: one matrix that does what the frozen matrix and its adapter did together. */
public class AdapterMerging {
    /** sign is +1 to fold the adapter in and -1 to take it out again. */
    public static double[][] adapterMerging(double[][] w, double[][] a, double[][] b, int sign) {
        double[][] merged = new double[w.length][];
        for (int j = 0; j < w.length; j++) {
            merged[j] = w[j].clone();
            for (int k = 0; k < a.length; k++) {
                for (int c = 0; c < a[k].length; c++) {
                    merged[j][c] += sign * b[j][k] * a[k][c];
                }
            }
        }
        return merged;
    }

    /** The largest difference, over the rows of x, between the side path and the merged matrix. */
    public static double gap(double[][] x, double[][] w, double[][] a, double[][] b) {
        double[][] two = LowRankAdapter.lowRankAdapter(x, w, a, b);
        double[][] one = QueryKeyValue.linear(x, adapterMerging(w, a, b, 1));
        double worst = 0;
        for (int i = 0; i < two.length; i++) {
            for (int j = 0; j < two[i].length; j++) {
                worst = Math.max(worst, Math.abs(two[i][j] - one[i][j]));
            }
        }
        return worst;
    }
}
```

## On the shelf

`torch.matmul` forms B A; one addition puts it into the weight.

## Referee

`referee/BkAdapterMerging.java`: merged and two-path outputs equal exactly on integers, within a derived bound on doubles; removal restores W; rounded weights and a second adapter break equality; multiply-adds counted; the page numbers.
