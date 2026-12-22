<!-- V1 · 2026-12-21 20:04 CST -->
# B-bulkhead · Bulkhead

Layer 6 · level 3 · lenses: rel · keep or derive: KEEP

## The pressure

A worker pool (layer 2) is shared by every kind of call. If one dependency slows from 10 ms to 2 s, the calls to it pile up and take every worker, and requests that never touch that dependency also wait. One slow part becomes a whole outage.

## The block

**Picture.** A ship divided into sealed compartments. A hole floods one compartment; the ship floats.

**Rule.** Give each dependency, or each class of caller, its own pool of size k_i, with the sum of k_i no more than the total. A slow dependency can hold at most k_i workers.

**Cost.** Idle workers in quiet pools while busy pools queue: less sharing means less peak capacity. More pools to size and watch.

**Breaks when.** Pools are sized from averages. A pool of 20 workers for a dependency that gets 200 calls a second can absorb latency up to 20 ÷ 200 = 0.1 s per call; at 2 s it needs 200 × 2 = 400 workers, so its callers queue, but the other pools keep running.

**Unlocks.** B-tenant-isolation.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Little's law (Q03) gives the workers a dependency holds: its rate times its latency. Capping a pool caps the damage one dependency can do, which is the containment that D01 asks for.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. The name comes from ships; we have not read a source on its use in software.

## On AWS

Pointers only: Lambda (reserved concurrency per function), SQS (a separate queue and consumer per kind of work), ECS (separate services per workload).

## In numbers

DR-006: 2,000 requests a second at 50 ms hold 2000 × 50 ÷ 1000 = 100 workers; that is the size of the compartment.

## Referee

Q03Little tests Little's law, which sizes each compartment.
