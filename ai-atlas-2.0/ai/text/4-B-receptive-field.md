<!-- V1 · 2026-12-23 16:18 CST -->
# B-receptive-field · The receptive field

Layer 4 · level 5 · keep or derive: DERIVE

## The pressure

One B-convolution of 3 × 3 sees nine numbers. A face, a word on a sign or the loop of a 6 spans far more than that, and one unit that sees only a 3 × 3 window cannot decide anything about it. The question is how far up a stack a unit must sit before its window covers the thing to be found.

## The block

**Picture.** Stand on a high floor of a building: each window of your floor looks down on a few windows of the floor below, and each of those on a few more. The higher you stand, the wider the patch of street you see. Pooling is a lift that skips floors and widens the view fastest.

**Rule.** For layers of kernel side k_l and step s_l, bottom first: `r_0 = 1`, `j_0 = 1`, `r_l = r_(l−1) + (k_l − 1)·j_(l−1)`, `j_l = j_(l−1)·s_l`. Here r is the side of the input window one unit sees and j the distance, in input places, between two neighbouring units of that layer.

**Cost.** None: arithmetic on the sizes, `O(layers)`.

**Breaks when.** The answer needs a relation between two far parts of the input wider than r: a program can raise one row of the input at a time and see that rows outside the window never change the unit. The formula also gives the largest window; the units near its edge are reached by few paths and count for less.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Derive it from B-convolution and B-pooling. A layer of side k joins k neighbouring units of the layer below. Those units sit j_(l−1) input places apart, so the k of them span `(k − 1)·j_(l−1)` more places than one of them does: that is the step from r_(l−1) to r_l. A step s spaces the layer's own units s units of the layer below apart, so the spacing grows by the factor s. Pooling of side 2 and step 2 counts as a layer with k = 2 and s = 2. `measured` checks the formula by experiment: on stacks of 3, 4 and 5 layers it finds windows of 7, 12 and 18, the same as `receptiveField`.

**Fact** F-S1-043 (as of 2026-12-23): Hubel and Wiesel, below.

**Story** [label: independent] Recording from the visual cortex of cats around 1958 and publishing in 1959, Hubel and Wiesel found that each cell answers light in only one patch of the retina, its receptive field, with a preferred orientation; they shared the 1981 Nobel Prize (F-S1-043). The word passed from the eye to the network. [src: src-hubel-obituary-2014]

## In numbers

Three layers of 3 × 3 at step 1 see a window of `1 + 3·(3 − 1) = 7` (DR-L4a-009). They hold `3 · 9 = 27` weights per pair of channels (DR-L4a-010), against `7 · 7 = 49` for one 7 × 7 kernel that sees the same window (DR-L4a-011), and they bend the signal three times instead of once. Convolution 3, pooling 2 at step 2, then two more convolutions of 3: `1 + 2 + 1 + 2·2 + 2·2 = 12` (DR-L4a-012); the pooling doubled the worth of every later layer.

## In code

`receptiveField` is the formula; `measured` raises each row of a flat input in turn and finds the span that moves the top-left unit; `weights` is the count above.

Uses: `Convolution`, `Pooling`

```java
package atlas;

import java.util.Arrays;

/** How much of the input one unit of a stack can see. */
public class ReceptiveField {
    /** Side of the window of the input seen by one unit at the
     *  top, for layers of kernel sides k and steps s, bottom
     *  first: r grows by (k − 1)·j, where j, the distance in input
     *  places between two neighbouring units, is the product of
     *  the steps below. */
    public static long receptiveField(int[] kernels, int[] steps) {
        long r = 1, j = 1;
        for (int l = 0; l < kernels.length; l++) {
            r += (kernels[l] - 1) * j;
            j *= steps[l];
        }
        return r;
    }

    /** The same side found by experiment on an (n × n) input.
     *  Kind "c" is a convolution with every weight 1, kind "p" a
     *  max pooling. Each row of the input in turn is raised; the
     *  answer is the span of rows that change the top-left unit. */
    public static int measured(String[] kinds, int[] kernels,
            int[] steps, int n) {
        double before = stack(flat(n), kinds, kernels, steps)[0][0];
        int lo = n, hi = -1;
        for (int i = 0; i < n; i++) {
            double[][] x = flat(n);
            Arrays.fill(x[i], 1.5);
            if (stack(x, kinds, kernels, steps)[0][0] != before) {
                lo = Math.min(lo, i);
                hi = Math.max(hi, i);
            }
        }
        return hi < 0 ? 0 : hi - lo + 1;
    }

    private static double[][] flat(int n) {
        double[][] x = new double[n][n];
        for (double[] row : x) {
            Arrays.fill(row, 0.5);
        }
        return x;
    }

    private static double[][] stack(double[][] x, String[] kinds,
            int[] kernels, int[] steps) {
        for (int l = 0; l < kinds.length; l++) {
            if (kinds[l].equals("p")) {
                x = Pooling.pooling(x, kernels[l], steps[l]);
            } else {
                double[][] k = new double[kernels[l]][kernels[l]];
                for (double[] row : k) {
                    Arrays.fill(row, 1.0);
                }
                x = Convolution.convolution(x, k, 0, steps[l]);
            }
        }
        return x;
    }

    /** Weights per pair of channels: a stack of this many kernels
     *  of side 3, against one kernel that sees the same window. */
    public static long[] weights(int layers) {
        int[] k = new int[layers];
        int[] s = new int[layers];
        Arrays.fill(k, 3);
        Arrays.fill(s, 1);
        long side = receptiveField(k, s);
        return new long[] {9L * layers, side * side};
    }
}
```

## On the shelf

No NumPy or PyTorch name: it is arithmetic on the `kernel_size` and `stride` of each `torch.nn.Conv2d` and `torch.nn.MaxPool2d` of a model.

## Referee

none: cited
