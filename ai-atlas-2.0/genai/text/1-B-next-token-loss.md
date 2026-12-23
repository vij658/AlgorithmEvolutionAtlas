<!-- V2 · 2026-12-23 15:16 CST -->
# B-next-token-loss · Surprise at the next token

Layer 1 · level 1 · keep or derive: KEEP

## The pressure

A model and its rival each give a long text a tiny probability. The number shrinks with every token and soon rounds to 0, and two texts of different length cannot be compared.

## The block

**Picture.** At each place, ask what chance the model gave the token that really came. Take minus its natural log. Average over the places. Lower is better.

**Rule.** `L = −(1/n) · Σi ln q_i[t_i]` where q_i is the model's distribution over V tokens at place i, t_i is the true token and n the number of places.

**Cost.** n logarithms and n additions, after the model has produced its n distributions.

**Breaks when.** some q_i[t_i] is 0: the loss is infinite.

**Unlocks.** B-perplexity, B-neural-language-model, B-decoder-language-model, B-direct-preference-loss.

## Logic, Fact and Story

**Logic** By A-sequence-factorisation the probability of the text is P = Π q_i[t_i]. So L = −ln P / n: the log turns the product into a sum that does not underflow, and dividing by n makes texts of different length comparable. It is the average cross-entropy of ai/B-cross-entropy, with the true next token as the answer. Lowering L and raising P are the same thing.

**Fact** none.

**Story** [label: unknown] We have not read a source for the first use of this number on language. Remember it as the price a model pays for each surprise.

## In numbers

Suppose the true tokens got 0.5, 0.25 and 0.125. Then L = (ln 2 + ln 4 + ln 8) / 3 = 2 · ln 2 ≈ 1.386 (drill DR-L1b-004). A model that gave 1 every time would score 0.

## In code

Uses: none

```java
package atlas;

/** The mean of -ln of the probability that was given to the token that really came next. */
public class NextTokenLoss {
    /** q[i] is the predicted distribution at place i, target[i] the true token. Infinite if any truth got 0. */
    public static double nextTokenLoss(double[][] q, int[] target) {
        if (target.length == 0 || q.length != target.length) {
            throw new IllegalArgumentException("need one distribution per target, and at least one");
        }
        double sum = 0;
        for (int i = 0; i < target.length; i++) {
            sum -= Math.log(q[i][target[i]]);
        }
        return sum / target.length;
    }
}
```

## On the shelf

`torch.nn.functional.cross_entropy`, which takes scores before the softmax, not probabilities.

## Referee

BkNextTokenLoss: the class against an integer form with power-of-two chances, the product, reordering, repetition, a zero chance, underflow and the page numbers.
