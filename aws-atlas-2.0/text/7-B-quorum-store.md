<!-- V1 · 2026-12-21 20:06 CST -->
# B-quorum-store · Quorum reads and writes

Layer 7 · level 4 · lenses: rel · keep or derive: DERIVE

## The pressure

A partitioned store (layer 4) keeps several copies of each key, and waiting for all of them makes every write as slow as the slowest. Waiting for one is fast but lets a read land on a copy that missed the last write.

## The block

**Picture.** Three notebooks hold each key. Write to any two, read from any two: at least one notebook you read was written.

**Rule.**
- n copies, write acknowledged by w, read asks r
- if r + w > n, every read meets the latest acknowledged write
- if w > n ÷ 2, two writes also meet, so they can be ordered

**Cost.** Each operation waits for the slowest of its w or r copies, and survives only n − w (or n − r) copies being down. DERIVE: it follows in a line from D05.

**Breaks when.** The sums are tuned for speed. With n = 3, w = 2 and r = 1, r + w = 3, not more than 3, so a read can land on the one copy the write skipped and return the old value.

**Unlocks.** none placed yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Two sets drawn from n that together hold more than n members must share one (D05). That single fact gives both the read rule and the write rule.

**Fact** (AWS, dated). DynamoDB reads are eventually consistent unless the caller asks for a strongly consistent read, which costs twice as much and is not offered on global secondary indexes or streams, F008, as of 2026-12-21.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: DynamoDB (consistent-read option on reads), Amazon Keyspaces (consistency level per request).

## In numbers

DR-012: with 5 copies and a write quorum of 3, the smallest read quorum is 5 − 3 + 1 = 3.

## Referee

D05Quorum tests every choice of r and w for small n.
