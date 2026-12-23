<!-- V3 · 2026-12-23 15:42 CST -->
# B-vectorised-batch · A batch as one matrix

Layer 2 · level 3 · keep or derive: DERIVE

## The pressure

A loop that sends one example at a time through a layer does the arithmetic right and the moving wrong: when the weight matrix is large, it is fetched from memory again for every single example.

## The block

**Picture.** A cook who walks to the pantry for flour once for every pancake. Line up a hundred bowls, fetch the flour once, and fill them all.

**Rule.** `Y = X Wᵀ + b`

- `X` (B × n): a batch of B examples, one per row
- `W` (m × n): the weights; `Wᵀ` is W turned, (n × m)
- `b`: m shifts, added to every row
- `Y` (B × m): one row of answers per example

**Cost.** `B m n` multiply-adds, as in the loop. Bytes moved: the loop about `8 B m n`, the product about `8 (B n + m n + B m)`.

**Breaks when.** The weights stay in fast memory anyway, so the loop loses little. Or the batch itself no longer fits, and X is fetched again. A program can compare both time floors for its sizes.

**Unlocks.** B-minibatch-sgd.

## Logic, Fact and Story

**Logic** Derived from three parts. Row i of `X Wᵀ` holds the sums `Σ_j x_ij w_kj`, one for each output k: exactly `W x_i`, so the loop and the product give equal answers (B-linear-layer). Both do `B m n` multiply-adds (A-matmul-cost). Only the traffic differs, and A-data-movement says time is at least the larger of work over arithmetic rate and bytes over bandwidth. So count the bytes.

**Fact** none.

**Story** [label: unknown] Who first stacked a batch of examples into one matrix product to run a network is not known to this book.

## In numbers

Take 1000 inputs, 1000 outputs and a batch of 100, on a made-up machine that does 8 multiply-adds and moves 16 bytes in each tick.

- Both ways do 100 million multiply-adds (DR-L2a-028).
- The loop moves 801.6 million bytes (DR-L2a-029) and waits for memory: at least 50.1 million ticks (DR-L2a-031).
- The one product moves 9.6 million bytes (DR-L2a-030) and waits for arithmetic: 12.5 million ticks (DR-L2a-032).
- That is about 4 times faster (DR-L2a-033) for the same answers.

## In code

`oneByOne` is the loop, `vectorisedBatch` the single product; `loopTicks` and `batchTicks` give their time floors.

Uses: `MatrixAsMap`, `LinearLayer`, `MatmulCost`, `DataMovement`

```java
package atlas;

/** A batch as one matrix: rows in, rows out. */
public class VectorisedBatch {
    /** x is (B × n), one example per row; w is (m × n). The
     *  answer is (B × m) = x·wᵀ, with b added to every row. */
    public static double[][] vectorisedBatch(
            double[][] w, double[] b, double[][] x) {
        int m = w.length, n = w[0].length;
        double[][] turned = new double[n][m];
        for (int k = 0; k < m; k++) {
            for (int j = 0; j < n; j++) {
                turned[j][k] = w[k][j];
            }
        }
        double[][] y = MatrixAsMap.compose(x, turned);
        for (double[] row : y) {
            for (int k = 0; k < m; k++) {
                row[k] += b[k];
            }
        }
        return y;
    }

    /** The loop that the one product replaces. */
    public static double[][] oneByOne(
            double[][] w, double[] b, double[][] x) {
        double[][] y = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            y[i] = LinearLayer.linearLayer(w, b, x[i]);
        }
        return y;
    }

    /** Time floor in ticks, one row at a time, with w fetched
     *  again for every row; 8 bytes a number. */
    public static long loopTicks(long batch, long m, long n,
            long rate, long bandwidth) {
        long work = MatmulCost.matmulCost(batch, n, m);
        long bytes = 8 * batch
                * MatmulCost.numbersTouched(m, n, 1);
        return DataMovement.dataMovement(
                work, bytes, rate, bandwidth);
    }

    /** The same for one matrix product: w fetched once. */
    public static long batchTicks(long batch, long m, long n,
            long rate, long bandwidth) {
        long work = MatmulCost.matmulCost(batch, n, m);
        long bytes = 8 * MatmulCost.numbersTouched(batch, n, m);
        return DataMovement.dataMovement(
                work, bytes, rate, bandwidth);
    }
}
```

## On the shelf

PyTorch: `torch.matmul` on a batch of rows.

## Referee

`BkVectorisedBatch`: the product against exact whole-number sums and against the loop; B m n multiply-adds, counted; both time floors against a machine that counts every number moved; the worked numbers, 801.6 and 9.6 million bytes, 50.1 and 12.5 million ticks, about 4 times; when arithmetic is the floor the loop loses nothing.
