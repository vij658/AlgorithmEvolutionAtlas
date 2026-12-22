<!-- V1 · 2026-12-21 20:08 CST -->
# B-safe-deploy · Safe deployment

Layer 8 · level 6 · lenses: ops, rel · keep or derive: KEEP

## The pressure

Most outages start with a change. A bad release pushed to the whole fleet at once fails every request until someone notices: ten minutes of that is 10 ÷ 43.2 = 23 percent of a month's budget at 99.9 percent. The fleet is already spread over zones; the release should be too.

## The block

**Picture.** A new recipe tried on one table, then one room, then the whole restaurant, with the old recipe kept ready.

**Rule.**
- deploy in waves: one host, then one zone, then the rest, with a wait between waves
- watch the three signals and roll back automatically when they cross a line
- keep each release backward compatible: the old version must read what the new one writes, so rollback is safe

**Cost.** Slower releases, more versions running at once, and format changes split into two deployments.

**Breaks when.** The new version writes data the old one cannot read. Rolling back then breaks the hosts that roll back. And a first wave of 1 percent for 10 minutes spends only 0.01 × 10 = 0.1 of a minute of full outage, but only if the alarm watches that wave.

**Unlocks.** B-game-day.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Exposure is the share of traffic hit times the time until rollback; waves cut the share, alarms cut the time. Copies in several zones (B-multi-az-service) give natural waves.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: CodeDeploy (rolling and canary deployments with automatic rollback), CloudFormation (stack updates with rollback), AWS AppConfig (staged configuration changes).

## In numbers

proposed: wave = 0.01, minutes = 10; wave × minutes = 0.1 minutes of full-outage exposure, against 10 for a deploy to everyone.

## Referee

none: cited. No class tests the exposure rule yet.
