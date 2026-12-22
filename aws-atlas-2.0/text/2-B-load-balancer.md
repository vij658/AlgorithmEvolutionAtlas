<!-- V1 · 2026-12-21 20:36 CST -->
# B-load-balancer · Load balancer

Layer 2 · level 2 · lenses: perf, rel · keep or derive: KEEP

## The pressure

One machine takes 1,000 requests a second and the service needs 6,000. Clients know one address, not nine. Something has to stand at that address and spread the requests over the machines behind it. That something is a part in every request's path, so it can fail like any other (Q05), and it needs copies.

## The block

**Picture.** The host at a restaurant door, who sends each party to a table with room. Guests never see the kitchen, and a table that closes is simply not offered.

**Rule.**
- one name for many machines; the balancer picks a machine for each request or each connection
- round robin gives each machine its turn; least outstanding requests gives the next one to the machine with the fewest in progress; a hash of the client keeps one client on one machine (D08)
- machines needed = ceil(peak ÷ (capacity of one × 0.7)) = ceil(6,000 ÷ 700) = 9, so 667 requests a second each
- the balancer is several nodes, at least one per zone, behind one name (B-dns), so that it is not a single point

**Cost.** One more hop in every request and a part that must itself be sized. Balancing by connection is cheap and coarse; by request it can look inside, and costs more.

**Breaks when.** Requests differ in cost. Round robin evens out counts, not work: if one request in a hundred costs a hundred times more, some machines queue (Q04) while others idle. Or a hash sends one heavy client to one machine however many exist.

**Unlocks.** B-stateless-fleet and B-health-check.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Spreading is counting. For it to work the machines behind the balancer must be interchangeable, which is the next block's job.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: Application Load Balancer (looks at each request) and Network Load Balancer (works at the connection level). Look up the routing methods each one offers.

## In numbers

proposed: machines = ceil(6,000 ÷ (1,000 × 0.7)) = 9, by the same sum as DR-019.

## Referee

none: cited. The page rests on D08, which has no checker class yet.
