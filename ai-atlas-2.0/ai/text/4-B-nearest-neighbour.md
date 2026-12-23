<!-- V1 · 2026-12-23 16:16 CST -->
# B-nearest-neighbour · Exact nearest neighbour search

Layer 4 · level 2 · keep or derive: DERIVE

## The pressure

B-cosine-similarity says how alike two vectors are. The question people actually ask is "which of the stored items is most like this one?", and nothing tells us where to look, so the plain answer is to score every stored vector and keep the best.

## The block

**Picture.** A query walks past every shelf of a store with a ruler, measures how close each item is, and keeps the best k in its pocket. It never skips a shelf, so it never misses, and the walk is as long as the store.

**Rule.** `nn(q) = argmax over i of cos(x_i, q)`, for n stored vectors x_1 … x_n of d numbers each; `topK` keeps the k best in order. With straight-line distance the rule is `argmin over i of ‖x_i − q‖²`.

**Cost.** One query: n cosines, about n·d multiply-adds. b queries at once: the matrix product (b × d) times (d × n), b·n·d multiply-adds by A-matmul-cost. Memory: all n·d stored numbers are read for every query.

**Breaks when.** n·d per query is more work than the time allowed: a program can count the multiply-adds against a budget. And in high dimensions many distances crowd together, so the best match may be barely better than the hundredth.

**Unlocks.** B-approximate-nearest-neighbour, B-k-means.

## Logic, Fact and Story

**Logic** The search is exact by construction: every row is scored, so the returned row has the largest score of all n. The two rules agree on unit vectors: `‖x − q‖² = ‖x‖² + ‖q‖² − 2 x·q`, and when both lengths are 1 this is `2 − 2 cos`, so the smallest distance is the largest cosine. The cost is the matrix product because the n scores of one query are the entries of X q, and b queries are X Qᵀ.

**Fact** none.

**Story** [label: documented] In a 1951 report for the USAF School of Aviation Medicine, Fix and Hodges judged a new point by the k nearest sample points around it when the two populations' distributions were unknown, and proved the rule approaches the best likelihood-ratio rule as samples grow (F-S1-100). [src: src-fix-hodges-1951]

## In numbers

One query against a million stored vectors of 256 numbers costs `1 000 000 × 256 = 256 000 000` multiply-adds (DR-L4b-003). With stored rows (10, 0), (1, 1), (0, 3) and (−2, −2), the query (1, 1.2) picks row 1 by cosine, its top two are rows 1 and 2, and straight-line distance also picks row 1.

## In code

Uses: `CosineSimilarity`, `MatmulCost`

```java
package atlas;

/** Find the stored vectors most like a query by trying them all. */
public class NearestNeighbour {
    /** The row of `stored` with the largest cosine to q. Every
     *  one of the n rows is compared, so nothing can be missed. */
    public static int nearestNeighbour(double[][] stored, double[] q) {
        int best = -1;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < stored.length; i++) {
            double s = CosineSimilarity.cosineSimilarity(stored[i], q);
            if (s > bestScore) {
                best = i;
                bestScore = s;
            }
        }
        return best;
    }

    /** The k rows with the largest cosine to q, best first
     *  (ties go to the lower row number). */
    public static int[] topK(double[][] stored, double[] q, int k) {
        k = Math.min(k, stored.length);
        double[] score = new double[stored.length];
        for (int i = 0; i < stored.length; i++) {
            score[i] = CosineSimilarity.cosineSimilarity(stored[i], q);
        }
        int[] out = new int[k];
        boolean[] taken = new boolean[stored.length];
        for (int r = 0; r < k; r++) {
            int best = -1;
            for (int i = 0; i < stored.length; i++) {
                if (!taken[i] && (best < 0 || score[i] > score[best])) {
                    best = i;
                }
            }
            taken[best] = true;
            out[r] = best;
        }
        return out;
    }

    /** ‖x − y‖², the squared straight-line distance. */
    public static double squaredDistance(double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double sum = 0;
        for (int i = 0; i < x.length; i++) {
            double g = x[i] - y[i];
            sum += g * g;
        }
        return sum;
    }

    /** The row closest to q by straight-line distance. */
    public static int nearestByDistance(double[][] stored, double[] q) {
        int best = -1;
        double bestGap = Double.POSITIVE_INFINITY;
        for (int i = 0; i < stored.length; i++) {
            double g = squaredDistance(stored[i], q);
            if (g < bestGap) {
                best = i;
                bestGap = g;
            }
        }
        return best;
    }

    /** Multiply-adds to compare b queries with n stored vectors
     *  of d numbers: the matrix product (b × d) times (d × n). */
    public static long work(long b, long d, long n) {
        return MatmulCost.matmulCost(b, d, n);
    }
}
```

## On the shelf

In PyTorch, `torch.cdist` gives all distances between two sets of rows and `torch.topk` keeps the k best; in NumPy, `np.argpartition` over the distances.

## Referee

none: cited
