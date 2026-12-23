<!-- V10 · 2026-12-23 08:03 CST -->
# B-load-balancer · Load balancer

Layer 2 · level 2 · lenses: perf, rel · keep or derive: KEEP

## The pressure

One machine takes 1,000 requests a second and the service needs 6,000. Clients know one address, not a list of machines. Something has to stand at that address and spread the requests over the machines behind it. That something is a part in every request's path, so it can fail like any other (Q05), and it needs copies.

## The block

**Picture.** The host at a restaurant door, who sends each party to a table with room. Guests never see the kitchen, and a table that closes is simply not offered.

**Rule.**
- one name for many machines; the balancer picks a machine for each request or each connection
- round robin gives each machine its turn; least outstanding requests gives the next one to the machine with the fewest in progress; a hash of the client keeps one client on one machine (D08)
- machines needed = ceil(peak ÷ (capacity of one × 0.7)) = ceil(6,000 ÷ 700) = 9, so 667 requests a second each; 0.7 plans each machine at 70 percent busy (Q04)
- the balancer is several nodes, at least one per zone, behind one name (B-dns), so that it is not a single point

**Cost.** One more hop in every request and a part that must itself be sized. Balancing by connection is cheap and coarse; by request it can look inside, and costs more.

**Breaks when.** Requests differ in cost. Round robin evens out counts, not work: if one request in a hundred costs a hundred times more, some machines queue (Q04) while others idle. Or a hash sends one heavy client to one machine however many exist.

**Unlocks.** B-stateless-fleet and B-health-check.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Spreading is counting. For it to work the machines behind the balancer must be interchangeable, which is the next block's job.

**Fact** (AWS, dated). F206: A load balancer can fail open: when every server fails its check it keeps sending traffic to all of them. Automation that takes servers out of service needs rate limits and thresholds so a partial problem does not become a full outage. F109: Amazon services reject excess requests early so that the requests they accept keep low latency, and they give load-balancer health pings the highest priority so that an overloaded fleet is not shrunk further. F714: Elastic Load Balancing names Application, Network and Gateway Load Balancers among its current types, with the Classic Load Balancer called the previous generation that users should move off. A load balancer spreads incoming traffic over targets such as instances, containers and IP addresses in one or more Availability Zones, checks the health of its targets, and sends traffic only to healthy ones.

**Story** `[label: documented]` `[src: src-ec2-scaling-2009, src-vogels-scaling-2009]`. AWS announced Elastic Load Balancing on 17 May 2009, as a public beta beside CloudWatch and Auto Scaling (F515). Vogels wrote that it spreads traffic and stops sending to unhealthy instances, part of the automation Amazon already used inside its own retail platform (F516).

## On AWS

Pointers only: Application Load Balancer (looks at each request) and Network Load Balancer (works at the connection level). Look up the routing methods each one offers.

## In numbers

DR-107: machines = ceil(6,000 ÷ (1,000 × 0.7)) = 9, by the same sum as DR-019.

More drills: DR-073, DR-074.

## Referee

D08Hashing sends a million keys to buckets with two hash functions, evenly and with a skewed mix, and checks that hashing spreads keys but not one hot key (D08). BkLoadBalancer: round robin keeps the counts within one, yet one 100 ms request on one of nine machines leaves 12 waiting while 8 stand free; least outstanding makes none wait and keeps its busiest queue within ceil(most in progress ÷ machines). By connection the busiest machine carries at least 188 of 980 requests, by request 109.
