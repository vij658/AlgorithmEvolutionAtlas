<!-- V1 · 2026-12-23 16:18 CST -->
# B-contrastive-learning · Contrastive learning

Layer 4 · level 6 · keep or derive: DERIVE

## The pressure

B-embedding-lookup gives each id a row, but the rows only become useful when training pushes alike items together, and that has needed labels. Labels are scarce and costly. Pairs are free: two crops of one photo, a query and the page that was clicked, two sentences next to each other.

## The block

**Picture.** A batch of n pairs is a seating plan with n chairs. Each left item must pick its own partner out of all n right items. Scores are cosines; the loss is the surprise at the true partner, so training pulls each true pair together and pushes every wrong pairing apart.

**Rule.** For pairs (a_i, b_i), i = 1 … n, scores `s_ij = cos(a_i, b_j) / τ` with a temperature τ > 0, and `L = (1/n) Σ over i of −ln softmax(s_i)[i]`: for each row, B-cross-entropy with the right answer i.

**Cost.** n² cosines of d numbers, about 3·n²·d multiply-adds, and n softmaxes of n numbers. Memory: the n × n score table.

**Breaks when.** The batch holds two items that really are alike but are not paired: the loss pushes them apart anyway. And if all vectors collapse to one, every score is equal and the loss is stuck at ln n; a program can check that value.

**Unlocks.** Nothing in this track yet.

## Logic, Fact and Story

**Logic** Row i is a classification over n choices, so B-cross-entropy gives the slope on the scores: `softmax(s_i) − onehot(i)`. It is negative only at the true partner, so a step down raises that score and lowers the others. The chain rule carries it to the vectors: `∂cos(a, b)/∂a = b/(‖a‖‖b‖) − cos · a/‖a‖²`, and B-backprop sends the same slopes on into whatever network made a and b. If all scores are equal the softmax is flat and the loss is ln n, the cost of a blind guess; with perfect pairs (cos 1 for partners, 0 otherwise) row loss is `ln(1 + (n − 1) e^(−1/τ))`. A smaller τ sharpens the softmax.

**Fact** none.

**Story** [label: documented] Hadsell, Chopra and LeCun, in a 2006 CVPR paper, learned a mapping to a small space from pairs alone: similar pairs drawn together, dissimilar pairs pushed apart only while closer than a margin, so that not every point collapses onto one spot (F-S1-107). The batch form on this page, with every other item as a wrong answer, came later; its first use is not checked here. [src: src-hadsell-2006]

## In numbers

Two pairs, τ = 0.1. Perfect vectors give each row the scores (10, 0) and loss `ln(1 + e^(−10)) = 0.0000454` (DR-L4b-009). All four vectors equal give `ln 2 = 0.6931` (DR-L4b-010). From the rows (1, 0.2), (0.3, 1), (0.9, 1), (1, −0.4) at τ = 0.5, five steps of 0.5 take the loss from 1.2642 to 0.6642, 0.4556, 0.3269, 0.2417 and 0.1860.

## In code

Uses: `EmbeddingLookup`, `CosineSimilarity`, `CrossEntropy`, `DotProduct`

```java
package atlas;

/** Learn vectors from pairs: the true partner must score
 *  higher than every other item in the batch. */
public class ContrastiveLearning {
    /** Scores of the batch: s[i][j] = cos(a_i, b_j) / τ, where
     *  a_i is row left[i] and b_j is row right[j] of the table. */
    public static double[][] scores(double[][] table, int[] left,
            int[] right, double tau) {
        int n = left.length;
        double[][] s = new double[n][n];
        for (int i = 0; i < n; i++) {
            double[] a = EmbeddingLookup.embeddingLookup(table, left[i]);
            for (int j = 0; j < n; j++) {
                double[] b = EmbeddingLookup.embeddingLookup(table, right[j]);
                s[i][j] = CosineSimilarity.cosineSimilarity(a, b) / tau;
            }
        }
        return s;
    }

    /** The mean loss over the batch: row i is a classification
     *  over the n items whose right answer is item i. */
    public static double contrastiveLearning(double[][] table,
            int[] left, int[] right, double tau) {
        double[][] s = scores(table, left, right, tau);
        double sum = 0;
        for (int i = 0; i < s.length; i++) {
            sum += CrossEntropy.crossEntropy(s[i], i);
        }
        return sum / s.length;
    }

    /** The slope of row i's loss on its n scores: softmax minus
     *  the one-hot of i. It pulls s[i][i] up and the rest down. */
    public static double[] scoreSlopes(double[][] s, int i) {
        return CrossEntropy.gradient(s[i], i);
    }

    /** One step down the slope, by the chain rule: the loss moves
     *  with each score, and the score cos(a, b)/τ moves with a by
     *  (b/(‖a‖‖b‖) − cos·a/‖a‖²)/τ, and the same way with b.
     *  Every row of the batch is changed; returns the new loss. */
    public static double step(double[][] table, int[] left,
            int[] right, double tau, double eta) {
        int n = left.length, d = table[0].length;
        double[][] s = scores(table, left, right, tau);
        double[][] grad = new double[table.length][d];
        for (int i = 0; i < n; i++) {
            double[] g = scoreSlopes(s, i);
            double[] a = table[left[i]];
            double na = DotProduct.norm(a);
            for (int j = 0; j < n; j++) {
                double[] b = table[right[j]];
                double nb = DotProduct.norm(b);
                double c = s[i][j] * tau;
                double w = g[j] / (n * tau);
                for (int t = 0; t < d; t++) {
                    grad[left[i]][t] += w * (b[t] / (na * nb) - c * a[t] / (na * na));
                    grad[right[j]][t] += w * (a[t] / (na * nb) - c * b[t] / (nb * nb));
                }
            }
        }
        for (int r = 0; r < table.length; r++) {
            for (int t = 0; t < d; t++) {
                table[r][t] -= eta * grad[r][t];
            }
        }
        return contrastiveLearning(table, left, right, tau);
    }
}
```

## On the shelf

In PyTorch, `torch.nn.functional.cosine_similarity` for the score table and `torch.nn.CrossEntropyLoss` with targets 0 … n − 1 on it.

## Referee

none: cited
