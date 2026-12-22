<!-- V1 · 2026-12-21 20:02 CST -->
# B-cache-aside · Cache-aside read path

Layer 3 · level 3 · lenses: perf · keep or derive: KEEP

## The pressure

The fleet scales, but every request still reads the one record store. At 10,000 reads a second the store, sized for a few thousand, falls behind, and each read waits for a disk. Most of those reads ask for the same few popular records again and again.

## The block

**Picture.** A sticky note on the desk beside the filing cabinet. Check the note first; if the answer is not there, walk to the cabinet, read it, and write a new note.

**Rule.**
- reads reaching the store = rate × (1 − hit ratio)
- average read time = hit × cache time + (1 − hit) × (cache time + store time)

**Cost.** A second system to run and pay for, and answers that can be stale: the cache does not know when the store changes unless it is told or the entry expires.

**Breaks when.** The hit ratio falls. At 10,000 reads a second, a 95 percent hit ratio leaves 500 for the store; at 90 percent it is 1,000, twice as many. A store sized for 600 survives the first and fails the second. Test it by emptying the cache under load.

**Unlocks.** B-eviction-ttl, B-stampede-guard, B-edge-cache, B-write-policy, B-session-state and B-fan-out-write; LC-0146, DS-001, DS-004 and DS-052 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A copy near the reader is faster than the original far away, and two copies agree only if they see the same changes in the same order. With a 1 ms cache, a 10 ms store and a 95 percent hit ratio, a read averages 0.95 × 1 + 0.05 × 11 = 1.5 ms.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: ElastiCache (managed in-memory caches), DAX (a cache that sits in front of DynamoDB).

## In numbers

DR-018: 10,000 reads a second with a 95 percent hit ratio leave 10,000 × 0.05 = 500 reads a second for the store.

## Referee

none: cited
