<!-- V1 · 2026-12-23 16:16 CST -->
# B-pooling · Pooling

Layer 4 · level 4 · keep or derive: DERIVE

## The pressure

B-convolution keeps a map as large as the picture: a 224 × 224 map stays 50,176 numbers per channel, layer after layer. Once a map says "an edge is here", the exact place no longer matters much, but every later layer still pays for every place.

## The block

**Picture.** Cut the map into tiles of 2 × 2 and keep one number per tile, the largest (max pooling) or the mean (average pooling). The map shrinks to a quarter, and an edge that moves by one place inside its tile gives the same number.

**Rule.** `y[i][j] = max over u, v < size of x[s·i + u][s·j + v]`, with windows of (size × size) started every s places; the output side is `(n − size) / s + 1`, rounded down. Average pooling replaces the max by the mean.

**Cost.** One comparison or addition per number in each window: `out_places · size²`. No knobs at all.

**Breaks when.** The exact position is the answer (where the pupil of an eye sits, which square of a board a piece is on): moving the strongest value inside its window leaves the output unchanged, so a program can show two different inputs that pool to the same map.

**Unlocks.** B-receptive-field.

## Logic, Fact and Story

**Logic** Derive average pooling from B-convolution: it is a convolution with every weight fixed at 1 / size², no shift and step `s = size`; `average` builds exactly that kernel and calls `Convolution.convolution`. Max pooling uses the same windows and the same output side but keeps the largest number instead of a weighted sum, so it is no longer linear. With size and step 2 the side halves, so the count of numbers falls to a quarter, and a peak may move anywhere within its 2 × 2 tile without changing the output.

**Fact** F-S1-042 (as of 2026-12-23): the neocognitron below.

**Story** [label: documented] In 1980 Fukushima's neocognitron stacked layers of S-cells, which find a pattern, and C-cells, which answer the same way wherever in a small region the pattern sits (F-S1-042). The C-cell layer is the ancestor of pooling, though the paper's abstract does not use that word. [src: src-fukushima-1980]

## In numbers

The map `1 2 3 4 / 5 6 7 8 / 9 10 11 12 / 13 14 15 16`, pooled 2 × 2 with step 2, gives `6 8 / 14 16` by max and `3.5 5.5 / 11.5 13.5` by mean. A 224 × 224 map keeps `((224 − 2) / 2 + 1)² = 12,544` numbers (DR-L4a-005), a fraction 0.25 of the 50,176 it had (DR-L4a-006).

## In code

`pooling` is the max; `average` is the fixed-kernel convolution; `kept` counts what is left.

Uses: `Convolution`

```java
package atlas;

/** Keep one number per neighbourhood: the largest or the mean. */
public class Pooling {
    /** The largest value of each (size × size) window, windows
     *  started every stride places. */
    public static double[][] pooling(double[][] x, int size,
            int stride) {
        int oh = Convolution.outputSize(x.length, size, stride, 0);
        int ow = Convolution.outputSize(x[0].length, size, stride, 0);
        double[][] y = new double[oh][ow];
        for (int i = 0; i < oh; i++) {
            for (int j = 0; j < ow; j++) {
                double best = Double.NEGATIVE_INFINITY;
                for (int u = 0; u < size; u++) {
                    for (int v = 0; v < size; v++) {
                        best = Math.max(best,
                                x[stride * i + u][stride * j + v]);
                    }
                }
                y[i][j] = best;
            }
        }
        return y;
    }

    /** Average pooling is a convolution whose kernel is fixed:
     *  every weight 1 / size², no shift, step = stride. */
    public static double[][] average(double[][] x, int size,
            int stride) {
        double[][] k = new double[size][size];
        for (double[] row : k) {
            java.util.Arrays.fill(row, 1.0 / (size * size));
        }
        return Convolution.convolution(x, k, 0, stride);
    }

    /** Numbers left of an (n × n) map after one pooling step. */
    public static long kept(int n, int size, int stride) {
        long side = Convolution.outputSize(n, size, stride, 0);
        return side * side;
    }
}
```

## On the shelf

`torch.nn.MaxPool2d` and `torch.nn.AvgPool2d`, each with a `kernel_size` and a `stride`.

## Referee

none: cited
