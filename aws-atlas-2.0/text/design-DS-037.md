<!-- V3 · 2026-12-23 08:41 CST -->
# DS-037 · Object storage

## The ask

Build a store that keeps billions of objects, each fetched whole by its name, and almost never loses one. The figures are invented and each is worked out.

- 10 billion objects averaging 1 MB: 10,000,000,000 × 1 MB = 10 PB.
- 50,000 reads and 5,000 writes a second.
- Three copies on disks of 20 TB: 30 PB ÷ 20 TB = 1,500 disks; at an invented 2 percent failing a year, 1,500 × 0.02 = 30 disks a year.
- A written object must survive the loss of a whole zone; a write, once confirmed, is read back by the next request.

DR-044 is the same sum: disk failures a week = disks × yearly failure rate ÷ 52 = 1,500 × 0.02 ÷ 52 = 0.58.

## Version 1: one machine

One server with a large file system; an object is a file and its name is the path. It works for a few terabytes. What breaks first is size: 10 PB is hundreds of disks, more than any machine holds. And one machine's disks, if one of them fails, take objects with them for good.

## Then, one pressure at a time

### Step 1 · Keep names apart from bytes

**Pressure.** Finding an object among 10 billion by walking a file system is far too slow, and bytes must live on many machines.
**Block.** B-record-store: a metadata record per object, name, size, version, checksum and where its copies sit, about 200 bytes: 10,000,000,000 × 200 = 2 TB. A read looks up the record, then fetches the bytes from where it points.
**Cost.** Every read and write now touches two systems, and the metadata must be as safe as the bytes, since bytes without their record are lost in practice.
**Next.** 2 TB of records and 55,000 lookups a second outgrow one record store.

### Step 2 · Split the names

**Pressure.** 2 TB of metadata and 55,000 lookups a second.
**Block.** B-hash-partition: records placed by a hash of bucket and name over 40 nodes, 50 GB and about 1,375 lookups a second each (D08).
**Cost.** Listing "all names starting with photos/2026/" now asks all 40 nodes; a store that must list by prefix often would range-split names instead.
**Next.** The bytes need places too, and places change.

### Step 3 · A map of where bytes can go

**Pressure.** 1,500 disks come and go: 30 fail a year, new ones are added as data grows, and writers must know where to put copies.
**Block.** B-shard-map: storage nodes and their free space are listed in a small, strongly consistent map with a version. A writer picks three nodes from the current map and records them in the object's metadata; moving copies off a full or dying disk is a copy, then a metadata update, then a delete. The bytes fit the 1,500 disks: 50,000 reads × 1 MB = 50,000 MB a second out and 5,000 writes × 3 copies × 1 MB = 15,000 MB a second in, 65,000 ÷ 1,500 = 43 MB a second for each disk, well under the 200 MB a second a disk gives (invented).
**Cost.** A writer with an old map may choose a node that has just left; it gets "not here" and retries with the new version.
**Next.** Three copies must agree on what was written.

### Step 4 · Confirm a write by majority

**Pressure.** One of the three storage nodes is slow or down at the moment of a write; waiting for all three stalls writes, and waiting for one risks a confirmed object that exists in one copy only.
**Block.** B-quorum-store: write to three, confirm when two have it; reads take the newest version from what they reach, and the metadata names which copies hold the confirmed version. With w = 2 and r = 2 of 3, every read set meets every write set (D05).
**Cost.** The third copy may lag; a repair process must find it and complete it.
**Next.** Three copies in one building are one fire.

### Step 5 · One copy per zone, and fast repair

**Pressure.** All three copies in one zone die together with that zone; and a failed 20 TB disk re-copied from one source at 200 MB a second takes 20,000,000 ÷ 200 = 100,000 s, almost 28 hours of one missing copy.
**Block.** B-multi-az-service: the three copies of each object sit in three different zones, so a zone loss leaves two. A lost disk is rebuilt from the other copies of its many objects, spread over about 100 source disks, so 20 TB arrives in about 1,000 s.
**Cost.** Every write crosses zones, a millisecond or two, and cross-zone traffic is billed.
**Next.** Nothing more of our own: objects are replaced whole, never merged, so no conflict rules, and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| put and get whole objects by name | B-object-storage | Amazon S3 (F002) |
| a record per object | B-record-store | metadata store |
| 10 billion names | B-hash-partition | metadata partitions |
| where copies may go | B-shard-map | a strongly consistent placement map |
| confirmed writes are read back | B-quorum-store | two of three copies |
| a zone lost, nothing lost | B-multi-az-service | three Availability Zones |

When a zone fails, every object still has two copies; reads and writes go on, with writes confirmed by the two remaining copies, and repair restores the third once the zone returns or new space is found.

## Alternatives not taken

- Erasure coding instead of three copies: the object split into pieces plus parity pieces, less raw space than three full copies. It wins at this scale for cold data; three copies stay simpler for hot data.
- One metadata database with replicas: simpler, but every lookup through one primary. It wins at millions of objects.
- Copies in one zone and a backup in another: cheaper writes, but a zone loss means a restore. It wins for data that can wait a day.

## The six lenses, one line each

- Operational excellence: alarm on objects with fewer than three copies and on repair backlog age.
- Security: every request signed and checked against the bucket's policy; data encrypted at rest.
- Reliability: three zones, majority writes, repair spread over many disks.
- Performance efficiency: a lookup by hash and a fetch from the nearest copy.
- Cost optimization: older objects move to fewer, cheaper copies when their class allows.
- Sustainability: deleted objects' space returned promptly.

## Referee

D05Quorum checks that read and write sets of two of three always overlap, which is the promise of Step 4. D01Failures checks that at scale some parts fail every period, the 0.58 disks a week. The repair and size sums are proposed: sums.
