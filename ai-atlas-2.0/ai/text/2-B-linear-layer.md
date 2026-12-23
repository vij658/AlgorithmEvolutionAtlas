<!-- V3 · 2026-12-23 15:38 CST -->
# B-linear-layer · The linear layer

Layer 2 · level 2 · keep or derive: KEEP

## The pressure

One line gives one number. Ask the same inputs for a price, a delivery time and a risk score, and you are writing the same weighted sum three times with three sets of knobs.

## The block

**Picture.** A row of mixing desks. Every output listens to every input through its own set of volume knobs, then adds its own offset. Lay the sets side by side as rows and you have one matrix.

**Rule.** `y = W x + b`

- `x`: the input, n numbers
- `W`: the weights, m rows and n columns, written (m × n)
- `b`: one shift per output, m numbers
- `y`: the output, m numbers

Row i of W with `b_i` is a B-linear-model of its own.

**Cost.** `m n` multiply-adds for one input (A-matmul-cost) and `m n + m` knobs to store.

**Breaks when.** The answer bends. XOR wants 0 at (0, 0) and (1, 1) and 1 at (0, 1) and (1, 0). Both pairs have the same midpoint, and a linear layer's value at a midpoint is the average of its values at the two ends, so it would need to be 0 and 1 at once. A program can compare the target at a midpoint with the average at the ends.

**Unlocks.** B-vectorised-batch, B-least-squares, B-activation-functions, B-mlp, B-convolution, B-embedding-lookup.

## Logic, Fact and Story

**Logic** A matrix keeps sums and scaling (A-matrix-as-map), so it cannot move zero: that is why the shift b is separate. Two layers in a row are still one layer:

`W₂(W₁ x + b₁) + b₂ = (W₂ W₁) x + (W₂ b₁ + b₂)`

Stacking linear layers therefore adds no new shapes. Layer 3 puts something between them.

**Fact** none.

**Story** [label: independent] A 1990 review by Widrow and Lehr calls Madaline I one of the earliest trainable layered networks: inputs fed a layer of adaptive units, each a weighted sum, whose outputs went on to fixed logic. Writing a whole layer as one matrix came later. [src: src-widrow-lehr-1990]

## In numbers

Take `W = [[2, −1, 0], [1, 1, 1]]`, `b = (1, −2)` and `x = (3, 4, 5)`. The first output is 3 (DR-L2a-009) and the second is 10 (DR-L2a-010). This layer has 8 knobs (DR-L2a-012).

A layer from 784 inputs to 10 outputs has 7850 knobs (DR-A0-001) and costs 7840 multiply-adds for each input (DR-L2a-011).

## In code

`linearLayer` uses one matrix product. `oneModelPerOutput` calls a line per output and gives the same numbers.

Uses: `MatrixAsMap`, `LinearModel`, `MatmulCost`

```java
package atlas;

/** Many weighted sums at once: one matrix and one shift. */
public class LinearLayer {
    /** y = W x + b: W is (m × n), x has n numbers, y has m. */
    public static double[] linearLayer(
            double[][] w, double[] b, double[] x) {
        if (w.length != b.length) {
            throw new IllegalArgumentException("sizes differ");
        }
        double[] y = MatrixAsMap.matrixAsMap(w, x);
        for (int i = 0; i < y.length; i++) {
            y[i] += b[i];
        }
        return y;
    }

    /** The same answer, one line with knobs per output. */
    public static double[] oneModelPerOutput(
            double[][] w, double[] b, double[] x) {
        double[] y = new double[w.length];
        for (int i = 0; i < w.length; i++) {
            y[i] = LinearModel.linearModel(w[i], b[i], x);
        }
        return y;
    }

    /** Knobs of a layer to m outputs from n inputs: m·n + m. */
    public static long parameters(long m, long n) {
        return m * n + m;
    }

    /** Multiply-adds for one input: W (m × n) times x. */
    public static long multiplyAdds(long m, long n) {
        return MatmulCost.matmulCost(m, n, 1);
    }
}
```

## On the shelf

PyTorch: `torch.nn.Linear`.

## Referee

`BkLinearLayer`: y = W x + b against exact whole-number sums, and against one linear model per row; m n + m knobs and m n multiply-adds, counted; zero in gives the shift out; two layers fold into one; on the XOR corners every layer's ends add to the same, which a cut after the layer breaks; the worked numbers.
