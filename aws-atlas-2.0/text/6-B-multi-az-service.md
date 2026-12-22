<!-- V1 · 2026-12-21 20:05 CST -->
# B-multi-az-service · Multi-zone service

Layer 6 · level 5 · lenses: rel · keep or derive: KEEP

## The pressure

A fleet spread over zones (layer 2) still fails if one layer of it lives in one place: a single database, a single cache node, one NAT path. A part that exists once, in one zone at 99.9 percent, may be down 0.001 × 525,600 = 525.6 minutes a year, and the whole service goes down with it.

## The block

**Picture.** Two or three copies of every layer, one per zone, with a health check in front of each and a balancer that stops sending to a zone that fails its checks.

**Rule.**
- two independent zones: availability = 1 − (1 − a)^2
- any part still single sits in series: whole = zones × single part
- to lose one of z zones and still serve peak, each zone holds peak ÷ (z − 1)

**Cost.** Two or three times the copies, traffic between zones, and replication for every store.

**Breaks when.** One part is not copied, or the copies share fate. Two zones at 99.9 give 99.9999 percent, but a single 99.9 percent database behind them gives 0.999999 × 0.999 = 99.899 percent, worse than one zone alone.

**Unlocks.** B-static-stability, B-recovery-ladder, B-safe-deploy.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Parallel copies multiply unavailability only if they fail independently (Q06); anything they share is a series part (Q05).

**Fact** (AWS, dated). An Availability Zone is one or more data centres with their own power, networking and connectivity, set apart from the others in its Region so that they do not share failures such as a power loss or flood, F001, as of 2026-12-15. AWS says it runs over 100 Availability Zones, F013, as of 2026-12-15.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: ALB (cross-zone balancing and health checks), RDS Multi-AZ (a standby copy in another zone), Aurora (storage copied across zones), EC2 Auto Scaling (spreads instances across chosen zones).

## In numbers

DR-008: two independent zones at 99.9 percent: 100 × (1 − (1 − 0.999)^2) = 99.9999 percent.

## Referee

Q05Q06Availability tests the series and parallel rules used above.
