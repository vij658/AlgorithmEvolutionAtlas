<!-- V2 · 2026-12-23 15:35 CST -->
# B-decode-bandwidth-limit · Decoding limited by reading weights

Layer 5 · level 11 · keep or derive: KEEP

## The pressure

A machine that can do 10^14 operations a second writes one answer at under a hundred tokens a second. It is not busy computing. It is waiting for the weights to arrive, once per token.

## The block

**Picture.** A huge book read cover to cover to write one word. Readers who share the reading each get their word from the same pass.

**Rule.** `tokens/s <= batch / max(2·P·batch / R, P·b / B)`. For batch = 1 and reading in charge this is `B / (P·b)`: bandwidth over the bytes of the weights.

**Cost.** One full read of P·b bytes and 2·P·batch operations per step.

**Breaks when.** the batch passes `b·R / (2B)`; then a larger batch no longer adds tokens a second. Also when the weights sit in memory fast enough that R is reached first.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Each new token needs every weight of every layer once, apart from the single row looked up for the input. The arithmetic per weight is small, so the data cannot be reused before it is gone. Three repairs follow from the two terms: fewer bytes per weight, more tokens per read, or faster memory. Cache reads add to the bytes and lower the ceiling further.

**Fact** F-S1-064: in the analysis by Pope and others, loading weights dominates a decoding step at small batches and loading the cache at large ones, as of 2026-12-23.

**Story** [label: documented] The same serving study worked out which load dominates at which batch size [src: src-pope-2022].

## In numbers

A shape of 32 layers, width 4096, feed-forward width 11008 and 32000 tokens has 5165252608 weights. At 2 bytes each and 10^12 bytes a second, one sequence gets at most 96.8 tokens a second (drill DR-L5a-008). Arithmetic catches up at a batch of 100 (drill DR-L5a-009), where the total is about 9680.

## In code

Uses: `PrefillAndDecode`, `TrafficFloor`

```java
package atlas;

/** One decoding step reads every weight once, however few sequences share the read. */
public class DecodeBandwidthLimit {
    /** Least seconds for one step that writes one token for each of batch sequences. */
    public static double stepSeconds(long batch, long parameters, int bytesPerWeight, double rate, double bandwidth) {
        return PrefillAndDecode.passFloor(batch, parameters, bytesPerWeight, rate, bandwidth);
    }

    /** Most tokens a second over the whole batch. */
    public static double decodeBandwidthLimit(long batch, long parameters, int bytesPerWeight, double rate,
            double bandwidth) {
        return batch / stepSeconds(batch, parameters, bytesPerWeight, rate, bandwidth);
    }

    /** "memory" below the balance batch, "arithmetic" above it. */
    public static String limit(long batch, long parameters, int bytesPerWeight, double rate, double bandwidth) {
        return TrafficFloor.limit(2.0 * parameters * batch, (double) parameters * bytesPerWeight, rate, bandwidth);
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkDecodeBandwidthLimit`: step time from counted operations and bytes; `B / (P·b)` at batch 1; the rate rises with the batch, then stays flat; the page shape counted tensor by tensor; the page numbers.
