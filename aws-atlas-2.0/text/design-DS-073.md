<!-- V3 · 2026-12-23 08:52 CST -->
# DS-073 · Losing one of three zones

## The ask

One of three zones goes dark at noon. A web shop whose database primary sits in that zone must keep taking orders. Plan what fails over and how long each step takes. The figures are invented and each is worked out.

- 9 web servers, 3 in each zone, each 50 percent busy at noon.
- After the loss, 6 servers carry the load of 9: 0.5 × 3 / 2 = 75 percent busy.
- At 30 orders a second, every second without a database costs 30 orders that must be retried.
- Detection 30 s, database failover 120 s (assumed; measure it), name change seen in 5 s: 30 + 120 + 5 = 155 s without writes, 30 × 155 = 4,650 orders retried.

proposed: survivors' load = 0.5 × 3 / 2 = 0.75; seconds without writes = 30 + 120 + 5 = 155.

## Version 1: one machine

One server and one database in one zone. When the zone goes dark the shop is gone until the zone returns, which can be hours, and the orders of those hours are lost. Everything here is about making a zone an ordinary loss.

## Then, one pressure at a time

### Step 1 · Servers in every zone

**Pressure.** All web servers in one zone means the noon outage takes the whole shop.
**Block.** B-zone-spread: 9 servers, 3 per zone, behind a load balancer with a node in each zone; losing a zone leaves 6 of 9, two thirds of the capacity.
**Cost.** Traffic between zones, and nine servers bought where six carry the load once a zone is gone: 9 ÷ 6 = 1.5 times the cost.
**Next.** Two thirds of the capacity must be enough.

### Step 2 · Enough capacity already running

**Pressure.** At 50 percent each, the 6 survivors run at 75 percent; at 70 percent each they would run at 0.7 × 3 / 2 = 105 percent, and the shop would fail anyway.
**Block.** B-static-stability: run with spare capacity so losing a zone needs no new server; with 3 zones, utilisation stays at or below 2 / 3. Noon at 50 percent passes.
**Cost.** A third of the fleet is idle on a normal day. Relying on autoscaling at the moment of the loss would mean calling the control plane while it is busiest.
**Next.** The balancer must stop sending to the dark zone.

### Step 3 · Notice the dark zone

**Pressure.** Until the balancer stops using the lost servers, a third of requests fail.
**Block.** B-health-check and B-load-balancer: probe every 10 s, take a server out after 3 misses, so the dark zone's servers are out after 30 s.
**Cost.** 30 s of a third of requests failing, retried by the shoppers' browsers; the 10 orders a second among them (a third of 30) are already inside the 4,650 counted in the ask, since no write succeeds until the standby takes over.
**Next.** The web tier is fine; the database primary is in the dark zone.

### Step 4 · A standby in another zone

**Pressure.** The primary is gone, and no order can be written.
**Block.** B-multi-az-service: the database keeps a standby in a second zone, written in step with the primary, so a committed order is on both; the service promotes the standby when the primary is lost.
**Cost.** Each commit waits for the standby, a millisecond or two more. Promotion takes time; assume 120 s and measure it in a drill.
**Next.** The application must find the new primary.

### Step 5 · Follow the name, not the address

**Pressure.** Servers that cached the old primary's address keep trying it for as long as they hold it.
**Block.** B-dns: the application connects by a name whose record moves to the new primary; with a time to live of 5 s, every server sees the move within 5 s and reconnects.
**Cost.** A library that keeps an address longer than its lifetime makes the outage longer; test with the real client library.
**Next.** The plan needs numbers the business agreed to.

### Step 6 · Write down what this buys

**Pressure.** Without stated objectives nobody can say whether 155 s is good or bad.
**Block.** B-recovery-objectives: recovery time 155 s for writes, recovery point zero, because the standby holds every committed order; browsing dips for 30 s but never stops.
**Cost.** The numbers are only true once measured; a game day should drop a zone in a test environment and time each step.
**Next.** Nothing more of our own: losing a whole Region was not asked, and the database service supplies the agreement between primary and standby.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| servers in three zones | B-zone-spread | EC2 Auto Scaling group over three zones |
| capacity for a lost zone | B-static-stability | desired capacity sized at 2 / 3 |
| dark zone taken out | B-health-check, B-load-balancer | Application Load Balancer |
| primary replaced | B-multi-az-service | RDS Multi-AZ |
| clients follow the primary | B-dns | the RDS endpoint name |
| agreed targets | B-recovery-objectives | written in the runbook |

At noon, browsing dips for 30 s, writes stop for about 155 s, and 4,650 orders are retried; no committed order is lost, and the shop runs on 6 servers at 75 percent until the zone returns.

## Alternatives not taken

- Rebuild the database from the last backup in a live zone: cheap, but loses the orders since the backup and takes far longer. It wins for data that changes rarely.
- A database spread over three zones with a quorum: no single primary to fail over, but a different store and its own costs. It wins when 155 s without writes is too long.

## The six lenses, one line each

- Operational excellence: a game day each quarter that drops one zone in a copy of production.
- Security: the standby has the same encryption and access rules as the primary.
- Reliability: every layer has a copy in a second zone, and the survivors need nothing new.
- Performance efficiency: 75 percent after the loss keeps waits moderate (Q04).
- Cost optimization: a third of the fleet idles daily; that is the price of static stability.
- Sustainability: right-size the fleet to the 2 / 3 rule, not beyond it.

## Referee

Q05Q06Availability checks that parallel copies multiply downtime only when their failures are independent, which is why the copies sit in different zones. Q04Queue checks that time in system grows with load, which is why 75 percent after the loss is the limit and 105 percent is collapse. The failover times are proposed: sums.
