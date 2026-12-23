<!-- V8 · 2026-12-22 23:21 CST -->
# B-dns · Names and addresses

Layer 2 · level 2 · lenses: perf, rel · keep or derive: DERIVE

## The pressure

People and programs use names; the network uses addresses. Something has to turn one into the other, and the answer has to be able to change, when a machine is replaced or a Region fails. The answers are copied and remembered by every resolver and device along the way, so a change reaches different users at different times.

## The block

**Picture.** A phone book that people copy and keep in their drawers. When a number changes, those with old copies keep dialling the old one until their copy expires.

**Rule.**
- a record maps a name to an address, or to another name, and carries a time to live (TTL), the longest a copy may be kept
- a resolver asks the servers that own the name, keeps the answer for the TTL, and gives it to everyone who asks until then
- after a change the old answer can survive for up to the TTL: an hour at 3,600 s, a minute at 60 s
- to move a name quickly, lower its TTL a day ahead, change the record, and raise it again afterwards
- a lookup costs at least one round trip to the resolver (Q02), paid once per TTL per resolver

**Cost.** A short TTL means more lookups reach the owning servers, and more users pay for a lookup; with 1,000,000 resolvers each asking once per 60 s that is about 16,667 queries a second. A long one makes every change slow.

**Breaks when.** A client, library or device keeps an answer longer than the TTL says, so a change takes longer than planned. Or the name has a single owner and that owner is down. Or the plan for failover relies on a change that must wait out a long TTL.

**Unlocks.** B-edge-cache and B-global-routing.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A name is a level of indirection, which lets a thing move without telling everyone. The price is that the indirection is cached, so a move is only as fast as the oldest copy of the answer.

**Fact** (AWS, dated). F716: Route 53 offers these routing policies: simple for one resource, failover for active-passive, geolocation by where users are, geoproximity by where resources are with optional shifting, latency to the Region with the best latency, IP-based by the source address range, multivalue answer returning up to eight healthy records at random, weighted in set proportions, and AZ-affinity favouring the caller's own zone or Region. F717: A Route 53 health check probes the endpoint named in the check on a schedule, not when a query arrives, and not the address in the record itself. When a query comes, Route 53 picks a record by the routing policy and, if that record is unhealthy, drops it and picks again. A record with no health check is always treated as healthy.

**Story** `[label: documented]` `[src: src-rfc1034-1987]`. Before DNS, every host's name and address sat in one file, copied by every host from one center. As the network grew, each copy cost more and local changes waited on that center. RFC 1034, by Mockapetris in November 1987, describes the replacement: a hierarchical, distributed name space with local caching (F508).

## On AWS

Pointers only: Amazon Route 53 (records, routing policies and health checks). Look up its TTL settings and what its routing policies do when a target fails.

## In numbers

Worst-case age of an answer = the TTL, so 60 s against 3,600 s. DR-105: owner load = resolvers ÷ TTL = 1,000,000 ÷ 60 = 16,667 a second.

More drills: DR-075, DR-076.

## Referee

Q02Distance sends packets over fibre links in an event simulation and checks that no round trip beats the distance floor (Q02). BkDns tries every cache phase: the old answer lasts one TTL less a tick at most, or 299 s if a cache ignores TTLs under 300 s. Lower a TTL ahead by at least the old minus the new TTL: 3,540 s for 3,600 to 60.
