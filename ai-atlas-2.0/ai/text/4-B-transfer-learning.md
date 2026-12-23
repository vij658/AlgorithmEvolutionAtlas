<!-- V1 · 2026-12-23 16:18 CST -->
# B-transfer-learning · Transfer learning

Layer 4 · level 6 · keep or derive: DERIVE

## The pressure

A deep stack of B-convolution layers has tens of thousands of knobs or more. With a few hundred labelled pictures, B-backprop on all of them fits the noise of those few pictures. Yet the bottom layers of any picture network learn much the same things, edges and blobs and textures, whatever the task.

## The block

**Picture.** A cook who moves to a new restaurant does not relearn how to hold a knife; only the menu is new. Keep the lower layers of a network trained on a large task as they are, put a new top layer on them, and train only that top on the small task.

**Rule.** For a network of layers 0 to L − 1, keep layers `k < frozen` unchanged and take steps `θ_k ← θ_k − η · ∇_θk L` only for `k ≥ frozen`. With all convolutions frozen and one new linear layer from c numbers to m classes, the trained knobs are `c·m + m`.

**Cost.** The forward pass is unchanged. The backward pass need not form the slopes of frozen weights at all, and their outputs can be computed once per picture and stored.

**Breaks when.** The new task is far from the old one (X-ray images after photographs of pets): the kept features no longer fit, and the error of the new top stays high; a program can compare the error with the bottom frozen and with it retrained.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Derive it from B-backprop: the slopes of every layer come out of one backward pass, and nothing obliges a step to use all of them. Leaving some out is a choice of which knobs may move. With the bottom frozen, the network is the fixed map of the bottom followed by a small trainable model, so the number of free knobs falls to the head's, and B-overfitting-regularisation's rule (fewer free knobs, less memorised noise) does the rest. A gentler variant, fine-tuning, unfreezes the upper layers later with a small η.

**Fact** F-S1-045 (as of 2026-12-23): the 2014 paper below.

**Story** [label: documented] In 2014 Yosinski, Clune, Bengio and Lipson measured layer by layer how general the features of a deep convolutional network are. They found that transfer weakens as the tasks grow apart and that starting from transferred layers helps even after fine-tuning (F-S1-045). Reusing trained networks is older; this was a careful measure of it. [src: src-yosinski-2014]

## In numbers

Two convolutions of 3 × 3, from 3 colour channels to 64 and from 64 to 64, are kept: `(3·3·3 + 1)·64 + (3·3·64 + 1)·64 = 38,720` knobs (DR-L4a-013). A new head from 64 numbers to 10 classes has `64·10 + 10 = 650` (DR-L4a-014). Training only the head moves 650 of 39,370 knobs, a share of about 0.0165 (DR-L4a-015).

## In code

`transferLearning` steps only the layers from `frozen` up, so the frozen weights come back bit for bit as they went in; `loss` scores the result; `knobs` is the count above.

Uses: `Backprop`, `Mlp`, `Convolution`

```java
package atlas;

/** Keep the lower layers of a trained network; train the top. */
public class TransferLearning {
    /** The weights and shifts of a network of B-mlp. */
    public static class Net {
        public double[][][] w;
        public double[][] b;
    }

    /** Plain gradient steps on the squared error of B-backprop,
     *  one example at a time, that change only the layers from
     *  index `frozen` up. Layers below `frozen` are copied as they
     *  came: their slopes are found but never used. */
    public static Net transferLearning(String kind, Net start,
            double[][] xs, double[][] ts, int frozen, double eta,
            int epochs) {
        Net n = copy(start);
        for (int e = 0; e < epochs; e++) {
            for (int i = 0; i < xs.length; i++) {
                Backprop.Slopes s = Backprop.backprop(kind, n.w, n.b,
                        xs[i], ts[i]);
                for (int k = frozen; k < n.w.length; k++) {
                    for (int r = 0; r < n.w[k].length; r++) {
                        for (int c = 0; c < n.w[k][r].length; c++) {
                            n.w[k][r][c] -= eta * s.w[k][r][c];
                        }
                        n.b[k][r] -= eta * s.b[k][r];
                    }
                }
            }
        }
        return n;
    }

    /** The mean squared error of the network over the examples. */
    public static double loss(String kind, Net n, double[][] xs,
            double[][] ts) {
        double sum = 0;
        for (int i = 0; i < xs.length; i++) {
            double[] y = Mlp.mlp(kind, n.w, n.b, xs[i]);
            for (int j = 0; j < y.length; j++) {
                sum += (y[j] - ts[i][j]) * (y[j] - ts[i][j]);
            }
        }
        return sum / xs.length;
    }

    /** {frozen knobs, trained knobs}: convolutions of side k[l]
     *  from c[l] to c[l + 1] channels are kept, and one new linear
     *  layer from c[last] numbers to `classes` outputs is trained. */
    public static long[] knobs(int[] k, int[] c, int classes) {
        long frozen = 0;
        for (int l = 0; l < k.length; l++) {
            frozen += Convolution.parameters(k[l], c[l], c[l + 1]);
        }
        long head = Convolution.denseParameters(c[k.length], classes);
        return new long[] {frozen, head};
    }

    private static Net copy(Net a) {
        Net n = new Net();
        n.w = new double[a.w.length][][];
        n.b = new double[a.b.length][];
        for (int k = 0; k < a.w.length; k++) {
            n.w[k] = new double[a.w[k].length][];
            for (int r = 0; r < a.w[k].length; r++) {
                n.w[k][r] = a.w[k][r].clone();
            }
            n.b[k] = a.b[k].clone();
        }
        return n;
    }
}
```

## On the shelf

In PyTorch, set `requires_grad` to `False` on the kept parameters (or call `requires_grad_(False)` on the kept modules) and give the optimiser only the parameters of the new head.

## Referee

none: cited
