<!-- V5 · 2026-12-22 18:14 CST -->
# B-recovery-objectives · Recovery time and recovery point

Layer 6 · level 1 · lenses: rel · keep or derive: KEEP

## The pressure

"Be reliable" is not a requirement; nobody can build to it or test it. At scale something is always broken (D01), so recovery is a routine, and routines have numbers. Two of them decide most of the design and most of the bill: how long you may be down, and how much recent data you may lose.

## The block

**Picture.** An insurance policy. You choose what is covered and how long you can wait for the payout, and a shorter wait costs a higher premium.

**Rule.**
- RTO, the recovery time objective: the longest you may be down after a failure
- RPO, the recovery point objective: the most recent data you may lose, which equals the gap since the last usable copy (the backup interval, or the replication lag)
- an availability target gives a downtime allowance (Q05): 99.9 percent allows (1 − 0.999) × 525,600 = 525.6 minutes a year, 99.95 percent allows 262.8 minutes (DR-009), 99.99 percent allows 52.6
- set them for each system or part, not once for everything; a pair of small numbers selects a dearer rung of B-recovery-ladder

**Cost.** Each step down in RTO or RPO multiplies the cost, so a number set tighter than the business needs pays for a protection nobody uses. Pushing the numbers up is the cheapest saving, and the one that needs somebody with authority to sign it.

**Breaks when.** The numbers are wishes. An RTO of 1 hour that has never been measured, against a restore that takes 6.9 hours, protects nothing. Or the numbers are set for one part, but recovery of a chain adds up: restore the data, start the application, warm the caches, move traffic.

**Unlocks.** B-recovery-ladder.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A requirement that cannot be measured cannot be met. Two numbers, a time and an age of data, turn a feeling about safety into a price.

**Fact** (AWS, dated). F734: RDS fails a Multi-AZ instance over to its standby on its own when the primary host is unhealthy or unreachable, its storage fails, it is patched offline, or it is busy and unresponsive. Failover repoints the instance DNS record to the standby; the guide says it typically takes 60 to 120 seconds, longer with large transactions, and clients must reconnect. It advises a Java DNS cache of at most 60 seconds.

**Story** `[label: documented]` `[src: src-aws-dr-bcp]`. The AWS disaster recovery paper defines both numbers and says the business decides the largest values it will accept: the recovery time objective is the longest acceptable outage, the recovery point objective the longest acceptable gap since the last copy (F980). It grounds them in a business impact analysis, where an outage can cost more on some days than others, such as just before payday, and says not to build a recovery that costs more than the loss it prevents unless a rule requires it (F981).

## On AWS

Pointers only: the Reliability pillar of the Well-Architected Framework (F009 lists the six pillars) is where AWS frames recovery targets; read it for the questions to ask, not for numbers.

## In numbers

DR-009: downtime a year at 99.95 percent = (1 − 0.9995) × 365 × 24 × 60 = 262.8 minutes.

## Referee

BkRecoveryObjectives: 99.99 percent allows 52.56 minutes (the page rounds to 52.6); one 25,000 s restore breaks 99.95 percent and fits 99.9 once; a copy every four hours breaks a one-hour recovery point at 3 loss times in 4; in an invented four-step recovery the chain totals 27,100 s, not the restore's 25,000. Q05Q06Availability checks the availability arithmetic that gives the downtime allowance. D01Failures weights every failure pattern of small fleets exactly and simulates a fleet of 1000, to show that some machine failing is the normal case (D01).
