<!-- V2 · 2026-12-23 15:53 CST -->
# B-token-latency · First token and time per token

Layer 5 · level 14 · keep or derive: KEEP

## The pressure

A team reports one average time per request. Users complain that nothing happens for seconds, and others that long answers crawl: the single number mixes a wait with a speed and hides both.

## The block

**Picture.** A kettle and then a pour. You notice how long until the first drop, and how fast it flows after that.

**Rule.** `TTFT = t_1 − arrival`, `TPOT = (t_m − t_1)/(m − 1)`, `total = TTFT + (m − 1)·TPOT`, where t_i is when token i appears and m is the answer length. Report percentiles: the p-th is the smallest value with at least p percent at or below it.

**Cost.** two timestamps and a count per request.

**Breaks when.** the gaps are uneven: a stall in the middle, such as another request's long prompt, leaves TPOT almost unchanged. Test it by also recording the largest gap.

**Unlocks.** B-throughput-latency, B-response-streaming.

## Logic, Fact and Story

**Logic** The first token needs the queue wait and a pass over the whole prompt; each later token needs one decoding step (B-prefill-and-decode). They have different causes, so they are measured apart. With B-continuous-batching the step is shared, so the pace of one request depends on who else is in the batch. An average is pulled by rare slow requests and still does not say how slow they were; percentiles do.

**Fact** F-S1-070: NVIDIA defines time to first token, including queueing and prompt processing, separately from the average gap between later tokens, as of 2026-12-23.

**Story** [label: documented] NVIDIA's guide to benchmarking language model services names the two waits separately [src: src-nvidia-metrics].

## In numbers

A first token at 0.8 s and the 101st at 2.8 s give 0.02 s per token (drill DR-L5b-010). Ten first-token waits of 0.2, 0.2, 0.3, 0.3, 0.3, 0.3, 0.4, 0.4, 0.6 and 5.0 s have a mean of 0.8 s (drill DR-L5b-011), a middle value (p50) of 0.3 s, p90 of 0.6 s and p99 of 5.0 s.

## In code

Uses: none

```java
package atlas;

import java.util.Arrays;

/** Two numbers for each request: the wait for the first token, then the time for each later one. */
public class TokenLatency {
    /** times are when each token appeared; returns {first-token wait, mean time per later token}. */
    public static double[] tokenLatency(double arrival, double[] times) {
        int m = times.length;
        double gap = m > 1 ? (times[m - 1] - times[0]) / (m - 1) : 0;
        return new double[] {times[0] - arrival, gap};
    }

    /** Whole time of an answer of m tokens from the two numbers. */
    public static double total(double firstWait, double perToken, int m) {
        return firstWait + (m - 1) * perToken;
    }

    /** Nearest-rank percentile: the smallest value with at least p percent of all at or below it. */
    public static double percentile(double[] values, int p) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        int rank = (int) ((p * (long) sorted.length + 99) / 100);
        return sorted[Math.max(1, rank) - 1];
    }
}
```

## On the shelf

`time.perf_counter` in Python gives the timestamps around each token. On AWS: Amazon CloudWatch can keep percentiles.

## Referee

`BkTokenLatency`: token times built from exact parts on a 1/1024 s grid; first wait, mean gap and total rebuilt exactly; percentiles found by counting for every p; one stall moves the mean by G/(m - 1) and shows in the largest gap; the page numbers 0.02, 0.8, 0.3, 0.6 and 5.0.
