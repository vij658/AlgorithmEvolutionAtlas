<!-- V3 · 2026-12-23 15:53 CST -->
# B-gated-feed-forward · Gated feed-forward

Layer 2 · level 7 · keep or derive: DERIVE

## The pressure

A plain nonlinearity decides what passes from one number alone: the same map that carries the content also decides whether it gets through.

## The block

**Picture.** Make two widened copies of the vector. One, bent by a smooth curve, acts as a dial; the other carries content. Multiply them entry by entry, then narrow.

**Rule.** `y = W_down · (silu(W_up · x) ⊙ (W_gate · x))`, with silu(z) = z / (1 + e^(−z)), W_up and W_gate: (h × d), W_down: (d × h), and ⊙ the product entry by entry.

**Cost.** 3·d·h multiply-adds and h products per position, and 3·d·h weights without biases.

**Breaks when.** h is left equal to the plain dff, so weights and work grow by half and a comparison with the plain block is not fair.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Start from B-feed-forward-block, `W2 · f(W1 · x)`. From ai/B-activation-functions take a smooth f. Now let a second map of the same x multiply the result, so one part can switch another off. To keep the weight count, solve 3·d·h = 2·d·dff, which gives h = 2·dff/3. Whether the gate helps is a matter of measurement, not of logic.

**Fact** F-S1-012: Shazeer put gated linear units into the transformer feed-forward layer and reported that some variants beat plain ReLU and GELU layers, as of 2026-12-23.

**Story** [label: documented] Shazeer compared several gated variants inside the transformer [src: src-shazeer-2020].

## In numbers

For d = 512 and dff = 2048 the equal-weight hidden width is about 1365.3 (drill DR-L2b-003). Rounding to 1365 gives 3 × 512 × 1365 = 2096640 weights against 2097152. A toy with up = (1, 0), gate = (0, 1) and down the column (1, 1) gives (0, 0) for the input (2, 0), where the gate is shut, and (1.762, 1.762) for (2, 1).

## In code

Uses: `QueryKeyValue`

```java
package atlas;

/** A feed-forward block whose hidden vector is multiplied, entry by entry, by a second linear map. */
public class GatedFeedForward {
    /** x is (n x d), up and gate are (h x d), down is (d x h); no bias terms. */
    public static double[][] gatedFeedForward(double[][] x, double[][] up, double[][] gate, double[][] down) {
        double[][] hidden = QueryKeyValue.linear(x, up);
        double[][] pass = QueryKeyValue.linear(x, gate);
        for (int i = 0; i < hidden.length; i++) {
            for (int c = 0; c < hidden[i].length; c++) {
                hidden[i][c] = silu(hidden[i][c]) * pass[i][c];
            }
        }
        return QueryKeyValue.linear(hidden, down);
    }

    /** z times the logistic function of z. */
    public static double silu(double z) {
        return z / (1 + Math.exp(-z));
    }
}
```

## On the shelf

`torch.nn.functional.silu` with three `torch.nn.Linear` maps.

## Referee

`BkGatedFeedForward`: outputs match a tanh form of silu; a shut gate gives 0; weight and work counts; the hidden widths and the toy.
