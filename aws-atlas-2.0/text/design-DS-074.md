<!-- V3 · 2026-12-23 08:52 CST -->
# DS-074 · Losing a whole Region for a ledger

## The ask

A ledger runs in one Region and must recover in another within 1 hour, losing at most 5 minutes of entries. Design the copying, the switch over and the switch back. The figures are invented and each is worked out.

- 500 ledger entries a second: 5 minutes of loss is at most 500 × 300 = 150,000 entries.
- A nightly copy would risk 500 × 86,400 = 43,200,000 entries, far past the limit.
- 2 TB of ledger restored at 100 MB a second takes 2,000,000 MB / 100 / 3,600 = 5.6 hours, past the hour.
- Recovery time 1 hour, recovery point 5 minutes, and never two Regions writing the same ledger.

proposed: entries at risk = 500 × 300 = 150000; restore hours = 2000000 / 100 / 3600 = 5.6.

## Version 1: one machine

The ledger runs on a database in one Region with nightly backups in the same Region. When the Region is lost, so are the backups, and even a copy elsewhere would take 5.6 hours to restore and lose a day. Both targets fail.

## Then, one pressure at a time

### Step 1 · Write the targets down

**Pressure.** "Recover quickly" cannot be tested; 1 hour and 150,000 entries can.
**Block.** B-recovery-objectives: recovery time is the longest the ledger may be down, 1 hour; recovery point is the gap since the last usable copy, at most 300 seconds.
**Cost.** The targets now decide the design, and they must be measured, not assumed.
**Next.** Test the cheapest answer against them.

### Step 2 · Backups alone do not reach

**Pressure.** A nightly backup loses up to 43,200,000 entries and takes 5.6 hours to restore.
**Block.** B-backup-restore: keep backups, in another account and Region, as the defence against a mistaken delete; but they set neither the hour nor the five minutes.
**Cost.** Storage for the copies, and a restore that must still be tried now and then.
**Next.** Something must be copied live and something must already be running.

### Step 3 · Choose the rung

**Pressure.** The ladder runs from backups, hours, to both Regions live, seconds; 1 hour and 5 minutes sit in the middle.
**Block.** B-recovery-ladder: pilot light, with the data copied live and the application kept small in the second Region, ready to grow.
**Cost.** A database copy running all the time in the second Region, and a step to grow the application when needed.
**Next.** The copy must stay under 5 minutes behind.

### Step 4 · Ship the entries in order

**Pressure.** The second Region must hold every entry older than 5 minutes, in the same order.
**Block.** B-append-only-log: ledger entries already form a log with positions; the copy applies them in order and reports its position, so the lag is a number: newest position minus copied position.
**Cost.** The copy lags without waiting; alarm when the lag passes 60 seconds, which is 500 × 60 = 30,000 entries, well before 300 seconds, 150,000 entries.
**Next.** When the home Region goes, the copy must become the ledger.

### Step 5 · Switch over, once

**Pressure.** A ledger written in two Regions at once has two histories; a split here is worse than an hour down.
**Block.** B-multi-region: a person decides the switch, then the copy is promoted and the application in the second Region grows; the old Region is marked so it refuses writes if it returns.
**Cost.** The decision takes minutes of the hour. Up to 150,000 entries written in the lost Region may be missing; they are kept aside and reconciled, never dropped silently.
**Next.** Customers must reach the new Region.

### Step 6 · Send users to the live Region

**Pressure.** Clients still resolve the old Region's name.
**Block.** B-global-routing: the ledger's name points to the healthy Region; after the switch the record moves, and clients follow within its time to live.
**Cost.** An automatic switch on a failed health check could split the ledger, so routing follows the decision of Step 5, not the other way round.
**Next.** All of this must actually fit inside the hour.

### Step 7 · Rehearse, and switch back the same way

**Pressure.** A plan never run takes longer than written.
**Block.** B-game-day: twice a year, run the switch to the second Region and back in a copy of production and time every step against an invented budget: decide 15 + promote the copy 10 + grow the application 20 + move the name 2 + check the ledger 10 = 57 minutes, 3 inside the hour. The switch back is a planned move: copy the new entries back, stop writes, wait for zero lag, switch.
**Cost.** A planned stop of a minute or two for the switch back, at a quiet hour.
**Next.** Nothing more of our own: the database supplies the agreement inside each Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| targets written and measured | B-recovery-objectives | the runbook |
| copies against deletion | B-backup-restore | AWS Backup to another account and Region |
| data live in the second Region | B-recovery-ladder, B-append-only-log | Aurora Global Database |
| one Region writes at a time | B-multi-region | a promoted secondary Region |
| users follow the switch | B-global-routing | Route 53 |
| the plan proven | B-game-day | AWS Fault Injection Service |

When the home Region is lost, the team decides within 15 minutes, promotes the copy and grows the application, and the ledger is back in about 57 minutes by that budget, inside the hour, with about a minute of entries to reconcile if the lag alarm has been heeded (500 × 60 = 30,000), and never more than the 150,000 of the 5-minute target.

## Alternatives not taken

- Both Regions live, each writing: no switch needed, but two histories of one ledger must be merged. It wins only for data that can be merged, which money is not.
- Backups only: cheapest, but 5.6 hours and a day of entries. It wins for data that can wait a day.

## The six lenses, one line each

- Operational excellence: a runbook with timed steps and one named person who decides the switch.
- Security: keys and roles exist in both Regions; the backup account is separate from production.
- Reliability: lag alarm at 60 seconds, rehearsals twice a year.
- Performance efficiency: the second Region runs small until needed.
- Cost optimization: pilot light costs a database copy, not a full second fleet.
- Sustainability: no idle full-size fleet in the second Region.

## Referee

D06Partition runs a two-copy register on a network that drops messages and checks that no policy is both fresh and available on both sides during a partition, which is why the switch is decided by a person and the old Region refuses writes. Q01Units checks that amount divided by rate gives the time, which gives the 5.6-hour restore. The lag limits are proposed: sums.
