<!-- V6 · 2026-12-22 08:31 CST -->
# B-cache-aside · Cache-aside

Layer 3 · level 3 · lenses: perf · keep or derive: KEEP

## The pressure

A hundred popular records are read 10,000 times a second and each read of the store takes 10 ms. Memory in the same zone answers in about a millisecond (Q02 keeps it from being zero). The popular part of the data is small enough to hold in memory; the rest is not. The question is how to hold it without two copies drifting apart (D04).

## The block

**Picture.** A desk beside the filing cabinet. The papers you use most sit on the desk. If one is not there you fetch it from the cabinet and leave a copy on the desk for next time.

**Rule.**
- read: look in the cache; on a hit return it; on a miss read the store, put the value in the cache with a lifetime, and return it
- write: update the store, then delete the cache entry (a delete, not a set: two writers can cross), so the next read fills it afresh
- mean time = hit share × cache time + miss share × store time: at a 95 percent hit rate with 1 ms and 10 ms that is 0.95 × 1 + 0.05 × 10 = 1.45 ms
- the store sees only the misses: 10,000 × (1 − 0.95) = 500 reads a second (DR-018)

**Cost.** Memory, one more part in the path (Q05), and staleness: the cache may hold an old value until it is deleted or expires.

**Breaks when.** The hit rate is low, as when a million keys are read evenly and the cache holds ten thousand: about one read in a hundred is a hit. Or the cache is lost and the store takes 10,000 reads a second instead of 500, twenty times its usual load; B-stampede-guard exists for that day. Or a slow read fills the cache after a write has updated the store and deleted the entry: the old value stays until it expires. Of the 10 ways a read's three steps and a write's two can interleave, 1 does this; with the write deleting first and updating after, 6 do. Two writers that set the entry cross in 2 of their 6 orders; two that delete never do.

**Unlocks.** B-eviction-ttl, B-stampede-guard, B-edge-cache, B-write-policy, B-session-state and B-fan-out-write.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A copy near the use turns a slow read into a fast one, at the price of a second place where the truth can be out of date. Everything that follows is about how stale is acceptable and how to keep it so.

**Fact** (AWS, dated). F021: Queues should be bounded or served newest first so the system does not spend work on requests whose clients have already given up. A cache that goes cold can overload what sits behind it, so warm it first or limit concurrency.

**Story** `[label: documented]` `[src: src-fb-memcache-blog-2013, src-memcache-nsdi-2013]`. Facebook began using memcached in August 2005, when each page load ran ever larger database queries and load times were climbing (F476). Its engineers later described the pattern, in a 2013 paper, as a look-aside cache that lightens the read load on the databases: ask the cache, fill it from the backend on a miss, and on a write change the database and delete the key (F477).

## On AWS

Pointers only: Amazon ElastiCache (an in-memory store you manage the use of) and DAX (a cache built for DynamoDB). Look up how each treats a miss and an expiry.

## In numbers

DR-018: database reads left after a cache = 10,000 × (1 − 0.95) = 500 a second.

More drills: DR-098.

## Referee

Q02Distance: no round trip beats the distance floor (Q02). D04SameOrder: replicas fed one command log, one crashing and replaying from a snapshot, end in the same state (D04). BkCacheAside lists every order in which one read meets one write, and two writes meet, and runs a least-recently-used cache of 10,000 slots over a million keys read evenly.
