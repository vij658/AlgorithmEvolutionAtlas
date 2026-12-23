<!-- V2 · 2026-12-23 15:16 CST -->
# B-perplexity · Perplexity of held-out text

Layer 1 · level 2 · keep or derive: KEEP

## The pressure

A loss of 1.386 means little to a reader. How unsure was the model, in choices?

## The block

**Picture.** Undo the logarithm. The result is the size of a fair die that would surprise you as much as the model was surprised, on average.

**Rule.** `PP = exp(L)` where L is the next-token loss on text that was not used to fit the model. Equivalently PP = P^(−1/n) for text probability P and n places.

**Cost.** One exponential on top of the loss.

**Breaks when.** the test text was part of the training text (the number then flatters the model), or two models cut text into different tokens (their n and V differ, so the numbers do not compare).

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** If every true token got 1/m, then L = ln m and PP = m. In general PP is one over the geometric mean of the given probabilities. By A-prediction-is-compression the same predictor can write the text in about −log2 P = n · log2 PP bits, within 2 bits. So a lower perplexity is a shorter file.

**Fact** none.

**Story** [label: unknown] Who first named this number perplexity we have not traced.

## In numbers

For the true-token chances 0.5, 0.25, 0.125 the loss is about 1.386, so PP = exp(1.386) = 4 (drill DR-L1b-005): as unsure as a choice among 4. Over those 3 tokens that is 3 · log2 4 = 6 bits.

## In code

Uses: `NextTokenLoss`

```java
package atlas;

/** The exponential of the next-token loss. */
public class Perplexity {
    /** q and target come from text the model was not fitted on. */
    public static double perplexity(double[][] q, int[] target) {
        return Math.exp(NextTokenLoss.nextTokenLoss(q, target));
    }

    /** The bits an ideal coder needs for the whole text with this predictor, before rounding. */
    public static double bits(double[][] q, int[] target) {
        return target.length * Math.log(perplexity(q, target)) / Math.log(2);
    }
}
```

## On the shelf

`torch.exp` of the mean loss.

## Referee

BkPerplexity: the class against 1/m cases and the root of the product, bits against the code length, the page numbers, and two cuts of one text with equal bits but unequal perplexity.
