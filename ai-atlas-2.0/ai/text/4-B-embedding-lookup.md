<!-- V1 · 2026-12-23 16:16 CST -->
# B-embedding-lookup · Embedding lookup

Layer 4 · level 3 · keep or derive: KEEP

## The pressure

Words, users and products arrive as ids: word 4,117, user 88. Fed to B-linear-layer as one number, id 4,118 would sit next to 4,117 for no reason; as a one-hot vector of V numbers, every pair of ids is equally far apart and the input is mostly zeros.

## The block

**Picture.** A filing cabinet with one drawer per id. Each drawer holds a short card of d numbers. Asking for an id opens one drawer and hands over its card; training rewrites the cards so that ids that behave alike end up with alike cards.

**Rule.** `e = E[id]`, row `id` of a table E: (V × d), for V ids and d numbers per id. It equals `Eᵀ onehot(id)`, a linear layer with weight Eᵀ: (d × V) and no shift.

**Cost.** Memory: V·d numbers. Time: d numbers copied, and no multiply-adds; the one-hot route would spend d·V multiply-adds to get the same row.

**Breaks when.** An id was never seen in training: its row is still its random start. And when V·d no longer fits in memory; a program can compare `parameters(V, d)` with a budget.

**Unlocks.** B-contrastive-learning, B-word-embedding.

## Logic, Fact and Story

**Logic** By A-matrix-as-map, `Eᵀ x` adds up the columns of Eᵀ weighted by x. A one-hot x has a single 1, at place id, so the sum is column id of Eᵀ, which is row id of E. The lookup is therefore an ordinary linear layer, and its slope is too: only the row that was used gets a gradient, so one training step changes d numbers, not V·d. With no arithmetic and d numbers to move, A-data-movement says the lookup is limited by memory, never by the rate of sums.

**Fact** none.

**Story** [label: documented] In 2003 Bengio, Ducharme, Vincent and Jauvin learned a vector for each word together with the probability of word sequences, so that sentences of similar words share strength (F-S1-049). Each word's learned vector is a row of this table. [src: src-nplm-2003]

## In numbers

A table for 50,000 ids with 300 numbers each holds `50 000 × 300 = 15 000 000` numbers (DR-L4b-004). The one-hot route spends the same 15,000,000 multiply-adds for every id it looks up; the lookup spends none. For the table with rows (0.1, 0.2, 0.3), (0.4, 0.5, 0.6), (0.7, 0.8, 0.9), both routes give (0.4, 0.5, 0.6) for id 1.

## In code

Uses: `LinearLayer`, `DataMovement`

```java
package atlas;

/** Give every id its own learned row of a table. */
public class EmbeddingLookup {
    /** Row `id` of the table E: (V × d), copied out. */
    public static double[] embeddingLookup(double[][] e, int id) {
        if (id < 0 || id >= e.length) {
            throw new IllegalArgumentException("no such id");
        }
        return e[id].clone();
    }

    /** The same row another way: a linear layer with no shift
     *  whose weight is Eᵀ (d × V), fed the one-hot vector of id. */
    public static double[] byOneHot(double[][] e, int id) {
        int v = e.length, d = e[0].length;
        double[][] et = new double[d][v];
        for (int i = 0; i < v; i++) {
            for (int j = 0; j < d; j++) {
                et[j][i] = e[i][j];
            }
        }
        double[] oneHot = new double[v];
        oneHot[id] = 1;
        return LinearLayer.linearLayer(et, new double[d], oneHot);
    }

    /** Multiply-adds of the one-hot route: Eᵀ times one vector. */
    public static long oneHotWork(long v, long d) {
        return LinearLayer.multiplyAdds(d, v);
    }

    /** Numbers stored in the table: one row of d per id. */
    public static long parameters(long v, long d) {
        return Math.multiplyExact(v, d);
    }

    /** true when the lookup, which moves the row's bytes and
     *  does no arithmetic, waits on memory rather than on sums. */
    public static boolean memoryBound(long d, long bytesPerNumber,
            long rate, long bandwidth) {
        return DataMovement.memoryBound(0, d * bytesPerNumber, rate, bandwidth);
    }
}
```

## On the shelf

`torch.nn.Embedding(V, d)` in PyTorch; in NumPy, plain row indexing `E[ids]`.

## Referee

none: cited
