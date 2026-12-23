<!-- V2 · 2026-12-23 15:19 CST -->
# B-rotary-position · Rotating keys and queries by position

Layer 2 · level 7 · keep or derive: DERIVE

## The pressure

Adding a position mark to a token mixes what the word is with where it is, in the same numbers. The score between two tokens then depends on their absolute places, not just on how far apart they are.

## The block

**Picture.** Before the dot product, turn each query and each key like a clock hand, further for later positions. Only the angle between the two hands, set by their distance, shows in the score.

**Rule.** `q'(i) = R(i) q(i), k'(j) = R(j) k(j)` where R(p) turns each pair of coordinates a by the angle p / 10000^(2a/d), d being the query width. Values are not turned.

**Cost.** about 4·n·dk multiplications for the queries and keys, and no weights.

**Breaks when.** the query width is odd; or two distances differ by a whole turn in every pair, which the mix of slow and fast pairs keeps far away.

**Unlocks.** nothing in this book yet.

## Logic, Fact and Story

**Logic** Derive it: a rotation keeps lengths, its transpose turns backward, and two turns add their angles. So q'·k' = q^T R(i)^T R(j) k = q^T R(j − i) k. The score depends on i and j only through j − i. The angles are those of B-positional-encoding, and the maps are those of B-query-key-value.

**Fact** none.

**Story** [label: documented] Su and others set out rotary position embedding in the 2021 RoFormer paper [src: src-su-2021].

## In numbers

Take q = k = (1, 0). Positions 5 and 3 score −0.4161, and so do positions 105 and 103: the distance is 2 both times. In a second pair of a width of 4 that distance turns the hand by 2 / √10000 = 0.02 (drill DR-L2a-009).

## In code

Uses: `PositionalEncoding`, `QueryKeyValue`, `CausalMask`

```java
package atlas;

/** Turn each query and key by an angle that grows with its position, then attend as usual. */
public class RotaryPosition {
    /** Rotate the pairs (v[2i], v[2i+1]) by the angle of pair i at position pos. */
    public static double[] rotaryPosition(double[] v, int pos) {
        if (v.length % 2 != 0) {
            throw new IllegalArgumentException("width must be even");
        }
        double[] out = new double[v.length];
        for (int i = 0; i < v.length / 2; i++) {
            double a = PositionalEncoding.angle(pos, i, v.length);
            out[2 * i] = v[2 * i] * Math.cos(a) - v[2 * i + 1] * Math.sin(a);
            out[2 * i + 1] = v[2 * i] * Math.sin(a) + v[2 * i + 1] * Math.cos(a);
        }
        return out;
    }

    public static double[][] rotaryAttention(double[][] x, double[][] wq, double[][] wk, double[][] wv) {
        double[][][] qkv = QueryKeyValue.queryKeyValue(x, wq, wk, wv);
        for (int i = 0; i < x.length; i++) {
            qkv[0][i] = rotaryPosition(qkv[0][i], i);
            qkv[1][i] = rotaryPosition(qkv[1][i], i);
        }
        return CausalMask.causalAttention(qkv[0], qkv[1], qkv[2]);
    }
}
```

## On the shelf

There is no NumPy or PyTorch name for it here.

## Referee

`BkRotaryPosition`: turned queries and keys keep length and score only by distance; attention matches a model that turns neither; values stay; odd width refused; the multiplication count and page scores.
