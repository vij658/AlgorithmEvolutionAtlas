<!-- V1 · 2026-12-21 20:01 CST -->
# B-zone-spread · Spread over zones

Layer 2 · level 4 · lenses: rel · keep or derive: KEEP

## The pressure

The fleet of 14 interchangeable machines survives the loss of any one. But all 14 share one building, one power feed and one network. A flood or a bad power event takes all of them at once, and the independence the availability sums assumed is gone.

## The block

**Picture.** The same fleet split over three separate sites, each with its own power and network, behind one balancer. Losing a site loses a third of the machines, not all of them.

**Rule.**
- to carry the peak with one of z zones lost, each zone needs peak ÷ (z − 1)
- capacity bought = z ÷ (z − 1) times the peak: 1.5 times for three zones, 2 times for two

**Cost.** Extra machines that only matter on a bad day, traffic between zones, and data that must be copied across zones before it counts as safe.

**Breaks when.** A part is still shared: one database primary, one disk, one zone's balancer node, or a deploy that reaches every zone at once. Test it by turning one zone off in a drill; if anything stops, something was shared.

**Unlocks.** B-multi-az-service; DR-008 stands on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Parallel copies multiply their downtime only if their failures are independent. Spreading over places that share nothing is how independence is bought.

**Fact** (AWS, dated).
- A zone is one or more separate data centres in a Region with their own power, networking and connectivity, kept apart so that one event does not hit two, F001, as of 2026-12-15.
- AWS says it runs over 100 zones across many Regions, F013, as of 2026-12-15.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: ALB (one balancer with nodes in several zones), EC2 Auto Scaling (keeps the group balanced across the zones it is given).

## In numbers

DR-008: two independent zones at 99.9 percent each give 99.9999 percent if either can serve the whole load.

## Referee

Q05Q06Availability tests the parallel rule and why independence matters.
