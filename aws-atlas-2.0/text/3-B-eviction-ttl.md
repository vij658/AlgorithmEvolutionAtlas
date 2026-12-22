<!-- V7 · 2026-12-22 04:49 CST -->
# B-eviction-ttl · Eviction and lifetime

Layer 3 · level 4 · lenses: perf · keep or derive: DERIVE

## The pressure

The cache is a hundredth of the data: 10 GB in front of 1 TB. When it is full something must leave, and whatever stays gets older every second. Two choices decide how good the cache is: what to throw out, and how long an entry may live.

## The block

**Picture.** The desk next to the cabinet has room for ten folders. When an eleventh comes, the one untouched for longest goes back. And a note on each folder says when it must be thrown out, however often it is used.

**Rule.**
- evict the entry unused for longest (LRU), when recent use predicts the next use; keep the most often used instead when old favourites matter more
- give each entry a lifetime (TTL): an entry is never older than its TTL, so TTL is the bound on staleness
- if one caller at a time rebuilds an expired entry (B-stampede-guard), the store's load from refreshes is bounded by hot keys ÷ TTL: 1,000 hot keys at a TTL of 60 s cost at most 1,000 ÷ 60 = 16.7 reads a second, however many requests arrive
- add a little randomness to each TTL, so entries made together do not all expire together

**Cost.** A short TTL means fresh data and more store reads; a long one the reverse. A cache smaller than the hot set evicts entries that are about to be used again, and the hit rate falls.

**Breaks when.** One scan reads far more than the cache holds and pushes every useful entry out. Or the entries share one expiry time and the cache empties at one moment.

**Unlocks.** Nothing stands on it in the tree yet; B-stampede-guard is what to do when a hot entry expires.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A bounded cache must forget. The best thing to forget is whatever will not be needed for the longest time, which cannot be known, so rules guess from the past. A lifetime is a promise about the worst case.

**Fact** (AWS, dated). F437: In the default ElastiCache parameter groups for Valkey and Redis OSS, maxmemory-policy is volatile-lru: when memory is full, only keys that carry a TTL are evicted, least recently used first. With noeviction, a write fails with an out-of-memory error once the node is full. The page lists other policies too; allkeys-lfu is described as evicting any key by approximated least-frequent use. F434: DynamoDB's Time to Live removes an item some time after its expiry time, typically within a few days, not at the moment it passes. Until it is removed, an expired item can still appear in reads, queries and scans, so the guide tells readers to filter such items out. The TTL attribute must be a number holding Unix time in seconds. The first delete uses no write capacity; deletes copied to global-table replicas do.

**Story** `[label: documented]` `[src: src-belady-pioneer, src-xfetch-2015]`. Belady studied page replacement at IBM and published it in 1966; his optimal rule, which knows the whole future sequence of references, is the yardstick for practical eviction rules (F509). In 2015 Vattani and colleagues let each request refresh an entry early, with a chance that rises as expiry nears, so refreshes rarely coincide (F511).

## On AWS

Pointers only: Amazon ElastiCache (its default policy: F437) and the expiry of DynamoDB items (a lifetime that is not a deadline: F434). Look up the other eviction policies ElastiCache offers and how it treats entries that have no lifetime.

## In numbers

DR-115: store reads a second from refresh = hot keys ÷ TTL = 1,000 ÷ 60 = 16.7.

## Referee

BkEvictionTtl checks a cache against a plain list model, LRU against LFU on a moving working set and on one scan, and the refresh bound of 1,000 ÷ 60 = 16.7 reads a second, with and without jitter on the lifetimes. Q01Units counts one seeded event log three ways and checks that the totals agree exactly (Q01); the sums above follow that rule.
