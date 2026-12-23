<!-- V7 · 2026-12-23 08:03 CST -->
# B-recovery-ladder · The recovery ladder

Layer 6 · level 6 · lenses: rel, cost · keep or derive: KEEP

## The pressure

With the objectives written down, the question is how much to spend. There is no single answer, but there are four standard ones, each dearer than the last and each recovering faster. The skill is picking the cheapest rung that still meets both numbers, and being honest about the time it really takes.

## The block

**Picture.** One tyre fix per rung: a repair shop's phone number; a spare in the boot; a spare already mounted and flat; a second set of wheels turning with the first.

**Rule.**
- rung 1, backup and restore: copies of the data elsewhere and nothing running; recovery is a rebuild plus a restore, hours (6.9 hours for 5 TB, B-backup-restore); cost is storage only
- rung 2, pilot light: the data is replicated live and the application stays off or tiny; start it on demand, tens of minutes; cost is the data store running
- rung 3, warm standby: a scaled-down copy of the whole service already running; scale it up, minutes; cost is a fraction of the full one
- rung 4, both sites live: traffic is already shared (B-global-routing); recovery is a reroute, seconds to minutes; cost is about double
- choose the cheapest rung whose measured recovery fits the RTO and whose copy gap fits the RPO: a target of 30 minutes rules out rung 1 at once

**Cost.** Relative to one site, with invented ratios for illustration: 1.05, 1.2, 1.5 and 2.0 for the four rungs. What you save by choosing a lower rung is paid back in the length of every outage.

**Breaks when.** The rung is picked from the table and never run: real recovery turns out longer (B-game-day). Or recovery depends on something in the failed place, such as a tool, a key or a runbook stored there (B-static-stability).

**Unlocks.** B-multi-region and B-game-day.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Recovery time falls as spending rises, in steps rather than smoothly, and the two objectives say where to stop climbing. Money buys time on the first rung and readiness on the last.

**Fact** (AWS, dated). F438: AWS's disaster recovery paper describes four strategies. Backup and restore holds backups and rebuilds infrastructure after the event. Pilot light replicates data continuously and has core infrastructure in place, but application servers are off until failover. Warm standby runs a scaled-down working copy that takes reduced traffic at once and is then scaled up. Multi-site active/active serves traffic from several Regions, so there is no failover step. For the loss of one data center, backup and restore may be enough; for a Region, consider the other three. F439: The same paper says that for the strongest resilience a failover should use only data plane operations, because data planes usually carry higher availability goals than control planes. It counts Route 53 health checks and Application Recovery Controller routing controls as data plane, and changing weighted routing, Global Accelerator traffic dials, Auto Scaling or restoring from AWS Backup as control plane. It stresses regular tests of the recovery plan, backups included.

**Story** `[label: documented]` `[src: src-aws-dr-options]`. AWS's disaster recovery paper lays out these four strategies and says to choose by the recovery objectives: losing one data center may need only backup and restore, losing a Region calls for one of the other three (F438). It adds that rebuilding must be quick, so deploy with infrastructure as code (F497), and that failover itself should use only data plane actions (F439).

## On AWS

Pointers only: AWS Elastic Disaster Recovery (continuous copying of servers to a recovery site) and Amazon Route 53 (to move traffic). Look up the recovery time each documents, and compare it with your own measurement.

## In numbers

DR-147: restore time = 5 TB ÷ 200 MB/s = 25,000 s = 6.9 h, which misses a 30 minute target, so rung 1 is out.

More drills: DR-096.

## Referee

BkRecoveryLadder checks the pick over 45 target pairs: 30 minutes rules out rung 1; a 6 minute standby misses a 5 minute goal.
