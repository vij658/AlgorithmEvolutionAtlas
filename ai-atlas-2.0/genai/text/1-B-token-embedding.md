<!-- V2 · 2026-12-23 14:59 CST -->
# B-token-embedding · One learned vector per token

Layer 1 · level 4 · keep or derive: KEEP

## The pressure

An id is only a name: id 258 is not one more than id 257 in any useful sense, so arithmetic on ids tells a model nothing.

## The block

**Picture.** A table has one row of numbers for each id. To read a text, copy out the row for each of its ids. Training moves the rows so that useful likenesses show up.

**Rule.** `X[i] = E[ids[i]]` where E: (V × d) is the table, V the vocabulary size, d the width, and X: (n × d) for n tokens.

**Cost.** The table holds V times d numbers. Looking up n tokens copies n times d of them.

**Breaks when.** an id is at least V, so there is no row; or the table was trained with another tokeniser, so rows belong to the wrong pieces.

**Unlocks.** B-neural-language-model, B-self-attention, B-output-head, B-image-patches.

## Logic, Fact and Story

**Logic** Picking row t of E is the same as multiplying a row that is 1 at place t and 0 elsewhere by E, which is the block ai/B-embedding-lookup. So the rows are ordinary weights and gradients reach them. Here the ids come from B-subword-encoding, and the class does the lookup itself, since this track has no class for that AI block yet.

**Fact** none.

**Story** [label: documented] Bengio and others proposed learning a vector for each word together with the prediction of the next word, so that unseen sentences of similar words can still score well [src: src-bengio-2003].

## In numbers

With 256 byte ids, 4 merged ids and 1 end mark the vocabulary is 261. With width 3 the table holds 261 × 3 = 783 numbers (drill DR-L1a-007). The word `lower` has the ids `[257, 101, 114]`, so its lookup returns 3 rows of 3 numbers.

## In code

Uses: `SubwordEncoding`

```java
package atlas;

import java.util.List;

/** A table with one vector per id; the vectors of a text are rows copied out of it. */
public class TokenEmbedding {
    /** table has one row per id; the result has one row per token of the text. */
    public static double[][] tokenEmbedding(double[][] table, List<int[]> merges, String text) {
        List<Integer> ids = SubwordEncoding.subwordEncoding(merges, text);
        double[][] out = new double[ids.size()][];
        for (int i = 0; i < ids.size(); i++) {
            out[i] = table[ids.get(i)].clone();
        }
        return out;
    }
}
```

## On the shelf

`torch.nn.Embedding`. Its table is learned with the rest of the model.

## Referee

`BkTokenEmbedding`: the lookup equals a one-hot matrix times the table, row for row, with a second encoder; page numbers and missing rows.
