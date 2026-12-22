<!-- V1 · 2026-12-21 20:06 CST -->
# B-replicated-log · Replicated log by consensus

Layer 7 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

A leader and a log (layer 5) give one order on one machine. When that machine dies, the copies must already agree on every entry it acknowledged, or acknowledged writes vanish. Copying in the background loses the last few seconds; copying to all waits for the slowest.

## The block

**Picture.** A clerk reads each entry aloud; it is final once more than half the copyists have written it down. Any later clerk must come from that same majority and so knows every final entry.

**Rule.**
- an entry is committed when a majority of n copies has stored it, in log order
- every copy applies committed entries in log order, so all reach the same state (D04)
- a new leader must hold every committed entry

**Cost.** Each write waits for the majority's slowest member; all writes pass through one leader, which caps throughput (Q08).

**Breaks when.** The majority spans distance. With copies in three zones a commit waits for one other zone's round trip; with copies in Regions 4,000 km apart it waits at least 4,000 ÷ 100 = 40 ms per write.

**Unlocks.** B-quorum-store, B-atomic-commit.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Same operations in the same order give the same state (D04); two majorities always overlap (D05), so a committed entry survives any change of leader. Distance sets a floor on each commit (Q02).

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. The consensus papers are with reading job S6; until they are read, no origin is claimed here.

## On AWS

Pointers only: Aurora (storage written to several copies across zones), DynamoDB (data replicated across zones), Amazon MSK (Kafka keeps a set of in-sync copies).

## In numbers

DR-004: a round trip over 4,000 km takes at least 4000 ÷ 100 = 40 ms, the floor for one cross-Region commit.

## Referee

D05Quorum tests the overlap of majorities that keeps committed entries.
