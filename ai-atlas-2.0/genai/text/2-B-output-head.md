<!-- V2 · 2026-12-23 15:28 CST -->
# B-output-head · From the last vector back to tokens

Layer 2 · level 8 · keep or derive: KEEP

## The pressure

The stack ends in one vector of width d per position. Choosing a next token needs one probability for every token of the vocabulary.

## The block

**Picture.** Normalise the last vector once more, compare it with every token vector by dot product, and turn the scores into shares.

**Rule.** `p = softmax(E · Norm(h))`, with h of length d, E the (V × d) token table and p of length V. Using the embedding table here again is called tying.

**Cost.** n·V·d multiply-adds for n positions; no new matrix when tied, V·d more weights when not.

**Breaks when.** the vocabulary of the head differs from that of the tokens; or the table is tied but input and output are meant to use different widths.

**Unlocks.** B-decoder-language-model.

## Logic, Fact and Story

**Logic** B-token-embedding gave each token a vector. A dot product with the final vector scores how well each one fits, and softmax makes the scores a distribution. B-transformer-block leaves its sums unnormalised, so one last norm comes first. When only the next token is wanted, the head is needed for the last position alone.

**Fact** F-S1-009: Press and Wolf recommended tying the output matrix to the input embedding, which shrank translation models to under half their size without loss, as of 2026-12-23.

**Story** [label: documented] Press and Wolf studied tying the output embedding [src: src-press-wolf-2016].

## In numbers

The normalised vector (1, −1) against the token vectors (1, 0), (0, 1) and (0, 0) scores 1, −1 and 0, which become about 0.665, 0.090 and 0.245 (drill DR-L2b-006). With V = 50000 and d = 512, tying saves 25600000 weights.

## In code

Uses: `QueryKeyValue`, `TransformerBlock`

```java
package atlas;

/** A last normalisation, one score per token by dot product with that token's vector, then softmax. */
public class OutputHead {
    /** h is (n x d), table is the (vocabulary x d) embedding table; the result is (n x vocabulary). */
    public static double[][] outputHead(double[][] h, double[] gain, double[] shift, double[][] table) {
        double[][] score = QueryKeyValue.linear(TransformerBlock.layerNorm(h, gain, shift), table);
        for (double[] row : score) {
            softmax(row);
        }
        return score;
    }

    /** Turns one row of scores into probabilities, in place. */
    public static void softmax(double[] row) {
        double top = Double.NEGATIVE_INFINITY;
        for (double s : row) {
            top = Math.max(top, s);
        }
        double sum = 0;
        for (int t = 0; t < row.length; t++) {
            row[t] = Math.exp(row[t] - top);
            sum += row[t];
        }
        for (int t = 0; t < row.length; t++) {
            row[t] /= sum;
        }
    }
}
```

## On the shelf

`torch.nn.Linear` without bias; its weight may be the embedding weight.

## Referee

`BkOutputHead`: outputs match a second head within a rounding bound; rows sum to 1; the last position alone suffices; widths follow the table; the page toy.
