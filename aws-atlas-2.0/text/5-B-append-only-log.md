<!-- V8 · 2026-12-23 08:03 CST -->
# B-append-only-log · Append-only log

Layer 5 · level 1 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A queue forgets a message once it is taken. That is a problem when billing and search both need the same events, when a consumer crashes and must go back, or when a new consumer should start from the beginning. Keep the records instead, in order, and let every reader remember where it got to.

## The block

**Picture.** A diary with numbered lines. Writers add only at the end. Each reader keeps a bookmark and can move it back to re-read.

**Rule.**
- append: a record gets the next position, 0, 1, 2 and so on, and is never changed
- read: by position; the reader stores the last position it handled, and after a crash it resumes from the next one
- every reader sees the same order, and that order comes from the positions, not from any clock (D03, D04)
- records are kept for a time or a size and then dropped from the front; a reader further behind than that loses records
- 1,000 records a second of 1 KB each is 1 MB a second, 86.4 GB a day, and 604.8 GB for seven days of retention

**Cost.** Storage for the whole retention, where a queue frees space as it is read. A single log is one serial lane (one shard or partition, Q08), so its throughput has a ceiling and big streams are split into several.

**Breaks when.** A reader saves its position before it handles the record, and a crash loses the record; or after, and a crash repeats it. Saving after is the safe order, so the consumer must cope with repeats (D07). Order holds inside one lane only, never across lanes.

**Unlocks.** B-ordering-keys, B-time-window and B-replicated-log.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A log makes order a stored fact. The position is the time on which all readers and copies agree, which is what D03 says clocks cannot give.

**Fact** (AWS, dated). F729: A Kinesis data stream keeps records for 24 hours by default and can be set to keep them for up to 8,760 hours, which is 365 days. The guide says a retention period above 24 hours costs extra and sends readers to the pricing page for how much. F728: Kinesis gives each record a sequence number when it is written, unique per partition key within its shard and generally rising over time for one key. Each shard is read by one consumer instance at a time, which keeps records in order within a shard; sequence numbers do not order records across the whole stream.

**Story** `[label: documented]` `[src: src-kafka-2011]`. Kreps, Narkhede and Rao of LinkedIn presented Kafka in June 2011 to carry large volumes of activity data that the message systems of the day handled poorly (F519). Each partition of a topic is a log to which messages are appended; a message is addressed by its offset, and consumers keep their own offsets, so they can rewind (F520).

## On AWS

Pointers only: Amazon Kinesis Data Streams and Amazon MSK. Look up the retention each offers and the throughput of one shard or partition.

## In numbers

Bytes a day = 1,000 × 1,000 × 86,400 = 86.4 GB. DR-134: seven days = 604.8 GB.

## Referee

D03Clocks runs four processes with drifting clocks and checks that logical and vector clocks respect cause and effect, found from messages and not from clocks, while raw timestamps misorder events (D03). D04SameOrder replays one command log into three replicas built differently, one of them crashing and replaying from a snapshot, and checks that they end in the same state (D04). BkAppendOnlyLog keeps a position naming the same record after the front is dropped, shows three readers see one order, and crashes a reader before every step: saving after handling repeats at most one record and loses none, saving first loses one and repeats none. A reader stalled s ticks behind a log keeping R records loses max(0, s - R).
