<!-- V8 · 2026-12-23 14:39 CST -->
# B-block-storage · Block storage on a disk

Layer 1 · level 1 · lenses: perf, rel · keep or derive: KEEP

## The pressure

A program needs somewhere to keep data that outlives the process and that it can change a few bytes at a time, quickly. The simplest answer is a disk attached to the machine. It is fast and simple, and it has one catch that shapes everything after it: the data lives and dies with that machine.

## The block

**Picture.** A filing cabinet bolted to one desk. Pulling out a folder is quick. If the desk goes, so does the cabinet.

**Rule.**
- time to read n bytes = access time + n ÷ throughput
- small reads are paid for in access time, large reads in throughput
- stored per year = bytes per event × events a day × 365
- one disk on one machine is one failure domain (everything that fails together)

**Cost.** With made-up numbers of 1 ms access time and 200 MB a second, reading 4 KB takes about 1.02 ms and reading 1 GB takes about 5,001 ms. Sizing by capacity alone misses this: the same disk is quick at one job and slow at another.

**Breaks when.** The disk is treated as if it were durable. One copy has one chance of loss, and a second copy on the same machine is not a second chance: the machine takes both. A real copy needs a different machine, and for the zone-sized failures a different zone.

**Unlocks.** B-record-store stands on it. Copies on other machines start in B-read-replica on layer 3, and B-backup-restore on layer 6 is the habit of copying on purpose.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A store that can change bytes in place is what databases are built on, because they update records without rewriting everything. What it cannot do on its own is outlive the machine it is attached to.

**Fact** (AWS, dated). F445: An Amazon EBS snapshot saves only the blocks that changed since the most recent snapshot. Deleting a snapshot removes only the data that no other snapshot references, so it may not lower the storage bill. Snapshots live in S3 buckets that the customer cannot reach directly and are managed through the EC2 console or API; a volume made from a snapshot starts as an exact replica of the source volume at snapshot time.

**Story** `[label: documented]` `[src: src-ebs-preview-2008, src-vogels-ebs-2008]`. In April 2008, before the service existed, AWS described the gap: an instance's own disk, 160 GB to 1.7 TB, vanished when the instance stopped, and S3 and SimpleDB could not readily be used like a file system (F986). When EBS launched that August, Vogels said Amazon had studied how its own services use storage and found three patterns: key-value for S3, simple structured data for SimpleDB, and blocks for EBS, whose volume lives apart from the instance, in one zone, mounted by one instance at a time (F987).

## On AWS

Pointers only: Amazon EBS (a disk that is network-attached to one instance; the documentation says how its volume types and limits differ), instance store (a disk inside the host, gone when the instance goes), and snapshots (the copy made on purpose).

## In numbers

DR-003: 2,000,000 uploads a day at 3 MB for 365 days add 2,000,000 × 3 × 365 ÷ 1,000,000 = 2,190 TB a year, in decimal units.

More drills: DR-071, DR-072.

## Referee

Q01Units counts one seeded event log three ways (per-second buckets, per-hour buckets, size times count) and checks that the totals agree exactly (Q01). Q02Distance sends packets over fibre links in an event simulation and checks that no round trip beats the distance floor (Q02). BkBlockStorage replays reads on a disk model from 1 KB to 1 GB, finds the size where transfer time equals access time, shows the same 10,000,000,000 bytes costing 51 times more as 4 KB reads than as 1 GB reads, tallies the year by day, and tests which placements of two copies survive one failure.
