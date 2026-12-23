<!-- V4 · 2026-12-23 15:53 CST -->
# B-multi-head-attention · Several attention heads side by side

Layer 2 · level 6 · keep or derive: KEEP

## The pressure

One head gives one set of weights, so one average per position. A verb that must find both its subject and its topic gets a blur of the two.

## The block

**Picture.** Run several small attentions at once, each with its own queries, keys and values. Put their answers side by side and mix them with one last map.

**Rule.** `Y = concat(head(1), …, head(h)) Wo^T` where head(a) is self-attention with its own maps of size (d/h × d), and Wo: (d × d). The usual choice is dk = dv = d/h.

**Cost.** with dk = dv = d/h the maps hold 3·d² weights and Wo another d², the same for every h; the h score matrices take h·n² numbers if stored.

**Breaks when.** d is not a multiple of h under this choice of sizes; or all heads start with the same weights, their columns of Wo included, so they stay copies of one another.

**Unlocks.** B-grouped-query-attention, B-transformer-block.

## Logic, Fact and Story

**Logic** Each head is B-self-attention, unchanged. Splitting the width keeps the arithmetic of one wide head while giving h independent sets of weights. Nothing forces a head to learn a readable job such as grammar; the split only makes different jobs possible.

**Fact** none.

**Story** [label: unknown] Why eight or any other count was first chosen is not recorded here.

## In numbers

With d = 512 and h = 8 each head is 64 wide and the four maps hold 4 × 512 × 512 = 1048576 weights (drill DR-L2a-006). A toy with two heads of width 1, one reading the first coordinate and one the second, with Wo the identity, turns the rows (1, 0), (0, 1), (1, 1) into (1, 0), (0.5, 0.7311) and (0.8446, 0.8446).

## In code

Uses: `SelfAttention`, `QueryKeyValue`

```java
package atlas;

/** Several self-attentions with their own weights, joined side by side and mixed by one more map. */
public class MultiHeadAttention {
    /** wq[h], wk[h], wv[h] belong to head h; wo is (dout x heads*dv). */
    public static double[][] multiHeadAttention(double[][] x, double[][][] wq, double[][][] wk, double[][][] wv,
            double[][] wo) {
        double[][][] heads = new double[wq.length][][];
        for (int h = 0; h < wq.length; h++) {
            heads[h] = SelfAttention.selfAttention(x, wq[h], wk[h], wv[h]);
        }
        return QueryKeyValue.linear(concat(heads), wo);
    }

    /** heads[h] is (n x dv); row i of the result is row i of every head, one after another. */
    public static double[][] concat(double[][][] heads) {
        int n = heads[0].length;
        int dv = heads[0][0].length;
        double[][] out = new double[n][heads.length * dv];
        for (int h = 0; h < heads.length; h++) {
            for (int i = 0; i < n; i++) {
                System.arraycopy(heads[h][i], 0, out[i], h * dv, dv);
            }
        }
        return out;
    }
}
```

## On the shelf

`torch.nn.MultiheadAttention`.

## Referee

`BkMultiHeadAttention`: outputs match heads computed apart and mixed; 4·d² weights for every head count; exact gradients show equal heads stay copies only if their columns of Wo are equal too; the page toy.
