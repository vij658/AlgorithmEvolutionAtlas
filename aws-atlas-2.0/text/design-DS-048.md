<!-- V3 · 2026-12-22 03:51 CST -->
# DS-048 · Backup and restore

## The ask

A company runs 300 systems, from small tools to large databases. Back all of them up, keep the copies safe from accidents and from attackers, and prove, not hope, that each copy can be restored in time. The figures are invented and each is worked out.

- 300 systems averaging 500 GB hold 300 × 500 / 1,000 = 150 TB; the largest holds 5 TB.
- About 5 percent changes each day: 150 × 0.05 = 7.5 TB of new copy a night.
- Restoring an average system at 200 MB a second takes 500,000 / 200 = 2,500 s, about 42 minutes.
- If each untested copy has a 1 percent chance of being unusable, the chance that all 300 are good is 0.99^300 = 4.9 percent: on a bad day about 300 × 0.01 = 3 are not.

DR-147 is the same sum for the largest system: 5,000,000 MB / 200 / 3,600 = 6.9 hours to restore 5 TB.

## Version 1: one machine

Each system's owner runs a nightly dump to a disk on the same machine. It is cheap and nearly every team does it. What breaks first is fate: the disk that dies, the person who deletes, or the attacker who encrypts the machine takes the copy with it, and nobody has ever tried a restore.

## Then, one pressure at a time

### Step 1 · Copies kept somewhere else

**Pressure.** A copy beside its original shares every failure of the original, and 150 TB of copies need a home that does not fill up.
**Block.** B-object-storage: each backup is written as objects to a separate backup account in a second Region, a store designed for very high durability with copies across zones (F002). B-backup-restore: the copy is made on a schedule and kept apart from what it protects.
**Cost.** Transfer to the second Region, and storage that grows with every copy kept: 150 TB full plus 30 nightly changes of 7.5 TB is 150 + 30 × 7.5 = 375 TB.
**Next.** The copies are safe from the original's fate; nobody has said how fresh or how fast they must be.

### Step 2 · Numbers for each system

**Pressure.** One nightly rule for all 300 systems loses up to 24 hours of the payments system while overspending on a wiki.
**Block.** B-recovery-objectives: 30 systems in tier 1 get a recovery point of 1 hour and a recovery time of 2 hours; the rest get 24 hours and 8 hours. Tier 1 copies its changes every hour.
**Cost.** Hourly copies for 30 systems, and someone with authority must sign each number. The 5 TB system cannot restore in 2 hours at 6.9 hours, so it needs a standing replica, a higher rung, which this design names and leaves to its owner.
**Next.** The schedule now has 300 jobs, and most want the same quiet hour.

### Step 3 · A schedule that does not stampede

**Pressure.** 300 jobs all due at 02:00 send 7.5 TB at once to one backup account and slow every system together.
**Block.** B-delayed-work: each job's due time is stored as data, in universal time, and spread over a four-hour window, 300 / 240 = 1.25 starts a minute. The night's 7.5 TB then flows at 7,500,000 / 14,400 = 521 MB a second. A job may run twice or late, so each copy is named by system and time and a rerun simply replaces it.
**Cost.** Precision: a job starts a few minutes after its time, and the scheduler's own store must survive a restart.
**Next.** The copies exist on time; they must now be safe from people.

### Step 4 · Copies that production cannot delete

**Pressure.** An attacker holding a production role deletes the backups before encrypting the systems; a careless admin deletes the master key and every copy becomes unreadable.
**Block.** B-least-privilege: production roles may write copies but never delete them, a deletion lock of 30 days holds in the backup account, and every use of a permission is recorded. B-encryption-keys: each copy is encrypted under a master key owned by the backup account, whose deletion needs a waiting period and two people.
**Cost.** A second account to run, and a restore now needs permission to use the key as well as to read the copy.
**Next.** The copies are fresh and protected; whether they restore is still unknown.

### Step 5 · Restore every copy, on a timetable

**Pressure.** With a 1 percent chance per copy of being bad, about 3 of 300 fail on the day they are needed.
**Block.** B-game-day in two sizes. Small: restore every system once a month into a scratch account, 300 / 30 = 10 restores a day at about 42 minutes each, and check row counts and checksums. Large: each quarter, rebuild one tier 1 system from nothing and time detect + decide + restore + verify against its 2-hour target.
**Cost.** About 10 × 42 = 420 minutes of restore machines a day, and a team's afternoon each quarter.
**Next.** Nothing more: the ask needs no splits, queues or agreement, and a second live Region is a higher rung than backup.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| copies away from the original | B-backup-restore, B-object-storage | AWS Backup with copies to S3 in a second account and Region |
| a point and a time for each system | B-recovery-objectives | AWS Backup plans per tier |
| jobs spread over the night | B-delayed-work | EventBridge Scheduler |
| copies production cannot delete | B-least-privilege, B-encryption-keys | IAM, CloudTrail, KMS |
| every copy restored and checked | B-game-day | AWS Backup restore testing |

If ransomware takes the production account, the backup account still holds 30 days of locked, encrypted copies under its own key; the tier 1 systems come back first, about 42 minutes each; to have the other 29 back inside the 2 hours, 15 restores run side by side, two in a row each, 2 × 42 = 84 minutes, while the 5 TB system fails over to its standing replica.

## Alternatives not taken

- Snapshots only, in the same account: fast and cheap, but they share the account's fate. It wins for undoing an ordinary mistake.
- Restore tests on a sample of systems: a tenth of the work, but the untested ones are exactly where the 3 bad copies hide. It wins when systems are built from one template.
- A live replica of everything: recovery in minutes, but about twice the cost. It wins only for tier 1.

## The six lenses, one line each

- Operational excellence: a daily report of copies made, restores passed and restores failed.
- Security: a separate account, a deletion lock and a key that production cannot delete.
- Reliability: every copy restored once a month; the 5 TB system gets a replica.
- Performance efficiency: copies spread over four hours keep production fast at night.
- Cost optimization: age old copies to colder storage; keep fewer monthly copies than daily ones.
- Sustainability: copy only the changes each night, not 150 TB.

## Referee

D01Failures checks that in a fleet of independent parts each failing with probability p, about n × p fail and none fails with chance (1 − p)^n, which gives the 4.9 percent and the 3 bad copies. The restore times and transfer rates are proposed: sums.
