<!-- V1 · 2026-12-21 20:05 CST -->
# B-queue · Queue

Layer 5 · level 1 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A pool of 40 workers that each take 25 ms absorbs 1,600 requests a second. A burst of 3,000 a second for one minute is 1,400 a second too many, and a pool with nowhere to put them refuses them. Most bursts are short; the work could simply wait its turn.

## The block

**Picture.** A ticket line in front of the counters. Arrivals join the back, free workers take from the front, and the line grows in a rush and shrinks in a lull.

**Rule.**
- backlog growth = arrival rate − service rate
- time to drain = backlog ÷ (service rate − arrival rate)
- wait in line ≈ backlog ÷ service rate (Little's law)

**Cost.** Callers no longer get an answer straight away, so the work must make sense done later. A queue hides slowness: it looks healthy right up to the moment the backlog is hours long. Messages can arrive twice or out of order.

**Breaks when.** Arrivals stay above service. The burst above leaves 84,000 waiting; with arrivals back at 1,200 a second the pool drains them at 400 a second, which takes 210 seconds. Near full load the wait grows without bound, so a queue run at 95 percent busy is a queue that is always far behind.

**Unlocks.** B-pub-sub, B-idempotent-consumer, B-dead-letter, B-backpressure, B-delayed-work, B-outbox, B-saga; problems LC-0622 and LC-1188; design DS-004.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A line only trades time for capacity. Over any long stretch, what goes in must come out at the same average rate, or the line grows forever.

**Fact** (AWS, dated). Standard SQS queues promise at-least-once delivery and only best-effort ordering, so consumers must cope with duplicates and messages out of order; F007, as of 2026-12-19.

**Story** `[label: unknown]`. Queues are older than computers, but we have read no source to tell their history here.

## On AWS

Pointers only: SQS (standard and FIFO queues; read the delivery and ordering promises of each).

## In numbers

DR-024: 40 workers × 1,000 ÷ 25 ms = 1,600 a second. DR-020: 3,600,000 ÷ (2,000 − 1,200) ÷ 60 = 75 minutes to drain.

## Referee

Q03Little tests the wait-in-line rule. The R1 branch adds Q04Queue, which shows the wait exploding near full load.
