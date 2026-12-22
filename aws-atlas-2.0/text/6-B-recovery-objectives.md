<!-- V1 · 2026-12-21 20:05 CST -->
# B-recovery-objectives · Recovery time and recovery point

Layer 6 · level 1 · lenses: rel · keep or derive: KEEP

## The pressure

Every recovery choice costs money, and without a target there is no way to know when to stop spending. A service promised at 99.95 percent may be down 262.8 minutes a year; a single four-hour recovery spends 240 of them.

## The block

**Picture.** Two dials on a wall. One says how long the service may be down after a disaster (RTO). The other says how many minutes of recent writes it may lose (RPO).

**Rule.**
- yearly downtime budget = (1 − availability) × 525,600 minutes
- RTO must fit in what is left of that budget after normal failures
- RPO is set by how often data leaves the failure domain

**Cost.** Each halving of RTO or RPO moves the design up a rung of the recovery ladder, and each rung costs more to run.

**Breaks when.** The two numbers are chosen apart from the business. At 99.99 percent the yearly budget is about 52.6 minutes, so an RTO of one hour cannot be met even once.

**Unlocks.** B-recovery-ladder.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Parts in series multiply (Q05), and failure at scale is certain (D01), so the question is never whether recovery happens but how fast and with how much loss.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin of the two terms.

## On AWS

Pointers only: the AWS Resilience Hub (assesses a workload against chosen RTO and RPO), the reliability pillar of the Well-Architected Framework (where the terms are used).

## In numbers

DR-009: at 99.95 percent, (1 − 0.9995) × 365 × 24 × 60 = 262.8 minutes a year.

## Referee

Q05Q06Availability tests the series rule that sets the budget.
