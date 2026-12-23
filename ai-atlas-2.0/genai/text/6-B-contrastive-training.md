<!-- V2 · 2026-12-23 15:34 CST -->
# B-contrastive-training · Pulling pairs together, pushing others apart

Layer 6 · level 9 · keep or derive: DERIVE

## The pressure

Averaged token vectors are not arranged by meaning of any particular kind: nothing has asked a question to land near its answer. The training must ask exactly that.

## The block

**Picture.** Take a batch of matching pairs. Each query should choose its own passage from all the passages in the batch. Raising the right score pulls a pair together; lowering the others pushes them apart.

**Rule.** `L = −(1/B) Σ i ln( exp(q(i)·p(i)/τ) / Σ j exp(q(i)·p(j)/τ) )` with B pairs of unit vectors and temperature τ > 0. Its gradient is `∂L/∂q(i) = (1/(Bτ)) (Σ j w(i,j) p(j) − p(i))`, where w(i, j) is the softmax share.

**Cost.** B² dot products of length d for B pairs, after 2B encoder passes.

**Breaks when.** another passage in the batch also answers query i: the loss then pushes away a right answer.

**Unlocks.** B-image-text-contrast.

## Logic, Fact and Story

**Logic** Choosing the right passage among B is a classification with B classes, so the loss is ai/B-cross-entropy with the matching passage as the true class. Differentiate −ln of the share: the score of j gets w(i, j), minus 1 when j = i; a score is q(i)·p(j)/τ, so its derivative with respect to q(i) is p(j)/τ. The step against the gradient moves q(i) toward p(i) and away from the share-weighted average of all of them. With all scores equal the loss is ln B. A small τ makes the hardest wrong passage dominate.

**Fact** as of 2026-12-23, F-S2-058: dense passage retrieval uses the other passages in a batch as wrong answers for each question.

**Story** [label: documented] Contrastive predictive coding trained representations with a contrastive loss in which the true sample must be picked from among noise samples [src: src-oord-2018].

## In numbers

Queries (1, 0) and (0, 1), passages (0.6, 0.8) and (0.8, 0.6), τ = 0.1: each query scores its own passage 0.6 and the other 0.8, so the loss is ln(1 + e²) = 2.127 (drill DR-L6a-005). One step of 0.01 against the query gradient lowers it to 2.096.

## In code

Uses: `PassageEmbedding`

```java
package atlas;

/** Row i of the queries belongs with row i of the passages; every other passage in the batch is wrong. */
public class ContrastiveTraining {
    /** Mean over queries of minus the log of the share the matching passage gets. */
    public static double contrastiveTraining(double[][] q, double[][] p, double temperature) {
        double[][] share = shares(q, p, temperature);
        double loss = 0;
        for (int i = 0; i < q.length; i++) {
            loss -= Math.log(share[i][i]) / q.length;
        }
        return loss;
    }

    /** share[i][j] is the softmax over j of dot(q[i], p[j]) / temperature. */
    public static double[][] shares(double[][] q, double[][] p, double temperature) {
        if (q.length != p.length || temperature <= 0) {
            throw new IllegalArgumentException("need one passage per query and a positive temperature");
        }
        double[][] out = new double[q.length][p.length];
        for (int i = 0; i < q.length; i++) {
            double top = Double.NEGATIVE_INFINITY;
            for (int j = 0; j < p.length; j++) {
                out[i][j] = PassageEmbedding.dot(q[i], p[j]) / temperature;
                top = Math.max(top, out[i][j]);
            }
            double sum = 0;
            for (int j = 0; j < p.length; j++) {
                out[i][j] = Math.exp(out[i][j] - top);
                sum += out[i][j];
            }
            for (int j = 0; j < p.length; j++) {
                out[i][j] /= sum;
            }
        }
        return out;
    }

    /** The gradient of the loss with respect to the query vectors. */
    public static double[][] queryGradient(double[][] q, double[][] p, double temperature) {
        double[][] share = shares(q, p, temperature);
        double[][] g = new double[q.length][q[0].length];
        for (int i = 0; i < q.length; i++) {
            for (int j = 0; j < p.length; j++) {
                double pull = share[i][j] - (i == j ? 1 : 0);
                for (int c = 0; c < g[i].length; c++) {
                    g[i][c] += pull * p[j][c] / (temperature * q.length);
                }
            }
        }
        return g;
    }
}
```

## On the shelf

`torch.nn.functional.cross_entropy` applied to the matrix of similarities, with the diagonal as the targets.

## Referee

`referee/BkContrastiveTraining.java` recomputes the loss from its definition, compares the gradient with central differences on 300 random batches, shows a gradient without the matching-passage term failing, and checks ln B for equal scores, the pull of the hardest wrong passage at small τ, 2.127 and 2.096.
