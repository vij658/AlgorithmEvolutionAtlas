<!-- V2 · 2026-12-23 16:09 CST -->
# B-vanishing-gradient · Vanishing and exploding gradients

Layer 3 · level 6 · keep or derive: DERIVE

## The pressure

B-backprop works for two layers. Make the network twenty layers deep and the first layers barely move while the last ones learn, or the slopes overflow. The same rule that gives every knob its slope multiplies one factor per layer on the way down.

## The block

**Picture.** A rumour passed down a line of people. If each one repeats only half of what they heard, the far end hears nothing; if each one adds half again, the far end hears a roar.

**Rule.** `δ_(k−1) = σ′(z_(k−1)) ⊙ (W_kᵀ δ_k)`, so the slope reaching layer 1 is a product of one such factor per layer. If each factor scales the length by r, after d layers the slope is `r^d` times the top one.

**Cost.** Nothing extra: it is a property of the backward pass.

**Breaks when.** The factors stay below 1 (the slope vanishes) or above 1 (it explodes) for many layers. A program can measure the slope's length layer by layer.

**Unlocks.** B-residual-connection, B-recurrent-network.

## Logic, Fact and Story

**Logic** Derive it from B-backprop and B-initialisation. With weights of variance `gain / n` and independent of δ, the squared length of `W_kᵀ δ_k` is about `gain` times that of `δ_k`, by the same sum as in B-initialisation. A ReLU keeps about half the entries, so each step back scales the squared length by `gain / 2`, and the length by `√(gain / 2)`. A sigmoid's slope is at most 0.25, so in a chain of single units with weights of 1 each step shrinks the slope by at least four. Gain 2 with ReLU keeps the factor 1 on average, which is why B-initialisation and this block go together.

**Fact** F-S1-083 and F-S1-084 (as of 2026-12-23): the 1991 and 1994 findings below.

**Story** [label: documented] In his 1991 diploma thesis in Munich, Josef Hochreiter showed that an error sent back through time in a recurrent network is scaled by a product of weights and slopes, so it falls or grows exponentially with the number of steps (F-S1-083). In 1994 Bengio, Simard and Frasconi argued, independently, that a network which stores information robustly makes the slope from early inputs shrink towards zero (F-S1-084). [src: src-hochreiter-1991, src-long-dependencies-1994]

## In numbers

Twenty ReLU layers with gain 1: the slope at layer 1 is about `(1/2)^9.5 ≈ 0.0014` of the slope at layer 20 (DR-L3b-019); `vanishingGradient("relu", 20, 256, 1, s)` measures between 0.001 and 0.002 for seeds 1 to 6, and near 1 with gain 2.

Ten sigmoid layers with unit weights, even at their steepest point, shrink the slope to `0.25¹⁰ ≈ 9.5 × 10⁻⁷` (DR-L3b-020). Twenty layers that each scale it by 1.5 blow it up 3325 times (DR-L3b-021).

## In code

`vanishingGradient` builds a deep network with B-initialisation and measures each layer's slope with B-backprop; `chain` is the one-number version.

Uses: `Initialisation`, `Mlp`, `Backprop`

```java
package atlas;

import java.util.Random;

/** The slope reaching layer k is a product of one factor per
 *  layer above it. */
public class VanishingGradient {
    /** The length of the loss's slope in the shifts of each
     *  layer, first layer first, for a deep network of equal
     *  widths and one random input. The target is the output
     *  plus random ±1 entries, so the slope that starts the walk
     *  back does not depend on the weights. */
    public static double[] vanishingGradient(String kind,
            int depth, int width, double gain, long seed) {
        Random r = new Random(seed);
        double[][][] w = Initialisation.network(r, depth, width, gain);
        double[][] b = Initialisation.zeroShifts(depth, width);
        double[] x = new double[width];
        for (int j = 0; j < width; j++) {
            x[j] = 2 * r.nextDouble() - 1;
        }
        double[] t = Mlp.mlp(kind, w, b, x);
        for (int i = 0; i < width; i++) {
            t[i] += r.nextBoolean() ? 1 : -1;
        }
        Backprop.Slopes s = Backprop.backprop(kind, w, b, x, t);
        double[] norms = new double[depth];
        for (int k = 0; k < depth; k++) {
            double sum = 0;
            for (double v : s.b[k]) {
                sum += v * v;
            }
            norms[k] = Math.sqrt(sum);
        }
        return norms;
    }

    /** One number per layer: a chain of `depth` layers that
     *  each scale the slope by `factor`. */
    public static double chain(double factor, int depth) {
        double g = 1;
        for (int k = 0; k < depth; k++) {
            g *= factor;
        }
        return g;
    }
}
```

## On the shelf

PyTorch: the lengths of each parameter's `.grad`; `torch.nn.utils.clip_grad_norm_` caps their total length.

## Referee

`BkVanishingGradient`: each layer's measured length against a walk back written from the Rule on the same network; doubling every weight scales delta k layers down by exactly 2^k; sigmoid chains shrink the slope at least fourfold per layer, tanh chains need not; `chain` gives the worked powers; seeds 1 to 6 give 0.001 to 0.002 with gain 1.
