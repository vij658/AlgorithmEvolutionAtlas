<!-- V7 · 2026-12-23 08:03 CST -->
# B-hash-partition · Hash partitioning

Layer 4 · level 3 · lenses: perf · keep or derive: KEEP

## The pressure

One machine holds 2 TB and takes 1,000 writes a second. The business needs 12,000 a second. A bigger machine is a bigger single point; copies do not help writes. The remaining way is to cut the data into pieces and give each piece its own machine, and the cut must be one that every client can compute without asking anyone.

## The block

**Picture.** Letters sorted into pigeonholes by a number computed from the address. Everyone who knows the sum finds the same pigeonhole, and each hole belongs to its own clerk.

**Rule.**
- store = hash of the key, mod n; a good hash puts m keys into n stores almost evenly (D08): one million keys in 100 stores land near 10,000 each
- capacity grows with n, if the load is spread: plan each store at 70 percent at most (Q04), so for a peak of 12,000 and 1,000 per store you need ceil(12,000 ÷ 700) = 18 stores (DR-019)
- the spread is only as even as the keys are many (random keys fill stores unevenly): the busiest store takes 1.25 times the mean at 1,000 equally busy keys (835 a second on 18 stores, over the plan) and 1.007 at a million (671)
- an operation on one key goes to one store; an operation across keys, such as a join, a transaction or a range scan, now spans stores
- changing n changes the answer for most keys

**Cost.** Locality is given up: neighbouring keys are far apart, so range queries ask every store (B-scatter-gather). Each store is a failure point of its own, and a cross-key promise is dearer.

**Breaks when.** One key carries a big share of the traffic: the hash cannot help, that key stays in one store however many exist (D08, B-hot-key-split). It also breaks when keys are few: about 52,000 equally busy keys keep the busiest of 18 stores within 5 percent of the mean in 96 runs of 100. And when n changes: going from 9 stores to 10 moves 90 percent of the keys (DR-022, B-consistent-hashing).

**Unlocks.** B-consistent-hashing, B-hot-key-split, B-secondary-index, B-fan-out-write, B-fan-out-read, B-scatter-gather, B-ordering-keys, B-quorum-store, B-atomic-commit and B-tenant-isolation.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Spreading by hash turns capacity into counting: n stores hold about 1 ÷ n of the keys each. What it gives up is the order and the neighbourhood of the keys.

**Fact** (AWS, dated). F727: A Kinesis data stream is made of shards, each a fixed unit of capacity: writes of up to 1,000 records and 1 MB per second, reads of up to 5 calls and 2 MB per second. The producer gives each record a partition key of up to 256 characters; an MD5 hash of the key picks the shard by hash range. On-demand mode adds shards by itself; provisioned mode bills per shard-hour for a count the owner sets.

**Story** `[label: documented]` `[src: src-dynamo-2007]`. Dynamo's 2007 paper starts from a requirement: the store must grow one node at a time with little disruption. Its answer is to hash each key to a position on a ring and give the item to the next node clockwise (F982). Random positions proved uneven, and the authors measured it: nodes out of balance by more than 15 percent were about a fifth of the fleet at low load and about a tenth at high load (F983).

## On AWS

Pointers only: Amazon DynamoDB places each item by a hash of its partition key. Look up how it handles a hot partition and how much a single partition can take.

## In numbers

DR-019: shards for a write peak of 12,000 with 1,000 per shard planned at 70 percent = ceil(12,000 ÷ (1,000 × 0.7)) = 18.

More drills: DR-097.

## Referee

D08Hashing: hashing spreads a million keys but not one hot key (D08). BkHashPartition: the share of keys that stay when n grows by one (1 in n + 1); 1,000 and a million equally busy keys on 18 stores.
