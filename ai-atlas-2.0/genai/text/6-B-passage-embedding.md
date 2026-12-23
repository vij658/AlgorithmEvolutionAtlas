<!-- V2 · 2026-12-23 15:34 CST -->
# B-passage-embedding · One vector for a passage

Layer 6 · level 8 · keep or derive: KEEP

## The pressure

A model reads a limited window, and a library is far longer. To find the right page first, texts must be comparable by arithmetic: one fixed-size vector for each passage, however long it is.

## The block

**Picture.** Run the passage through the transformer, get one vector per token, average them, and shrink the average to length 1. Passages now are points on a sphere, and likeness is the angle between them.

**Rule.** `e = m / ‖m‖, m = (1/n) Σ h(i)` where h(i), of length d, is the transformer output at token i of n. Then `e1 · e2` is the cosine of the angle between two passages (ai/B-cosine-similarity).

**Cost.** one forward pass over n tokens, then n × d additions; the stored vector takes d numbers whatever n was.

**Breaks when.** the passage is longer than the window, or covers several topics: the average sits between them and is close to none. An empty text has no vector.

**Unlocks.** B-contrastive-training, B-brute-force-search, B-chunking, B-answer-cache.

## Logic, Fact and Story

**Logic** A sum of rows does not grow in size with n once divided by n, and dividing by its length removes size altogether, so only direction is left. The transformer block of this track hides the future from each position, so early tokens cannot read later ones; encoders built for search usually drop that mask. Likeness means something only after training (B-contrastive-training): with random weights the points are arbitrary.

**Fact** none.

**Story** [label: documented] Karpukhin and others trained one encoder for questions and another for passages and beat a keyword baseline at finding the passage that answers [src: src-karpukhin-2020].

## In numbers

Two token outputs (3, 0) and (1, 4) have mean (2, 2). Its length is √8, so the passage vector is (0.7071, 0.7071) (drill DR-L6a-002).

## In code

Uses: `TokenEmbedding`, `TransformerBlock`

```java
package atlas;

import java.util.List;

/** One vector for a text: run the transformer block, average the rows, scale to length 1. */
public class PassageEmbedding {
    public static double[] passageEmbedding(double[][] table, List<int[]> merges, String text,
            TransformerBlock.Weights w) {
        double[][] x = TokenEmbedding.tokenEmbedding(table, merges, text);
        if (x.length == 0) {
            throw new IllegalArgumentException("an empty text has no vector");
        }
        return pool(TransformerBlock.transformerBlock(x, w));
    }

    /** The mean of the rows, divided by its length. */
    public static double[] pool(double[][] rows) {
        double[] mean = new double[rows[0].length];
        for (double[] row : rows) {
            for (int c = 0; c < mean.length; c++) {
                mean[c] += row[c] / rows.length;
            }
        }
        return unit(mean);
    }

    public static double[] unit(double[] v) {
        double length = Math.sqrt(dot(v, v));
        if (length == 0) {
            throw new IllegalArgumentException("a zero vector has no direction");
        }
        double[] out = new double[v.length];
        for (int c = 0; c < v.length; c++) {
            out[c] = v[c] / length;
        }
        return out;
    }

    /** For two vectors of length 1 this is the cosine of the angle between them. */
    public static double dot(double[] a, double[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("vectors differ in length");
        }
        double sum = 0;
        for (int c = 0; c < a.length; c++) {
            sum += a[c] * b[c];
        }
        return sum;
    }
}
```

## On the shelf

`torch.mean` over the token vectors, then a division by the norm.

## Referee

`referee/BkPassageEmbedding.java` rebuilds 400 vectors by hand: table rows, transformer block, average, length 1. It checks unit length, the cosine identity, that dividing by n leaves the direction, that later tokens never reach earlier outputs, refusal of empty text, and (0.7071, 0.7071). Meaning after training is not decided.
