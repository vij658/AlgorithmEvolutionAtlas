<!-- V1 · 2026-12-23 16:15 CST -->
# PR-P3-007 · Normalising with a batch of two

## The ask

A layer's batch normalisation works well with batches of 64. Memory runs short and the batch drops to two rows, then to one. Show what batch normalisation gives for a batch of two rows (7, 100, 0.2) and (3, 900, 0.1), and for the first row alone. Then layer-normalise the single examples (2, 4, 6) and (1, 5, 9). Finally, say what a running mean with rate 0.1 is for, and how far it has got after three batches.

## The walk

- B-batch-norm scales each column by the mean and variance of the rows in the batch, then lets two learned knobs per column undo it; `running` keeps averages for test time, when there is no batch.
- B-layer-norm turns the same scaling sideways: each example is scaled by the mean and variance of its own features, so the batch never enters.

## The answer

In a batch of two, each column's mean sits halfway between the two values and its deviation is half their gap. So every value becomes plus or minus one, whatever the gap was. The class prints it: 7 against 3 becomes about 0.9999988 (DR-P3-032), 100 against 900 becomes −1 and 1, and 0.2 against 0.1 becomes about 0.998 (DR-P3-033), short of 1 only because of the small ε under the root. What survives is which row was bigger, nothing about by how much, and the next layer sees nearly the same inputs on every batch. With one row it is worse: every column minus its own mean is 0, so the layer outputs zeros and its slopes vanish.

Layer normalisation never looks across rows. The example (2, 4, 6) has mean 4, and the 6 becomes about 1.2247; the example (1, 5, 9) has mean 5 and a spread twice as large, and its 9 becomes about 1.2247 too (DR-P3-034). Each example is put on the same scale by its own numbers, so a batch of one is as good as a batch of a thousand, and a sequence can be scaled one position at a time.

Batch normalisation also needs the running averages, because at test time one example arrives alone. They update as kept ← 0.9 · kept + 0.1 · seen. Starting from 0 with batches of mean 5, three updates reach only 5 · (1 − 0.9³), about 1.355 (DR-P3-035): the average needs tens of batches before it can stand in for the real mean, and a model tested too early is scaled by the wrong numbers.

Keep in memory: batch statistics need a batch; with tiny batches or sequences, scale each example by itself.

```java
import atlas.*;
import java.util.Arrays;

/** PR-P3-007: batch norm with batches of two and one, and layer norm. */
public class TinyBatches {
    public static void main(String[] args) {
        double eps = 1e-5;
        double[][] two = {{7, 100, 0.2}, {3, 900, 0.1}};
        System.out.println("batch of two:");
        for (double[] row : BatchNorm.normalise(two, eps)) {
            System.out.println("  " + Arrays.toString(row));
        }
        double[][] one = {{7, 100, 0.2}};
        System.out.println("batch of one: "
                + Arrays.toString(BatchNorm.normalise(one, eps)[0]));
        double[] g = {1, 1, 1}, b = {0, 0, 0};
        System.out.println("layer norm of (2, 4, 6): "
                + Arrays.toString(LayerNorm.layerNorm(new double[] {2, 4, 6}, g, b, eps)));
        System.out.println("layer norm of (1, 5, 9): "
                + Arrays.toString(LayerNorm.layerNorm(new double[] {1, 5, 9}, g, b, eps)));
        double[] kept = {0};
        for (int t = 0; t < 3; t++) {
            kept = BatchNorm.running(kept, new double[] {5}, 0.1);
        }
        System.out.println("running mean after 3 batches of mean 5, from 0: " + kept[0]);
    }
}
```

Uses: `BatchNorm`, `LayerNorm`.
