<!-- V1 · 2026-12-23 15:41 CST -->
# PR-P2-001 · Three inputs through one layer in one product

## The ask

A layer maps three numbers to two with the rows (2, −1, 0) and (1, 1, 1) and the shifts 1 and −2. Send the three inputs (3, 4, 5), (1, 0, 2) and (0, 2, 1) through it, once with a loop over the rows and once as one matrix product. Show that the answers agree, and count the work and the bytes each way.

## The walk

- B-linear-layer gives one input its two outputs: one weighted sum per row of the weights, plus that row's shift.
- B-vectorised-batch stacks the three inputs as the rows of one (3 × 3) matrix X and computes X·Wᵀ, then adds the shifts to every row. Its `oneByOne` method is the loop it replaces.

## The answer

The first input gives (3, 10), as on the layer's page (DR-L2a-009, DR-L2a-010). The second gives 2·1 − 0 + 0 + 1 = 3 (DR-P2-001) and 1 + 0 + 2 − 2 = 1 (DR-P2-002). The third gives 0 − 2 + 0 + 1 = −1 (DR-P2-003) and 0 + 2 + 1 − 2 = 1 (DR-P2-004). The loop and the product print the same table, because each entry of X·Wᵀ is the dot product of one input row with one weight row, which is exactly what the loop computes.

The layer has 2·3 + 2 = 8 knobs (DR-L2a-012). Either way the work is 3 · 2 · 3 = 18 multiply-adds (DR-P2-005): the product does not save arithmetic. What it saves is traffic. The loop fetches the six weights again for every row, so with 8 bytes a number it moves 8 · 3 · (6 + 3 + 2) = 264 bytes (DR-P2-006). The product reads the batch, the weights once and writes the answers: 8 · (9 + 6 + 6) = 168 bytes (DR-P2-007). At this size the gap is small; at 100 rows through a 1000 by 1000 layer it is 801,600,000 bytes against 9,600,000 (DR-L2a-029, DR-L2a-030), and memory, not arithmetic, sets the loop's speed.

```java
import atlas.*;
import java.util.Arrays;

/** PR-P2-001: three inputs through one layer, looped and as one product. */
public class BatchInOneProduct {
    public static void main(String[] args) {
        double[][] w = {{2, -1, 0}, {1, 1, 1}};
        double[] b = {1, -2};
        double[][] x = {{3, 4, 5}, {1, 0, 2}, {0, 2, 1}};
        double[][] fast = VectorisedBatch.vectorisedBatch(w, b, x);
        double[][] slow = VectorisedBatch.oneByOne(w, b, x);
        for (int i = 0; i < x.length; i++) {
            System.out.println(Arrays.toString(x[i]) + " -> "
                    + Arrays.toString(fast[i]));
        }
        System.out.println("same as the loop: "
                + Arrays.deepEquals(fast, slow));
        System.out.println("knobs " + LinearLayer.parameters(2, 3)
                + ", multiply-adds per row "
                + LinearLayer.multiplyAdds(2, 3));
    }
}
```

Uses: `VectorisedBatch`, `LinearLayer`.
