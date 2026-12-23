<!-- V3 · 2026-12-23 05:34 CST -->
# DS-058 · File sync from a thousand users to millions

## The ask

A file-sync service began with 1,000 users on one machine. It now has 2,000,000 users with about 5 GB each. Lay out the path from one store, to copies, to splits, so that every device sees every change and no file is lost. The figures are invented and each is worked out.

- 2,000,000 × 5 GB = 10,000,000 GB, 10 PB of file bytes; at the start 1,000 × 5 GB was 5 TB.
- At about 1 MB a file, that is 5,000 files a user and 10,000,000,000 files; at 500 bytes of record each, 5 TB of file records.
- Each user changes 50 files a day: 100,000,000 changes, 1,157 a second, and 3,472 at three times the average.
- Two devices per user ask "anything new?" every minute: 2,000,000 × 2 / 60 = 66,667 checks a second.

DR-003 does the same kind of sum for storage added per year: uploads × size × days.

## Version 1: one machine

One server keeps the files on its own disks and a table that lists each file, its path and its owner. A device uploads, the table changes, and other devices ask the table what changed. For 1,000 users and 5 TB this works. What breaks first is the bytes: 10 PB will not fit on any one machine, and its disks are the only copy.

## Then, one pressure at a time

### Step 1 · Size what grew

**Pressure.** Two thousand times the users means 10 PB of bytes, 5 TB of records, 3,472 changes and 66,667 checks a second; each grows on its own curve.
**Block.** B-sizing: treat bytes, records, writes and checks as four separate numbers, because each breaks a different part.
**Cost.** None yet; but the plan now has four bottlenecks instead of one.
**Next.** The largest number, 10 PB of bytes, goes first.

### Step 2 · Bytes in object storage, records in a database

**Pressure.** 10 PB of bytes on one machine's disks, and one copy of each.
**Block.** B-object-storage: each file's bytes go in as a whole object under a new key, in a store designed for very high durability that keeps copies across zones (F002). B-record-store: the table keeps only the record, path, size, version and object key, 5 TB instead of 10 PB.
**Cost.** A change to a file means uploading a whole new object, and two writes, the object then the record, must not leave one without the other: the record points to an object only after the upload finished.
**Next.** Two devices change the same file at once.

### Step 3 · Keep versions, never overwrite

**Pressure.** A laptop and a phone both edit report.doc offline; whichever syncs last wipes the other's work, and a user who deletes a file by mistake has no way back.
**Block.** B-versioned-store: each change appends (file, version, object) with a version from one counter per user, never from device clocks. "What changed since version v?" is a simple read; a conflict keeps both as two files; any old version can be restored.
**Cost.** Storage grows with each version: 100,000,000 changes a day, each a whole 1 MB object, is 100 TB a day, so 30 days of versions are 100 TB × 30 = 3 PB, 30 percent on top of the 10 PB; keep 30 days, then let old versions go.
**Next.** The record table now takes 66,667 checks a second.

### Step 4 · Copies of the record table for the checks

**Pressure.** 66,667 checks a second against one store that answers, say, 10,000 (invented).
**Block.** B-read-replica: copies apply the record changes in the same order and answer the checks; ceil(66,667 / 7,000) = 10 copies of one table would carry it.
**Cost.** A copy can be a little behind, so a device may learn of a change a minute later; it asks by version, so it never misses one. But ten copies of a 5 TB table is where copies stop paying, and writes still go to one machine.
**Next.** The table itself must be cut.

### Step 5 · Split the records by user

**Pressure.** 3,472 writes a second and 5 TB of records on one primary that takes 1,000 writes.
**Block.** B-hash-partition: hash each user to one of ceil(3,472 / 700) = 5 stores; all of a user's files live on one store, so a sync check is one read on one store. With two copies each, 15 machines take 66,667 / 15 = 4,444 checks a second each.
**Cost.** Anything across users, such as a folder shared by two people, now spans stores, and changing the count from 5 to 6 by hash moves most users.
**Next.** The service keeps growing; stores must be added without moving everyone.

### Step 6 · Move users in small pieces

**Pressure.** Going from 9 stores to 10 by hash-mod moves about 90 percent of users at once (DR-022).
**Block.** B-shard-map: users hash to many small buckets, and a small versioned map says which store holds each bucket. Moving a bucket copies it while the old store keeps serving, replays the changes made meanwhile, then switches the map. A bucket of one thousandth of the records is 5 TB / 1,000 = 5 GB, and 5 GB at 200 MB a second is 5,000 / 200 = 25 s; moving a whole store of 1 TB would take 1,000,000 / 200 = 5,000 s, about 83 minutes.
**Cost.** The map is one more store every move depends on; devices cache it and refresh when a store answers "not mine".
**Next.** Nothing more: the ask does not include a second Region or shared-folder agreement.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| four numbers sized apart | B-sizing | the team's own capacity sheet |
| 10 PB of bytes, durable | B-object-storage | S3 |
| file records and their versions | B-record-store, B-versioned-store | DynamoDB, or Aurora |
| 66,667 checks a second | B-read-replica | Aurora replicas, or DynamoDB reads |
| records split by user, moved in buckets | B-hash-partition, B-shard-map | DynamoDB partitions, or a bucket map in a small table |

When a record store fails, a copy takes over and only that store's fifth of users wait; their files are safe in object storage throughout. When a move fails half-way, the map still points at the old store, which kept serving.

## Alternatives not taken

- Keep everything on bigger machines with bigger disks: no redesign, but one copy and a ceiling. It wins up to a few hundred terabytes.
- Last writer wins instead of versions: simpler, but a user loses work silently. It wins for files only one device ever edits.
- Devices are told of changes instead of asking: fewer checks, but 4,000,000 open connections. It wins when changes must appear within a second.
- Name each chunk of a file by a hash of its bytes (B-content-dedup): a file copied or edited a little uploads only the new chunks, but every device must cut and hash its files. It wins when users keep many large files that change a little.

## The six lenses, one line each

- Operational excellence: watch checks a second per store and the age of moves in progress.
- Security: each object is readable only through its owner's record; shared links are signed and expire.
- Reliability: bytes in durable storage, records with copies, and 30 days of versions to undo mistakes.
- Performance efficiency: a sync check is one read on one store.
- Cost optimization: move versions older than a week to cheaper storage.
- Sustainability: upload only the changed parts of large files.

## Referee

D04SameOrder checks that copies applying the same operations in the same order end equal, which lets copies answer the checks. D08Hashing checks that a hash spreads distinct users evenly over stores. The store counts and the move time are proposed: sums.
