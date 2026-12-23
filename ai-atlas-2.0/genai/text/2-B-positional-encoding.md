<!-- V3 · 2026-12-23 15:53 CST -->
# B-positional-encoding · Telling attention where each token is

Layer 2 · level 6 · keep or derive: DERIVE

## The pressure

Self-attention sums over earlier tokens, and a sum does not care about order. Swap the first two words and the third position gets exactly the same answer.

## The block

**Picture.** Give each place its own pattern of waves, fast ones and slow ones, and add it to the token vector. Like the hands of a clock, the patterns together tell places apart.

**Rule.** `P[p][2i] = sin(p / 10000^(2i/d))`, `P[p][2i+1] = cos(p / 10000^(2i/d))` with positions p and pairs i counted from 0, d even. The input becomes X + P.

**Cost.** n·d additions and no weights.

**Breaks when.** the model must treat places beyond the lengths it was trained on; the formula still gives numbers, but nothing promises the model reads them well.

**Unlocks.** B-learned-positions, B-rotary-position, B-decoder-language-model, B-patch-transformer.

## Logic, Fact and Story

**Logic** Why something is needed: in B-self-attention the weight on token j uses only its own vector and the query, and the weighted sum has no order. So reordering the earlier tokens leaves the last output unchanged. Why these waves: the angle-addition rules give sin((p + k)w) and cos((p + k)w) as a rotation of the pair at p by the angle k·w. A shift by k places is therefore the same linear map everywhere, which a learned query or key map can use.

**Fact** none.

**Story** [label: unknown] The road to sine and cosine marks is not traced here.

## In numbers

At position 1 with d = 4, the first pair turns at 1 radian per place and the second at 1 / √10000 = 0.01 (drill DR-L2a-007), giving (0.8415, 0.5403, 0.0100, 1.0000). With identity query, key and value maps and no marks, swapping the first two rows of (1, 0), (0, 1), (1, 1) leaves the last output at (0.7517, 0.7517); with marks it goes from (1.5024, 0.8667) to (1.7514, 0.6596).

## In code

Uses: `SelfAttention`

```java
package atlas;

/** Sines and cosines of many speeds, added to the token vectors so that order can be read. */
public class PositionalEncoding {
    /** The angle of pair number pair (from 0) at position pos, for width d. */
    public static double angle(int pos, int pair, int d) {
        return pos / Math.pow(10000.0, 2.0 * pair / d);
    }

    /** (n x d) with d even: columns 2i and 2i+1 hold sin and cos of the same angle. */
    public static double[][] positionalEncoding(int n, int d) {
        if (d % 2 != 0) {
            throw new IllegalArgumentException("width must be even");
        }
        double[][] p = new double[n][d];
        for (int pos = 0; pos < n; pos++) {
            for (int i = 0; i < d / 2; i++) {
                p[pos][2 * i] = Math.sin(angle(pos, i, d));
                p[pos][2 * i + 1] = Math.cos(angle(pos, i, d));
            }
        }
        return p;
    }

    /** x plus the first rows of p, one per token. */
    public static double[][] add(double[][] x, double[][] p) {
        if (x.length > p.length) {
            throw new IllegalArgumentException("more tokens than positions");
        }
        double[][] out = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i].clone();
            for (int c = 0; c < out[i].length; c++) {
                out[i][c] += p[i][c];
            }
        }
        return out;
    }

    public static double[][] positionedAttention(double[][] x, double[][] wq, double[][] wk, double[][] wv) {
        double[][] marked = add(x, positionalEncoding(x.length, x[0].length));
        return SelfAttention.selfAttention(marked, wq, wk, wv);
    }
}
```

## On the shelf

`torch.sin` and `torch.cos` build the table.

## Referee

`BkPositionalEncoding`: the table matches repeated rotation; a shift is one rotation everywhere; without marks the order of earlier rows leaves the last output, with them it does not; the page numbers.
