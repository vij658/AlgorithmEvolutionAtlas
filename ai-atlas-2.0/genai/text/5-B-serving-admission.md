<!-- V2 · 2026-12-23 15:53 CST -->
# B-serving-admission · Admitting only what fits

Layer 5 · level 14 · keep or derive: DERIVE

## The pressure

Refilling the batch at every step invites one more request whenever a slot is free. Each request's cache keeps growing, and when the memory runs out, some answer that was half written has nowhere to put its next token.

## The block

**Picture.** A car park that asks each driver for the longest they might stay and sells a space only if one is sure to be free. The rest queue at the gate; a truck too big for any space is sent away.

**Rule.** `worst_i = (prompt_i + maxNew_i) · bytes per token`. `admit the head of the queue while reserved + worst ≤ budget`. `refuse if worst > budget`.

**Cost.** O(1) per admission; the price is memory reserved and not yet used.

**Breaks when.** the reservation is below the worst case (then admitted answers can run out), or maxNew is far above real lengths (then memory sits idle while requests queue). Both can be measured from logs.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** By B-kv-cache-size a token costs a fixed number of bytes: two numbers per layer, key-value head and head width. So a request's largest possible cache is known before it runs. If the sum of those largest sizes is within the budget, no admitted request can ever fail for memory. Admitting on the expected size packs more in, but then needs a second plan for overflow: evict a request and compute it again, or swap it out.

**Fact** F-S1-068: when cache space runs out, vLLM preempts some requests and recomputes them later, and its guide advises lowering concurrency to reduce this, as of 2026-12-23.

**Story** [label: documented] The vLLM tuning guide tells operators what to turn down when requests keep being preempted [src: src-vllm-optimization].

## In numbers

With 32 layers, 8 key-value heads of width 128 and 16 bits, a token takes 131072 bytes. A request with a 1000-token prompt and up to 1000 new ones may need 262144000 bytes (drill DR-L5b-007). A budget of 16000000000 bytes admits 61 (drill DR-L5b-008). If answers really stop at 200, a reservation of that size would fit 101 (drill DR-L5b-009).

## In code

Uses: `KvCacheSize`

```java
package atlas;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/** A request enters only when the cache it may come to need is free. */
public class ServingAdmission {
    private final long budget;
    private final long bytesPerToken;
    private long reserved = 0;
    private int next = 0;
    private final ArrayDeque<int[]> waiting = new ArrayDeque<>();
    private final Map<Integer, Long> running = new HashMap<>();

    public ServingAdmission(long budget, int layers, int kvHeads, int headWidth, int bits) {
        this.budget = budget;
        this.bytesPerToken = KvCacheSize.kvCacheSize(layers, kvHeads, headWidth, 1, bits);
    }

    /** The most cache a request can ever hold: its prompt and the longest answer allowed. */
    public long worstBytes(int prompt, int maxNew) {
        return (long) (prompt + maxNew) * bytesPerToken;
    }

    /** Queue a request and return its number, or -1 if it could never fit. */
    public int offer(int prompt, int maxNew) {
        if (worstBytes(prompt, maxNew) > budget) {
            return -1;
        }
        waiting.add(new int[] {next, prompt, maxNew});
        return next++;
    }

    /** Admit from the head of the queue while the worst case still fits; returns how many entered. */
    public int servingAdmission() {
        int entered = 0;
        while (!waiting.isEmpty() && reserved + worstBytes(waiting.peek()[1], waiting.peek()[2]) <= budget) {
            int[] r = waiting.remove();
            running.put(r[0], worstBytes(r[1], r[2]));
            reserved += worstBytes(r[1], r[2]);
            entered++;
        }
        return entered;
    }

    public void release(int request) {
        Long bytes = running.remove(request);
        if (bytes != null) {
            reserved -= bytes;
        }
    }

    public long reserved() {
        return reserved;
    }

    public int queued() {
        return waiting.size();
    }
}
```

## On the shelf

No NumPy or PyTorch name. The same habit is in aws/B-backpressure and aws/B-load-shedding. On AWS: Amazon SQS can hold the waiting requests.

## Referee

`BkServingAdmission`: a ledger of worst cases counted coordinate by coordinate, against seeded streams of offers, admissions and releases; refusals only for what can never fit; admitted caches grown token by token never pass the budget, while a prompt-only reservation does; the page numbers 131072, 262144000, 61 and 101.
