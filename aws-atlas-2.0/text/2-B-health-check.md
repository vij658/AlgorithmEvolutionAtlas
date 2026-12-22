<!-- V1 · 2026-12-21 20:01 CST -->
# B-health-check · Health check

Layer 2 · level 3 · lenses: rel, ops · keep or derive: KEEP

## The pressure

Fourteen machines each take about 496 requests a second. One of them hangs. The balancer does not know, so it keeps sending that machine its share, and every one of those requests fails. Something has to decide which machines should get traffic, and nothing tells us for sure.

## The block

**Picture.** The doorman knocks on each desk every few seconds. A desk that does not answer three knocks in a row is skipped until it answers again.

**Rule.**
- time to notice ≈ check interval × failures in a row before removal
- requests lost while noticing ≈ rate per machine × time to notice

**Cost.** Checks are traffic of their own. A strict check removes healthy machines on a slow moment; a loose one keeps sick machines for longer. A check that only asks whether the process is alive misses a machine that is alive and wrong.

**Breaks when.** The check tests something the real requests do not need, or misses something they do. A deep check that calls the database can mark every machine sick at once when the database slows, and then the balancer has nowhere to send anything.

**Unlocks.** B-multi-az-service and B-global-routing.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Silence is ambiguous: a machine that does not answer may be dead, slow or cut off, so removal is always a guess. Checking every 10 seconds and removing after 3 misses means up to 30 seconds of traffic to a dead machine; at 496 requests a second that is about 14,880 failed requests.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: ELB health checks (decide which targets behind a balancer get traffic), Route 53 health checks (decide which addresses a name returns).

## In numbers

proposed: lost = per_machine*interval*misses with per_machine=496.03, interval=10, misses=3 gives about 14,881 requests sent to a dead machine before it is removed.

## Referee

none: cited
