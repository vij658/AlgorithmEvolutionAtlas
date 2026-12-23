<!-- V2 · 2026-12-23 15:16 CST -->
# B-greedy-decoding · Always take the likeliest token

Layer 1 · level 1 · keep or derive: DERIVE

## The pressure

A model gives a distribution, not a text. Something must pick one token, append it and ask again.

## The block

**Picture.** At every step take the tallest bar, add that token to the text, and ask the model again.

**Rule.** `x_next = argmax_t q[t]` where q is the model's distribution given all tokens so far. Ties go to the lowest id.

**Cost.** Per new token one call of the model and V comparisons.

**Breaks when.** the same short context returns: with a model that looks at a fixed number of tokens, the output then repeats that cycle for ever.

**Unlocks.** B-temperature-sampling, B-beam-search, B-memorised-text.

## Logic, Fact and Story

**Logic** By A-sequence-factorisation the text's probability is the product of the chosen chances. Greedy makes each factor as large as it can at its turn. That does not make the product the largest possible, since an early choice fixes which factors come later. It has no random part: the same model and prompt give the same text.

**Fact** none.

**Story** [label: documented] Holtzman and others reported that decoding for the most likely text gives bland and repetitive output [src: src-holtzman-2019].

## In numbers

Let token A be followed by B with chance 0.6, and B by A with chance 0.7. Greedy from A writes B A B A and never stops. The product for those four steps is 0.6 · 0.7 · 0.6 · 0.7 = 0.1764 (drill DR-L1b-008).

## In code

Uses: none

```java
package atlas;

import java.util.Arrays;
import java.util.function.Function;

/** Writes by taking the likeliest next token every time. */
public class GreedyDecoding {
    /** The index of the largest probability; the lowest index wins a tie. */
    public static int greedyDecoding(double[] p) {
        int best = 0;
        for (int i = 1; i < p.length; i++) {
            if (p[i] > p[best]) {
                best = i;
            }
        }
        return best;
    }

    /** model maps all tokens so far to next-token probabilities. Returns the prompt plus steps tokens. */
    public static int[] generate(Function<int[], double[]> model, int[] prompt, int steps) {
        int[] seq = prompt.clone();
        for (int s = 0; s < steps; s++) {
            int next = greedyDecoding(model.apply(seq));
            seq = Arrays.copyOf(seq, seq.length + 1);
            seq[seq.length - 1] = next;
        }
        return seq;
    }
}
```

## On the shelf

`torch.argmax`.

## Referee

BkGreedyDecoding: every small weight vector with its ties, every 3-token one-step table walked and seen to cycle, the page numbers, and a case where greedy misses the likeliest text.
