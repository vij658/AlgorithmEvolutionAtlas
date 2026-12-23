<!-- V1 · 2026-12-23 15:25 CST -->
# PR-P2-002 · Many heads with fewer keys

## The ask

A layer has 8 query heads, each 64 wide. When may key and value heads be shared without changing the output at all, and how much does sharing save when it does change the model?

## The walk

B-multi-head-attention gives every head its own query, key and value maps, then joins the heads and mixes them. B-grouped-query-attention keeps all the query heads but lets neighbours use one key map and one value map.

## The answer

The output is the same when the heads in a group already had equal key and value maps: the grouped form only stops computing and storing the copies. The program builds two heads with equal keys and values and unequal queries, and compares the two classes.

```java
import atlas.*;
import java.util.Arrays;

public class SharedKeys {
    public static void main(String[] args) {
        double[][] x = {{1, 0}, {0, 1}, {1, 1}};
        double[][] a = {{1, 0}};
        double[][] b = {{0, 1}};
        double[][][] q = {a, b};
        double[][] shared = {{1, 1}};
        double[][][] k = {shared, shared};
        double[][] mix = {{1, 0}, {0, 1}};
        double[][] full = MultiHeadAttention.multiHeadAttention(x, q, k, k, mix);
        double[][] grouped = GroupedQueryAttention.groupedQueryAttention(
                x, q, new double[][][] {shared}, new double[][][] {shared}, mix);
        System.out.println(Arrays.deepEquals(full, grouped));
    }
}
```

A trained model with a set per head has unequal maps, so choosing groups means training a different, smaller model, and only a test on held-out text says what it lost.

What is saved, per token and layer: a set per head keeps 1024 numbers (drill DR-P2-006); two groups keep 256 (drill DR-P2-007). Weights fall too. With d = 512 the four maps of the full form hold 1048576 weights (drill DR-L2a-006), and with two groups the layer holds 655360 (drill DR-P2-008).

The work of scoring does not fall: every query head still compares itself with every open position.
