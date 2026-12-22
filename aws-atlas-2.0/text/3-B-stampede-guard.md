<!-- V1 · 2026-12-21 20:03 CST -->
# B-stampede-guard · Stampede guard

Layer 3 · level 4 · lenses: rel, perf · keep or derive: KEEP

## The pressure

One entry in the cache, the home page, is read 5,000 times a second. When it expires, every reader misses at the same moment, and every one of them goes to the store to rebuild it. The store, which was resting behind a 95 percent hit ratio, suddenly gets a crowd all asking the same question.

## The block

**Picture.** A shop with one sample on the counter. When it is taken away, one assistant fetches the next while the queue waits, instead of every customer running to the stockroom.

**Rule.**
- misses in flight during a rebuild = read rate × rebuild time (Little's law)
- with a guard, rebuilds in flight = 1 per key; the others wait, or take the old value

**Cost.** Some readers wait for the rebuild or see a value a few moments old. The guard itself needs a lock or a flag, which is one more thing that can get stuck.

**Breaks when.** The lock outlives the rebuilder: if the one caller holding it crashes, everyone waits until the lock expires. Also when many hot keys expire together because they were filled together; spreading expiry times with a little randomness prevents that.

**Unlocks.** No block stands on it yet; DS-052 stands on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). At 5,000 reads a second and a rebuild that takes 0.2 seconds, 5,000 × 0.2 = 1,000 identical requests reach the store at once. Near full load, a burst like that pushes the store's wait time up sharply, which makes the rebuild slower, which lets more misses pile up.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: ElastiCache (where a short-lived lock key or an early refresh can be kept beside the cached value).

## In numbers

DR-005: 500 requests a second that each take 0.2 seconds keep 100 inside at once; the same rule at 5,000 a second gives 1,000 rebuilds.

## Referee

Q03Little tests Little's law, the rule behind the count of misses in flight.
