<!-- V2 · 2026-12-23 16:05 CST -->
# B-initialisation · Weight initialisation

Layer 3 · level 5 · keep or derive: KEEP

## The pressure

A deep B-mlp starts from random knobs. Draw them too small and every layer shrinks the signal; draw them too large and every layer grows it. Twenty ReLU layers that each halve the mean square leave less than one millionth of it.

## The block

**Picture.** A row of loudspeakers, each feeding the next. Each one sums many inputs, so its volume knob must be turned down by the number of inputs; set it right and the sound reaching the end is as loud as at the start.

**Rule.** Draw each weight of a layer with n inputs with mean 0 and variance `gain / n`:

- even draw on `[−a, a]` with `a = √(3 · gain / n)`, since its variance is `a² / 3`
- gain 2 before ReLU, gain 1 before tanh or no bend
- shifts start at 0

**Cost.** One random number per weight, once.

**Breaks when.** The gain does not match the bend: with ReLU and gain g, the mean square of each layer's outputs is `g / 2` times the one before, so any g other than 2 shrinks or grows it geometrically with depth. A program can measure the mean square layer by layer.

**Unlocks.** B-vanishing-gradient.

## Logic, Fact and Story

**Logic** For `z_i = Σ_j W_ij h_j` with weights independent of the inputs and of mean 0, A-expectation-linear gives `E[z_i] = 0` and `E[z_i²] = Σ_j Var(W_ij) E[h_j²] = n · (gain / n) · E[h²] = gain · E[h²]`. ReLU keeps the positive half of a sum that is symmetric about 0, so `E[relu(z)²] = E[z²] / 2`. Gain 2 makes the factor 1. A wide layer averages many terms, so by A-large-numbers the measured mean square sits close to its expectation.

**Fact** F-S1-040 (as of 2026-12-23): the 2010 report below.

**Story** [label: documented] In 2010 Glorot and Bengio reported that with the usual random start, the sigmoid's mean away from zero could push the top hidden layer into saturation and slow training, and proposed a new way to draw the starting weights that converged much faster (F-S1-040). The formula on this page is derived above, not quoted from that paper. [src: src-glorot-2010]

## In numbers

A layer of 256 inputs before ReLU draws its weights from `[−0.153, 0.153]` (DR-L3b-016).

After 20 ReLU layers with gain 1 the mean square is `(1/2)²⁰ ≈ 9.5 × 10⁻⁷` (DR-L3b-017); with gain 4 it is `2²⁰ = 1048576` (DR-L3b-018); with gain 2 it stays 1. `spread("relu", 20, 256, g, 1)` measures the same three cases.

## In code

`initialisation` draws one layer, `network` stacks them, and `spread` measures the mean square after each layer.

Uses: `Mlp`, `LargeNumbers`

```java
package atlas;

import java.util.Random;

/** Start the weights at a size set by the number of inputs. */
public class Initialisation {
    /** An (out × in) matrix of weights drawn evenly from
     *  [−a, a] with a = √(3 · gain / in), so each weight has
     *  variance gain / in. gain 2 suits ReLU, 1 suits tanh. */
    public static double[][] initialisation(Random r,
            int out, int in, double gain) {
        double a = Math.sqrt(3 * gain / in);
        double[][] w = new double[out][in];
        for (int i = 0; i < out; i++) {
            for (int j = 0; j < in; j++) {
                w[i][j] = (2 * r.nextDouble() - 1) * a;
            }
        }
        return w;
    }

    /** A network of `depth` layers, each (width × width), with
     *  zero shifts. */
    public static double[][][] network(Random r,
            int depth, int width, double gain) {
        double[][][] w = new double[depth][][];
        for (int k = 0; k < depth; k++) {
            w[k] = initialisation(r, width, width, gain);
        }
        return w;
    }

    public static double[][] zeroShifts(int depth, int width) {
        return new double[depth][width];
    }

    /** The mean square of the outputs of each bent layer, for
     *  one input whose entries are −1 or 1 with equal chance. */
    public static double[] spread(String kind, int depth,
            int width, double gain, long seed) {
        Random r = new Random(seed);
        double[][][] w = network(r, depth + 1, width, gain);
        double[] x = new double[width];
        double[] values = {-1, 1};
        double[] half = {0.5, 0.5};
        for (int j = 0; j < width; j++) {
            x[j] = LargeNumbers.draw(r, values, half);
        }
        double[][] all = Mlp.forward(kind, w,
                zeroShifts(depth + 1, width), x);
        double[] out = new double[depth];
        double[] even = new double[width];
        java.util.Arrays.fill(even, 1.0 / width);
        for (int k = 0; k < depth; k++) {
            double[] h = all[2 * k + 1];
            double[] sq = new double[width];
            for (int j = 0; j < width; j++) {
                sq[j] = h[j] * h[j];
            }
            out[k] = LargeNumbers.meanAndVariance(sq, even)[0];
        }
        return out;
    }
}
```

## On the shelf

PyTorch: the functions of `torch.nn.init`.

## Referee

`BkInitialisation`: weights stay in [−a, a] with mean 0 and variance gain / n, to six standard deviations; one layer gives E z² = gain; ReLU keeps half of a symmetric mean square, exactly; over 50 seeds each layer's measured mean square is gain / 2 times the one below, for gains 1, 2 and 4; the worked numbers.
