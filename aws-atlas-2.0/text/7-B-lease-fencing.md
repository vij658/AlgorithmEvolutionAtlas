<!-- V1 · 2026-12-21 20:06 CST -->
# B-lease-fencing · Lease and fencing token

Layer 7 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

An election picks one leader, but the old leader does not know it lost. A process paused for 15 seconds by a long garbage collection wakes up still believing it leads, and writes. If its lease was 10 seconds, a new leader has been acting for 5 of them.

## The block

**Picture.** A parking ticket with an end time and a serial number. The guard at the gate checks the number, not the driver's belief.

**Rule.**
- a leader acts only while its lease is unexpired by its own clock, minus a margin for drift
- every grant carries a token that only grows: t1 < t2 < t3
- storage remembers the highest token it has seen and refuses any write with a lower one

**Cost.** A short lease means frequent renewals and false losses; a long lease means a slow takeover after a real failure.

**Breaks when.** Storage cannot check the token. A pause of 15 s against a lease of 10 s leaves 15 − 10 = 5 s in which two leaders write unless the store compares tokens.

**Unlocks.** B-replicated-log.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Clocks drift and cannot order events across machines (D03), so a lease alone is a hope. A number that only grows can order them, and the store is the one place every writer must pass.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: DynamoDB (a condition on a version attribute acts as a fencing check), S3 (conditional writes on an object version).

## In numbers

proposed: pause = 15, lease = 10; pause − lease = 5 s with two leaders if nothing fences.

## Referee

none: cited. No class in referee/ tests D03 or fencing yet.
