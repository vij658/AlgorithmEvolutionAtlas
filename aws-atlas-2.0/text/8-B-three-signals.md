<!-- V1 · 2026-12-21 20:07 CST -->
# B-three-signals · Metrics, logs and traces

Layer 8 · level 1 · lenses: ops · keep or derive: KEEP

## The pressure

Layers 6 and 7 made the system survive failure, which also makes failure quieter: a retry hides a flaky call, a failover hides a lost zone. A design can be correct and still fail in operation, and nobody can fix what nobody can see.

## The block

**Picture.** A car's dashboard (metrics: how fast, how hot), its trip log (logs: what happened, in words), and the route drawn on a map (traces: where one journey spent its time).

**Rule.**
- metrics: numbers over time, cheap to keep, answer "is something wrong, and since when"
- logs: one record per event, rich and costly, answer "what exactly happened"
- traces: one request followed across services, answer "where did the time go"

**Cost.** Storage and processing that grow with traffic; logs above all.

**Breaks when.** Every request writes a log line. At 2,314.8 requests a second, a day brings 2,314.8 × 86,400 = 200 million lines; at 1 KB each that is 200 GB a day before anything is searched.

**Unlocks.** B-slo-error-budget, B-safe-deploy, B-game-day.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Little's law (Q03) links the metrics: requests in flight equal rate times latency, so two of them predict the third. With no shared clock (D03), a trace follows a request by an id it carries, not by timestamps.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin of the three-signal split.

## On AWS

Pointers only: CloudWatch (metrics, logs and alarms), X-Ray (traces across services), CloudTrail (a log of API calls).

## In numbers

proposed: rate = 2314.8, bytes = 1000; rate × 86400 × bytes ÷ 10^9 = 200 GB of logs a day.

## Referee

Q03Little tests Little's law, which ties the three core metrics together.
