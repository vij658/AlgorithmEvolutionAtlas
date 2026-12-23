<!-- V8 · 2026-12-23 08:03 CST -->
# B-read-replica · Read replica

Layer 3 · level 3 · lenses: perf, rel · keep or derive: KEEP

## The pressure

A database takes 10,000 reads and 500 writes a second, and reads are 95 percent of the work. One machine is at its limit. Copies that follow the primary can share the reads; writes still go to one place, the serial part (Q08). The copies are never quite current, because they apply the primary's changes a moment after it does.

## The block

**Picture.** Photocopies of the master ledger placed in other offices. Looking something up is quick and local; each copy is as old as the last courier delivery.

**Rule.**
- the primary takes all writes and ships its log; each replica applies the same operations in the same order (D04), so it ends equal, a little later
- read capacity grows with the copies: three replicas make four machines, so 10,000 reads become 2,500 each before writes (every copy also applies them, so 3.5 times one machine, not 4); write capacity does not grow
- a read from a replica can be old by the lag; a user who writes and reads back at once may not see the write, so send that user to the primary for a short while
- if the primary waits until a majority of copies hold each change before it answers (D05), a replica chosen from that majority has every acknowledged write when it is promoted

**Cost.** Each replica costs a machine. A replica that cannot apply changes as fast as they come falls further behind without limit (Q04). Promoting a replica that has not seen the last changes loses them: a lag of 0.5 s at 500 writes a second is 250 writes on average.

**Breaks when.** A program needs its own latest write, or needs two reads to agree and they hit different replicas. Or a failover promotes the most lagging copy.

**Unlocks.** B-multi-region copies data to another Region in the same way, with a longer lag.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Copies that apply the same changes in the same order end equal, but not at the same time (D04). A replica trades freshness for capacity, and the lag is the price.

**Fact** (AWS, dated). F317: DynamoDB splits a table into partitions by key range and replicates each across Availability Zones, with Multi-Paxos electing a leader. Only the leader takes writes and strongly consistent reads, and a write is acknowledged once a quorum of replicas has stored its log record. F733: A Multi-AZ DB instance in RDS keeps a standby in a different Availability Zone and replicates to it synchronously. The guide says the standby cannot serve reads, so this is not a way to scale reads (use a read replica or a Multi-AZ DB cluster for that), and that synchronous replication can raise write and commit latency compared with a single-zone instance.

**Story** `[label: documented]` `[src: src-rds-readrep-2010]`. When RDS announced read replicas in 2010, it described this block's pressure in plain words: read-heavy web applications overload one database, so the reads are spread over copies that follow the main instance (F495). It named the cost at once as well: the copies are asynchronous and can lag, so a read that must see the latest write goes to the main instance (F495), and replicas complement Multi-AZ without replacing it (F496).

## On AWS

Pointers only: Amazon RDS read replicas and Amazon Aurora replicas. Look up how each reports its lag, and whether replicas share storage with the primary.

## In numbers

Reads per machine = 10,000 ÷ 4 = 2,500. DR-116: writes lost on promotion = write rate × lag = 500 × 0.5 = 250.

## Referee

BkReadReplica: four machines carry 3.5 times one, not 4, because every copy applies every write. A lag of 0.5 s loses 250 writes on average, more in half the failures; promoting the most lagging of three copies loses 459, the most advanced 83. D05Quorum checks that a majority-acknowledged write survives a change of primary. D04SameOrder replays one log into three replicas, one crashing, and checks they end equal (D04).
