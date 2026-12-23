<!-- V1 · 2026-12-23 16:16 CST -->
# B-convolution · Convolution

Layer 4 · level 3 · keep or derive: KEEP

## The pressure

B-linear-layer joins every input to every output. A grey picture of 28 × 28 has 784 numbers; a dense layer that makes 32 maps of 26 × 26 from it needs 16,981,120 knobs (DR-L4a-002), and it must learn an edge at the top left and the same edge at the bottom right as two unrelated things.

## The block

**Picture.** A small stencil of 3 × 3 weights slides over the picture one step at a time. At each place it multiplies the nine numbers under it by its nine weights and adds them. The same nine weights are used everywhere, so a pattern learned in one corner is found in every corner.

**Rule.** `y[i][j] = b + Σ_u Σ_v k[u][v] · x[s·i + u][s·j + v]`, for an input x of (h × w), a kernel k of (k × k), a shift b and a step s. The output side is `(n + 2p − k) / s + 1`, rounded down, for an input side n with p zeros of padding on each edge. With c_in channels in and c_out out there is one kernel of (k × k × c_in) per output channel.

**Cost.** Knobs `(k·k·c_in + 1)·c_out`, whatever the picture's size. Multiply-adds `places · k·k·c_in · c_out`, the A-matmul-cost of a (places × k·k·c_in) matrix times a (k·k·c_in × c_out) matrix.

**Breaks when.** The answer depends on where a pattern sits (shifting the input by one place shifts the output by one place, so a program can test that the map commutes with a shift), or when one output must see the whole input: one 3 × 3 layer sees only nine numbers.

**Unlocks.** B-pooling, B-receptive-field, B-data-augmentation, B-transfer-learning.

## Logic, Fact and Story

**Logic** A convolution is a linear layer whose matrix has a fixed shape: one row per output place, zeros outside the window, and the same k·k numbers in every row. `asLinearLayer` builds that matrix and gives the same outputs as `convolution`, so everything true of B-linear-layer (its slope, its cost bound) holds here; only the count of free knobs falls, from (outputs × inputs) to k·k. Because each row is the row above moved along, shifting the input moves the output the same way. Mathematicians would flip the kernel first and call the unflipped sliding sum a cross-correlation; since the kernel is learned, a flip only stores the same numbers in the other order.

**Fact** F-S1-041 (as of 2026-12-23): the zip code network below.

**Story** [label: documented] In 1989 LeCun and colleagues read the zip codes of United States post with a network whose feature maps reused one small set of weights at every place over 5 × 5 neighbourhoods. It had 98,442 connections but only 2,578 free knobs (F-S1-041). Sharing the weights is the whole trick of this block. [src: src-lecun-1989]

## In numbers

A 28 × 28 grey picture, 32 kernels of 3 × 3, step 1, no padding. Each map has side `(28 − 3) / 1 + 1 = 26` (DR-L4a-003). The knobs are `(3·3·1 + 1)·32 = 320` (DR-L4a-001) against 16,981,120 for the dense layer with the same input and output (DR-L4a-002), about 53,000 times fewer. The work is `676 · 9 · 32 = 194,688` multiply-adds (DR-L4a-004). The model page's 64 kernels over 3 colour channels have `(3·3·3 + 1)·64 = 1,792` knobs (DR-A0-006).

## In code

`convolution` slides the kernel; `asLinearLayer` is the same map as a matrix, checked by the referee seat; `parameters` and `multiplyAdds` are the counts above.

Uses: `LinearLayer`, `MatmulCost`

```java
package atlas;

/** One small set of weights slid over every place of a picture. */
public class Convolution {
    /** Output side for an input side n, kernel side k, step s
     *  and p zeros of padding on each edge: (n + 2p − k) / s + 1. */
    public static int outputSize(int n, int k, int s, int p) {
        if (n + 2 * p < k || s < 1) {
            throw new IllegalArgumentException("kernel larger than input");
        }
        return (n + 2 * p - k) / s + 1;
    }

    /** y[i][j] = b + Σ_u Σ_v k[u][v] · x[s·i + u][s·j + v]:
     *  one channel in, one channel out, no padding. */
    public static double[][] convolution(double[][] x,
            double[][] k, double b, int s) {
        int oh = outputSize(x.length, k.length, s, 0);
        int ow = outputSize(x[0].length, k[0].length, s, 0);
        double[][] y = new double[oh][ow];
        for (int i = 0; i < oh; i++) {
            for (int j = 0; j < ow; j++) {
                double sum = b;
                for (int u = 0; u < k.length; u++) {
                    for (int v = 0; v < k[0].length; v++) {
                        sum += k[u][v] * x[s * i + u][s * j + v];
                    }
                }
                y[i][j] = sum;
            }
        }
        return y;
    }

    /** The same map written as B-linear-layer: a matrix with one
     *  row per output place, mostly zeros, the kernel repeated in
     *  every row. Pictures are read row by row into a vector. */
    public static double[] asLinearLayer(double[][] x,
            double[][] k, double b, int s) {
        int h = x.length, w = x[0].length;
        int oh = outputSize(h, k.length, s, 0);
        int ow = outputSize(w, k[0].length, s, 0);
        double[][] m = new double[oh * ow][h * w];
        double[] shift = new double[oh * ow];
        for (int i = 0; i < oh; i++) {
            for (int j = 0; j < ow; j++) {
                int row = i * ow + j;
                shift[row] = b;
                for (int u = 0; u < k.length; u++) {
                    for (int v = 0; v < k[0].length; v++) {
                        m[row][(s * i + u) * w + s * j + v] = k[u][v];
                    }
                }
            }
        }
        double[] flat = new double[h * w];
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                flat[i * w + j] = x[i][j];
            }
        }
        return LinearLayer.linearLayer(m, shift, flat);
    }

    /** Knobs of c_out kernels of side k over c_in channels,
     *  one shift each: (k·k·c_in + 1)·c_out. */
    public static long parameters(long k, long cIn, long cOut) {
        return (k * k * cIn + 1) * cOut;
    }

    /** Knobs of a dense layer that maps the same input to the
     *  same output: every output number sees every input. */
    public static long denseParameters(long inputs, long outputs) {
        return LinearLayer.parameters(outputs, inputs);
    }

    /** Multiply-adds: one (k·k·c_in) dot product for each of the
     *  places and output channels, a product of A-matmul-cost
     *  shape (places × k·k·c_in) times (k·k·c_in × c_out). */
    public static long multiplyAdds(long places, long k, long cIn,
            long cOut) {
        return MatmulCost.matmulCost(places, k * k * cIn, cOut);
    }
}
```

## On the shelf

`torch.nn.Conv2d` takes the channels in, the channels out, the kernel size, the step (`stride`) and the `padding`; `torch.nn.functional.conv2d` is the same without stored weights.

## Referee

none: cited
