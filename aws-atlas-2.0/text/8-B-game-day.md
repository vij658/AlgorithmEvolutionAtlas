<!-- V1 · 2026-12-21 20:08 CST -->
# B-game-day · Game day

Layer 8 · level 7 · lenses: ops, rel · keep or derive: KEEP

## The pressure

The recovery ladder, the second Region, the alarms and the rollbacks are all plans, and a plan never run is a guess. A fleet of 2,000 machines that each fail 4 percent of the time a year loses one about every 4.6 days, so recovery will be tested whether or not anyone chose to test it.

## The block

**Picture.** A fire drill: the alarm rings on a planned day, everyone walks out, and someone times it and writes down which door was locked.

**Rule.**
- state what should happen (a hypothesis) before breaking anything
- inject one failure on a plan, with a stop button and a limit on how much can be hurt
- measure recovery against the objectives, fix what failed, and repeat on a schedule

**Cost.** Planned risk to production, time from several teams, and real fixes that the drill uncovers.

**Breaks when.** The drill avoids the real path. If failover is practised only in a test account, the production runbook, its permissions and its alarms remain untested, and the first real run is during an outage.

**Unlocks.** none placed yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). At scale failure is certain (D01), so the choice is between finding the weak step on a planned day and finding it during an incident. Every untested step in a recovery is a part in series (Q05).

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: AWS Fault Injection Service (planned experiments with stop conditions), AWS Resilience Hub (checks a workload against its objectives), CloudWatch (watches the drill).

## In numbers

DR-014: 2,000 machines at 4 percent a year fail every 365 ÷ (2000 × 0.04) = 4.56 days on average.

## Referee

Q05Q06Availability tests the series rule that makes each untested step count.
