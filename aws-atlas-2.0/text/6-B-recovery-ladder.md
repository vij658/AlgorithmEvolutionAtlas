<!-- V1 · 2026-12-21 20:05 CST -->
# B-recovery-ladder · Recovery ladder

Layer 6 · level 6 · lenses: rel, cost · keep or derive: KEEP

## The pressure

Recovery objectives say how fast and with how little loss; backups and multi-zone services are the tools. A Region-wide failure defeats every zone at once, and a restore that takes hours cannot meet a one-hour RTO. The choice is how much to keep running elsewhere.

## The block

**Picture.** A ladder with four rungs: backups only; a small core always running elsewhere (pilot light); a smaller full copy (warm standby); a full second site taking traffic (active-active). Each rung up recovers faster and costs more.

**Rule.**
- choose the lowest rung whose recovery time fits the RTO
- RPO is set by how data reaches the other site: periodic copies, or continuous replication
- a second site helps only if it fails independently of the first (Q06)

**Cost.** From storage alone on the lowest rung to roughly a second bill on the top one, plus the work of keeping the copy current and tested.

**Breaks when.** The failover depends on the failed place. If the runbook needs a console or control plane in the lost Region, or DNS changes that take longer than the RTO, the higher rung gives no benefit.

**Unlocks.** B-multi-region, B-game-day.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Two independent sites at 99.9 percent each give 99.9999 percent if switching is instant (Q06); slow switching adds its time to every incident.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read the source of the four rung names.

## On AWS

Pointers only: AWS Elastic Disaster Recovery (keeps servers replicated to another Region), Route 53 (moves users with health checks), AWS Backup (copies to another Region).

## In numbers

DR-008: two independent sites at 99.9 percent: 100 × (1 − (1 − 0.999)^2) = 99.9999 percent, if failover is instant.

## Referee

Q05Q06Availability tests the parallel rule behind the top rungs.
