<!-- V3 · 2026-12-21 21:12 CST -->
# B-write-policy · Write policy

Layer 3 · level 4 · lenses: perf · keep or derive: DERIVE

## The pressure

Cache-aside says to write the store and drop the cache entry. There are other choices, and they differ in what is lost when the cache dies and in what a reader sees just after a write. The two copies are written in some order, and in a different order they can end different (D04).

## The block

**Picture.** A shopkeeper who enters each sale. Writing the till and the ledger together is slow and safe; writing the till now and the ledger at closing is fast and loses the day if the till is stolen.

**Rule.**
- write-through: write the cache and the store together and answer when both have it; a write waits for both and nothing is lost
- write-around: write the store only and drop the cache entry; the next read fills it; simple, and the next read pays
- write-back: write the cache and the store later, in batches; fast, and gives the store fewer writes, but anything not yet flushed is lost if the cache is lost
- 500 writes a second flushed every 5 s puts 500 × 5 = 2,500 writes at risk at any moment
- always use one path and one order, for example store first, then cache: two writers using two orders leave the copies unequal for good

**Cost.** Write-through costs latency, write-back costs durability, and write-around costs one miss after each write. Each needs the cache to be a part you can trust with the data that it holds.

**Breaks when.** Write-back holds data that matters, such as money, and the cache fails. Or two writers update cache and store in opposite orders and the copies disagree.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Where there are two copies, a write is two operations, and the order and the failure between them decide what a reader can see. The policy is a choice of which failure to accept.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: DAX (a cache for DynamoDB that can pass writes through to it) and Amazon ElastiCache. Look up which write modes each supports.

## In numbers

DR-120: writes at risk with write-back = rate × flush interval = 500 × 5 = 2,500.

## Referee

D04SameOrder replays one command log into three replicas built differently, one of them crashing and replaying from a snapshot, and checks that they end in the same state (D04).
