<!-- V2 · 2026-12-23 16:02 CST -->
# B-mlp · The multilayer perceptron

Layer 3 · level 4 · keep or derive: KEEP

## The pressure

The models of layer 2 were linear in features someone chose. XOR becomes easy if you invent the feature `x · y` by hand, but nobody can write by hand the features of a photo or a sound. Hand-made features run out.

## The block

**Picture.** An assembly line. Each station mixes everything the station before it made, then bends the result. Early stations make simple features, later ones combine them, and the last station is a plain linear read-out.

**Rule.** `h₀ = x;  h_k = σ(W_k h_(k−1) + b_k) for k = 1 … L−1;  y = W_L h_(L−1) + b_L`

- `W_k`: (n_k × n_(k−1)), so layer k turns `n_(k−1)` numbers into `n_k`
- σ: a bend from B-activation-functions; the last layer is not bent

**Cost.** Knobs `Σ (n_k n_(k−1) + n_k)`; multiply-adds per input `Σ n_k n_(k−1)` (B-linear-layer, once per layer).

**Breaks when.** The hidden layer is too narrow for the shape. One bent unit cannot do XOR: the output rises or falls with a single sum `a x + b y + c`, and XOR's corners have `s(0,1) + s(1,0) = s(0,0) + s(1,1)`, so the two corners that must be high cannot both lie above the two that must be low.

**Unlocks.** B-backprop, B-initialisation, B-residual-connection, B-dropout, B-recurrent-network, B-message-passing.

## Logic, Fact and Story

**Logic** A bend breaks the collapse of stacked linear layers (B-activation-functions), so each hidden layer can make new features out of the ones below it. Two ReLU units already solve XOR. The whole network is a chain of maps, so A-chain-rule gives its slopes; walking that chain efficiently is B-backprop. A network says nothing about how its knobs should be found, only what it can draw once they are.

**Fact** F-S1-037 (as of 2026-12-23): the 1989 approximation theorem below.

**Story** [label: documented] Hornik, Stinchcombe and White proved in 1989 that one hidden layer of squashing units can come as close as wanted to any continuous function on a closed, bounded set, while saying nothing about how many units that takes (F-S1-037). Width is the price the theorem leaves open. [src: src-hornik-1989]

## In numbers

The two-hinge XOR network of B-activation-functions as an MLP: `W₁ = [[1, 1], [1, 1]]`, `b₁ = (0, −1)`, `W₂ = [[1, −2]]`, `b₂ = (0)`. It has 9 knobs (DR-L3b-011).

A network from 784 inputs through 100 hidden units to 10 outputs has 79510 knobs (DR-L3b-009) and costs 79400 multiply-adds per input (DR-L3b-010).

## In code

`forward` keeps every layer's sums and outputs (B-backprop needs them), `mlp` returns the output, and the two counters give the cost.

Uses: `LinearLayer`, `ActivationFunctions`

```java
package atlas;

/** Linear layers with a bend between each pair. */
public class Mlp {
    /** Every layer's sums z and outputs h for one input:
     *  {z_1, h_1, z_2, h_2, ...}. The last layer is not bent. */
    public static double[][] forward(String kind,
            double[][][] w, double[][] b, double[] x) {
        double[][] out = new double[2 * w.length][];
        double[] h = x;
        for (int k = 0; k < w.length; k++) {
            double[] z = LinearLayer.linearLayer(w[k], b[k], h);
            boolean last = k == w.length - 1;
            h = new double[z.length];
            for (int i = 0; i < z.length; i++) {
                h[i] = last ? z[i]
                        : ActivationFunctions.apply(kind, z[i]);
            }
            out[2 * k] = z;
            out[2 * k + 1] = h;
        }
        return out;
    }

    /** The output of the whole network for one input. */
    public static double[] mlp(String kind,
            double[][][] w, double[][] b, double[] x) {
        double[][] all = forward(kind, w, b, x);
        return all[all.length - 1];
    }

    /** Knobs of a network with these widths, input first. */
    public static long parameters(long[] widths) {
        long total = 0;
        for (int k = 1; k < widths.length; k++) {
            total += LinearLayer.parameters(widths[k], widths[k - 1]);
        }
        return total;
    }

    /** Multiply-adds of one forward pass for one input. */
    public static long multiplyAdds(long[] widths) {
        long total = 0;
        for (int k = 1; k < widths.length; k++) {
            total += LinearLayer.multiplyAdds(widths[k], widths[k - 1]);
        }
        return total;
    }
}
```

## On the shelf

PyTorch: `torch.nn.Sequential` holding `torch.nn.Linear` layers with a bend such as `torch.nn.ReLU` between them.

## Referee

`BkMlp`: random ReLU and straight networks against exact whole-number sums, layer by layer, the last layer left straight; knob and multiply-add counts against the arrays; every single bent unit with small whole-number knobs fails to separate XOR, which the two-hinge network does; the worked counts 9, 79510 and 79400.
