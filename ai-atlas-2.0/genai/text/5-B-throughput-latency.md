<!-- V2 · 2026-12-23 15:55 CST -->
# B-throughput-latency · The trade between batch and wait

Layer 5 · level 15 · keep or derive: KEEP

## The pressure

A larger batch gives more tokens a second from the same machine, so the operator raises it. Each user's text now arrives more slowly, and past some arrival rate the queue only grows.

## The block

**Picture.** A bus that takes longer for each rider it picks up. More riders per trip moves more people an hour and makes every one of them ride longer.

**Rule.** `step = f + c·b` seconds, `throughput = b / step` tokens a second, `time per token = step`, for b requests, fixed cost f and cost c each. To carry λ requests a second of m tokens: `b = λ·m·f / (1 − λ·m·c)`, only if `λ·m·c < 1`.

**Cost.** throughput never passes `1/c`, while the time per token grows without bound.

**Breaks when.** the step time is not a straight line in b (measure it), or arrivals come in bursts: the formula is a long-run average and a burst can queue even below the limit.

**Unlocks.** B-cost-per-token.

## Logic, Fact and Story

**Logic** In the steady state tokens must leave as fast as they are asked for: λ·m per second. By A-littles-law the requests in flight equal λ times the stay, and the stay is m steps (prefill left out), so `b = λ·m·(f + c·b)`. Solving for b gives the rule. As λ·m·c nears 1 the needed batch runs away. The user's limit on time per token caps b at the largest value with `f + c·b` within it; take the point between the two.

**Fact** F-S1-071: more concurrent requests raise total tokens a second until the GPU saturates, while each user receives tokens more slowly, as of 2026-12-23.

**Story** [label: documented] NVIDIA's benchmarking guide describes this trade between total output and each user's speed [src: src-nvidia-metrics].

## In numbers

With f = 0.02 s and c = 0.0005 s, batch 1 gives about 49 tokens a second at 0.0205 s each; batch 32 gives about 889 at 0.036 s (drill DR-L5b-012). Five requests a second of 200 tokens need a batch of 40 (drill DR-L5b-013). A limit of 0.05 s per token allows at most 60.

## In code

Uses: `TokenLatency`, `LittlesLaw`

```java
package atlas;

/** A step costs f seconds once and c seconds for each request in the batch. */
public class ThroughputLatency {
    /** Returns {tokens a second, seconds between one request's tokens} at batch size b. */
    public static double[] throughputLatency(int b, double f, double c) {
        double step = f + c * b;
        return new double[] {b / step, step};
    }

    /** Batch that carries rate requests a second of m tokens each; infinite when none can. */
    public static double batchFor(double rate, int m, double f, double c) {
        double demand = rate * m;
        return demand * c < 1 ? demand * f / (1 - demand * c) : Double.POSITIVE_INFINITY;
    }

    /** Requests in flight at batch b if each request stays for m steps. */
    public static double inFlight(double rate, int m, double b, double f, double c) {
        double stay = TokenLatency.total(f + c * b, f + c * b, m);
        return LittlesLaw.littlesLaw(rate, stay);
    }

    /** Largest batch whose time per token stays within limit, or 0 if even one request misses it. */
    public static int largestBatch(double limit, double f, double c) {
        int b = 0;
        while (b < 1_000_000 && f + c * (b + 1) <= limit) {
            b++;
        }
        return b;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon SageMaker endpoints.

## Referee

`BkThroughputLatency`: time in whole microseconds so every rate is an exact fraction; throughput rises with b and never passes 1/c; at the batch batchFor gives, a machine stepped by hand serves exactly the demand and Little's law gives the batch back; the largest batch by integers; the page numbers 49, 889, 40 and 60.
