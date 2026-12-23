<!-- V2 · 2026-12-23 15:55 CST -->
# B-split-prefill-serving · Separate machines for prefill and decode

Layer 5 · level 14 · keep or derive: DERIVE

## The pressure

A request with a 4000-token prompt joins a running batch. While its prompt is read, every other answer in the batch stands still, and their users see a stutter.

## The block

**Picture.** One counter takes new orders and another hands out food. A very long order no longer stops the handing out, but each tray must be carried across.

**Rule.** `shared gap = step + P`, with P the seconds to read the new prompt. Split: the gap stays `step`, and the new request's first token waits `P + n·bytes per token / link rate` when nothing queues.

**Cost.** two pools to size, and the cache of n tokens crosses the link once per request.

**Breaks when.** the transfer takes longer than the stall it removes, or the mix of long and short requests shifts so that one pool idles while the other queues. Both pool loads can be watched.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-prefill-and-decode says reading a prompt is one large pass that arithmetic tends to limit, while writing is many small ones that memory speed limits. In one batch they share the machine, so a long prompt adds its whole time to everyone's next gap. Apart, each pool can be sized and batched for its own limit, and the price is moving the cache. Cutting the prompt into chunks run between decode steps is the other repair and needs no second pool.

**Fact** F-S1-055: DistServe ran prompt processing and decoding on separate GPUs to stop them interfering, as of 2026-12-23.

**Story** [label: documented] The DistServe authors separated the two phases so each could be tuned for its own latency target [src: src-zhong-2024].

## In numbers

A made-up machine does 2·10^15 operations a second and reads 3·10^12 bytes a second. For 8·10^9 weights of 2 bytes, a 4000-token prompt takes 0.032 s (drill DR-L5b-019), so a 0.02 s gap becomes 0.052 s. Moving 4000 · 131072 bytes over a 25·10^9 link takes 0.02097152 s (drill DR-L5b-020): split, the new request's first token waits 0.05297152 s and the others feel nothing.

## In code

Uses: `PrefillAndDecode`

```java
package atlas;

/** Read prompts on one set of machines, write answers on another, and ship the cache between. */
public class SplitPrefillServing {
    /** Gap seen by a request mid-answer when a prompt of n tokens is read in front of its step. */
    public static double sharedGap(double step, long n, long parameters, int bytesPerWeight,
            double rate, double bandwidth) {
        return step + PrefillAndDecode.passFloor(n, parameters, bytesPerWeight, rate, bandwidth);
    }

    /** Seconds to move the keys and values of n tokens over the link. */
    public static double transfer(long n, long bytesPerToken, double linkBytesPerSecond) {
        return n * bytesPerToken / linkBytesPerSecond;
    }

    /** First-token wait of a new request when split, with no queue: read the prompt, then ship it. */
    public static double splitPrefillServing(long n, long parameters, int bytesPerWeight, double rate,
            double bandwidth, long bytesPerToken, double link) {
        return PrefillAndDecode.passFloor(n, parameters, bytesPerWeight, rate, bandwidth)
                + transfer(n, bytesPerToken, link);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: two groups of accelerator instances with a fast network between them.

## Referee

`BkSplitPrefillServing`: shared and split timelines in whole nanoseconds, the prompt time taken as the larger of arithmetic and weight reading, each counted apart; the shared gap is step plus prompt time, the split gap the step alone, and split costs the new request exactly the link time; the page numbers 0.032, 0.052, 0.02097152 and 0.05297152.
