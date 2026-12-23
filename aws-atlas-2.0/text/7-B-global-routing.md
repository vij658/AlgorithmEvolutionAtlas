<!-- V7 · 2026-12-23 14:39 CST -->
# B-global-routing · Routing users to a Region

Layer 7 · level 4 · lenses: perf, rel · keep or derive: DERIVE

## The pressure

A user 16,000 km from the only Region pays for the distance on every round trip: 2 × 16,000 ÷ 200,000 = 0.16 s, and a request that needs three round trips takes about half a second before any work is done. A second Region 1,000 km away costs 2 × 1,000 ÷ 200,000 = 0.01 s, 10 ms, per round trip. And when a Region fails, users must be moved, quickly.

## The block

**Picture.** A switchboard with a live list of which offices are open. It connects each caller to the nearest open one and reconnects them when one closes.

**Rule.**
- send each user to the nearest healthy Region, by measured latency or by location
- a health check decides what is healthy; fail it three times in a row, 10 s apart, and the Region is dropped 20 to 30 s after it fails, by when in the period it fails
- DNS answers are cached for their time to live (TTL), so users keep going to the old answer for up to the TTL after the answer changes: time to move is at most detection + TTL = 30 + 60 = 90 s, and 55 s on average
- a front door with fixed addresses, behind which the route changes, does not wait for caches: it moves in the detection time alone, 20 to 30 s

**Cost.** Health checks cost something, and the second Region must run. To take over from a failed one it must hold enough room: two Regions each at 60 percent of capacity face 120 percent when one fails, so each must stay at 50 percent or lower.

**Breaks when.** The health check tests the wrong thing: a port that is open while the application is broken says healthy, and a check on a shared dependency fails in every Region at once, so all are dropped. A flapping check also moves users back and forth.

**Unlocks.** B-multi-region.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Distance sets a floor on latency (Q02), and failover is a race between how fast you notice and how long old answers live in caches.

**Fact** (AWS, dated). F716: Route 53 offers these routing policies: simple for one resource, failover for active-passive, geolocation by where users are, geoproximity by where resources are with optional shifting, latency to the Region with the best latency, IP-based by the source address range, multivalue answer returning up to eight healthy records at random, weighted in set proportions, and AZ-affinity favouring the caller's own zone or Region.

**Story** `[label: documented]` `[src: src-route53-lbr-2012]`. On 21 March 2012 Jeff Barr announced latency based routing for Route 53: each user is answered with the Region of lowest network latency, using the same technology as CloudFront and a store of anonymous latency measurements taken across the internet (F884). The same post shows how to move gradually: a weighted record sends about 1 percent of queries to the latency rule and the share is raised over time. It mentions no health checks, only that records in other zones serve retrying clients (F885).

## On AWS

Pointers only: Amazon Route 53 (routing policies and health checks) and AWS Global Accelerator (fixed addresses that lead to healthy endpoints). Look up the failover time each one documents.

## In numbers

DR-155: time to move at worst = 3 checks × 10 s + a TTL of 60 s = 90 s; on average 25 + 30 = 55 s. DR-114: round trip = 2 × distance ÷ speed in fibre = 2 × 16,000 ÷ 200,000 = 0.16 s.

## Referee

BkGlobalRouting sweeps every millisecond of the check period and every age of a cached answer: a Region is dropped 20 s to just under 30 s after it fails; users behind DNS move 20 s to just under 90 s after it fails (mean 55 s), behind a front door in the detection time alone; two Regions must each stay at 50 percent or less.
