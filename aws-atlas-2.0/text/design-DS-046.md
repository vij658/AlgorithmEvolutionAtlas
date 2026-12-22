<!-- V1 · 2026-12-21 21:50 CST -->
# DS-046 · Live database migration

## The ask

Move a running database to a different engine while the application keeps working: no planned downtime, no lost write, and a way back at every step. The figures are invented and each is worked out.

- The database holds 4 TB and takes 2,000 writes and 20,000 reads a second, all day.
- Copying 4 TB at 200 MB a second takes 4,000,000 / 200 = 20,000 s, about 5.6 hours.
- In those 5.6 hours the old database takes 2,000 × 20,000 = 40,000,000 more writes, about 40 GB at 1 KB each.
- The application may pause writes for a few seconds once; reads may never stop.

proposed: catch-up time = 2,000 × 20,000 / (10,000 − 2,000) = 5,000 s, if the new engine applies 10,000 changes a second (DR-020 does the same kind of sum: backlog ÷ (drain − arrive)).

## Version 1: one machine

Stop the application, dump the old database, load the dump into the new one, start again. It works for a small database. Here the dump and the load each take about 5.6 hours, so the shop is down for about 2 × 20,000 / 3,600 = 11 hours, and if the new engine misbehaves the next morning there is no clean way back.

## Then, one pressure at a time

### Step 1 · A way back before anything moves

**Pressure.** A migration is a large change to the one copy of 4 TB; a mistake in it could damage the data itself.
**Block.** B-backup-restore: take a full copy, keep it in another account, and restore it once into a scratch database, timed. At 200 MB a second the restore takes 20,000 s, so the way back is known to cost 5.6 hours.
**Cost.** Storage for the copy and an afternoon of restore. The copy only counts once the restore has run.
**Next.** The data is safe; it still has to move without stopping writes.

### Step 2 · Copy, then follow the changes

**Pressure.** 40,000,000 writes arrive during the 5.6-hour copy, and the copy alone would be 5.6 hours out of date the moment it ends.
**Block.** B-change-stream on B-append-only-log: every write to the old engine is also appended to an ordered change log. Note its position, copy everything up to it, then read every change after it in order and apply it to the new engine. A reader keeps its last position, so after a crash it resumes from the next one. At 10,000 changes a second against 2,000 new ones, the backlog clears in 40,000,000 / 8,000 = 5,000 s, about 83 minutes.
**Cost.** The log must keep the changes for longer than the copy and the catch-up together, about 7 hours here, or the reader falls off its front.
**Next.** A crashed reader resumes from a saved position, which can be just before a change it has already applied.

### Step 3 · Apply each change exactly once in effect

**Pressure.** If the reader saves its position after applying, a crash repeats changes; an "add 10 to the balance" applied twice is a wrong balance.
**Block.** B-idempotent-consumer: turn every change into a write of the whole row by its key, which repeats harmlessly, and store the last applied log position in the same transaction as the change.
**Cost.** Each change becomes a full-row write, and the position table is one more write per batch.
**Next.** The new engine now follows the old one closely, like a copy.

### Step 4 · Read from the new engine, and compare

**Pressure.** Nobody yet knows whether the new engine gives the same answers to the 20,000 reads a second.
**Block.** B-read-replica: treat the new engine as a replica that applies the same changes in the same order, so it ends equal, a little later. Send a copy of 1 percent of reads, 20,000 × 0.01 = 200 a second, to both engines and compare the answers. B-three-signals: count mismatches, the lag in seconds and the latency per engine.
**Cost.** Twice the work for the compared reads, and mismatches that come only from lag must be told apart from real ones.
**Next.** The answers match; the traffic can move.

### Step 5 · Move reads, then writes, in steps

**Pressure.** Moving all reads at once risks every user meeting the same unknown bug; the writes cannot be split at all.
**Block.** B-safe-deploy: move reads in waves, 1 percent, 10 percent, then all, each held while the signals stay clean. For the writes, pause them on the old engine, wait for the lag to reach zero, switch the writer and resume: at a lag of 0.5 s that holds 2,000 × 0.5 = 1,000 writes for half a second. Keep a change feed running backwards, new to old, so the old engine can still read what the new one wrote and a rollback loses nothing.
**Cost.** A second feed to run for the weeks before the old engine is switched off, and one brief pause in writes.
**Next.** Nothing more: no splits or Regions are asked for, and agreement is the old engine's until the one switch.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a tested way back | B-backup-restore | AWS Backup or RDS snapshots |
| copy while live, then follow the changes | B-change-stream, B-append-only-log | AWS Database Migration Service |
| no change applied twice | B-idempotent-consumer | the target database's own transactions |
| new engine checked as a follower | B-read-replica, B-three-signals | CloudWatch metrics and logs |
| reads and writes moved in steps | B-safe-deploy | the application's own settings, deployed by CodeDeploy |

The worst expected failure is a bug in the new engine found after the write switch. The backward feed has kept the old engine current, so the writer switches back with another half-second pause. If the data itself is damaged, the tested backup is the last way back, at 5.6 hours.

## Alternatives not taken

- Stop, dump and load: simple and exact, but about 11 hours down. It wins for a database of a few gigabytes, or a weekend of agreed downtime.
- The application writes to both engines at once: no log reader, but a failure between the two writes leaves them different. It wins only with a check that compares every row afterwards.
- Move one table at a time: smaller steps, but joins across engines break in between. It wins when tables are truly independent.

## The six lenses, one line each

- Operational excellence: a dashboard of lag, mismatches and backlog age decides each step, not a calendar.
- Security: the migration role reads the old engine and writes the new one, and nothing else.
- Reliability: a timed restore, a backward feed and waves make every step reversible.
- Performance efficiency: the new engine is sized to apply 10,000 changes a second while serving reads.
- Cost optimization: run both engines for as short a time as the backward feed is needed.
- Sustainability: switch the old engine and its feed off once a month of traffic has passed cleanly.

## Referee

D04SameOrder checks that copies applying the same operations in the same order end equal, even one rebuilt from a snapshot and replaying, which is exactly the copy-then-follow step. D07Idempotency checks that a retried payment through a lossy channel is applied once when the operation repeats harmlessly. The copy, catch-up and pause figures are proposed: sums.
