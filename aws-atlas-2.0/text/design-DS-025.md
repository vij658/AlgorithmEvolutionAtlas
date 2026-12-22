<!-- V2 · 2026-12-22 03:51 CST -->
# DS-025 · Database disaster recovery

## The ask

A company's main database must come back after its Region is lost, within a loss of data and a time of outage that the business has agreed to. The figures are invented and each is worked out.

- 8 TB of data and 400 writes a second, day and night.
- The business accepts losing at most 15 minutes of writes: 400 × 900 = 360,000 writes.
- It accepts at most 1 hour without the database.
- A restore reads at about 200 MB a second: 8,000,000 MB ÷ 200 = 40,000 s, 11.1 hours.

DR-130 is the same sum: restore time = size in MB ÷ speed = 8,000,000 ÷ 200 = 40,000 seconds.

## Version 1: one machine

One database server with a nightly backup written to a second disk in the same machine. It runs for years. What breaks first is the size of the bet: the backup sits in the same Region, so losing the Region loses both, and even a surviving backup is up to 24 hours old, 400 × 86,400 = 34,560,000 writes.

## Then, one pressure at a time

### Step 1 · Write the two numbers down

**Pressure.** "As fast as possible" cannot be tested or priced; without numbers every option looks either too dear or too weak.
**Block.** B-recovery-objectives: recovery point 15 minutes, recovery time 1 hour, set for this database and not for every system.
**Cost.** Small numbers pick dearer designs, and the business must sign the trade.
**Next.** Find the cheapest design that meets both.

### Step 2 · Copies outside the Region

**Pressure.** The only backup dies with the Region.
**Block.** B-backup-restore: a snapshot every 15 minutes, plus the transaction log in between, copied to a second Region and a second account, locked against deletion for 35 days. The copy gap now meets the 15 minutes.
**Cost.** A restore of 8 TB takes 11.1 hours, eleven times the recovery time, and a copy counts only once a restore from it has been timed.
**Next.** The data must already be waiting in the second Region.

### Step 3 · A live copy in the second Region

**Pressure.** 11.1 hours to restore against 1 hour allowed.
**Block.** B-read-replica: a replica in the second Region applies the primary's log in the same order (D04) and trails it by about 2 seconds, so a loss costs 400 × 2 = 800 writes, far under 360,000. Promoting it takes minutes, not hours.
**Cost.** The replica runs every day. It also copies mistakes: a wrong delete reaches it 2 seconds later, which is why Step 2's backups stay.
**Next.** The database is ready; the programs that use it are not.

### Step 4 · Choose the rung

**Pressure.** A database without its application serves no one; running the whole application twice doubles the bill.
**Block.** B-recovery-ladder: the pilot-light rung. The data is live in the second Region; the application there is defined, but only one small machine runs. Recovery is promote, scale up, switch the name. Warm standby would be faster; backup and restore is already ruled out by Step 3.
**Cost.** Starting the fleet at recovery time leans on the control plane of the second Region (F006), and on its quotas being large enough.
**Next.** The second Region must really be able to take over.

### Step 5 · Make the second Region a real home

**Pressure.** The plan assumes the second Region allows the same fleet size, holds the same keys and roles, and can be reached by the users.
**Block.** B-multi-region: the second Region's quotas are raised in advance to the full fleet, its encryption keys, roles and settings are copied from the same code, and the name switch is prepared with a short lifetime.
**Cost.** Everything changed in the first Region must be changed in the second, or it drifts.
**Next.** Nobody has measured the hour yet.

### Step 6 · Run it before you need it

**Pressure.** The 1-hour target is a guess until the steps are timed.
**Block.** B-game-day: run the failover in a test window and time each step: detect 5 minutes, decide 10, promote 5, scale the application 20, check 10, so 5 + 10 + 5 + 20 + 10 = 50 minutes. That meets the hour with 10 minutes to spare.
**Cost.** A day of people's time each quarter, and a test that must have an abort condition so the drill does not become the outage.
**Next.** Nothing more of our own: the ask needs no splitting, no conflict rules and no live traffic in two Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| agreed loss and downtime | B-recovery-objectives | written targets per system |
| copies outside the Region | B-backup-restore | AWS Backup, cross-Region and cross-account copy |
| data ready in minutes | B-read-replica | Aurora Global Database or RDS cross-Region replica |
| cheapest rung that fits | B-recovery-ladder | pilot light, a small fleet in the second Region |
| second Region able to take over | B-multi-region | Service Quotas, AWS CloudFormation, Route 53 |
| the hour is measured | B-game-day | AWS Fault Injection Service |

When the Region is lost, about 800 writes are gone, the replica is promoted, the fleet starts, and the name moves: 50 minutes when last measured. If the failure was a bad delete instead, the replica is useless and the 15-minute backups are the way back.

## Alternatives not taken

- Backups only: the cheapest, but 11.1 hours to restore. It wins when the business can wait a day.
- Warm standby: a small running copy of the whole application, recovery in minutes. It wins when the recovery time is 15 minutes.
- Both Regions live: recovery in seconds, about twice the cost, and conflict rules. It wins when an hour of outage costs more than a second stack.

## The six lenses, one line each

- Operational excellence: a written runbook that the game day keeps true.
- Security: backups in a separate account, locked against deletion, with their own keys.
- Reliability: two independent ways back, a live replica for Region loss and backups for mistakes.
- Performance efficiency: the replica can also serve reports that would load the primary.
- Cost optimization: pilot light pays for the data store, not for a second fleet.
- Sustainability: move old backups to colder storage and delete them on schedule.

## Referee

D04SameOrder checks that copies applying the same commands in the same order end equal, which is why the replica holds the primary's data. Q01Units checks the rate and time sums, here size ÷ speed for the restore and rate × time for the writes at risk. The timings of the game day are proposed: sums.
