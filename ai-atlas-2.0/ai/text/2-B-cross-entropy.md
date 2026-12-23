<!-- V2 · 2026-12-23 15:43 CST -->
# B-cross-entropy · Cross-entropy loss

Layer 2 · level 3 · keep or derive: KEEP

## The pressure

Softmax gives chances, and layer 1 would score them by squared error. But when the model is confidently wrong, giving the true class a chance near 0, the slope of squared error on that score is near 0 too. The model barely moves exactly when it is most wrong.

## The block

**Picture.** A weather forecaster is paid by how surprised she was. Saying 1 percent for rain on a day it pours costs her a lot; saying 90 percent costs little. Surprise punishes confident mistakes hard, and that is what makes her honest.

**Rule.** For one example with scores s and true class y:

`L = −ln q[y] = LSE(s) − s[y]`, with `q = softmax(s)`

Its slope on the scores: `∂L/∂s = q − onehot(y)`, where onehot(y) is 1 at y and 0 elsewhere.

For a target spread over the classes, p: `H(p, q) = −Σ p · ln q = H(p) + KL(p ‖ q)` (H in nats).

**Cost.** One log-sum-exp per example; the slope costs one softmax.

**Breaks when.** A chance of exactly 0 on the true class: the loss is infinite. Computing `ln(softmax(s)[y])` in two steps instead of `LSE(s) − s[y]` can take the log of a chance that rounded to 0.

**Unlocks.** B-maximum-likelihood, B-logistic-regression, B-contrastive-learning, B-perplexity.

## Logic, Fact and Story

**Logic** `−ln(exp(s[y]) / Σ exp(s)) = LSE(s) − s[y]`: no softmax is needed for the value. The slope of LSE on s[i] is `exp(s[i]) / Σ exp(s) = q[i]`, and the slope of `−s[y]` is −1 at y, so the slope is `q − onehot(y)`. On the true score it is `q[y] − 1`, near −1 when q[y] is near 0: a full push. Squared error on the chance, `(1 − q[y])²`, has slope `−2 (1 − q[y]) · q[y] (1 − q[y])` on the same score, using the softmax slope `q (1 − q)`, which vanishes as q[y] goes to 0. Since H(p) does not depend on the model, lowering cross-entropy lowers KL(p ‖ q) (B-kl-divergence).

**Fact** none.

**Story** [label: documented] In the same paper that named softmax, John Bridle replaced squared error with a relative-entropy score, the average negative log of the chance given to the correct class. He showed that this matched a training rule that had already helped speech recognisers. [src: src-bridle-1990]

## In numbers

Scores 2, 1 and 0.

- True class is the one with score 0: loss 2.4076 nats (DR-L2b-012); true class has score 2: 0.4076 (DR-L2b-013).
- Slope on the true score 0: −0.9100 (DR-L2b-014).
- When the true class has chance 0.01: squared error's slope is −0.0196 (DR-L2b-015), cross-entropy's −0.99 (DR-L2b-016), about fifty times stronger.

## In code

`crossEntropy` needs only log-sum-exp; `gradient` needs softmax; `entropyPlusKl` gets H(p, q) a second way.

Uses: `LogSumExp`, `Softmax`, `Entropy`, `KlDivergence`

```java
package atlas;

/** Score a classifier by its surprise at the true answer. */
public class CrossEntropy {
    /** −ln q[y] with q = softmax(s), computed as
     *  ln Σ exp(s) − s[y], in nats. */
    public static double crossEntropy(double[] s, int y) {
        return LogSumExp.logSumExp(s) - s[y];
    }

    /** The slope of the loss on each score: q − onehot(y). */
    public static double[] gradient(double[] s, int y) {
        double[] g = Softmax.softmax(s);
        g[y] -= 1;
        return g;
    }

    /** H(p, q) = −Σ p·ln q in nats, for a target p that is
     *  spread over the classes. */
    public static double between(double[] p, double[] q) {
        double h = 0;
        for (int k = 0; k < p.length; k++) {
            if (p[k] > 0) h -= p[k] * Math.log(q[k]);
        }
        return h;
    }

    /** The same number another way: H(p) in nats plus
     *  KL(p ‖ q). */
    public static double entropyPlusKl(double[] p, double[] q) {
        return Entropy.entropy(p) * Math.log(2)
            + KlDivergence.klDivergence(p, q);
    }
}
```

## On the shelf

PyTorch: `torch.nn.CrossEntropyLoss`. Read its documentation for what it expects as input.

## Referee

`BkCrossEntropy`: the loss against the same sum worked in 80-digit decimals, within a bound derived from the roundings; the slope q − onehot(y) against the model and against nudged scores; one subtraction stays finite where the two-step log fails; H(p, q) equals H(p) plus KL; squared error's weak slope at 0.01; the worked numbers.
