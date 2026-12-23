<!-- V11 · 2026-12-23 15:17 CST -->
# B-write-policy · Write policy

Layer 3 · level 4 · lenses: perf · keep or derive: DERIVE

## The pressure

Cache-aside says to write the store and drop the cache entry. Other choices differ in what is lost when the cache dies and in what a reader sees just after a write. The two copies are written in some order, and in a different order they can end different (D04).

## The block

**Picture.** A shopkeeper who enters each sale. Writing the till and the ledger together is slow and safe; writing the till now and the ledger at closing is fast and loses the day if the till is stolen.

**Rule.**
- write-through: write the cache and the store together and answer when both have it; a write waits for both and nothing is lost
- write-around: write the store only and drop the cache entry; the next read fills it; simple, and the next read pays
- write-back: write the cache and the store later, in batches; fast, and the store gets one write per key per flush (2,500 writes on 100 keys become 100, on a million keys 2,497), but anything not yet flushed is lost if the cache is lost
- 500 writes a second flushed every 5 s puts up to 500 × 5 = 2,500 writes at risk just before each flush and 1,250 at a random moment; random arrivals pass 2,500 in about 0.7 percent of crashes
- always use one path and one order, for example store first, then cache: of the 6 ways two writers' steps can interleave, opposite orders end unequal for good in 4 and the same order still in 2 (one writer overtakes the other between its two steps); one writer at a time always ends equal

**Cost.** Write-through costs latency, write-back costs durability, and write-around costs one miss after each write. Each needs a cache you can trust with its data.

**Breaks when.** Write-back holds data that matters, such as money, and the cache fails. Or two writers update cache and store in opposite orders and the copies disagree.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Where there are two copies, a write is two operations, and the order and the failure between them decide what a reader can see. The policy is a choice of which failure to accept.

**Fact** (AWS, dated). F436: DAX is a write-through cache: for PutItem, UpdateItem, DeleteItem and BatchWriteItem the data goes to the DynamoDB table first and then to the DAX cluster, and the call succeeds only if both writes do. Eventually consistent reads are answered from DAX on a hit; strongly consistent reads pass through to DynamoDB and are not cached. An item stays in the item cache for 5 minutes by default.

**Story** `[label: documented]` `[src: src-smith-cache-1982, src-dax-writethrough-blog-2017]`. The choice is older than AWS. Alan Jay Smith's 1982 survey of cache memories already named store-through against copy-back updating of main memory among its design questions, and headed its section on the subject write-through against copy-back (F894). AWS lays the same choice out for DynamoDB users in a June 2017 post on its Database Blog about DAX, the in-line cache: a side cache leaves the look-up, the fill and the invalidation to the application, while a cache in line takes the application's calls itself (F882). In its write-through order the table is written first and the cache second, so a failed write leaves the cache untouched; the post also names write-around and write-back, and says DAX is currently not a write-back cache (F883).

## On AWS

Pointers only: DAX (a cache for DynamoDB that writes through to it: F436) and Amazon ElastiCache. Look up which write modes ElastiCache supports.

## In numbers

DR-120: the most writes at risk with write-back = rate × flush interval = 500 × 5 = 2,500.

## Referee

BkWritePolicy lists every interleaving of two writers, crashes a write-back cache at random instants and counts the rows each flush writes. D04SameOrder replays one command log into three replicas and checks that they end in the same state (D04).
