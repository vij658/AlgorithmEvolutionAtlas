<!-- V2 · 2026-12-23 15:17 CST -->
# B-causal-mask · Hiding the future

Layer 2 · level 3 · keep or derive: KEEP

## The pressure

A model trained to guess token i + 1 while its attention can read token i + 1 only has to copy it. The training loss looks excellent and the model cannot write, since at writing time the next token does not exist.

## The block

**Picture.** A staircase of permissions. The first position sees itself; each later one sees itself and everything before. The upper right half of the score matrix is shut.

**Rule.** `allowed[i][j] = (j ≤ i)`; a shut entry is removed from the softmax, which is the same as adding −∞ to its score.

**Cost.** n·(n + 1)/2 open pairs out of n² for n tokens.

**Breaks when.** changing a later token changes the output at an earlier position. A program can test exactly that.

**Unlocks.** B-self-attention.

## Logic, Fact and Story

**Logic** A-sequence-factorisation writes the chance of a text as a product of P(x(i) | x(1) … x(i−1)). Factor i may use only the tokens before x(i). With the mask, the output at position i depends on positions up to i, so it can serve as the prediction for the next token, and one pass over n tokens scores all n factors at once. Every row still has its own position open, so the softmax always has something to weigh.

**Fact** none.

**Story** [label: documented] The first GPT paper trained a decoder-only transformer with masked self-attention to predict the next token [src: src-radford-2018].

## In numbers

For 8 tokens the mask opens 8 × 9 / 2 = 36 pairs and shuts 28 (drill DR-L2a-004). With the tokens (1, 0), (0, 1), (1, 1) used as queries, keys and values, the middle row weighs the first two 0.3302 and 0.6698 and the third 0.

## In code

Uses: `ScaledDotProduct`

```java
package atlas;

/** Position i may look at positions 0 to i, never later ones. */
public class CausalMask {
    public static boolean[][] causalMask(int n) {
        boolean[][] allowed = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j <= i; j++) {
                allowed[i][j] = true;
            }
        }
        return allowed;
    }

    public static double[][] causalAttention(double[][] q, double[][] k, double[][] v) {
        return ScaledDotProduct.scaledDotProduct(q, k, v, causalMask(q.length));
    }
}
```

## On the shelf

`torch.triu` builds the triangle of shut entries.

## Referee

`BkCausalMask`: the staircase and its open pairs up to 40 tokens; outputs match adding minus infinity; changing a later token leaves earlier rows bit for bit, though not without the mask; the page numbers.
