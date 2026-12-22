<!-- V1 · 2026-12-21 20:04 CST -->
# B-circuit-breaker · Circuit breaker

Layer 6 · level 2 · lenses: rel · keep or derive: DERIVE

## The pressure

Timeouts and retries treat each call alone. When a dependency is down for minutes, a service doing 2,000 calls a second that each wait 0.5 s for a timeout keeps 2,000 × 0.5 = 1,000 calls in flight, all doomed. It spends its workers and the dependency's recovery on work that cannot succeed.

## The block

**Picture.** A fuse in the wall. After too many failures it trips and calls fail at once without leaving the building. After a pause it lets one call through to test the line.

**Rule.** Closed while the recent error rate is below a threshold; open (fail fast) when it is above; half-open after a pause, letting a few test calls decide whether to close again.

**Cost.** A new mode that is rarely exercised and therefore hard to test; while open, some calls that would have worked are refused. DERIVE: it is a timeout plus a counter plus a timer, and can be rebuilt from those.

**Breaks when.** The threshold is per host while failures are partial. If 1 of 10 dependency hosts fails, each caller sees about 10 percent errors; a breaker set to open at 50 percent never trips, and one set at 5 percent cuts off the 90 percent that work.

**Unlocks.** B-bulkhead; placed: DS-054.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). At scale some part is always failing (D01); a caller that keeps sending to it pays a timeout each time. Failing fast trades a little availability for a lot of capacity.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a source on the pattern's origin.

## On AWS

Pointers only: there is no managed breaker; it lives in the calling code or a library, with CloudWatch metrics showing when it opens.

## In numbers

proposed: rate = 2000, timeout = 0.5; rate × timeout = 1000 doomed calls in flight while the dependency is down.

## Referee

none: cited. No class in referee/ tests a breaker yet.
