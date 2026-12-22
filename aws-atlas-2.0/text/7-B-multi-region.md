<!-- V1 · 2026-12-21 20:07 CST -->
# B-multi-region · Two-Region service

Layer 7 · level 7 · lenses: rel · keep or derive: KEEP

## The pressure

Every block so far lives inside one Region, so a Region-wide failure takes all of it. The recovery ladder says a second site is the top rung, and global routing can send users there; what remains is the data, which must already be in the second Region when the first is lost.

## The block

**Picture.** Two offices in two cities. Either the second is a quiet copy that wakes up in an emergency (active-passive), or both serve customers every day (active-active).

**Rule.**
- asynchronous copying: writes are fast, and a failover loses what was not yet copied: lost ≈ write rate × lag
- synchronous copying: nothing acknowledged is lost, and every write pays the round trip between Regions
- active-active needs a conflict rule (B-conflict-resolution) or one home Region per item

**Cost.** Up to twice the running cost, traffic between Regions, and a failover that must be practised to be trusted.

**Breaks when.** The promise ignores the lag. At 500 writes a second and a lag of 1 s, a failover can lose about 500 acknowledged writes; making the copy synchronous over 4,000 km adds at least 40 ms to each write.

**Unlocks.** B-game-day.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Independent sites multiply unavailability (Q06), but a split between them forces a choice between consistency and availability (D06), and distance makes every synchronous write slow (Q02).

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: Aurora Global Database (a primary Region with read copies elsewhere), S3 replication (copies objects to another Region), DynamoDB global tables (writes in several Regions), Route 53 (moves users).

## In numbers

proposed: rate = 500, lag = 1; rate × lag = 500 writes at risk in an asynchronous failover.

## Referee

Q05Q06Availability tests the parallel rule behind two independent sites.
