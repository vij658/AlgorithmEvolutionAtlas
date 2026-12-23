<!-- V2 · 2026-12-23 15:35 CST -->
# B-prefill-and-decode · Reading the prompt, then writing

Layer 5 · level 10 · keep or derive: KEEP

## The pressure

A model reads a thousand-token prompt and then writes an answer. All thousand tokens of the prompt are known at once. Token 2 of the answer does not exist until token 1 has been chosen.

## The block

**Picture.** Reading is one wide pass over the whole prompt. Writing is a long chain of narrow passes, one token each, every one waiting for the one before it.

**Rule.** `t_pass(n) >= max(2·P·n / R, P·b / B)` where n is the tokens in the pass, P the weights, b the bytes per weight, R the operations a second and B the bytes read a second. Prefill is n = the prompt length; each decode step has n = 1.

**Cost.** One prefill pass, then one pass per answer token. Cache traffic and the growth of attention with length are left out of this floor.

**Breaks when.** `n` reaches `b·R / (2B)`: from there arithmetic, not reading, sets the floor, even for a pass counted as decoding.

**Unlocks.** B-kv-cache, B-decode-bandwidth-limit, B-token-latency, B-split-prefill-serving.

## Logic, Fact and Story

**Logic** A-traffic-floor says a step cannot end before its arithmetic is done or its bytes are read. A pass reads each weight once, however many tokens it carries, while its arithmetic grows with the tokens. So wide passes are limited by arithmetic and narrow ones by reading. The causal mask lets the prompt run in parallel; sampling forces the answer to run in series.

**Fact** F-S1-063: Pope and others observed that decoding is limited by memory traffic and prompt processing by arithmetic, as of 2026-12-23.

**Story** [label: documented] A 2022 study of how to serve large transformers separated the two phases by what limits each [src: src-pope-2022].

## In numbers

Take a made-up machine of 10^14 operations and 10^12 bytes a second, 7·10^9 weights and 2 bytes each. A prompt of 1000 tokens takes at least 0.14 s, set by arithmetic (drill DR-L5a-001). One decode step takes at least 0.014 s, set by reading (drill DR-L5a-002). The two floors meet at 100 tokens.

## In code

Uses: `DecoderLanguageModel`, `TransformerBlock`, `TrafficFloor`

```java
package atlas;

/** A prompt is read in one pass; an answer costs one pass for each new token. */
public class PrefillAndDecode {
    /** One pass over the whole prompt; returns the distribution of the first new token. */
    public static double[] prefill(int[] prompt, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        double[][] p = DecoderLanguageModel.decoderLanguageModel(prompt, table, blocks, gain, shift);
        return p[p.length - 1];
    }

    /** Greedy writing: token t + 1 cannot start before token t is chosen. */
    public static int[] prefillAndDecode(int[] prompt, int newTokens, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        int[] ids = java.util.Arrays.copyOf(prompt, prompt.length + newTokens);
        for (int n = prompt.length; n < ids.length; n++) {
            double[] p = prefill(java.util.Arrays.copyOf(ids, n), table, blocks, gain, shift);
            for (int t = 1; t < p.length; t++) {
                if (p[t] > p[ids[n]]) {
                    ids[n] = t;
                }
            }
        }
        return java.util.Arrays.copyOfRange(ids, prompt.length, ids.length);
    }

    /** Least seconds for a pass over n new tokens: 2 operations per weight per token, weights read once. */
    public static double passFloor(long n, long parameters, int bytesPerWeight, double rate, double bandwidth) {
        return TrafficFloor.trafficFloor(2.0 * parameters * n, (double) parameters * bytesPerWeight, rate, bandwidth);
    }

    /** The number of tokens in one pass at which arithmetic and reading take equally long. */
    public static double balanceTokens(int bytesPerWeight, double rate, double bandwidth) {
        return bytesPerWeight * rate / (2 * bandwidth);
    }
}
```

## On the shelf

No NumPy or PyTorch name. In a serving stack the two phases usually appear as separate timings: time to the first token and time per later token.

## Referee

`BkPrefillAndDecode`: counted operations and bytes against the pass floor; the balance point by search; each prompt row from one wide pass, bit for bit; every written token from a second full pass; the page numbers.
