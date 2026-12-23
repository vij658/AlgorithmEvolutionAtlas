<!-- V2 · 2026-12-23 15:37 CST -->
# B-log-sum-exp · Log of a sum of exponentials

Layer 2 · level 1 · keep or derive: DERIVE

## The pressure

Turning scores into chances, and scoring a classifier, both need `ln Σ exp(s)`. A score of 1000 is ordinary for a model, but `exp(1000)` is far beyond the largest double, so the sum becomes infinity and every number after it is lost.

## The block

**Picture.** Weighing a feather and an elephant on a kitchen scale breaks the scale. Weigh the elephant on a truck scale, then add the feather as a tiny correction. Pull the largest term out, and what is left is small.

**Rule.** `ln Σ exp(s[i]) = m + ln Σ exp(s[i] − m)`, where `m = max s[i]`.

- s: k scores, any real numbers
- after the shift every exponent is at most 0, so every term lies in (0, 1], and the largest term is exactly 1

**Cost.** Two passes over k scores: one for the maximum, one for k exps and a log.

**Breaks when.** Every score is minus infinity (the sum is empty: the answer is minus infinity, which the code returns). The plain form overflows once one score is past what exp can hold.

**Unlocks.** B-softmax, B-hidden-markov-model, B-naive-bayes, B-conditional-random-field.

## Logic, Fact and Story

**Logic** Derivation in two lines. Factor `exp(m)` out of every term: `Σ exp(s[i]) = exp(m) · Σ exp(s[i] − m)`. Take ln of both sides; ln turns the product into a sum: `m + ln Σ exp(s[i] − m)`. The same answer, with no huge number on the way. The sum inside is between 1 and k, so its log is between 0 and ln k: no overflow and no log of 0. Doubles round every step (A-float-precision), and the shift keeps each step small enough to round well.

**Fact** In Java an overflow gives a signed infinity and throws no error (F-A0-010, read 2026-12-23). The plain form fails without a word.

**Story** [label: folklore] A 2019 paper on computing this function calls the shift by the maximum a well known way to avoid overflow, proves that every shifted exponential then lies between 0 and 1, and gives no first source for the trick. [src: src-blanchard-2019]

## In numbers

Two scores of 1000 each.

- Shifted: `1000 + ln(1 + 1)` = 1000.6931 (DR-L2b-006).
- Plain: `exp(1000)` overflows, and the class's `naive` method returns infinity.

## In code

Uses: none

```java
package atlas;

/** ln Σ exp(s[i]) without overflow: take the largest out first. */
public class LogSumExp {
    /** m + ln Σ exp(s[i] − m), with m the largest score.
     *  Every exp is at most 1, and the one for m is exactly 1. */
    public static double logSumExp(double[] s) {
        double m = Double.NEGATIVE_INFINITY;
        for (double v : s) m = Math.max(m, v);
        if (m == Double.NEGATIVE_INFINITY) return m;
        double sum = 0;
        for (double v : s) sum += Math.exp(v - m);
        return m + Math.log(sum);
    }

    /** The textbook form, for comparison: overflows to
     *  infinity once one score is too large for exp. */
    public static double naive(double[] s) {
        double sum = 0;
        for (double v : s) sum += Math.exp(v);
        return Math.log(sum);
    }
}
```

## On the shelf

PyTorch: `torch.logsumexp`. NumPy: `numpy.logaddexp`, for two inputs at a time.

## Referee

`BkLogSumExp`: the class against the same sum worked in 80-digit decimals, within a bound derived from the roundings; one score comes back exactly; the answer lies between the largest score and that plus ln k; 710, 1000 and 1e308 stay finite where the plain form overflows; minus infinity and no scores; the worked 1000.6931.
