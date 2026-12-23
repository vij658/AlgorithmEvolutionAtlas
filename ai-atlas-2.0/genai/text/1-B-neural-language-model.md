<!-- V3 · 2026-12-23 16:03 CST -->
# B-neural-language-model · A network that predicts the next token

Layer 1 · level 5 · keep or derive: DERIVE

## The pressure

A count table learns nothing about `dog` from sentences about `cat`, and most longer histories never occur at all.

## The block

**Picture.** Look up a vector for each of the last c tokens and join them. A small network turns that into one score per vocabulary token. A softmax turns the scores into chances: e to the power of each score, divided by the sum of these.

**Rule.** `q = softmax(W2 · tanh(W1 · x + b1) + b2)` where x joins the c embedding rows (c·d numbers), W1: (h × c·d), W2: (V × h), b1 has h numbers and b2 has V. The loss is the mean of −ln q[true token] over places that have c tokens before them.

**Cost.** Per place about c·d·h + h·V multiply-adds (one multiplication and one addition each). The biases b1 and b2 are numbers added to the sums. Parameters: V·d + h·c·d + h + V·h + V.

**Breaks when.** the text has no more than c tokens, or an id is at least V. Anything further back than c tokens cannot change q.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Start from B-next-token-loss and replace the row of counts by a function of the history. Tokens with similar rows in the table give similar x, hence similar q, so what is learned about one helps the other. The table and the four weight arrays are fitted by gradient steps that lower the loss (ai/B-backprop, ai/B-gradient-descent). The gradient is the direction in which the numbers raise the loss fastest, so a step goes the other way. The class does its own layer and softmax, since this track has no classes for those AI blocks yet; it shows prediction and loss, not training.

**Fact** none.

**Story** [label: documented] Bengio and others proposed learning a vector for each word together with the prediction of the next word, so that unseen sentences of similar words can still score well [src: src-bengio-2003].

## In numbers

Take V = 261, d = 3, c = 2, h = 4. The parameters are 783 + 24 + 4 + 1044 + 261 = 2116 (drill DR-L1b-006). With every weight and bias at zero all 261 tokens are equally likely, so the loss is ln 261 ≈ 5.565 (drill DR-L1b-007): about where training starts when the first weights are small.

## In code

Uses: `TokenEmbedding`, `SubwordEncoding`, `NextTokenLoss`

```java
package atlas;

import java.util.List;

/** Embeddings of the last c tokens, one tanh layer, then a score per token and a softmax. */
public class NeuralLanguageModel {
    /** w1 is (h x c*d), b1 has h numbers, w2 is (V x h), b2 has V. Returns V probabilities. */
    public static double[] predict(double[][] context, double[][] w1, double[] b1, double[][] w2, double[] b2) {
        int d = context[0].length;
        double[] x = new double[context.length * d];
        for (int i = 0; i < context.length; i++) {
            System.arraycopy(context[i], 0, x, i * d, d);
        }
        double[] hidden = affine(w1, x, b1);
        for (int i = 0; i < hidden.length; i++) {
            hidden[i] = Math.tanh(hidden[i]);
        }
        return softmax(affine(w2, hidden, b2));
    }

    /** The mean next-token loss of a text; its first c tokens serve only as context. */
    public static double neuralLanguageModel(double[][] table, List<int[]> merges, String text, int c,
            double[][] w1, double[] b1, double[][] w2, double[] b2) {
        double[][] rows = TokenEmbedding.tokenEmbedding(table, merges, text);
        List<Integer> ids = SubwordEncoding.subwordEncoding(merges, text);
        double[][] q = new double[rows.length - c][];
        int[] target = new int[rows.length - c];
        for (int i = c; i < rows.length; i++) {
            q[i - c] = predict(java.util.Arrays.copyOfRange(rows, i - c, i), w1, b1, w2, b2);
            target[i - c] = ids.get(i);
        }
        return NextTokenLoss.nextTokenLoss(q, target);
    }

    private static double[] affine(double[][] w, double[] x, double[] b) {
        double[] y = b.clone();
        for (int i = 0; i < w.length; i++) {
            for (int j = 0; j < x.length; j++) {
                y[i] += w[i][j] * x[j];
            }
        }
        return y;
    }

    private static double[] softmax(double[] s) {
        double top = s[0];
        for (double v : s) {
            top = Math.max(top, v);
        }
        double[] p = new double[s.length];
        double sum = 0;
        for (int i = 0; i < s.length; i++) {
            p[i] = Math.exp(s[i] - top);
            sum += p[i];
        }
        for (int i = 0; i < s.length; i++) {
            p[i] /= sum;
        }
        return p;
    }
}
```

## On the shelf

`torch.nn.Sequential` chains such layers in order.

## Referee

BkNeuralLanguageModel: predict and the mean loss against explicit sums with log-sum-exp on seeded nets, the parameter count, ln 261 and no gradient except b2 at all zero, and refused inputs.
