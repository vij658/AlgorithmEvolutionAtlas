<!-- V1 · 2026-12-21 20:07 CST -->
# B-global-routing · Routing users to a Region

Layer 7 · level 4 · lenses: perf, rel · keep or derive: KEEP

## The pressure

A service in one Region is far from most of the world. A user 12,000 km away pays at least 12,000 ÷ 100 = 120 ms for every round trip before any work is done, and a page that needs five round trips feels slow however fast the servers are. And if that one Region fails, everyone fails together.

## The block

**Picture.** A sign at every motorway junction pointing each driver to the nearest open service station, and turning when one closes.

**Rule.**
- answer each user's lookup with the healthy Region that is nearest, or has the lowest measured latency
- remove a Region from answers when its health checks fail
- a move takes at least as long as the cached answer lives (the DNS TTL), unless routing happens at the network edge

**Cost.** Every Region must hold or reach the user's data, and health checks must be good enough to trust with all traffic.

**Breaks when.** Caching outlives the failure. With a TTL of 300 s, resolvers that obey it keep sending users to the failed Region for up to 5 minutes, and some resolvers keep answers longer.

**Unlocks.** B-multi-region.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Distance sets a floor on latency (Q02); a name lookup is a cached answer (layer 2, B-dns) whose age decides how fast users move.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: Route 53 (latency, geolocation and failover routing with health checks), Global Accelerator (fixed addresses that steer traffic at the edge), CloudFront (edge locations in front of a Region).

## In numbers

DR-004: a round trip over 4,000 km takes at least 4000 ÷ 100 = 40 ms; at 12,000 km it is 120 ms.

## Referee

none: cited. No class in referee/ tests Q02 yet.
