<!-- V1 · 2026-12-21 20:01 CST -->
# B-load-balancer · Load balancer

Layer 2 · level 2 · lenses: perf, rel · keep or derive: KEEP

## The pressure

The sizing drill says the peak is 6,944 requests a second. One machine serves about 500. No single machine, however large, carries the peak, and the one machine we have is also the one thing whose loss takes everything down. Callers know one address; the work has to reach many machines.

## The block

**Picture.** A doorman at one entrance. Every caller walks to the same door; the doorman points each one to a free desk behind it. Callers never learn how many desks there are.

**Rule.**
- machines needed = ⌈peak rate ÷ rate per machine⌉
- each machine sees about peak rate ÷ machines, if the spreading is even

**Cost.** One more hop on every request, one more part to run, and a part that sits in series with everything behind it. So the balancer itself is several nodes, not one.

**Breaks when.** The spreading is uneven. If requests are routed by a hash of a key and one key carries a large share, one machine gets that share whatever the count. It also breaks when a machine is dead and the balancer keeps sending to it; that is the next block, the health check.

**Unlocks.** B-stateless-fleet and B-health-check.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Spreading turns one big rate into many small ones, but only work that can go to any machine spreads. A part every request passes through multiplies into the availability of the whole.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin for the load balancer, so we do not claim one.

## On AWS

Pointers only: ALB (spreads web requests and can route by path or host), NLB (spreads connections at the transport level).

## In numbers

proposed: machines = ceil(peak/per_machine) with peak=6944.444, per_machine=500 gives 14 machines, each seeing about 496 requests a second.

## Referee

Q05Q06Availability tests the series rule: a balancer every request passes through multiplies into the whole.
