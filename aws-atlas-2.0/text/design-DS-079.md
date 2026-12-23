<!-- V2 · 2026-12-23 09:05 CST -->
# DS-079 · Restoring a deleted production table

## The ask

An operator deleted a table holding 2 years of customer records. Restore it within 2 hours, losing at most 15 minutes of changes, and make the same mistake hard to repeat. The figures are invented and each is worked out.

- 200 GB of records; restored at 50 MB a second: 200,000 / 50 / 60 = 66.7 minutes.
- 100 changes a second: 15 minutes is at most 100 × 900 = 90,000 changes that may be lost.
- A nightly snapshot alone risks a full day: 100 × 86,400 = 8,640,000 changes.
- Replaying a day of changes at 5,000 a second: 8,640,000 / 5,000 / 60 = 28.8 minutes, so restore plus replay is 66.7 + 28.8 = 95.5 minutes.

proposed: restore minutes = 200000 / 50 / 60 + 100 × 86400 / 5000 / 60 = 95.5.

## Version 1: one machine

One database, nightly copies, and operators who can run any command. The nightly copy would bring back the table as it was last night, losing up to 8,640,000 changes, and nothing stops the same command tomorrow.

## Then, one pressure at a time

### Step 1 · Agree the targets

**Pressure.** Without numbers, the restore cannot be judged good enough.
**Block.** B-recovery-objectives: recovery time 2 hours, recovery point 15 minutes; the point equals the gap since the last usable copy of the changes.
**Cost.** Both numbers must be measured in a drill, not assumed.
**Next.** Test the copies against them.

### Step 2 · Snapshots for the bulk

**Pressure.** 200 GB must come back from somewhere outside the live database, in 66.7 minutes.
**Block.** B-backup-restore: nightly snapshots, kept apart from the original and from the operators' usual account, give the bulk of the table quickly.
**Cost.** A snapshot is up to 24 hours old; alone it misses the recovery point by 8.6 million changes.
**Next.** The changes since the snapshot must be kept too.

### Step 3 · Keep every change

**Pressure.** The 15-minute point needs every change since the snapshot.
**Block.** B-append-only-log: the database's change log is archived continuously, in pieces of 5 minutes, so at most 5 minutes of changes wait unarchived, 100 × 300 = 30,000, inside the 90,000 allowed, and the restore is the snapshot plus a replay of the log.
**Cost.** Log storage for the retention period; a broken archive is found only by a restore drill.
**Next.** The replay must stop just before the delete, not after it.

### Step 4 · Restore to the second before

**Pressure.** Replaying to now replays the delete too.
**Block.** B-versioned-store: the restore reads the data as of a chosen moment, the last second before the delete, into a new table, which is compared and then put in place of the lost one.
**Cost.** About 95.5 minutes to restore, inside the 2 hours; writes made to other tables after the delete that refer to the lost rows must be checked.
**Next.** The command that deleted it must become hard to run.

### Step 5 · Nobody holds the power by default

**Pressure.** Every operator could drop a production table with one command.
**Block.** B-least-privilege: day-to-day roles cannot delete production tables at all; deletion needs a separate role taken for one hour, by two people, and every use is recorded; tables also carry deletion protection.
**Cost.** A slower path for a rare real deletion; the break-glass role itself must be tested.
**Next.** Protection set by hand can be removed by hand.

### Step 6 · Settings in reviewed files

**Pressure.** Deletion protection turned off once for a test stays off.
**Block.** B-infra-as-code: tables, their protection and their backup settings are defined in reviewed files; removing a table is a change to the file that someone else approves.
**Cost.** Hand changes during an incident must be written back into the files afterwards.
**Next.** Nothing more of our own: no Region failure, splitting or agreement is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| targets written down | B-recovery-objectives | the runbook |
| nightly copies kept apart | B-backup-restore | AWS Backup with a vault in another account |
| every change kept | B-append-only-log | RDS automated backups with transaction logs |
| restore to a chosen second | B-versioned-store | RDS point-in-time restore |
| deletion needs two people | B-least-privilege | IAM roles, deletion protection |
| settings reviewed | B-infra-as-code | CloudFormation |

Next time, if a table is lost, the team restores to the second before the loss into a new table in about 95.5 minutes, checks it and swaps it in, losing nothing written before that second.

## Alternatives not taken

- A live copy in another zone: fast to promote, but it deletes the table too, a moment later. It wins against hardware loss, not mistakes.
- Soft delete, marking rows instead of removing them: easy undo for rows, but a dropped table is not a row. It wins for records users delete themselves.

## The six lenses, one line each

- Operational excellence: a restore drill each quarter that times every step against the 2 hours.
- Security: deletion powers held by nobody by default, used only through a recorded two-person role.
- Reliability: copies outside the operators' reach survive the same mistake that hits the table.
- Performance efficiency: restore into a new table, so the live database keeps serving other tables.
- Cost optimization: keep the change log as long as a mistake may go unnoticed, not forever.
- Sustainability: snapshots store only what changed since the last one.

## Referee

Q01Units checks that an amount divided by a rate gives the time, which gives the 66.7 and 28.8 minutes. D04SameOrder checks that replaying the same operations in the same order rebuilds the same state, which is why snapshot plus log replay gives back the table. The restore speeds are proposed: sums.
