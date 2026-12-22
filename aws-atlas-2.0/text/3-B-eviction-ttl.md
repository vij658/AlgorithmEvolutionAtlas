<!-- V1 · 2026-12-21 20:02 CST -->
# B-eviction-ttl · Eviction and expiry

Layer 3 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

The cache in front of the store is full. Every new answer has to push an old one out, and the answers already inside are getting older: a price changed ten minutes ago, and the cache still shows the old one. Two questions have to be settled: what leaves, and for how long anything may stay.

## The block

**Picture.** A small shelf. When it is full, the item nobody has touched for longest goes back to storage. Every item also carries a sell-by time and is thrown out when it passes, used or not.

**Rule.**
- memory needed = entries kept × bytes per entry
- oldest answer a reader can see ≤ time-to-live, when entries are not updated on change

**Cost.** A short time-to-live means more misses and more store reads; a long one means staler answers. Keeping track of use order or counts costs memory and time on every read.

**Breaks when.** The working set no longer fits: if readers touch 3 million entries in a few minutes but the cache holds 2 million, least-recently-used evicts entries just before they are needed and the hit ratio collapses. Test it by comparing the hit ratio with the count of distinct keys read in a window.

**Unlocks.** No block stands on it yet; LC-0146 and LC-0460 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A cache can only keep what fits, so it must guess what will be asked next; recent use and frequent use are the two usual guesses. Two million entries of 1 KB need about 2 GB before any overhead.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: ElastiCache (lets you choose the eviction policy and set an expiry on each key).

## In numbers

proposed: memory = entries*kb/1000000 with entries=2000000, kb=1 gives 2 GB.

## Referee

none: cited
