<!-- V2 · 2026-12-23 15:28 CST -->
# B-mixture-of-experts · Sparse expert layers

Layer 2 · level 7 · keep or derive: DERIVE

## The pressure

A wider feed-forward block holds more weights, but then every token pays for all of them. The work per token grows as fast as the store of weights.

## The block

**Picture.** Keep many small networks. A gate looks at the token, picks a few of them, runs only those, and blends their answers by the gate scores.

**Rule.** `y = Σ_{e in top k} p_e · expert_e(x)`, where s = W_g · x has one score per expert, p is the softmax of the k highest scores, and each expert is a feed-forward block.

**Cost.** experts·d multiply-adds for the gate and k times one expert per token; the weights of all experts must still be stored.

**Breaks when.** the gate sends nearly all tokens to the same few experts, so the others learn nothing and their machines stand idle; a count of tokens per expert shows it.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Start from B-feed-forward-block and make copies with their own weights. Running them all would multiply the work, so score the copies with one small map and run the best k. Stored weights now grow with the number of experts and work per token with k. Picking the top k is a hard choice, so training needs care to reach experts that are rarely picked and to spread the load.

**Fact** F-S1-016: Shazeer and others added a sparsely gated layer of many expert networks that sends each input to only a few of them, as of 2026-12-23. F-S1-017: the Switch Transformer simplified expert routing and reported a sparse model with a trillion parameters, as of 2026-12-23.

**Story** [label: documented] Shazeer and others introduced the sparsely gated layer in 2017 [src: src-shazeer-2017].

## In numbers

Eight experts with d = 512 and dff = 2048 store 8 × 2 × 512 × 2048 = 16777216 weights (drill DR-L2b-004), but with k = 2 one token uses 4194304 of them, plus 4096 for the gate.

## In code

Uses: `FeedForwardBlock`, `QueryKeyValue`

```java
package atlas;

/** A gate picks a few experts for each token; only those run, and their outputs are mixed. */
public class MixtureOfExperts {
    /** gate is (experts x d). Expert e is a feed-forward block with w1[e], b1[e], w2[e], b2[e]. */
    public static double[][] mixtureOfExperts(double[][] x, double[][] gate, int k,
            double[][][] w1, double[][] b1, double[][][] w2, double[][] b2) {
        if (k < 1 || k > gate.length) {
            throw new IllegalArgumentException("need 1 <= k <= number of experts");
        }
        double[][] score = QueryKeyValue.linear(x, gate);
        double[][] out = new double[x.length][x[0].length];
        for (int i = 0; i < x.length; i++) {
            int[] chosen = top(score[i], k);
            double[] share = shares(score[i], chosen);
            for (int a = 0; a < k; a++) {
                int e = chosen[a];
                double[] y = FeedForwardBlock.feedForwardBlock(new double[][] {x[i]}, w1[e], b1[e], w2[e], b2[e])[0];
                for (int c = 0; c < y.length; c++) {
                    out[i][c] += share[a] * y[c];
                }
            }
        }
        return out;
    }

    /** The indexes of the k highest scores, best first; ties go to the lower index. */
    public static int[] top(double[] score, int k) {
        int[] chosen = new int[k];
        boolean[] taken = new boolean[score.length];
        for (int a = 0; a < k; a++) {
            int best = -1;
            for (int e = 0; e < score.length; e++) {
                if (!taken[e] && (best < 0 || score[e] > score[best])) {
                    best = e;
                }
            }
            taken[best] = true;
            chosen[a] = best;
        }
        return chosen;
    }

    /** Softmax over the chosen scores only; chosen[0] must be the highest. */
    public static double[] shares(double[] score, int[] chosen) {
        double[] p = new double[chosen.length];
        double sum = 0;
        for (int a = 0; a < chosen.length; a++) {
            p[a] = Math.exp(score[chosen[a]] - score[chosen[0]]);
            sum += p[a];
        }
        for (int a = 0; a < chosen.length; a++) {
            p[a] /= sum;
        }
        return p;
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkMixtureOfExperts`: outputs match experts computed apart; unchosen experts can be absent; a leaning gate leaves experts idle in a count; the page numbers.
