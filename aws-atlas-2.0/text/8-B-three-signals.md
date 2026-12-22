<!-- V1 · 2026-12-21 20:16 CST -->
# B-three-signals · Metrics, logs and traces

Layer 8 · level 1 · lenses: ops · keep or derive: KEEP

## The pressure

A design that is right on paper fails at three in the morning, and the first question is always the same: what is it doing right now? At 2,000 requests a second the service produces 172,800,000 events a day. Nobody can read that, so the evidence has to be kept in three shapes, each one built to answer one kind of question.

## The block

**Picture.** A car. The dashboard dials are metrics: few numbers, always current. The black box recorder is the log: every event, in order, kept for later. The route on a map is the trace: one journey, stop by stop, with the time spent at each.

**Rule.**
- a metric is a number per time bucket, so its size depends on how many series and how often, not on traffic: 50 series at one point a minute is 50 × 1,440 = 72,000 points a day
- a log is one record per event, so its size grows with traffic: 2,000 a second × 500 bytes × 86,400 s = 86.4 GB a day
- a trace follows one request across machines under one id, so each hop adds a span to the same trace
- metrics say that something is wrong, traces say where, logs say why

**Cost.** Logs are the dear one: they scale with traffic. Keep every error and sample the rest. Metrics are cheap until someone puts a user id in a label, which turns one series into millions.

**Breaks when.** The three do not share a request id and the clocks differ. With a clock skew of 2 s, a log line that was written after the failure can look as if it came before it, and the order you read is not the order that happened.

**Unlocks.** B-slo-error-budget, B-safe-deploy and B-game-day all begin by reading these signals.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A system can be observed only through what it emits. The questions you will need to answer are not all known in advance, so a record must be rich enough to answer a new one, and a number must be cheap enough to watch all the time.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin for the three-signals split, so we do not claim one.

## On AWS

Pointers only: Amazon CloudWatch (metrics, logs and alarms in one place) and AWS X-Ray (traces). Look up how each one is billed before choosing what to emit.

## In numbers

proposed: log bytes a day = rate × bytes per line × 86,400 = 2,000 × 500 × 86,400 ÷ 1,000,000,000 = 86.4 GB. The checker has no drill for it yet.

## Referee

none: cited. The sizes follow from Q01 and the ordering problem from D03; neither has a checker class for this page.
