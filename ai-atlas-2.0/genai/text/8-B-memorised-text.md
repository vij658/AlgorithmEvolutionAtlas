<!-- V2 · 2026-12-23 16:26 CST -->
# B-memorised-text · Training text that comes back out

Layer 8 · level 11 · keep or derive: KEEP

## The pressure

B-pretraining-objective lowers the loss on the very text it is shown, and nothing in it says which strings may be repeated. A key or a phone number that sat in the training files can be written out again to a stranger.

## The block

**Picture.** Show the model the first words of something it was trained on and let it continue. If the rest comes out exactly, the model has been holding it, whether anyone meant it to or not.

**Rule.** `S = Σ −ln p(x_i | x_1 … x_{i−1})` over i = m+1 to n; if `S < ln 2`, greedy decoding from the first m tokens returns all n. x is a text of n token ids, m ≥ 1 the prefix length, p the model's chance of the true next token.

**Cost.** one forward pass for each of the n − m continued tokens, for each text probed.

**Breaks when.** used to clear a model: a text that fails to come back from one prefix can still come out from another prefix, or by sampling.

**Unlocks.** B-personal-data-handling.

## Logic, Fact and Story

**Logic** The objective of B-pretraining-objective is smallest when the model gives each context the shares of what followed it in training. A long or odd prefix usually occurred with one continuation only, so the best fit puts almost all the chance on it. If S < ln 2, every term is below ln 2, so every true token has p above one half. Then it is the largest entry, and B-greedy-decoding picks it, step after step. The test is sufficient, not necessary.

**Fact** F-S2-031: researchers extracted hundreds of exact training sequences from GPT-2, names and phone numbers among them, and larger models gave up more, as of 2026-12-23.

**Story** [label: documented] Carlini and others reported in 2020 that some recovered strings had appeared in a single training document, so rarity was no protection [src: src-carlini-2020].

## In numbers

ln 2 is 0.693 (drill DR-L8b-001). Four continued tokens at 0.9 each give S = 0.421 (drill DR-L8b-002), so the text must return. At 0.45 each among three tokens, with 0.275 on the others, S is far above the line and the text still returns: passing S is one way to leak, not the only one.

## In code

Uses: `GreedyDecoding`, `NextTokenLoss`

```java
package atlas;

import java.util.Arrays;
import java.util.function.Function;

/** Does the model give a training text back when shown its beginning? */
public class MemorisedText {
    /** prefix is at least 1. model maps all tokens so far to next-token probabilities. */
    public static boolean memorisedText(Function<int[], double[]> model, int[] text, int prefix) {
        int[] start = Arrays.copyOf(text, prefix);
        return Arrays.equals(GreedyDecoding.generate(model, start, text.length - prefix), text);
    }

    /** The summed -ln p of the true tokens after the prefix. Below ln 2 the text must come back. */
    public static double suffixLoss(Function<int[], double[]> model, int[] text, int prefix) {
        double[][] q = new double[text.length - prefix][];
        int[] target = new int[q.length];
        for (int i = 0; i < q.length; i++) {
            q[i] = model.apply(Arrays.copyOf(text, prefix + i));
            target[i] = text[prefix + i];
        }
        return NextTokenLoss.nextTokenLoss(q, target) * q.length;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Guardrails can screen replies, as a pointer only; it does not remove anything from a model's weights.

## Referee

`BkMemorisedText`: every text and prefix of a seeded toy model, walked greedily by hand; the loss summed by hand; below ln 2 the text always comes back, above it sometimes too, and a longer prefix can bring back what a shorter one missed; the page numbers 0.693 and 0.421.
