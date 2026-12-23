<!-- V9 · 2026-12-23 08:03 CST -->
# B-hot-key-split · Splitting a hot key

Layer 4 · level 4 · lenses: perf · keep or derive: DERIVE

## The pressure

One counter, a like count or a seats-left count, draws half of all the writes: 10,000 of 20,000 a second, and a store takes 1,000. Hash partitioning cannot help, since that key lives in one bucket however many buckets exist (D08). The half that is serial caps the whole at 1 ÷ 0.5 = 2 times what one store does (Q08), whether there are 10 stores or 100.

## The block

**Picture.** One shop assistant with one very popular product. Hiring more assistants for the other aisles does nothing. The product has to be put on several shelves, and a customer who wants the full count looks at all of them.

**Rule.**
- split the hot key into k sub-keys, key#0 to key#(k−1), each a key of its own, stored wherever its hash sends it
- a write goes to one sub-key chosen at random; a read of the whole must read all k and merge them
- choose k from the load: 10,000 ÷ (1,000 × 0.7) = 14.3, so at least 15, about one per store
- split only the keys known to be hot; a list of them is kept and updated from the metrics

**Cost.** Every read of the whole key costs k lookups, 15 times as many, and a write that must be read back at once needs the merge. The hot list needs upkeep.

**Breaks when.** The hot set moves faster than it is detected: a new celebrity every hour. Or the sub-keys collide: hashed into 100 stores, 15 put two in one store 67 times in 100 (a shared-birthday count), and that store takes 2 × 666.7 = 1,333 a second against its 1,000. Fifty sub-keys break the 70 percent plan 15 times in 100 (a store over 1,000 1 time in 1,000), at 50 lookups a read. Or an operation must be atomic across the sub-keys, which brings back the cost of B-atomic-commit. When reads are the problem and the value changes rarely, a cache or a copy (B-cache-aside, B-read-replica) is cheaper than a split.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A serial part cannot be shared by adding machines. The only way out is to turn one thing into several things, and to pay for putting them together again.

**Fact** (AWS, dated). F443: Each DynamoDB partition is designed for at most 3,000 read units and 1,000 write units a second, where a read unit is one strongly consistent read, or two eventually consistent reads, of an item up to 4 KB, and a write unit is one write of an item up to 1 KB. The guide asks for uniform read and write activity across all partition keys of a table and its indexes, and says adaptive capacity applies to both on-demand and provisioned tables.

**Story** `[label: documented]` `[src: src-dynamodb-2022]`. DynamoDB's own paper tells this story. It first divided a table's throughput equally among its partitions and found that access is not uniform, so a table could be throttled although its total provisioned throughput was enough, and customers provisioned more than they needed (F498). It then split partitions for consumption, but traffic aimed at a single item gains nothing from a split, and the system detects that pattern and does not split (F499).

## On AWS

Pointers only: no AWS service stands for this block. Look up how the store you use reports a hot key or partition, and what it offers before you split by hand.

## In numbers

DR-126: sub-keys = ceil(10,000 ÷ (1,000 × 0.7)) = 15. DR-127: speed-up cap with a serial share of 0.5 = 1 ÷ 0.5 = 2 times.

## Referee

D08Hashing: hashing spreads many keys but not one hot key (D08). Q08SpeedUp: the speed-up never passes the serial limit (Q08). BkHotKeySplit: 15 to 100 sub-keys hashed into 20 to 1,000 stores, exactly and in a million seeded runs; how often two share a store and a store runs over its plan or its 1,000.
