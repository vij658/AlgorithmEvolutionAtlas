<!-- V3 · 2026-12-23 15:28 CST -->
# B-forward-operation-count · Counting the work of one pass

Layer 2 · level 11 · keep or derive: KEEP

## The pressure

Time and money follow the arithmetic done. The weight count alone misses the attention scores, which grow with the square of the text.

## The block

**Picture.** Each token passes once through nearly every weight. On top, each token is compared with every earlier one in every layer.

**Rule.** `W(n) = L·(4·n·d² + n·(n+1)·d + 2·n·d·dff) + n·V·d` multiply-adds for n tokens, with the symbols of B-parameter-count. n·(n+1)·d is scores plus averages over the n·(n+1)/2 open pairs.

**Cost.** the count itself; a multiply-add is often counted as two floating operations.

**Breaks when.** a model is sparse, has grouped heads or runs the head for the last position only, so that a count of the products it makes differs from the formula.

**Unlocks.** B-compute-budget.

## Logic, Fact and Story

**Logic** A matrix used on a vector does one multiply-add per weight. So each token costs about one per matrix weight, the tied table counted once in the head. Attention adds L·d·n·(n+1), which holds no weights. Norms, softmax and the other steps outside matrix products are left out. The count is of work needed: the plain loops in the classes here do more.

**Fact** F-S1-109: Kaplan and others counted about two floating operations per parameter per token forward and about six per token in training, as of 2026-12-23.

**Story** [label: documented] Kaplan and others used such counts to measure compute [src: src-kaplan-2020].

## In numbers

For n = 1000, V = 50000, d = 512, L = 6 and dff = 2048 the pass takes 47549440000 multiply-adds (drill DR-L2b-010). The model has 44474368 matrix weights, so the weight part is 44474368000 and the pair part, 6 × 512 × 1000 × 1001 = 3075072000, is about 6 percent.

## In code

Uses: `ParameterCount`

```java
package atlas;

/** Multiply-adds of the matrix products of one forward pass of the decoder model over n tokens. */
public class ForwardOperationCount {
    /** Masked attention: a pair (i, j) with j <= i costs d to score and d to average, over all heads. */
    public static long forwardOperationCount(long n, long vocabulary, long d, long layers, long dff) {
        long maps = n * (4 * d * d);
        long pairs = n * (n + 1) / 2;
        long attention = 2 * pairs * d;
        long feedForward = n * (2 * d * dff);
        long head = n * vocabulary * d;
        return layers * (maps + attention + feedForward) + head;
    }

    /** Weights that sit in a matrix, the tied table once: close to all of them. */
    public static long matrixWeights(long vocabulary, long d, long layers, long dff) {
        return ParameterCount.parameterCount(vocabulary, d, layers, dff) - layers * (dff + 5 * d) - 2 * d;
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkForwardOperationCount`: a token by token walk over the matrix products equals the formula on small models; grouped keys or a last-only head differ; the page numbers.
