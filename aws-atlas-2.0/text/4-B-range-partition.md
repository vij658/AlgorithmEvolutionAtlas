<!-- V7 · 2026-12-23 08:03 CST -->
# B-range-partition · Range partitioning

Layer 4 · level 3 · lenses: perf · keep or derive: DERIVE

## The pressure

A report asks for all orders from one week. Cut by hash, those orders are spread over every store and the query must ask them all. Cut by range, the orders of one week sit together and the query asks one store. The price of that neighbourhood is that new orders also sit together, and all of them arrive at the newest range.

## The block

**Picture.** A set of encyclopedia volumes. A to C in volume one, and so on. Looking up everything from Ba to Bz opens one book; but everyone writing a new entry about today queues at the last volume.

**Rule.**
- cut the ordered key space into ranges, each held by one store: weeks 1 to 52 on 52 stores
- a range query visits only the stores whose range overlaps: one week is 1 store, against 52 stores if the same data were cut by hash
- when a range grows too big or too hot, split it in two at a middle key
- the table of boundaries has to be known to everyone (B-shard-map)

**Cost.** Writes are not spread. Keys that grow with time put every new write on the newest range: its store takes all of them, so write capacity is that of one store, 52 times lower than the 52 stores could give. That is a serial part in the sense of Q08.

**Breaks when.** The key grows in order (a time, a counter). The fix is to put a small bucket in front, key = (hash of id mod 10, time): writes now spread over 10 stores and a range query asks 10, a fair middle. It also breaks when a few ranges are far more popular than others.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Locality and balance pull against each other. Hashing buys balance and loses the neighbourhood; ranges keep the neighbourhood and risk a hot end. A design picks which the questions it must answer need most.

**Fact** (AWS, dated). F317: DynamoDB splits a table into partitions by key range and replicates each across Availability Zones, with Multi-Paxos electing a leader. Only the leader takes writes and strongly consistent reads, and a write is acknowledged once a quorum of replicas has stored its log record. In plain words: Multi-Paxos is how the copies agree on one leader, and a quorum is a majority of them.

**Story** `[label: documented]` `[src: src-bigtable-2006]`. After two and a half years of work Google described Bigtable in 2006; more than sixty of its products and projects were using it. Its answer to a table too big for one machine was to cut the table by row range into pieces called tablets: a table starts as one tablet and splits by itself as it grows, to about 100 to 200 MB by default (F478).

## On AWS

Pointers only: no AWS service stands for this block. Many stores sort items inside one partition by a sort key, which gives ranges within a partition. Look up whether the store you use can cut ranges across machines.

## In numbers

proposed: stores visited by a one-week query = 1 with ranges by week, against 52 with hash over 52 stores; write capacity with all new writes on the newest range = 1 store, not 52.

More drills: DR-067, DR-068.

## Referee

D08Hashing sends a million keys to buckets with two hash functions, evenly and with a skewed mix, and checks that hashing spreads keys but not one hot key (D08). BkRangePartition splits ranges and checks that every key stays in exactly one; a one-week query visits 1 store (2 when unaligned) against 52 by hash; 52,000 new writes land on one store, 10.4 times a limit of 5,000, and after splits still on one store at a time; a bucket in front spreads them over 10.
