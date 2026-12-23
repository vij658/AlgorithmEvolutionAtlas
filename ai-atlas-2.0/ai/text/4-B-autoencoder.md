<!-- V1 · 2026-12-23 16:20 CST -->
# B-autoencoder · Autoencoders

Layer 4 · level 8 · keep or derive: DERIVE

## The pressure

B-principal-components keeps the best flat directions, but much data lies on curves: faces, handwriting, sounds. Flat directions need many components to follow a curve. B-backprop can train any network to fit a target; what is missing is a target when there are no labels.

## The block

**Picture.** A funnel and a mirror image of it. The encoder squeezes each input through a narrow neck of r numbers, the code; the decoder widens it back to the full size. Training compares the rebuilt input with the original, so the neck must keep whatever matters most for rebuilding.

**Rule.** `code = f(W₁ x + b₁)`, `x̂ = W₂ code + b₂`, with W₁: (r × d), W₂: (d × r), r < d and a bend f, trained to make the mean of `‖x̂ − x‖²` small. The input is its own target.

**Cost.** A forward pass: 2·r·d multiply-adds; the backward pass about the same again (B-backprop). Memory: 2·r·d + r + d knobs.

**Breaks when.** The neck is as wide as the input: the net can copy and learns nothing. With no bend (f flat) it can do no better than principal components; a program can compare its error with B-principal-components' missed variance. And nothing makes the codes between training points mean anything, so it cannot generate new data.

**Unlocks.** B-variational-autoencoder.

## Logic, Fact and Story

**Logic** Without a bend, `x̂ = W₂W₁ x + (W₂b₁ + b₂)`: one matrix of rank at most r plus a shift. By B-principal-components the best such map misses exactly the variance outside the top r directions, so the trained error can approach that floor but never pass it. Each output is then a line in the input, so B-mean-squared-error scores it one output at a time. A bend lets the code follow a curve, and only then can an autoencoder beat the flat floor.

**Fact** none.

**Story** [label: documented] In Science in July 2006 Hinton and Salakhutdinov showed that deep autoencoders, squeezing data through a small central code, can be trained if each layer is first pretrained on its own, and that they rebuilt data better than principal components, for example with a 30-number code for handwritten digits (F-S1-106). The idea of rebuilding the input through a narrow layer is older; its first use is not checked here. [src: src-hinton-salakhutdinov-2006]

## In numbers

On the five points of B-principal-components, the best flat rebuild from one number misses `0.04` per point (DR-L4b-014). A flat autoencoder d = 2 → r = 1 → 2, trained with step 0.01 from seed 5, has error 0.0438 after 10 passes over the data, 0.0425 after 100, 0.0412 after 500 and 0.0405 after 2,000: it creeps down to the floor and does not pass it.

## In code

Uses: `Backprop`, `Mlp`, `MatrixAsMap`, `MeanSquaredError`, `PrincipalComponents`

```java
package atlas;

/** Squeeze the input into a short code and learn to rebuild it. */
public class Autoencoder {
    /** Weights {encoder, decoder} and shifts of a network
     *  d → r → d of the given bend, trained by B-backprop to
     *  rebuild each row of x, one row at a time. */
    public static class Net {
        public double[][][] w;
        public double[][] b;
        public String kind;
    }

    public static Net autoencoder(double[][] x, int r, String kind,
            int epochs, double eta, long seed) {
        int d = x[0].length;
        java.util.Random rnd = new java.util.Random(seed);
        Net net = new Net();
        net.kind = kind;
        net.w = new double[][][] {new double[r][d], new double[d][r]};
        net.b = new double[][] {new double[r], new double[d]};
        for (double[][] layer : net.w) {
            for (double[] row : layer) {
                for (int j = 0; j < row.length; j++) {
                    row[j] = 0.5 * (rnd.nextDouble() - 0.5);
                }
            }
        }
        for (int e = 0; e < epochs; e++) {
            for (double[] row : x) {
                Backprop.Slopes s = Backprop.backprop(kind, net.w, net.b, row, row);
                for (int k = 0; k < 2; k++) {
                    for (int i = 0; i < net.w[k].length; i++) {
                        for (int j = 0; j < net.w[k][i].length; j++) {
                            net.w[k][i][j] -= eta * s.w[k][i][j];
                        }
                        net.b[k][i] -= eta * s.b[k][i];
                    }
                }
            }
        }
        return net;
    }

    /** The code of one row: the encoder's output, r numbers. */
    public static double[] code(Net net, double[] row) {
        return Mlp.forward(net.kind, net.w, net.b, row)[1];
    }

    /** Mean over rows of the squared rebuilding error, summed over
     *  the d outputs. For a flat (linear) net the whole thing is
     *  one matrix M = W₂W₁ and shift c = W₂b₁ + b₂, so output j is
     *  a line in the input and B-mean-squared-error scores it. */
    public static double linearError(Net net, double[][] x) {
        int d = x[0].length;
        double[][] m = MatrixAsMap.compose(net.w[1], net.w[0]);
        double[] c = MatrixAsMap.matrixAsMap(net.w[1], net.b[0]);
        double sum = 0;
        for (int j = 0; j < d; j++) {
            double[] target = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                target[i] = x[i][j];
            }
            sum += MeanSquaredError.meanSquaredError(m[j], c[j] + net.b[1][j], x, target);
        }
        return sum;
    }

    /** The floor no flat net with an r-number code can beat:
     *  what the first r principal directions miss. */
    public static double floor(double[][] x, int r) {
        return PrincipalComponents.droppedVariance(x, r, 200);
    }
}
```

## On the shelf

PyTorch has no autoencoder class: write the encoder and the decoder as two `torch.nn.Module` objects (for example `torch.nn.Linear` layers) and train with `torch.nn.MSELoss` against the input itself.

## Referee

none: cited
