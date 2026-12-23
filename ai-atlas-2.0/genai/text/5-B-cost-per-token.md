<!-- V2 · 2026-12-23 15:55 CST -->
# B-cost-per-token · What one token costs

Layer 5 · level 16 · keep or derive: KEEP

## The pressure

A feature works and users like it, and nobody can say whether each answer is paid for. The machine is rented by the second whether its batch is full or empty.

## The block

**Picture.** A taxi on a day rate. The price of a ride is the day's rent divided by the rides actually taken, not by the rides that would fit.

**Rule.** `cost per token = price per second / (peak tokens a second · busy share)`, where the peak is `b / (f + c·b)` at the batch you run and busy is the share of time spent at it.

**Cost.** one division; multiply by a million for the usual unit.

**Breaks when.** the machine also reads prompts: then count input and output tokens apart, since they take different time. Also wrong when busy is measured as time switched on rather than tokens served.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** A-unit-cost says one unit costs c/r, the price per second over units per second. Here r is the tokens really served. B-throughput-latency gives the peak at batch b, and the latency limit decides which b is allowed, so the price of a token depends on the promise made to the user. Idle time divides straight into the cost: a quarter of the load means four times the cost.

**Fact** F-S1-072: NVIDIA works out serving cost from yearly server, hosting and licence cost divided by the requests one server answers within a latency limit, as of 2026-12-23.

**Story** [label: documented] NVIDIA's write-up on inference cost counts only the requests a server answers within its latency limit [src: src-nvidia-cost].

## In numbers

Take a made-up machine priced at 0.001 cost units a second, at batch 32 with f = 0.02 s and c = 0.0005 s. Full all the time, a million tokens cost 1.125 units (drill DR-L5b-014). Busy a quarter of the time, they cost 4.5 (drill DR-L5b-015).

## In code

Uses: `ThroughputLatency`, `UnitCost`

```java
package atlas;

/** The price of a second of machine divided by the tokens it really serves in that second. */
public class CostPerToken {
    /** busy is the share of time with a full batch of b; the rest is paid for and serves nothing. */
    public static double costPerToken(double pricePerSecond, int b, double f, double c, double busy) {
        double peak = ThroughputLatency.throughputLatency(b, f, c)[0];
        return UnitCost.unitCost(pricePerSecond, peak * busy);
    }
}
```

## On the shelf

No NumPy or PyTorch name. See aws/B-cost-levers for what lowers the price side. On AWS: Amazon EC2, Amazon Bedrock.

## Referee

`BkCostPerToken`: a paid timeline in microseconds, busy for k full steps and idle for the rest, billed microsecond by microsecond and divided by the tokens served; half as busy costs twice as much; counting switched-on time as busy reads too low; the page numbers 1.125 and 4.5.
