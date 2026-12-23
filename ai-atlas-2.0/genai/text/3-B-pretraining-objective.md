<!-- V2 · 2026-12-23 15:36 CST -->
# B-pretraining-objective · Learn by predicting the next token

Layer 3 · level 10 · keep or derive: KEEP

## The pressure

The decoder of layer 2 has random weights, so its guesses are noise. Training needs right answers, and text labelled by people is far too scarce to set that many weights.

## The block

**Picture.** Slide along any text. At every place the model guesses the coming token, then the text itself shows the answer. No person has to label anything.

**Rule.** `J(θ) = −(1/N) · Σ_documents Σ_t ln p_θ(x_{t+1} | x_1 … x_t)`, with θ all the weights, x the ids of one document and N the number of predictions in all documents together.

**Cost.** one forward pass per document; a document of n ids gives n − 1 predictions.

**Breaks when.** the pieces are averaged document by document instead of token by token, so a short document counts as much as a long one; or no document has two ids.

**Unlocks.** B-document-packing, B-corpus-cleaning, B-training-step, B-scaling-law-fit, B-memorised-text.

## Logic, Fact and Story

**Logic** By the chain rule of probability, the probability of a text is the product of the next-token probabilities. ai/B-maximum-likelihood asks for the weights that make the data most probable. Taking −ln turns the product into a sum, and dividing by N does not move the best point. So the objective is B-next-token-loss, weighted by tokens. A low value means the text is predictable to the model, not that the model is true or useful.

**Fact** F-S1-021: the first GPT paper pretrained on unlabelled text by maximising the probability of each token given those before it, and then tuned on labelled tasks, as of 2026-12-23.

**Story** [label: documented] Radford and others reported this two-stage recipe in 2018 [src: src-radford-2018].

## In numbers

Two documents give 4 and 8 predictions with mean losses 1 and 3. The mean over tokens is (4·1 + 8·3)/12 = 2.3333 (drill DR-L3a-001), not the 2 that a mean of the two means gives. With an all-zero table of 5 tokens the class returns ln 5 = 1.6094.

## In code

Uses: `DecoderLanguageModel`, `TransformerBlock`

```java
package atlas;

import java.util.List;

/** The mean of -ln of the probability of each true next token, over every token of every document. */
public class PretrainingObjective {
    /** A document of n ids gives n - 1 predictions; one of fewer than two ids gives none. */
    public static double pretrainingObjective(List<int[]> documents, double[][] table,
            TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        double[] loss = new double[documents.size()];
        int[] count = new int[documents.size()];
        for (int k = 0; k < loss.length; k++) {
            int[] ids = documents.get(k);
            if (ids.length >= 2) {
                loss[k] = DecoderLanguageModel.loss(ids, table, blocks, gain, shift);
                count[k] = ids.length - 1;
            }
        }
        return perToken(loss, count);
    }

    /** Joins the mean losses of pieces into the mean over all their tokens. */
    public static double perToken(double[] meanLoss, int[] tokens) {
        double sum = 0;
        long n = 0;
        for (int k = 0; k < meanLoss.length; k++) {
            sum += meanLoss[k] * tokens[k];
            n += tokens[k];
        }
        if (n == 0) {
            throw new IllegalArgumentException("need at least one next token");
        }
        return sum / n;
    }
}
```

## On the shelf

`torch.nn.functional.cross_entropy`, with the targets shifted one place to the left of the inputs.

## Referee

`BkPretrainingObjective` (simulation): a unigram case worked by hand, the chain rule through the decoder, token weighting against document weighting, the numbers 2.3333 and 1.6094, and refusal of one-id documents.
