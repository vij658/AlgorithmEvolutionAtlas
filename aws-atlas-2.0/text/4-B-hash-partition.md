<!-- V1 · 2026-12-21 20:04 CST -->
# B-hash-partition · Partition by hash

Layer 4 · level 3 · lenses: perf · keep or derive: KEEP

## The pressure

One record store is one machine. Suppose it takes 1,000 writes a second and the launch-day peak is 12,000. No cache helps, because caches only absorb reads; every write still lands on the one store. The design needs twelve stores' worth of writing, and a rule that tells every caller which store holds which key.

## The block

**Picture.** A row of numbered bins. Each key is put through a hash, which scatters keys like shuffled cards, and the remainder after dividing by the number of bins names the bin.

**Rule.**
- store = hash(key) mod n
- stores needed = ⌈peak ÷ (capacity per store × safe utilisation)⌉

**Cost.** Anything that touches two keys now may touch two machines: joins, totals, transactions and range scans get harder. And changing n moves most keys: going from 9 to 10 stores sends 90 percent of the keys somewhere new.

**Breaks when.** One key carries more than one store can take. At 12,000 writes a second, a key with 10 percent of the traffic sends 1,200 a second to a single store rated at 1,000. The hash spreads keys, not traffic.

**Unlocks.** B-consistent-hashing, B-hot-key-split, B-secondary-index, B-fan-out-write, B-fan-out-read, B-scatter-gather, B-ordering-keys, B-quorum-store, B-atomic-commit, B-tenant-isolation; designs DS-001 and DS-053.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A good hash sends many distinct keys into n bins almost evenly, because no pattern in the keys survives the hash. It cannot split one key, so a skewed mix stays skewed.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a source on who first split a database by hashing its keys, so we claim no origin.

## On AWS

Pointers only: DynamoDB (look up how the partition key you choose places each item).

## In numbers

DR-019: ⌈12,000 ÷ (1,000 × 0.7)⌉ = 18 stores, planning each at 70 percent. DR-022 gives the 90 percent that moves when n goes from 9 to 10.

## Referee

none: cited until the R1 branch is folded. Its class D08Hashing shows both halves: uniform keys spread within a small margin, and a skewed mix leaves the hottest bucket far above the mean for two different hash functions.
