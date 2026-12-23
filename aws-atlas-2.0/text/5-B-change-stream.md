<!-- V6 · 2026-12-23 08:03 CST -->
# B-change-stream · Change stream

Layer 5 · level 3 · lenses: rel, ops · keep or derive: KEEP

## The pressure

An orders database takes 2,000 writes a second, and an analytics warehouse must follow it within 5 minutes with no lost or doubled rows (DS-069). Asking the database every minute what changed misses deletes and loads the store. Writing the order and then also sending it to a queue loses a change whenever the process dies between the two steps.

## The block

**Picture.** A numbered book holding a copy of every receipt. The accountant and the stock room each read it at their own pace with their own bookmark; nobody asks the till.

**Rule.**
- the record store (B-record-store) appends every committed change, with the key, the new value and a rising sequence number, to an ordered log (B-append-only-log) in the same step as the write
- each reader keeps its own position and resumes from it after a crash
- order is kept per key or per partition, not across the whole store
- a reader may see a change twice, so it applies a change only if its sequence number is newer than the one it last applied for that key
- moving a live database (DS-046) is a snapshot plus a replay of the stream from the snapshot's position

**Cost.** The log keeps changes only for a limited time. Each reader's lag is a number to alarm on. A reader that crashes or retries sees a change again, so processing is at least once even where the log holds each record once; readers must be idempotent.

**Breaks when.** A reader falls further behind than the log keeps changes: the oldest ones are gone and it must start again from a snapshot. So does a reader slower than the writer. Applying 1,500 of 2,000 changes a second, a reader falls 500 a second behind; after 10 minutes 300,000 changes wait, 200 s of work even if writes stopped.

**Unlocks.** Nothing stands on it in the tree yet. It is kept because DS-041, DS-046 and DS-069 need it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Two writes to two systems cannot be made one step from outside, but one write that the store itself also logs can.

**Fact** (AWS, dated). F617: The DynamoDB guide says a stream records each create, update and delete of an item in near real time, with the item's key and, by choice, its old and new images. Each record appears exactly once and records for one item follow the order of its changes, but there is no order across a partition. Records live 24 hours, and a write that changes nothing adds no record.

**Story** `[label: documented]` `[src: src-databus-2013, src-ddb-streams-2014]`. LinkedIn built Databus in 2005 to capture committed changes from its databases, in commit order, for systems such as a search index, and open-sourced it in 2013 (F612). AWS announced DynamoDB Streams in November 2014 as an ordered record of item changes kept for 24 hours (F616).

## On AWS

Pointers only: Amazon DynamoDB Streams (the changes to a table, ordered per item), Amazon Kinesis Data Streams (a log many readers follow) and AWS Database Migration Service (a full load, then ongoing changes).

## In numbers

DR-131: seconds to replay the changes made while a 1 TB copy ran = 1,000,000 / 200 × 1 / 200 = 25 s (the replay step of B-shard-map's live move: 5,000 s of copying, 1 MB a second of new writes = 5,000 MB, replayed at 200 MB a second).

More drills: DR-087, DR-088.

## Referee

D07Idempotency injects crashes between applying and acknowledging and checks that a repeated delivery has one effect only when the applied mark is stored with the effect (D07), which is what a stream reader must do. BkChangeStream logs each change in the same step as the write, so a copy never misses one that a two-step send loses, and shows the guard stops a repeated batch doubling rows. Order holds per key, not across partitions. Replaying 5,000 MB at 200 MB a second takes 25 s, 25.13 s with changes still arriving.
