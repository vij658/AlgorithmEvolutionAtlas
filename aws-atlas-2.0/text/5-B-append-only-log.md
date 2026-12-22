<!-- V1 · 2026-12-21 20:05 CST -->
# B-append-only-log · Append-only log

Layer 5 · level 1 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A queue forgets a message once a worker takes it. When a second team wants the same order events for search, or a new index must be built from last week's changes, there is nothing left to read. And with many workers pulling from one queue, nobody sees the events in one agreed order.

## The block

**Picture.** A ledger where lines are only ever added at the bottom and numbered. Each reader keeps a bookmark and reads on from it at its own pace; reading does not remove anything.

**Rule.**
- every record gets the next position number
- each reader stores its own position and resumes there
- storage per day = records a second × bytes each × 86,400

**Cost.** It grows forever unless old records expire, so a retention period must be chosen. One log has one write rate, so busy logs are split into lanes, and order then holds only inside each lane.

**Breaks when.** A reader falls further behind than the retention. With 24 hours kept and a reader down for 30 hours, it has lost 6 hours for good. At 2,000 records a second of 1 KB each, a day already holds 172.8 GB.

**Unlocks.** B-ordering-keys, B-time-window, B-replicated-log.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Readers that start equal and apply the same records in the same order end in the same state, so a log lets any number of copies agree without talking to each other.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on its history.

## On AWS

Pointers only: Kinesis Data Streams (records read by position within a shard), MSK (managed Kafka topics and partitions).

## In numbers

proposed: rate=2000; kb=1; rate*kb*1000*86400/1e9 = 172.8 GB a day.

## Referee

none: cited until the R1 branch is folded. Its class D04SameOrder shows that copies fed the same sequence end equal and that different orders can end different.
