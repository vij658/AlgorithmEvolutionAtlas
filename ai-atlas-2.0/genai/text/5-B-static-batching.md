<!-- V2 · 2026-12-23 15:50 CST -->
# B-static-batching · Serving requests in a fixed batch

Layer 5 · level 12 · keep or derive: DERIVE

## The pressure

One request at a time reads every weight to make one token, so most of the arithmetic units wait. Serving several together shares that read, but the simplest way of grouping them brings its own waste.

## The block

**Picture.** A tour bus with b seats. It leaves full and comes back only when the passenger with the longest trip is done. Everyone who got off early leaves an empty seat riding along.

**Rule.** `steps = Σ over groups of max(m_i)` where each group holds b requests and m_i is the answer length of request i. `useful share = Σ m_i / (steps · b)`. A step costs `f + c·b` seconds: f once for the pass, c for each slot.

**Cost.** `steps · b` slot-steps paid for, `Σ m_i` of them wanted. Each request's share of one step is `f/b + c`.

**Breaks when.** the answer lengths differ: the useful share is below 1 whenever a group holds two different lengths, which a program can test from the lengths alone.

**Unlocks.** B-continuous-batching.

## Logic, Fact and Story

**Logic** From A-shared-fixed-cost: one pass costs f once plus c for each of b slots, so each pays `f/b + c`, which falls as b grows. That is why batching pays. But the group is fixed at the start, so it runs for max(m_i) steps. A slot that finishes at m_i sits for max − m_i steps and writes nothing wanted. Adding these up over groups gives the two formulas. From B-kv-cache, a request with n prompt and m answer tokens still needs only n + m − 1 positions.

**Fact** F-S1-054: with a fixed batch, sequences that finish early leave slots idle until the longest ends, as of 2026-12-23.

**Story** [label: documented] A guide to serving language models described the idle slots that fixed batches leave behind [src: src-anyscale-batching].

## In numbers

Eight answers of 10, 200, 20, 30, 40, 15, 25 and 35 tokens, served four at a time, take 200 + 40 = 240 steps (drill DR-L5b-001). They pay for 960 slot-steps and want 375 of them, a share of 0.390625 (drill DR-L5b-002).

## In code

Uses: `SharedFixedCost`, `KvCache`

```java
package atlas;

/** A group of requests starts together and the machine is freed only when the longest one ends. */
public class StaticBatching {
    /** Model steps to serve answers of these lengths in fixed groups of b, in arrival order. */
    public static long steps(int[] lengths, int b) {
        long steps = 0;
        for (int from = 0; from < lengths.length; from += b) {
            int longest = 0;
            for (int i = from; i < Math.min(from + b, lengths.length); i++) {
                longest = Math.max(longest, lengths[i]);
            }
            steps += longest;
        }
        return steps;
    }

    /** Share of slot-steps that wrote a wanted token; an empty or finished slot is waste. */
    public static double usefulShare(int[] lengths, int b) {
        long wanted = 0;
        for (int m : lengths) {
            wanted += m;
        }
        return (double) wanted / (steps(lengths, b) * b);
    }

    /** Seconds when a step costs f once plus c for each of the b slots, finished or not. */
    public static double staticBatching(int[] lengths, int b, double f, double c) {
        return steps(lengths, b) * b * SharedFixedCost.sharedFixedCost(f, c, b);
    }

    /** Token positions computed for one request with a cache. */
    public static long positions(int prompt, int answer) {
        return KvCache.positionsWith(prompt, answer);
    }
}
```

## On the shelf

`torch.nn.utils.rnn.pad_sequence` pads sequences of different lengths into one tensor; the padding is the waste in another form. On AWS: SageMaker endpoints or a container on EC2 with accelerators.

## Referee

`BkStaticBatching`: a clock that ticks one step at a time over every small list of answers; steps, paid and wanted slot-steps and seconds counted tick by tick; waste whenever a group is uneven; a refill-at-once variant told apart; the page numbers 240 and 0.390625.
