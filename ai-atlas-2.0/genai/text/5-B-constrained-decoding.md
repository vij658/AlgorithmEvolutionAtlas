<!-- V2 · 2026-12-23 15:37 CST -->
# B-constrained-decoding · Allowing only valid next tokens

Layer 5 · level 10 · keep or derive: KEEP

## The pressure

A program asks for a date or a JSON object and gets one with a missing bracket or a friendly sentence in front. One wrong token anywhere and the whole answer cannot be parsed.

## The block

**Picture.** A turnstile before the draw. A small map of the format says which tokens may pass from the current place; all others are set to zero and the rest share the probability.

**Rule.** `q(t) = p(t)·[next(state, t) exists] / Σ_u p(u)·[next(state, u) exists]`; draw t from q, then `state <- next(state, t)` until the end state.

**Cost.** One table row of V entries per step, on top of the model pass.

**Breaks when.** no allowed token remains, or the length budget ends before the end state: the output is not valid and the program must say so. The format being right says nothing about the content being right.

**Unlocks.** B-structured-output.

## Logic, Fact and Story

**Logic** Every token written is allowed from the current state, so a run that reaches the end state is in the format, whatever the model prefers. But renormalising step by step is not the model conditioned on valid outputs. Let a first token be a or b, each with probability 0.5; after a every continuation is valid, after b only a tenth of the mass is. Step by step keeps 0.5 and 0.5; conditioning on a valid whole would give about 0.909 and 0.091.

**Fact** F-S1-052: Willard and Louf treated generation as moves through a finite-state machine, so output is guaranteed to match a pattern or grammar, as of 2026-12-23.

**Story** [label: documented] Their 2023 paper also indexed the vocabulary by state to keep the check cheap [src: src-willard-louf-2023].

## In numbers

From p = (0.4, 0.3, 0.2, 0.1) with only the second and fourth tokens allowed, the kept mass is 0.4 (drill DR-L5a-014) and q = (0, 0.75, 0, 0.25).

## In code

Uses: `DecoderLanguageModel`, `TransformerBlock`, `TemperatureSampling`

```java
package atlas;

/** A small machine says which tokens may come next; the others get probability 0 before the draw. */
public class ConstrainedDecoding {
    /** next[state][token] is the state after the token, or -1 where the token would break the format. */
    public static double[] mask(double[] p, int[] allowedRow) {
        double[] q = new double[p.length];
        double sum = 0;
        for (int t = 0; t < p.length; t++) {
            q[t] = allowedRow[t] >= 0 ? p[t] : 0;
            sum += q[t];
        }
        if (!(sum > 0)) {
            throw new IllegalStateException("no allowed token has any probability");
        }
        for (int t = 0; t < p.length; t++) {
            q[t] /= sum;
        }
        return q;
    }

    /** Writes until state end is reached; u holds one uniform number per token. */
    public static int[] constrainedDecoding(int[] prompt, int[][] next, int end, double temperature, double[] u,
            double[][] table, TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        int[] ids = prompt.clone();
        int state = 0;
        for (int i = 0; state != end; i++) {
            if (i == u.length) {
                throw new IllegalStateException("out of length before the format was complete");
            }
            double[][] p = DecoderLanguageModel.decoderLanguageModel(ids, table, blocks, gain, shift);
            double[] q = mask(p[p.length - 1], next[state]);
            int token = TemperatureSampling.temperatureSampling(q, temperature, u[i]);
            ids = java.util.Arrays.copyOf(ids, ids.length + 1);
            ids[ids.length - 1] = token;
            state = next[state][token];
        }
        return java.util.Arrays.copyOfRange(ids, prompt.length, ids.length);
    }
}
```

## On the shelf

`torch.Tensor.masked_fill` sets refused scores to minus infinity. On AWS: structured outputs in Amazon Bedrock.

## Referee

`BkConstrainedDecoding`: a second walker over random format machines draws the same tokens; every token allowed; failures raised; step-by-step renormalising against conditioning on whole outputs; the page numbers.
