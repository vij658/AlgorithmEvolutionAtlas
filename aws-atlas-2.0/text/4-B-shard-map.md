<!-- V6 · 2026-12-23 08:03 CST -->
# B-shard-map · Shard map and moving keys

Layer 4 · level 5 · lenses: ops · keep or derive: DERIVE

## The pressure

Everyone must agree on which store holds which keys, and the answer changes as stores come and go. A client with an old map sends a request to the old owner in the middle of a move. The map must be small, versioned and cheap to read, and moving a slice must go on while the slice is still being served.

## The block

**Picture.** The directory board in a building, with a date on it. During a move a sign says "moving: ask at the old desk, they will redirect you".

**Rule.**
- the map lists each range, or each point on the ring, and its store, with a version number; it lives in a small store that is strongly consistent (B-quorum-store or B-replicated-log)
- clients keep a copy and refresh it when a store answers "not mine", with the new version attached
- moving a slice: copy it while the old store keeps serving; copy the changes made meanwhile; switch the map in one step and raise its version; the old store then redirects and finally deletes
- 1 TB at 200 MB a second takes 5,000 s, 83 minutes; writes of 1 MB a second meanwhile add 5 GB, caught up in 25 s

**Cost.** The map store is a part every move depends on, so its availability multiplies in (Q05); data requests do not, as clients cache. A move spends bandwidth and slows the source.

**Breaks when.** Two stores both believe they own a slice and both take writes: the map version, or a lease with a fencing token (a number that grows with each owner, so a store can refuse the older one; B-lease-fencing), must make one of them refuse. Or the map store is down while many clients hold old maps after a move.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A move is safe because ownership changes in one atomic step, at a point in the log that everyone agrees on (D04). Copying can be slow; switching must be instant and single.

**Fact** (AWS, dated). F443: Each DynamoDB partition is designed for at most 3,000 read units and 1,000 write units a second, where a read unit is one strongly consistent read, or two eventually consistent reads, of an item up to 4 KB, and a write unit is one write of an item up to 1 KB. The guide asks for uniform read and write activity across all partition keys of a table and its indexes, and says adaptive capacity applies to both on-demand and provisioned tables.

**Story** `[label: documented]` `[src: src-bigtable-2006]`. Once Bigtable had cut its tables into tablets spread over many servers (F478), a client needed to know which server held a row. The paper's answer was itself a table: a Chubby (lock service) file names the root tablet, the root lists the METADATA tablets, and those list the user tablets, three levels that clients cache; an empty cache costs three round trips (F479).

## On AWS

Pointers only: no AWS service stands for this block. Managed stores do this for you and hide the map; look up what their documentation says about rebalancing and what a client sees during it.

## In numbers

DR-130: move time = 1,000,000 MB ÷ 200 MB/s = 5,000 s. DR-131: changes during the copy = 5,000 s × 1 MB/s = 5 GB, caught up in 5,000 MB ÷ 200 MB/s = 25 s.

## Referee

BkShardMap checks the arithmetic: copy 5,000 s, first replay 25 s, 25.13 s with writes still arriving. In a small world every key has one owner at every tick, no write is lost, and a stale client is redirected or refused, never misled; skipping catch-up, a gap, an early claim, or an old store still answering reads is caught.
