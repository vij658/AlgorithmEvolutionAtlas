<!-- V2 · 2026-12-23 15:47 CST -->
# B-logistic-regression · Logistic regression

Layer 2 · level 4 · keep or derive: DERIVE

## The pressure

Layer 1's line predicts a number. Used for "will this customer leave?", it says 1.7 or −0.4, which are not chances. We need the line's score squeezed between 0 and 1, and a loss that punishes confident mistakes.

## The block

**Picture.** A dimmer switch on top of a ruler. The ruler (the line) can read any number; the dimmer turns very negative readings almost off, very positive ones almost fully on, and 0 to half brightness.

**Rule.** `p = sigmoid(w·x + b) = 1 / (1 + exp(−(w·x + b)))`

- x: n features of one example; w: n weights; b: the shift; p: the chance of yes
- fit w and b by gradient descent on the average cross-entropy, whose slope is `(p − y) · x` for w and `(p − y)` for b, with y = 1 for yes and 0 for no

**Cost.** Per step: one dot product per example, so n·m work for m examples of n features.

**Breaks when.** The two classes can be split perfectly by a line: the loss keeps falling as the weights grow, so they never settle. The classes are not split by a line at all: no weights fit well.

**Unlocks.** B-imitation-learning, B-word-embedding, B-sequence-labelling.

## Logic, Fact and Story

**Logic** Derivation from the needs. Give softmax (B-softmax) two scores, z for yes and 0 for no: the yes chance is `exp(z) / (exp(z) + 1) = sigmoid(z)`. Let the score be a line, `z = w·x + b` (B-linear-model). Cross-entropy on these two scores (B-cross-entropy) has slope `q − onehot` on the scores; on z that is `p − y`. The chain rule through `z = w·x + b` multiplies by x for each weight and by 1 for b. Averaging over examples and stepping against it is B-gradient-descent.

**Fact** none.

**Story** [label: documented] D. R. Cox, in the Journal of the Royal Statistical Society in 1958, studied sequences of 0s and 1s in which the chance of a 1 depends on other measured variables, and developed tests and estimates for them. The summary read does not show the logistic formula itself. [src: src-cox-1958]

## In numbers

One feature, w = 2, b = −1, at x = 1, so the score is 1.

- The chance of yes is 0.7311 (DR-L2b-017).
- If the answer is yes, the loss is 0.3133 nats (DR-L2b-018), and the slope on w is −0.2689 (DR-L2b-019): a step raises w.

## In code

The chance comes from the line and the sigmoid; the loss from cross-entropy; the walk from gradient descent.

Uses: `LinearModel`, `Softmax`, `CrossEntropy`, `GradientDescent`

```java
package atlas;

/** A line squashed into a chance, fitted by walking downhill
 *  on cross-entropy. */
public class LogisticRegression {
    /** P(yes | x) = sigmoid(w·x + b). */
    public static double probability(
            double[] w, double b, double[] x) {
        return Softmax.sigmoid(LinearModel.linearModel(w, b, x));
    }

    /** Cross-entropy of one example: the scores are (z, 0),
     *  class 0 is yes and class 1 is no. */
    public static double loss(
            double[] w, double b, double[] x, boolean yes) {
        double z = LinearModel.linearModel(w, b, x);
        return CrossEntropy.crossEntropy(
            new double[] {z, 0}, yes ? 0 : 1);
    }

    /** Fit the knobs {w[0..n−1], b} from zero: each step moves
     *  them by −eta times the average of (p − y)·(x, 1). */
    public static double[] logisticRegression(
            double[][] xs, boolean[] ys, double eta, int steps) {
        int n = xs[0].length;
        double[] k = new double[n + 1];
        for (int t = 0; t < steps; t++) {
            double[] g = new double[n + 1];
            double[] w = java.util.Arrays.copyOf(k, n);
            for (int i = 0; i < xs.length; i++) {
                double e = probability(w, k[n], xs[i])
                    - (ys[i] ? 1 : 0);
                for (int j = 0; j < n; j++) {
                    g[j] += e * xs[i][j] / xs.length;
                }
                g[n] += e / xs.length;
            }
            k = GradientDescent.step(k, g, eta);
        }
        return k;
    }
}
```

## On the shelf

PyTorch: `torch.nn.BCEWithLogitsLoss` is the loss; a `torch.nn.Linear` layer with one output gives the score.

## Referee

`BkLogisticRegression`: the chance against the plain sigmoid and the loss against the softplus, within derived bounds; the slope (p − y)(x, 1) against nudged knobs; the fit never rises and reaches the Newton minimum at the proved rate of gradient descent; XOR stays at ln 2; a perfect split never settles; the worked numbers.
