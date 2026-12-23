<!-- V7 · 2026-12-23 03:54 CST -->
# B-static-stability · Static stability

Layer 6 · level 6 · lenses: rel · keep or derive: KEEP

## The pressure

A zone fails and the plan says: start replacement machines in the other zone. But starting machines is a control-plane action (M07), and in a big event many customers ask for the same thing at once. The one moment the design needs a new resource is the moment it may be hardest to get one. A design that must create something to survive is unstable at the worst time.

## The block

**Picture.** A lifeboat already in the water, not a plan to build one after the ship has struck. It costs room on the deck every day and works on the day.

**Rule.**
- run enough spare capacity in advance that losing a zone needs no new resource: the survivors already hold the load
- with z zones each at utilisation u, losing one raises the others to u × z ÷ (z − 1); they cope if u ≤ (z − 1) ÷ z: 50 percent for two zones, 66.7 percent for three, 75 percent for four
- failover uses only what already runs: the balancer moves traffic away from the failed zone, nobody calls a create or change API during the outage
- a fleet that needs 12 machines at peak holds 12 × 2 = 24 over two zones, 12 × 3 ÷ 2 = 18 over three, 12 × 4 ÷ 3 = 16 over four

**Cost.** Paying for idle machines every day, 100 percent extra over two zones and 50 percent over three. More zones cost less in spare capacity, though not in complexity.

**Breaks when.** The numbers describe an average and not the peak, or the load has grown since they were set (B-capacity-planning). It also breaks when the switch itself needs a management call during the outage rather than happening on its own, and when nobody has tried it: B-game-day does.

**Unlocks.** Nothing stands on it in the tree yet; B-multi-region applies the same idea to a whole Region.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A plan that depends on new things being created in a crisis depends on the crisis not being large. Spare capacity bought in advance converts that dependence into a fixed, known cost.

**Fact** (AWS, dated). F006: a control plane handles the administrative APIs that create, read, update, delete and list resources, and a data plane does the service's main work. The page says the data plane is simpler and more reliable, so depending on it is likely to give higher availability than depending on the control plane. F116: In AWS services the data plane fleet is often 100 or more times larger than its control plane, and Amazon lets the smaller fleet set the pace of work, for example by having the control plane push to the data plane. F117: A common AWS pattern has the control plane write configuration to S3 and the data plane poll and cache it, so the data plane keeps running on its last known configuration while the control plane is down. The Builders' Library article on the smaller service in control says it might be impractical for large, changing configuration.

**Story** `[label: documented]` `[src: bl-31]`. The article that names the pattern says one lesson Amazon learned from building on Availability Zones was to be ready for impairments before they happen (F482). It contrasts waiting for a failure and then starting instances in the healthy zones with capacity already running, so that the failed zone's instances fail their health checks and traffic moves with nobody acting (F482, F483).

## On AWS

Pointers only: Auto Scaling groups and load balancers spread across zones; read how your scaling reacts to a lost zone, and whether it replaces capacity or only keeps what is left.

## In numbers

DR-151: spare for the loss of one of z zones: u ≤ (z − 1) ÷ z, so 12 machines of peak need 24 over two zones and 18 over three.

## Referee

BkStaticStability fails each zone in turn: 18 machines hold a peak of 12, 17 do not.
