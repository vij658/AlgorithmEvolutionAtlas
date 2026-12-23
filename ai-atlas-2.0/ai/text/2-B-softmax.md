<!-- V2 · 2026-12-23 15:41 CST -->
# B-softmax · Softmax

Layer 2 · level 2 · keep or derive: KEEP

## The pressure

One cut splits yes from no, but a digit reader must choose among ten digits. The model gives one score per class, any real numbers. We need them turned into chances: none negative, all adding to one, the largest score the most likely.

## The block

**Picture.** A vote where each candidate's score is turned into a share of the room. Every candidate gets some share, the leader gets the most, and the shares fill the room exactly.

**Rule.** `q[i] = exp(s[i]) / Σ exp(s[j]) = exp(s[i] − LSE(s))`

- s: k scores (often called logits); q: k chances
- LSE: the log of the sum of exps (B-log-sum-exp), so nothing overflows

**Cost.** k exps, one sum, k divisions.

**Breaks when.** Scores far apart make one chance round to 1 and the rest to 0, and the slopes used for learning vanish. Large scores leave a small rounding drift in the total of `exp(s − LSE)`, because LSE itself is rounded; the class divides it out.

**Unlocks.** B-cross-entropy, B-logistic-regression, B-discrete-sampling, B-policy-gradient, B-multiplicative-weights, B-encoder-decoder, B-calibration.

## Logic, Fact and Story

**Logic** Each exp is positive, so each q is positive, and dividing by the total makes them add to one: q is a distribution (A-probability-rules). Adding the same number c to every score multiplies top and bottom by `exp(c)`, so q does not change; only differences of scores count. With two classes and scores (z, 0), `q[0] = exp(z) / (exp(z) + 1) = 1 / (1 + exp(−z))`, the sigmoid. The slope of a chance on its own score is `q[i] · (1 − q[i])`, small when q is near 0 or 1.

**Fact** none.

**Story** [label: documented] John Bridle, in a NIPS paper with a 1990 Crown copyright, changed a network's output layer so that its outputs formed a probability distribution: the exp of each input over the sum of all of them. He named this normalised exponential softmax. [src: src-bridle-1990]

## In numbers

Scores 2, 1 and 0.

- The first gets 0.6652 (DR-L2b-010), the last 0.0900 (DR-L2b-011), the middle the rest.
- Scores 102, 101 and 100 give the same three chances: only the gaps count.

## In code

`softmax` asks log-sum-exp for the shift and checks the result is a distribution.

Uses: `LogSumExp`, `ProbabilityRules`

```java
package atlas;

/** Scores in, probabilities out: positive, and adding to one. */
public class Softmax {
    /** q[i] = exp(s[i] − ln Σ exp(s)): the same as
     *  exp(s[i]) / Σ exp(s), with no overflow. Large scores
     *  leave a rounding drift in the total, so the last loop
     *  divides it out. */
    public static double[] softmax(double[] s) {
        double lse = LogSumExp.logSumExp(s);
        double[] q = new double[s.length];
        double total = 0;
        for (int i = 0; i < s.length; i++) {
            q[i] = Math.exp(s[i] - lse);
            total += q[i];
        }
        for (int i = 0; i < s.length; i++) q[i] /= total;
        if (!ProbabilityRules.isDistribution(q)) {
            throw new IllegalStateException("not a distribution");
        }
        return q;
    }

    /** Two classes with scores z and 0: the first chance is
     *  1 / (1 + exp(−z)), the sigmoid. */
    public static double sigmoid(double z) {
        return softmax(new double[] {z, 0})[0];
    }
}
```

## On the shelf

PyTorch: `torch.nn.functional.softmax` (`torch.softmax` is an alias).

## Referee

`BkSoftmax`: each chance against the same division worked in 80-digit decimals, within a bound derived from the roundings; the chances are positive and add to 1; only the gaps of the scores count; two classes give the sigmoid; the slope q (1 − q) against nudged scores; no overflow at 1000; the worked 0.6652 and 0.0900.
