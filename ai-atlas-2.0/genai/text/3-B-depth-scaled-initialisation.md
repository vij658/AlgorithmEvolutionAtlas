<!-- V3 · 2026-12-23 15:44 CST -->
# B-depth-scaled-initialisation · Starting weights scaled by depth

Layer 3 · level 10 · keep or derive: DERIVE

## The pressure

Each residual branch adds its output to the running sum. With many layers the sum is large before training has begun, and the first steps are badly scaled.

## The block

**Picture.** Many small voices added to one. The more voices there are, the more quietly each must start.

**Rule.** `scale = 1/√(2·L)` on the output map of every branch: Wo of attention, W2 and b2 of the feed-forward block, with L layers and so 2·L branches.

**Cost.** one pass over the output maps, once, before training.

**Breaks when.** the branch outputs are strongly aligned with each other, so their variances do not simply add; or the branch count used is not the real one.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** For independent terms of mean zero, variances add (ai/A-expectation-linear). With input variance a and N branches of variance b, the sum has a + N·b, which grows with depth. Multiplying each branch output by s multiplies its variance by s², so s = 1/√N gives a + b at any depth. In a real stack the branches depend on each other, so this is a model of the start, not a law. Here every branch reads a normalised input, so b does not grow along the stack. ai/B-initialisation sets the scale inside a branch.

**Fact** F-S1-123: Zhang, Dauphin and Ma found that variance grows with depth in unnormalised residual networks, and scaled down the weights inside each branch according to the number of branches, as of 2026-12-23.

**Story** [label: documented] Zhang, Dauphin and Ma proposed this start, called Fixup, in 2019 [src: src-zhang-fixup-2019].

## In numbers

With L = 12 there are 24 branches and the scale is 0.2041 (drill DR-L3a-010). With a = b = 1 the model gives a variance of 25 unscaled and 2 scaled. In a seeded run of 12 random blocks of width 32, the mean square goes from 0.98 to 23.52 unscaled and to 2.08 scaled. Setup: 4 heads, inner 128, weight matrices normal with deviation 0.17, gains 1, shifts and biases 0, a standard normal input of 16 rows, seed 3.

## In code

Uses: `TransformerBlock`

```java
package atlas;

/** Shrinks the output maps of every residual branch by one over the square root of the number of branches. */
public class DepthScaledInitialisation {
    /** Two branches per block: attention ends in wo, the feed-forward block in w2 and b2. Changes them in place. */
    public static void depthScaledInitialisation(TransformerBlock.Weights[] blocks) {
        double s = scale(2 * blocks.length);
        for (TransformerBlock.Weights w : blocks) {
            for (double[] row : w.wo) {
                times(row, s);
            }
            for (double[] row : w.w2) {
                times(row, s);
            }
            times(w.b2, s);
        }
    }

    public static double scale(int branches) {
        return 1 / Math.sqrt(branches);
    }

    public static void times(double[] row, double s) {
        for (int i = 0; i < row.length; i++) {
            row[i] *= s;
        }
    }

    /** The variance after adding independent zero-mean branches, each scaled by s, to the input. */
    public static double sumVariance(double input, double branch, int branches, double s) {
        return input + branches * s * s * branch;
    }
}
```

## On the shelf

`torch.nn.init`, for instance its normal draw with a smaller deviation on the output maps.

## Referee

`BkDepthScaledInitialisation` (exhaustive): only the output maps change, each real branch shrinks by 1/√(2L), every sign pattern gives a + b scaled, aligned branches do not add so, 0.2041, 25, 2, and the seeded run.
