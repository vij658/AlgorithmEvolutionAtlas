<!-- V1 · 2026-12-21 20:05 CST -->
# B-backup-restore · Backup and restore

Layer 6 · level 2 · lenses: rel, cost · keep or derive: KEEP

## The pressure

Copies across zones protect against a lost machine, not a lost decision. A bad deploy that deletes rows, or a person who drops a table, is copied faithfully to every replica within seconds. Replicas give availability; only a copy from before the mistake gives the data back.

## The block

**Picture.** A shelf of dated snapshots, each one tried on a spare machine to prove it opens.

**Rule.**
- worst data lost = time between backups (RPO at most the interval)
- restore time ≈ size ÷ restore speed + checks
- a backup counts only after a restore has been tested

**Cost.** Storage for every kept copy, time to test restores, and a second account or Region if the copies must survive the loss of the first.

**Breaks when.** The data grows and the restore plan does not. A 2 TB store restored at 200 MB a second takes 2,000,000 ÷ 200 = 10,000 s, about 2.8 hours, before checks; with daily backups up to 24 hours of writes can be lost.

**Unlocks.** B-recovery-ladder.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Durability (data not lost) and availability (data reachable now) are different numbers (M02). A replica copies mistakes; a backup taken before them does not.

**Fact** (AWS, dated). S3 Standard is designed for eleven nines of durability and four nines of availability over a year, and most storage classes keep data in at least three zones, F002, as of 2026-12-16.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: AWS Backup (plans and vaults across services), S3 (where many backups land; versioning keeps old copies), RDS snapshots (point-in-time restore of a database).

## In numbers

proposed: size_mb = 2000000, speed = 200; size_mb ÷ speed ÷ 3600 = 2.78 hours to restore before checks.

## Referee

none: cited. The rule rests on M02 and F002.
