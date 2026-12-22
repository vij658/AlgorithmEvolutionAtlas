<!-- V1 · 2026-12-21 20:03 CST -->
# B-write-policy · Write-through and write-behind

Layer 3 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

Cache-aside handles reads, but writes still go straight to the store and the cache only learns of them when an entry expires. Readers see stale prices for a minute. And a game that records 2,000 score updates a second wants writes faster than the store can take them one by one.

## The block

**Picture.** Two ways to keep a notebook and a filing cabinet in step. Write-through: write in both before saying done. Write-behind: write in the notebook, say done, and file the pages later in batches.

**Rule.**
- write-through time = cache write + store write; the cache is never older than the store
- write-behind loss on a crash ≤ write rate × time between flushes

**Cost.** Write-through makes every write as slow as the store and fills the cache with entries nobody may read. Write-behind is fast but can lose acknowledged writes and can apply them in a different order.

**Breaks when.** Under write-behind the cache node dies before it flushes: at 2,000 writes a second and a flush every 5 seconds, up to 10,000 acknowledged writes are lost. Under write-through it breaks when the two writes disagree after a partial failure. Test both by killing the cache in the middle of a burst.

**Unlocks.** No block stands on it yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Two copies stay equal only if they apply the same writes in the same order. Write-through keeps the order by doing both together; write-behind trades that for speed and a window of possible loss.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: DAX (a write-through cache in front of DynamoDB), ElastiCache (where an application can build either policy).

## In numbers

proposed: at_risk = rate*flush with rate=2000, flush=5 gives 10,000 writes that could be lost.

## Referee

none: cited
