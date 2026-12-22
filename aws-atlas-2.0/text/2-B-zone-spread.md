<!-- V4 · 2026-12-21 22:09 CST -->
# B-zone-spread · Spreading a fleet over zones

Layer 2 · level 4 · lenses: rel · keep or derive: KEEP

## The pressure

A fleet of nine machines in one zone has the availability of that zone: when the zone has a bad hour, the whole service does. Zones are built so that they fail separately (M01), so the same nine machines placed three to a zone survive the loss of any one zone, as long as the other two can carry the traffic.

## The block

**Picture.** Three bridges over a river on three separate foundations. A flood that closes one leaves the other two open, but they must be wide enough for all the traffic.

**Rule.**
- the balancer has a node in every zone, and the machines are spread over the zones in equal numbers: 9 machines over 3 zones is 3 each
- when a zone is lost, 6 of 9 machines are left, 67 percent of the capacity, so the fleet must run at no more than 67 percent in ordinary times for the other two to cope (B-static-stability)
- an uneven spread is worse: with 5, 2 and 2, losing the big zone leaves 4 of 9, 44 percent
- the zones fail independently only for faults of the place, not for faults of your own code or settings that reach all of them at once (Q06)

**Cost.** More machines than one zone would need, and traffic between zones, which is billed (M06). The balancer must choose between keeping traffic in its own zone, which is cheaper, and spreading it evenly, which is steadier.

**Breaks when.** The fleet is spread and the store behind it is not: one single-zone database turns the whole service back into one zone (B-multi-az-service). Or a balancer node keeps sending to a zone in which no machine is healthy.

**Unlocks.** B-multi-az-service.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Parallel copies multiply unavailability only when they fail for different reasons (Q06). A zone is the unit within which reasons are shared, so the copies must be put in different units.

**Fact** (AWS, dated). F001: an Availability Zone is one or more data centres with independent power, networking and connectivity inside a Region, placed up to about 100 km apart so that one flood or power loss does not reach another zone. F410: The Builders' Library article on correlated failures says redundancy only pays when failures are independent. Its example gives one server a 0.01 percent chance of failing on a day and two independent servers a 0.000001 percent chance of both failing that day; a shared cause erodes that benefit. F411: The correlated-failures article names these sources of correlation: shared power, network and cooling; common dependencies such as DNS; operator actions and tools that touch many servers; hardware from one defective batch or of one age; identical software on every server; and clients that change behaviour together.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: Application Load Balancer (nodes in each zone) and EC2 Auto Scaling (spreads machines over the zones you give it). Look up how each treats a zone that loses its machines.

## In numbers

DR-112: capacity after losing one of three zones = 6 ÷ 9 = 67 percent. DR-113: with a spread of 5, 2, 2 it is 4 ÷ 9 = 44 percent.

## Referee

Q05Q06Availability checks the parallel rule that makes a second zone worth having.
