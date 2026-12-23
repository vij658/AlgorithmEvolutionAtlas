<!-- V2 · 2026-12-23 15:47 CST -->
# B-tensor-parallel · Splitting one layer across devices

Layer 3 · level 13 · keep or derive: DERIVE

## The pressure

One layer can be too large for a device, or its matrix product too slow. Splitting the batch or giving whole layers to devices does not help: the layer itself must be cut.

## The block

**Picture.** A wide hidden layer is a row of many small units. Give each device some of them. Each computes its units on the same input, and the devices add their outputs once at the end.

**Rule.** `f(X) = relu(X·W1ᵀ)·W2ᵀ = Σ_k relu(X·W1_kᵀ)·W2_kᵀ`: X is (n × d), W1 is (h × d) cut into rows W1_k, W2 is (d × h) cut into the matching columns W2_k.

**Cost.** multiply-adds per device 2·n·d·⌈h/k⌉ on k devices; weights per device 1/k; one exchange that sums (n × d) numbers, and another on the way back.

**Breaks when.** the function between the two matrices mixes units, such as a normalisation across the hidden width; or k exceeds h; or the exchange takes longer than the computation it saved.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Cut W1 by rows: each device gets its own hidden columns. An entrywise relu looks at one unit at a time, so it needs nothing from other devices. The second product is a sum over hidden units (ai/A-matmul-cost), so each device sums over its own units and the partial outputs add up to the whole. Cutting the first matrix one way and the second the other way saves the exchange in the middle.

**Fact** F-S1-032: Megatron-LM split the matrices within a transformer layer over several GPUs and added a few communication steps, reaching 8.3 billion parameters, as of 2026-12-23.

**Story** [label: documented] Shoeybi and others used cuts inside each layer to train models that did not fit on one device [src: src-shoeybi-2019].

## In numbers

With n = 1024, d = 512, h = 2048 one device does 2147483648 multiply-adds. On 4 devices each does 536870912 (drill DR-L3b-007). In a small random case the class gives the same output on 1 and 4 devices up to float rounding.

## In code

Uses: `QueryKeyValue`

```java
package atlas;

/** A two-matrix block with its hidden units shared out: one exchange, a sum, at the end. */
public class TensorParallel {
    /** relu(x w1^T) w2^T; x is (n x d), w1 is (h x d), w2 is (d x h). Device k holds some of the h units. */
    public static double[][] tensorParallel(double[][] x, double[][] w1, double[][] w2, int devices) {
        int h = w1.length;
        double[][] sum = new double[x.length][w2.length];
        for (int k = 0; k < devices; k++) {
            int from = h * k / devices;
            int to = h * (k + 1) / devices;
            if (from == to) {
                continue;
            }
            double[][] rows = java.util.Arrays.copyOfRange(w1, from, to);
            double[][] columns = new double[w2.length][];
            for (int r = 0; r < w2.length; r++) {
                columns[r] = java.util.Arrays.copyOfRange(w2[r], from, to);
            }
            double[][] hidden = QueryKeyValue.linear(x, rows);
            for (double[] row : hidden) {
                for (int c = 0; c < row.length; c++) {
                    row[c] = Math.max(0, row[c]);
                }
            }
            double[][] part = QueryKeyValue.linear(hidden, columns);
            for (int i = 0; i < sum.length; i++) {
                for (int c = 0; c < sum[i].length; c++) {
                    sum[i][c] += part[i][c];
                }
            }
        }
        return sum;
    }

    /** Multiply-adds of the busiest device for n rows: two products over its share of the units. */
    public static long multiplyAdds(long n, long d, long h, long devices) {
        return 2 * n * d * ((h + devices - 1) / devices);
    }
}
```

## On the shelf

`torch.distributed.tensor.parallel`. On AWS: the model parallelism library of Amazon SageMaker AI.

## Referee

`BkTensorParallel` (exhaustive): on integers every device count to h+2 gives the output of plain loops over units, the busiest share is counted, the page numbers, and a mixing function differing.
