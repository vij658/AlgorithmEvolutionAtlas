<!-- V1 · 2026-12-21 20:03 CST -->
# B-read-replica · Read replica

Layer 3 · level 3 · lenses: perf, rel · keep or derive: KEEP

## The pressure

A reporting tool sends 8,000 reads a second to a record store that also takes 300 writes a second, and one machine serves about 3,000 reads. Caching helps hot keys, but reports read wide and rarely repeat. The store needs more machines that can answer reads.

## The block

**Picture.** One writer keeps the master copy of a ledger. Assistants keep their own copies, updated from the writer's changes a moment later, and answer questions from them.

**Rule.**
- replicas for reads = ⌈read rate ÷ reads per machine⌉
- a replica's answer may be up to one lag behind the primary

**Cost.** Every replica applies every write, so writes do not scale. Readers can see old data, and a user who just wrote may read the older value back.

**Breaks when.** Lag grows: a heavy write burst or a long query on a replica lets it fall seconds or minutes behind. It also breaks when write volume is too much for one primary, since replicas only copy writes, never share them. Test it by writing a value and reading it at once from a replica.

**Unlocks.** B-multi-region.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Copies that apply the same writes in the same order end equal, but not at the same moment. A write acknowledged by the primary alone (w = 1) and a read from one replica (r = 1) out of n = 2 copies do not overlap, since 1 + 1 is not more than 2, so the read may miss the write. With 8,000 reads at 3,000 each, ⌈8,000 ÷ 3,000⌉ = 3 replicas.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: RDS read replicas (copies of a managed database that take reads), Aurora replicas (readers sharing the cluster's storage).

## In numbers

DR-012: with 5 copies and a write quorum of 3, a read must ask 5 − 3 + 1 = 3 copies to be sure to see the write; asking one replica gives no such promise.

## Referee

D05Quorum tests the overlap rule that explains why one replica can miss a write.
