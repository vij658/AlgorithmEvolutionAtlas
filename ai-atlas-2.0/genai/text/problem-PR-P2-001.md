<!-- V1 · 2026-12-23 15:25 CST -->
# PR-P2-001 · One attention head worked by hand

## The ask

Three tokens have the vectors (1, 0), (0, 1) and (1, 1). The query, key and value maps all leave a vector unchanged. Find the weights of causal self-attention, and show what goes wrong without the mask.

## The walk

B-query-key-value makes three vectors per token. B-scaled-dot-product scores each query against each key and divides by √2. B-causal-mask shuts every key that comes later. B-self-attention does the three steps over one sequence.

## The answer

```java
import atlas.*;
import java.util.Arrays;

public class OneHead {
    public static void main(String[] args) {
        double[][] x = {{1, 0}, {0, 1}, {1, 1}};
        double[][] one = {{1, 0}, {0, 1}};
        double[][][] qkv = QueryKeyValue.queryKeyValue(x, one, one, one);
        System.out.println(Arrays.deepToString(
                ScaledDotProduct.weights(qkv[0], qkv[1], CausalMask.causalMask(3))));
        System.out.println(Arrays.deepToString(ScaledDotProduct.weights(qkv[0], qkv[1], null)));
        System.out.println(Arrays.deepToString(SelfAttention.selfAttention(x, one, one, one)));
    }
}
```

With the mask, 6 of the nine pairs are open (drill DR-P2-005).

- Token 1 sees only itself, so its weight is 1 and its output is (1, 0).
- Token 2 scores 0 against token 1 and 1 against itself. After dividing, its weight on itself is about 0.670 (drill DR-P2-002) and the rest goes to token 1.
- Token 3 scores 1, 1 and 2. It puts about 0.503 on itself (drill DR-P2-003) and about 0.248 on each earlier token (drill DR-P2-004).

Each output is the average of the values under these weights.

Without the mask the first row changes: token 1 now gives weight to tokens 2 and 3. In a model that learns to predict the next token, token 2 is the answer at position 1, so the model could copy it in training and would have nothing to copy when writing.
