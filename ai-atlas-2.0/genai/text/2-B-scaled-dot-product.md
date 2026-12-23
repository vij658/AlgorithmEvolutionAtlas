<!-- V2 · 2026-12-23 15:17 CST -->
# B-scaled-dot-product · Scaled dot-product attention

Layer 2 · level 2 · keep or derive: KEEP

## The pressure

Queries and keys give no weights yet. Using raw dot products fails as vectors get long: at width dk = 64, with parts of unit size, a typical score is several units from zero, and the softmax puts nearly all its mass on one key.

## The block

**Picture.** Each query takes its dot product with every key, shrinks the scores by the square root of their length, turns them into weights, and reads the weighted average of the values.

**Rule.** `Attention(Q, K, V) = softmax(Q K^T / √dk) V` where Q: (m × dk), K: (n × dk), V: (n × dv), the softmax runs along each row, and the result is (m × dv). A hidden key is left out of the softmax and gets weight 0.

**Cost.** m·n·(dk + dv) multiply-adds and m·n exponentials; m·n scores if the matrix is stored.

**Breaks when.** a query is allowed to see no key, because the softmax of nothing is undefined.

**Unlocks.** B-causal-mask, B-cross-attention.

## Logic, Fact and Story

**Logic** Suppose the dk components of q and k are independent with mean 0 and variance 1. Each product qc·kc then has mean 0 and variance 1. By ai/A-expectation-linear the variances of independent terms add, so q·k has variance dk and standard deviation √dk. Dividing by √dk brings it back to 1 at every width. The softmax is ai/B-softmax; subtracting the largest score first changes nothing and avoids overflow. Trained vectors need not meet the assumption, so this is a reason for the divisor, not a guarantee.

**Fact** none.

**Story** [label: unknown] Who first chose this divisor, and after which run failed, is not recorded here.

## In numbers

At dk = 64 the standard deviation is 8. Two keys that score 8 and 0 give the first a weight of 0.9997 without scaling (drill DR-L2a-002). Divided by 8 the scores are 1 and 0, and its weight is 0.7311 (drill DR-L2a-003).

## In code

Uses: `QueryKeyValue`

```java
package atlas;

/** Attention: score each key by a dot product, divide by sqrt(dk), softmax, average the values. */
public class ScaledDotProduct {
    /** One row of weights per query. allowed may be null (all keys); a false entry gets weight 0. */
    public static double[][] weights(double[][] q, double[][] k, boolean[][] allowed) {
        double[][] w = new double[q.length][k.length];
        for (int i = 0; i < q.length; i++) {
            double[] score = new double[k.length];
            double top = Double.NEGATIVE_INFINITY;
            for (int j = 0; j < k.length; j++) {
                if (allowed != null && !allowed[i][j]) {
                    continue;
                }
                if (q[i].length != k[j].length) {
                    throw new IllegalArgumentException("a query and a key differ in length");
                }
                for (int c = 0; c < q[i].length; c++) {
                    score[j] += q[i][c] * k[j][c];
                }
                score[j] /= Math.sqrt(q[i].length);
                top = Math.max(top, score[j]);
            }
            if (top == Double.NEGATIVE_INFINITY) {
                throw new IllegalArgumentException("a query may see no key");
            }
            double sum = 0;
            for (int j = 0; j < k.length; j++) {
                if (allowed == null || allowed[i][j]) {
                    w[i][j] = Math.exp(score[j] - top);
                    sum += w[i][j];
                }
            }
            for (int j = 0; j < k.length; j++) {
                w[i][j] /= sum;
            }
        }
        return w;
    }

    public static double[][] scaledDotProduct(double[][] q, double[][] k, double[][] v, boolean[][] allowed) {
        double[][] w = weights(q, k, allowed);
        double[][] out = new double[q.length][];
        for (int i = 0; i < q.length; i++) {
            out[i] = QueryKeyValue.lookup(w[i], v);
        }
        return out;
    }
}
```

## On the shelf

`torch.nn.functional.scaled_dot_product_attention`. The softmax is written inside the class because this track has no class for ai/B-softmax.

## Referee

`BkScaledDotProduct`: weights and outputs match a second softmax formula; hidden keys weigh 0; variance dk over every sign vector up to width 6 and by binomial counts at 64; the page weights. Normal parts are only measured.
