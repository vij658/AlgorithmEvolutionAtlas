<!-- V2 · 2026-12-23 16:12 CST -->
# B-residual-connection · Residual connections

Layer 3 · level 7 · keep or derive: KEEP

## The pressure

B-vanishing-gradient showed that the slope reaching the first layer is a product of one factor per layer. Even with B-initialisation, a very deep plain network has many factors, and if they sit a little below one the first layers hardly learn. Deeper plain networks then train worse, not better.

## The block

**Picture.** A motorway with exits. Each block is a side road that may improve the traffic, but the motorway itself always runs straight through, so the traffic, and the blame flowing back, can always pass without taking any side road.

**Rule.** `y = x + F(x)`, where F is a small network (two linear layers with a bend) whose output has the same size as x.

The Jacobian is `I + J_F`, so through d blocks the slope is the product of the d factors `(I + J_F,k)`.

**Cost.** One addition per number, `O(n)`, on top of F.

**Breaks when.** F changes the size: x and F(x) cannot be added without a projection. And each block adds F(x) on top of x, so without normalisation the size of the signal grows with depth; a program can measure the output's length after each block.

**Unlocks.** B-gated-recurrence.

## Logic, Fact and Story

**Logic** By A-chain-rule the slope through a stack is the product of the blocks' Jacobians. A plain block contributes `J_F`; a residual block contributes `I + J_F`. Expanding the product of `(I + J_F,k)` gives the identity plus every product of a subset of the `J_F`: there is always a path that skips every block, so the slope cannot vanish merely because each `J_F` is small. With F at zero the block is the identity, so adding a block can at worst copy its input, which is why a deeper residual network is not forced to be worse than a shallower one.

**Fact** F-A0-014 and F-S1-087 (as of 2026-12-23): the 2015 paper below.

**Story** [label: documented] He, Zhang, Ren and Sun posted residual networks in December 2015 and reported that the shortcut form let accuracy keep improving with much greater depth (F-A0-014). They trained ImageNet networks of up to 152 layers, and an ensemble won first place in the ILSVRC 2015 classification task; on CIFAR-10 they also studied 100 and 1,000 layers (F-S1-087). [src: src-resnet-2015]

## In numbers

Ten blocks whose own slope is 0.1 each: without the skip the slope through them is `0.1¹⁰ = 10⁻¹⁰` (DR-L3b-031); with it, `1.1¹⁰ ≈ 2.59` (DR-L3b-032).

`depthSlope(50, 16, 0.2, s, false)` for seeds 1 to 3 gives a slope near `10⁻¹⁶` to `10⁻¹⁸` for 50 plain tanh steps, and `depthSlope(…, true)` gives between 15 and 50: the skip keeps it alive, and it grows instead.

## In code

`residualConnection` adds the input back; `step` and `depthSlope` build plain and residual stacks and measure their slopes with A-chain-rule; `chains` is the one-number version.

Uses: `Mlp`, `ChainRule`, `VanishingGradient`

```java
package atlas;

import java.util.Random;

/** Add each block's input back to its output. */
public class ResidualConnection {
    /** y = x + F(x), where F is a small network of B-mlp whose
     *  output has as many numbers as its input. */
    public static double[] residualConnection(String kind,
            double[][][] w, double[][] b, double[] x) {
        double[] f = Mlp.mlp(kind, w, b, x);
        if (f.length != x.length) {
            throw new IllegalArgumentException("F(x) and x differ in size");
        }
        double[] y = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            y[i] = x[i] + f[i];
        }
        return y;
    }

    /** One step x → [x +] tanh(W x), with its Jacobian. */
    public static ChainRule.Step step(double[][] w, boolean skip) {
        return new ChainRule.Step() {
            public double[] value(double[] x) {
                double[] y = new double[w.length];
                for (int i = 0; i < w.length; i++) {
                    double z = 0;
                    for (int j = 0; j < x.length; j++) {
                        z += w[i][j] * x[j];
                    }
                    y[i] = (skip ? x[i] : 0) + Math.tanh(z);
                }
                return y;
            }

            public double[][] jacobian(double[] x) {
                double[][] jac = new double[w.length][x.length];
                for (int i = 0; i < w.length; i++) {
                    double z = 0;
                    for (int j = 0; j < x.length; j++) {
                        z += w[i][j] * x[j];
                    }
                    double t = Math.tanh(z);
                    for (int j = 0; j < x.length; j++) {
                        jac[i][j] = (1 - t * t) * w[i][j]
                                + (skip && i == j ? 1 : 0);
                    }
                }
                return jac;
            }
        };
    }

    /** The size (root of the sum of squares) of the Jacobian of
     *  a stack of `depth` steps, plain or with the skip, with
     *  weights drawn evenly from [−scale, scale]. */
    public static double depthSlope(int depth, int width,
            double scale, long seed, boolean skip) {
        Random r = new Random(seed);
        ChainRule.Step[] steps = new ChainRule.Step[depth];
        for (int k = 0; k < depth; k++) {
            double[][] w = new double[width][width];
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < width; j++) {
                    w[i][j] = (2 * r.nextDouble() - 1) * scale;
                }
            }
            steps[k] = step(w, skip);
        }
        double[] x = new double[width];
        for (int j = 0; j < width; j++) {
            x[j] = 2 * r.nextDouble() - 1;
        }
        double[][] jac = ChainRule.chainRule(steps, x);
        double sum = 0;
        for (double[] row : jac) {
            for (double v : row) {
                sum += v * v;
            }
        }
        return Math.sqrt(sum);
    }

    /** The one-number version: a slope factor f per block,
     *  without and with the skip. */
    public static double[] chains(double f, int depth) {
        return new double[] {VanishingGradient.chain(f, depth),
                VanishingGradient.chain(1 + f, depth)};
    }
}
```

## On the shelf

PyTorch has no module for it: it is written as `x + f(x)` inside the `forward` method of a `torch.nn.Module`.

## Referee

`BkResidualConnection`: the block against x plus an exact whole-number F(x); a size change is refused; F at zero gives the identity; each step's Jacobian against nudging, and the skip adds the identity; the product of (I + J) equals the exact sum over every subset of blocks; the worked chains; the plain and skip slopes of seeds 1 to 3.
