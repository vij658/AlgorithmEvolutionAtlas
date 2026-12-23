<!-- V9 · 2026-12-23 08:03 CST -->
# B-object-storage · Object storage

Layer 1 · level 1 · lenses: cost, rel · keep or derive: KEEP

## The pressure

Photos, logs, backups and exports: a great deal of data, written once, read whole, kept for years. Nobody wants to run disks for it, and nobody can afford to lose it. The shape that fits is small: hand over an object under a name, and later hand over the name and get the object back.

## The block

**Picture.** A warehouse with tickets. You hand over a box and get a ticket; you hand over the ticket and get the box. Nobody opens the box inside the warehouse, so there is no editing in place and no renaming.

**Rule.**
- three moves on whole objects: put(key, bytes), get(key), delete(key)
- to change an object, put a new whole object under the same key
- expected loss per year = objects × (1 − durability)
- unreachable time per year = (1 − availability) × the length of the year

**Cost.** The bill is for bytes stored, for requests, and for bytes moved out. There is no charge for idle capacity because there is none to pay for.

**Breaks when.** Durability is read as availability. At 10,000,000,000 objects and a loss chance of 10⁻¹¹ per object a year (eleven nines), the expected loss is 0.1 object a year, so one object per ten years. An availability of 99.99 percent still leaves (1 − 0.9999) × 525,600 = 52.6 minutes a year when objects cannot be fetched at all, with nothing lost. The other break: using it as a file system when the app needs appends or renames.

**Unlocks.** Backups, logs and static content all land here. B-backup-restore on layer 6 stands on it; B-edge-cache on layer 3 is where static content from here is served near the reader, though it rests on other blocks.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Durability is the chance of never losing the object; availability is the chance of being able to reach it right now. They are separate numbers for the same object, and a design needs to ask for each one.

**Fact** (AWS, dated). F002: the standard storage class is designed for eleven nines of durability and four nines of availability over a year, and most classes keep data in at least three zones of a Region while one class keeps it in a single zone. F731: Every S3 class in the guide is designed for eleven nines of durability (99.999999999 percent) except Reduced Redundancy at 99.99 percent. Designed availability differs: 99.99 percent for Standard, 99.9 for Standard-IA, Intelligent-Tiering and Glacier Instant Retrieval, 99.95 for Express One Zone, 99.5 for One Zone-IA, and 99.99 for the two colder Glacier classes once objects are restored. All but the two one-zone classes keep data in at least three zones.

**Story** `[label: documented]` `[src: src-s3-launch-2006]`. On 14 March 2006 AWS announced Amazon S3 for software developers: storage reached through a programming interface over the Internet, with no minimum fee, and Amazon said it ran its own websites on the same storage (F504).

## On AWS

Pointers only: Amazon S3 (the storage classes differ in price, retrieval and how many zones hold the data; read the current table in the documentation), the S3 lifecycle rules (move or expire objects by age), and the Pricing Calculator for the three kinds of charge.

## In numbers

DR-015: 10,000,000,000 objects × 10⁻¹¹ = 0.1 object lost a year if the design target held exactly.

More drills: DR-099.

## Referee

Q01Units counts one seeded event log three ways (per-second buckets, per-hour buckets, size times count) and checks that the totals agree exactly (Q01). BkObjectStorage replays DR-015 and DR-099 (whose checker M02 has no class) in exact fractions, runs every interleaving of one put and one get on a copy-then-publish store (never a mix) and on an in-place store (mixes), and tests loss and outage arithmetic with seeded runs.
