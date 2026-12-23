<!-- V5 · 2026-12-22 18:02 CST -->
# B-backup-restore · Backup and restore

Layer 6 · level 2 · lenses: rel, cost · keep or derive: KEEP

## The pressure

Durability is the chance data is not lost to a failure of the hardware under it, and it is a different thing from being safe from your own mistakes (M02). A script that deletes the wrong prefix, or a bad deploy that corrupts rows, is copied faithfully to every replica. At 10,000,000,000 objects and a design target of one loss in 100,000,000,000 a year, the expected hardware loss is 0.1 object a year (DR-015); one wrong command can lose all of them.

## The block

**Picture.** An old copy of the ledger in a fireproof safe in another building, and a drill in which you actually open the safe and read it. A safe you have never opened is a hope.

**Rule.**
- copies are made on a schedule: the gap between copies is the most data you can lose, so a nightly copy risks 24 hours of writes, and at 500 writes a second that is 500 × 86,400 = 43,200,000 writes
- copies are kept apart from the original, in another account or Region, and locked against deletion for a time
- a copy counts only after a restore from it has been run and timed: 5 TB at 200 MB a second is 5,000,000 ÷ 200 = 25,000 s, 6.9 hours
- keep fewer old copies than recent ones; age them to cheaper storage

**Cost.** Storage for every copy kept, transfer to the second place, and the time of running restores. The restore time, not the copy cost, is usually the number that surprises.

**Breaks when.** The restore has never been tried: the copy is empty, corrupt, or sealed with a key that has since been deleted (B-encryption-keys). Or the copy sits in the same account as the original and whoever removed one removes the other. Or the restore takes 6.9 hours and the business had said 30 minutes.

**Unlocks.** B-recovery-ladder starts at this block, its first rung.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Replication copies mistakes as well as data. A defence against mistakes needs history, meaning older versions kept somewhere the mistake cannot reach.

**Fact** (AWS, dated). F002: S3 Standard is designed for 99.999999999 percent durability and 99.99 percent availability of objects over a year, and most storage classes keep data across at least three zones. That describes loss of hardware, and says nothing about an object that a command removed or overwrote.

**Story** `[label: documented]` `[src: src-gitlab-pm-2017]`. On 31 January 2017 GitLab lost data from its main database while repairing a broken standby, and found that none of its protections could bring it back: the daily dump had been storing nothing, snapshots were not made for recovery, and replication had already broken (F469). It restored from a six-hour-old snapshot over about 18 hours, lost what was written in between, and wrote that nobody had owned the testing of restores (F470).

## On AWS

Pointers only: AWS Backup (schedules, retention and copies to other accounts and Regions) and Amazon S3 (versioning and replication). Look up what each can lock against deletion, and what it costs to read back.

## In numbers

DR-015: objects lost a year at the design target = 10,000,000,000 × 10 to the power −11 = 0.1. DR-147: restore time = 5,000,000 MB ÷ 200 MB/s = 25,000 s = 6.9 h.

More drills: DR-095.

## Referee

BkBackupRestore: a nightly copy at 500 writes a second can lose 43,200,000 writes, never more; replicas copy a wrong delete at once while an older backup brings back what it held; restoring 5 TB takes 25,000 s, and 30 minutes would need 2,778 MB a second; a manifest catches 576 of 576 damaged copies, none without. The sums follow Q01.
