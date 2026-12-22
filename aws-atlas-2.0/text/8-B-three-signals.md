<!-- V6 · 2026-12-22 17:20 CST -->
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

**Fact** (AWS, dated). F202: Each unit of work, such as a request or a queue message, gets one structured log entry with its request id, counters and the timing and result of every dependency call; a trace id passed between services lets logs from different systems be lined up. F203: Amazon logs first and computes aggregate metrics from the logs later, and it watches high percentiles of latency rather than averages, because slow outliers hurt users and spread through call chains. F204: Dashboards help people judge customer impact, find causes and follow recovery, but detecting problems is left to automated alarms because people cannot watch screens reliably. Each dashboard is built for a named audience and purpose.

**Story** `[label: documented]` `[src: src-dapper-2010]`. Tracing as one signal is documented in Google's 2010 Dapper paper: one slow request crossed modules from many teams on thousands of machines, so Dapper sampled requests and instrumented a few shared libraries to follow them (F536). We have not read an origin for the three-signals split itself.

## On AWS

Pointers only: Amazon CloudWatch (metrics, logs and alarms in one place) and AWS X-Ray (traces). Look up how each one is billed before choosing what to emit.

## In numbers

DR-135: log bytes a day = rate × bytes per line × 86,400 = 2,000 × 500 × 86,400 ÷ 1,000,000,000 = 86.4 GB.

## Referee

Q03Little checks the rule that the number inside equals the rate times the time (Q03). D03Clocks runs four processes with drifting clocks and checks that logical and vector clocks respect cause and effect, found from messages and not from clocks, while raw timestamps misorder events (D03). BkThreeSignals adds the sizes of a day, one span per hop, and a seeded incident: the metric flags, the trace names the dependency, the log says why.
