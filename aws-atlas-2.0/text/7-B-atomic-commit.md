<!-- V1 · 2026-12-21 20:06 CST -->
# B-atomic-commit · Atomic commit across stores

Layer 7 · level 4 · lenses: rel · keep or derive: KEEP

## The pressure

Splitting data (layer 4) puts the two sides of one change on different machines: a debit on one partition, a credit on another. If one applies and the other fails, money appears or vanishes, and a timeout cannot say which side ran (D02).

## The block

**Picture.** A wedding: the officiant asks each party in turn and pronounces them married only after every yes. One no, or silence, and nobody is married.

**Rule.**
- phase 1, prepare: each participant locks, checks, and votes yes or no
- phase 2, commit if all voted yes, else abort; the decision is written before it is sent
- a participant that voted yes waits for the decision, whatever happens

**Cost.** Locks held across a network round trip, and success needs every participant: with 5 parts at 99.9 percent, a commit can complete only 0.999^5 = 99.5 percent of the time.

**Breaks when.** The coordinator dies after the votes and before the decision reaches everyone. Participants that voted yes are blocked, holding locks, until it returns.

**Unlocks.** B-saga is the alternative when the steps are long or cross services.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Silence is ambiguous (D02), so a participant that voted yes may not guess; same order gives same state only if all apply (D04). Parts in series multiply (Q05).

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. The papers on commit protocols are with reading job S6.

## On AWS

Pointers only: DynamoDB transactions (all-or-nothing over several items), RDS and Aurora (transactions inside one database).

## In numbers

DR-007: three parts at 99.9 percent in series give 100 × 0.999^3 = 99.7003 percent; five give 99.5.

## Referee

Q05Q06Availability tests the series rule that bounds how often a commit can finish.
