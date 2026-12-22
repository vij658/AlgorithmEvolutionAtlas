<!-- V8 · 2026-12-22 06:50 CST -->
# B-health-check · Health check

Layer 2 · level 3 · lenses: rel, ops · keep or derive: DERIVE

## The pressure

The balancer must stop sending requests to a machine that is dead, and it cannot see. It can only probe and wait. A probe that gets no answer might mean a dead machine, a slow one, or a broken path to it (D02). So a health check is a guess, and the settings of the guess decide how long traffic goes to a dead machine and how often a good one is wrongly dropped.

## The block

**Picture.** A watchman who knocks on each door every ten seconds. After three knocks with no answer he writes the room off; after two answers he writes it back on.

**Rule.**
- probe every 10 s; mark a machine out after 3 misses in a row, back in after 2 passes
- detection time is at most 3 × 10 = 30 s (20 s to just under 30 s, by when in the probe period the machine dies); at worst a machine with 1 ninth of the traffic of a 6,000 a second service takes 667 × 30 ≈ 20,000 requests it cannot serve
- a shallow probe asks only whether the process answers; a deep probe also tests what it depends on
- if every target looks unhealthy, send to all of them anyway; some chance beats certain failure

**Cost.** Probe traffic, small, and a trade between speed and calm: quick settings catch a dead machine fast and also drop good ones during a busy moment.

**Breaks when.** The check is too deep. A shared database slows, every machine fails its deep probe, and the balancer removes the whole fleet: a dependency's trouble becomes a total outage. Keep removal from rotation on the shallow side. It also breaks when the check is too shallow and a process that is up but returning errors stays in rotation.

**Unlocks.** B-multi-az-service and B-global-routing.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Silence cannot say why it is silent (D02). A health check turns it into a decision by a rule, and every rule is wrong sometimes. The design question is which wrong is cheaper.

**Fact** (AWS, dated). F205: Health checks come in levels: liveness (the server answers), local health (its own disk and processes) and dependency health. A dependency check can mark every server unhealthy when a shared dependency fails, so fast load-balancer checks are usually kept local. F206: A load balancer can fail open: when every server fails its check it keeps sending traffic to all of them. Automation that takes servers out of service needs rate limits and thresholds so a partial problem does not become a full outage. F717: A Route 53 health check probes the endpoint named in the check on a schedule, not when a query arrives, and not the address in the record itself. When a query comes, Route 53 picks a record by the routing policy and, if that record is unhealthy, drops it and picks again. A record with no health check is always treated as healthy.

**Story** `[label: documented]` `[src: src-ec2-scaling-2009, src-vogels-scaling-2009]`. AWS announced Elastic Load Balancing with Auto Scaling and CloudWatch on 17 May 2009 (F515). Vogels wrote that the balancer checks instance health and stops sending traffic to unhealthy instances until they recover (F516).

## On AWS

Pointers only: Elastic Load Balancing health checks (for machines behind a balancer) and Amazon Route 53 health checks (for endpoints and Regions). Look up the interval, threshold and path settings of each.

## In numbers

DR-106: requests lost before a dead machine is dropped, at worst = (6,000 ÷ 9) × (3 × 10 s) = 667 × 30 ≈ 20,000.

## Referee

BkHealthCheck plays the rule at every offset of a death inside the probe period: detection takes 20 s to just under 30 s, so 20,000 lost requests is the worst case (16,700 on average); a deep probe without the fail-open rule empties the fleet when a dependency fails. D02Silence checks that a caller who hears nothing cannot tell the worlds of a lossy call apart (D02).
