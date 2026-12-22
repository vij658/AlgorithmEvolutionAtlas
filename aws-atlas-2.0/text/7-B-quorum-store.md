<!-- V1 · 2026-12-21 20:22 CST -->
# B-quorum-store · Quorum reads and writes

Layer 7 · level 4 · lenses: rel · keep or derive: DERIVE

## The pressure

A key-value store keeps three copies of each item, spread by hash. A write that waits for all three is slow and fails when one machine is down. A write that waits for one is quick, and a read of another copy may miss it. There is a dial between the two, and the dial has a rule.

## The block

**Picture.** Three notebooks in three rooms. You update some of them and read some of them; if the number you update plus the number you read is more than three, the two sets must share a notebook, so you always see the latest note.

**Rule.**
- n copies; a write waits for w of them; a read asks r of them
- r + w > n means every read set shares at least one copy with every write set (D05), so the read meets the newest write
- for n = 3: w = 2 and r = 2 gives 4 > 3 and survives one lost copy on each side; w = 3 and r = 1 gives fast reads and writes that fail with one copy down; w = 1 and r = 1 gives 2, which is not above 3, so reads can be stale
- the reader keeps the answer with the highest version, so versions must come from a counter, not from clocks (D03)

**Cost.** Each operation touches several copies and waits for the slowest of the ones it needs, so tail latency (Q07) rises with r and w. Higher r or w also means fewer failures tolerated.

**Breaks when.** More than n − w copies are down, and writes stop. Also when a write lands on only 1 of 3 copies and the client sees an error: a later read that asks that copy can still return it.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Overlap is counting, not trust: two groups chosen from n copies that together exceed n must have a member in common.

**Fact** (AWS, dated). F008: DynamoDB reads are eventually consistent by default. Setting the consistent-read option on GetItem, Query or Scan returns the most recent data including all earlier successful writes, at twice the cost of an eventually consistent read. Strongly consistent reads are not available on global secondary indexes or on streams.

**Story** `[label: folklore]`. The r + w > n rule became widely known through Amazon's 2007 Dynamo paper. We have not read it here.

## On AWS

Pointers only: Amazon DynamoDB (the consistent-read option of F008 is the dial, set per read). Look up which other settings change what a read can return.

## In numbers

DR-012: with 5 copies and a write quorum of 3, the smallest read quorum is n − w + 1 = 3.

## Referee

D05Quorum checks that a read set and a write set with r + w above n always meet.
