<!-- V2 · 2026-12-23 15:19 CST -->
# B-cross-attention · Attending to a second sequence

Layer 2 · level 3 · keep or derive: DERIVE

## The pressure

A translator has a whole source sentence and a half-written target. Self-attention over the target never reads the source.

## The block

**Picture.** The sequence being written asks the questions; the other sequence supplies keys and values. Every writing position may read the whole of the other one.

**Rule.** `Y = softmax(Qx Ks^T / √dk) Vs` with Qx from X: (m × d) and Ks, Vs from the source S: (n × e). No mask. The result is (m × dv).

**Cost.** m·n·(dk + dv) multiply-adds for scores and averages; Ks and Vs are computed once and reused for every new target token.

**Breaks when.** the source is empty, so no key exists; or the output does not change when the source changes, which shows the source is being ignored.

**Unlocks.** B-encoder-decoder, B-text-conditioning.

## Logic, Fact and Story

**Logic** Derive it from B-scaled-dot-product: the formula never required Q, K and V to come from one place. Only the two lengths may differ, and dk must match. Nothing is hidden because the source is all given before writing starts. The source can be text, or vectors of another kind, such as patches of a picture.

**Fact** none.

**Story** [label: documented] Attention from the output side over a separate input appears in the 2014 alignment work on translation, before the transformer [src: src-bahdanau-2014].

## In numbers

A target of 20 tokens reading a source of 100 forms 2000 scores (drill DR-L2a-011). One query (2, 0) over the keys and values (1, 0), (0, 1), (1, 1) returns (0.8916, 0.5542).

## In code

Uses: `QueryKeyValue`, `ScaledDotProduct`

```java
package atlas;

/** Queries from one sequence, keys and values from another, with nothing hidden. */
public class CrossAttention {
    /** x is (m x d), source is (n x e); the result is (m x dv). */
    public static double[][] crossAttention(double[][] x, double[][] source,
            double[][] wq, double[][] wk, double[][] wv) {
        double[][] q = QueryKeyValue.linear(x, wq);
        double[][] k = QueryKeyValue.linear(source, wk);
        double[][] v = QueryKeyValue.linear(source, wv);
        return ScaledDotProduct.scaledDotProduct(q, k, v, null);
    }
}
```

## On the shelf

`torch.nn.MultiheadAttention` given separate query, key and value inputs.

## Referee

`BkCrossAttention`: outputs match the definition; the last source token is read by the first row; new target tokens leave earlier rows; an empty source is refused; the page numbers.
