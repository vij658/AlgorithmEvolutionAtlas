<!-- V2 · 2026-12-23 16:03 CST -->
# B-backprop · Backpropagation

Layer 3 · level 5 · keep or derive: KEEP

## The pressure

B-mlp can draw XOR, but only if someone finds its knobs. Nudging each knob (B-finite-differences) costs two forward passes per knob: for the 79510 knobs of a 784 to 100 to 10 network that is 159020 passes (DR-L3b-022) for a single step downhill.

## The block

**Picture.** A blame relay. The output says how wrong it was. Each layer passes the blame back to the layer below, split by how strongly each unit pushed, and keeps for its own knobs the share that went through them.

**Rule.** For the loss `L = Σ (y_i − t_i)²`:

- start: `δ_L = 2 (y − t)` (the last layer is not bent)
- layer k: `∂L/∂W_k = δ_k h_(k−1)ᵀ` and `∂L/∂b_k = δ_k`
- step down: `δ_(k−1) = σ′(z_(k−1)) ⊙ (W_kᵀ δ_k)`

`h_k` and `z_k` are the outputs and sums that `Mlp.forward` kept; `⊙` multiplies entry by entry.

**Cost.** One forward pass plus about twice its multiply-adds backwards: every `W_k` needs `δ_k h_(k−1)ᵀ`, and every layer but the first needs `W_kᵀ δ_k`. Memory: every `h_k` and `z_k` of the forward pass.

**Breaks when.** A unit sits at a kink, such as ReLU at exactly 0: the chosen slope is one of two, and nudging disagrees. The slopes also pass through one factor per layer, so a deep net can shrink or blow them up (B-vanishing-gradient).

**Unlocks.** B-vanishing-gradient, B-batch-norm, B-transfer-learning, B-autoencoder, B-contrastive-learning, B-deep-q-network, B-adversarial-examples, B-feature-attribution.

## Logic, Fact and Story

**Logic** This is B-autodiff in reverse mode on the steps of B-mlp, grouped by layer. For `z = W h + b`, the slope of z_i in `W_ij` is `h_j`, so the knob's slope is `δ_i h_j`. The slope in `h_j` sums over every output it feeds: `Σ_i W_ij δ_i`, which is `Wᵀ δ`. The bend multiplies by its own slope. `byTape` builds a tanh network on the tape of B-autodiff instead, a second model built another way.

**Fact** F-A0-017 and F-S1-039 (as of 2026-12-23): the 1986 letter below.

**Story** [label: documented] In 1986 Rumelhart, Hinton and Williams showed in Nature that repeatedly changing connection strengths to shrink the gap between a network's output and the wanted output lets hidden units learn useful features of their own (F-A0-017, F-S1-039). Earlier reverse-mode work is often named as prior, but that is not checked here. [src: src-backprop-1986]

## In numbers

The XOR network of B-mlp at input (2, 1) with target 0. Forward: `z₁ = (3, 2)`, `h₁ = (3, 2)`, `y = 3 − 4 = −1`, so `L = 1`.

Back: `δ₂ = 2 (−1 − 0) = −2`. Then `∂L/∂W₂ = (−6, −4)`; the first entry is DR-L3b-013. Next `W₂ᵀ δ₂ = (−2, 4)`, both units are on, so `δ₁ = (−2, 4)` and `∂L/∂W₁ = [[−4, −2], [8, 4]]`; the 8 is DR-L3b-012.

For 784 to 100 to 10 the backward pass costs 80400 multiply-adds (DR-L3b-014), about 1.01 times the forward pass (DR-L3b-015), against 159020 forward passes by nudging.

## In code

`backprop` walks the layers back; `byTape` gets the same slopes for a tanh network from the tape; `backwardMultiplyAdds` counts the cost.

Uses: `Mlp`, `ActivationFunctions`, `Autodiff`

```java
package atlas;

/** Every knob's slope from one pass forward and one back. */
public class Backprop {
    /** The slopes of the loss in every W, every b and the input. */
    public static class Slopes {
        public double[][][] w;
        public double[][] b;
        public double[] x;
    }

    /** Loss L = Σ (y_i − t_i)² of the network of B-mlp at x.
     *  Walk back: δ = ∂L/∂z of a layer; the layer's W gets
     *  δ times its input, its b gets δ, and the layer below
     *  gets Wᵀ δ times the slope of its bend. */
    public static Slopes backprop(String kind, double[][][] w,
            double[][] b, double[] x, double[] t) {
        double[][] all = Mlp.forward(kind, w, b, x);
        int layers = w.length;
        double[] y = all[2 * layers - 1];
        double[] delta = new double[y.length];
        for (int i = 0; i < y.length; i++) {
            delta[i] = 2 * (y[i] - t[i]); // the last layer is not bent
        }
        Slopes s = new Slopes();
        s.w = new double[layers][][];
        s.b = new double[layers][];
        for (int k = layers - 1; k >= 0; k--) {
            double[] in = k == 0 ? x : all[2 * k - 1];
            s.w[k] = new double[delta.length][in.length];
            for (int i = 0; i < delta.length; i++) {
                for (int j = 0; j < in.length; j++) {
                    s.w[k][i][j] = delta[i] * in[j];
                }
            }
            s.b[k] = delta.clone();
            double[] back = new double[in.length];
            for (int j = 0; j < in.length; j++) {
                for (int i = 0; i < delta.length; i++) {
                    back[j] += w[k][i][j] * delta[i];
                }
            }
            if (k == 0) {
                s.x = back;
            } else {
                double[] z = all[2 * k - 2];
                for (int j = 0; j < back.length; j++) {
                    back[j] *= ActivationFunctions.slope(kind, z[j]);
                }
                delta = back;
            }
        }
        return s;
    }

    /** The same slopes for a tanh network, found by recording
     *  every sum and product on a tape (B-autodiff): a second
     *  model built another way. Order: each layer's W row by
     *  row, then its b. */
    public static double[] byTape(double[][][] w, double[][] b,
            double[] x, double[] t) {
        Autodiff.Tape tape = new Autodiff.Tape();
        int[] h = new int[x.length];
        for (int j = 0; j < x.length; j++) {
            h[j] = tape.input(x[j]);
        }
        int count = 0;
        int[][][] wi = new int[w.length][][];
        int[][] bi = new int[w.length][];
        for (int k = 0; k < w.length; k++) {
            wi[k] = new int[w[k].length][];
            bi[k] = new int[w[k].length];
            for (int i = 0; i < w[k].length; i++) {
                wi[k][i] = new int[w[k][i].length];
                for (int j = 0; j < w[k][i].length; j++) {
                    wi[k][i][j] = tape.input(w[k][i][j]);
                    count++;
                }
                bi[k][i] = tape.input(b[k][i]);
                count++;
            }
        }
        for (int k = 0; k < w.length; k++) {
            int[] next = new int[w[k].length];
            for (int i = 0; i < w[k].length; i++) {
                int z = bi[k][i];
                for (int j = 0; j < h.length; j++) {
                    z = tape.add(z, tape.mul(wi[k][i][j], h[j]));
                }
                next[i] = k == w.length - 1 ? z : tape.tanh(z);
            }
            h = next;
        }
        int loss = tape.input(0);
        int minusOne = tape.input(-1);
        for (int i = 0; i < h.length; i++) {
            int gap = tape.add(h[i], tape.mul(minusOne, tape.input(t[i])));
            loss = tape.add(loss, tape.mul(gap, gap));
        }
        double[] g = Autodiff.autodiff(tape, loss);
        double[] out = new double[count];
        int n = 0;
        for (int k = 0; k < w.length; k++) {
            for (int i = 0; i < w[k].length; i++) {
                for (int j = 0; j < w[k][i].length; j++) {
                    out[n++] = g[wi[k][i][j]];
                }
                out[n++] = g[bi[k][i]];
            }
        }
        return out;
    }

    /** Multiply-adds of the backward pass for one input: δ times
     *  the input for every W, and Wᵀ δ for every layer but the
     *  first, whose input needs no slope for training. */
    public static long backwardMultiplyAdds(long[] widths) {
        long total = 0;
        for (int k = 1; k < widths.length; k++) {
            long cost = widths[k] * widths[k - 1];
            total += k == 1 ? cost : 2 * cost;
        }
        return total;
    }
}
```

## On the shelf

PyTorch: `loss.backward()` fills `.grad` of every tensor that asked for slopes.

## Referee

`BkBackprop`: every slope in W, b and x against exact forward mode, one run per knob, on whole-number ReLU and straight networks; tanh networks within a derived rounding bound; the tape slopes of a one-layer network; the backward cost counted, 80400 for 784 to 100 to 10; at the XOR kink the one-sided slopes differ; the worked slopes.
