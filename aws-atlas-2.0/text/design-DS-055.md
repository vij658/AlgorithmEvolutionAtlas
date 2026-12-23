<!-- V2 · 2026-12-23 08:52 CST -->
# DS-055 · Region failure drill

## The ask

A payments service runs in one Region with a standby in a second. Its owners say it can survive the loss of the whole first Region in 30 minutes. Plan and run a rehearsal that proves or disproves it, safely, and fix what it finds. The figures are invented and each is worked out.

- The service must be back within 30 minutes (recovery time) and may lose at most one minute of writes (recovery point).
- It takes 500 writes a second, copied to the second Region with about 1 s of lag: 500 × 1 = 500 writes at risk.
- At the peak it needs 40 machines; the standby Region runs 40 × 0.25 = 10.
- The drill may not harm real payments; anyone watching may stop it.

DR-165 is the same sum as step 4: 5 + 10 + 25 + 7 − 30 = 17 minutes over target.

## Version 1: one machine

The recovery plan is a page in a wiki that says "fail over to the second Region". It has never been run. What breaks first is belief: a recovery time that has never been measured protects nothing, and the steps it skips, such as who decides and where the dashboards live, are found on the worst day instead of a planned one.

## Then, one pressure at a time

### Step 1 · Numbers the drill can fail

**Pressure.** "Survives a Region loss" cannot be passed or failed; a drill needs a number to beat.
**Block.** B-recovery-objectives: back within 30 minutes, no more than one minute of writes lost, and recovery counted from the first failed payment to the first good one in the other Region, including detection, decision and checks.
**Cost.** Someone with authority must sign the numbers, and a tighter pair costs more at every later step.
**Next.** The numbers decide what the standby must already be.

### Step 2 · A rung that can meet them

**Pressure.** Restoring from backup takes hours: a database of 5 TB (an invented size) at 200 MB a second takes 5,000,000 / 200 / 3,600 = 6.9 hours (DR-147), far over 30 minutes; the standby must already hold the data.
**Block.** B-recovery-ladder: warm standby, rung 3, at an invented 1.5 times the cost of one site. B-multi-region: the data is copied without waiting, so the 1 s lag puts 500 writes at risk, inside the one-minute point.
**Cost.** The standby runs every day, and 10 machines must become 40 when it is needed.
**Next.** The drill must be able to see every step from outside the Region it removes.

### Step 3 · Signals that survive the Region

**Pressure.** The dashboards and logs live in the first Region; on the day it disappears, so does the view of the recovery.
**Block.** B-three-signals: metrics and logs from both Regions are copied to the standby Region, and a timer for each step (detect, decide, restore, verify) is written as the drill runs.
**Cost.** A second copy of the signals and their bill.
**Next.** Everything is in place to run it.

### Step 4 · Run the drill

**Pressure.** Nobody knows whether 30 minutes is true.
**Block.** B-game-day: write the hypothesis (payments resume within 30 minutes, under one minute of writes lost), start in a test copy, then in production at a quiet hour by cutting the first Region off from users rather than destroying anything, with an abort rule anyone may call. Measured: detect 5 + decide 10 + restore 25 + verify 7 = 47 minutes, 17 over target. The restore was the standby growing from 10 to 40 machines.
**Cost.** A team's evening, and a real if small risk to real payments, held by the abort rule.
**Next.** Fix the biggest step first.

### Step 5 · No growing during the outage

**Pressure.** 25 minutes went to starting 30 machines through the second Region's control plane, and a quota there almost stopped it.
**Block.** B-static-stability: the standby runs the full 40 machines every day, so failover asks for nothing new and needs no quota raised during the outage (F006). The restore step falls to about 2 minutes, promoting the copied database.
**Cost.** The standby now costs about as much as the primary: rung 3 becomes close to rung 4, an invented 2.0 times one site.
**Next.** Ten minutes still go to people deciding to move the users.

### Step 6 · Let health move the users

**Pressure.** A person spent 10 minutes deciding, then changed the routing by hand.
**Block.** B-global-routing: health checks drop the failed Region after 3 × 10 = 30 s, and a 60 s answer lifetime moves users in about 90 s. A person now confirms only the database promotion. The 5 minutes to detect stay, because a person must still be alerted and see that the whole Region is gone, and the 7 to verify stay, because the payment path is still checked by hand. Run again: 5 + 1.5 + 2 + 7 = 15.5 minutes, inside 30.
**Cost.** A health check that tests the wrong thing could move users on a false alarm; it must test the payment path, not a dependency both Regions share.
**Next.** Nothing more for this ask; repeat the drill each quarter, because the system will have changed.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| numbers to pass or fail | B-recovery-objectives | the service's own runbook |
| data and machines already in the second Region | B-recovery-ladder, B-multi-region, B-static-stability | Aurora Global Database, EC2 Auto Scaling |
| signals that survive the Region | B-three-signals | CloudWatch cross-Region dashboards |
| a safe rehearsal with an abort rule | B-game-day | AWS Fault Injection Service |
| users moved by health, not by a person | B-global-routing | Route 53 health checks and failover routing |

On a real Region loss the second run predicts about 15.5 minutes and about 500 lost writes. The largest step left is verification, 7 minutes, which the next drill can target.

## Alternatives not taken

- A tabletop exercise only: cheap and safe, but it finds none of the 25 minutes of scaling. It wins as the first rehearsal of a new team.
- Destroy real resources in production: the most honest test, but an outage if the hypothesis is wrong. It wins only after several clean partial drills.
- Both Regions live all the time: no failover at all, but conflicting writes must be resolved. It wins when a 15-minute gap is too long.

## The six lenses, one line each

- Operational excellence: the drill is a scheduled event with a written hypothesis and a timed record.
- Security: the second Region has the same roles and keys, checked in the drill, not assumed.
- Reliability: the measured time went from 47 to 15.5 minutes.
- Performance efficiency: the standby takes the full peak with no scaling.
- Cost optimization: full standby doubles the bill; the 30-minute target is what pays for it.
- Sustainability: the standby can serve read-only traffic instead of idling.

## Referee

D06Partition runs every read and write policy on a register split by a partition and shows that a cut-off side must either refuse or answer from a view that may be stale; the promoted standby is that side, which is why a person confirms the promotion. D01Failures checks how often independent parts fail. The drill timings are invented, and every sum here is proposed: sums.
