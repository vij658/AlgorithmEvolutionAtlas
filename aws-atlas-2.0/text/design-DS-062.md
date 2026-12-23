<!-- V4 · 2026-12-23 05:39 CST -->
# DS-062 · Food ordering grows from one city to forty

## The ask

A food-ordering service runs in 40 cities on one database that holds orders, menus and courier tracking and reaches 90 percent CPU every evening. Grow it without a long outage. The figures are invented and each is worked out.

- 1,200,000 orders a day, 40 percent of them in a three-hour evening: 0.4 × 1,200,000 / (3 × 3,600) = 44.4 orders a second at the evening peak (B-sizing).
- A customer reads about 30 menu pages before ordering: 44.4 × 30 ≈ 1,333 menu reads a second.
- 15,000 couriers on the road, each sending a position every 5 seconds: 15,000 / 5 = 3,000 writes a second.
- An order row of about 2 KB kept a year: 1,200,000 × 2,000 × 365 = 876 GB.
- At 90 percent busy the mean wait is 1 / (1 − 0.9) = 10 service times; at 70 percent it is 3.3 (Q04).

proposed: evening tracking writes = 15000 / 5 = 3000 a second; evening orders = 0.4 × 1200000 / (3 × 3600) = 44.4 a second.

## Version 1: one machine

One application server and one database hold everything, which worked for one city. At 90 percent CPU every extra order adds queueing for all the others, so a busy Friday tips it over, and the only fix one machine offers is a bigger one, bought with an outage.

## Then, one pressure at a time

### Step 1 · Many application machines

**Pressure.** One application server carries the evening and holds the sessions, so every later change of routing means restarting it.
**Block.** B-stateless-fleet: every machine is built from one image and keeps nothing that matters, so sessions and carts go to a shared store and any machine answers any request.
**Cost.** A load balancer and a session store; the database is the only stateful part left.
**Next.** The database is still at 90 percent; look at what it spends its CPU on.

### Step 2 · Cache the menus

**Pressure.** 1,333 menu reads a second ask for data that changes a few times a day.
**Block.** B-cache-aside: read the cache first, fill it from the database on a miss, and drop the entry when a restaurant edits its menu. At 95 percent hits, 1,333 × 0.05 = 67 reads a second reach the database.
**Cost.** A missed drop leaves an old menu, so each entry also carries a lifetime of a few minutes; a cold cache sends all 1,333 a second back.
**Next.** The other reads, order history and restaurant dashboards, still hit the primary.

### Step 3 · Read copies for the dashboards

**Pressure.** Restaurant dashboards and order history poll the primary all evening, and none of them needs the last second.
**Block.** B-read-replica: the primary ships its log, each copy applies the same changes in the same order, and the dashboards read from the copies.
**Cost.** A copy lags a little, so a customer who has just ordered reads that order from the primary.
**Next.** Writes are what is left on the primary, and the largest writer is not orders at all.

### Step 4 · Move tracking to its own store

**Pressure.** 3,000 position writes a second is 68 times the order rate, and each point is useless after the delivery ends.
**Block.** B-hash-partition: courier positions go to a separate store spread by a hash of the courier id, so the load divides evenly over its partitions and no city's evening lands on one node.
**Cost.** Two stores to run; a lost position is acceptable where a lost order is not.
**Next.** Forty cities still share one order database, and one failure would stop them all.

### Step 5 · Split orders by city

**Pressure.** After steps 2 to 4 the order database carries 44.4 orders and 67 menu reads a second, 44.4 + 67 = 111 reads and writes against the 44.4 + 1,333 + 3,000 = 4,377 it took before, counting each as one, so load no longer forces a split: even eighty cities would make 2 × 44.4 = 89 orders a second. What remains is that one failure stops all forty cities, and growth is per city: every new city adds its own evening to the same machine.
**Block.** B-shard-map: a small, strongly kept map lists which database holds each city, with a version; the application looks the city up and goes there. Forty cities over four databases is ten each at first.
**Cost.** A national report must ask every database, and a city making 15 percent of all orders sits on one database alone.
**Next.** The map says where a city lives; the last step is moving one without a long outage.

### Step 6 · Move one city at a time

**Pressure.** Each move from the old database must stop that city's writes, and a long stop in the evening loses orders.
**Block.** B-shard-map again, with a copy and catch-up: copy the city's rows to the new database, stream the changes until it is a second behind, pause that city's writes, apply the last changes, raise the map version and resume.
**Cost.** A pause of seconds for one city, at 4 a.m.; the old database must refuse a server holding a stale map.
**Next.** Nothing more of our own: no second Region was asked for, and agreement between databases is never needed because an order lives in one city.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| any app machine answers | B-stateless-fleet | EC2 Auto Scaling behind Application Load Balancer |
| 1,333 menu reads a second | B-cache-aside | ElastiCache |
| dashboards off the primary | B-read-replica | RDS read replicas |
| 3,000 position writes a second | B-hash-partition | DynamoDB |
| cities spread and moved | B-shard-map | several RDS databases, a small DynamoDB map table |

When one order database fails, only its ten cities wait for its standby; the other thirty never notice.

## Alternatives not taken

- One order database for all cities, kept after steps 1 to 4: by the sums it would carry eighty cities and it is the simplest, but one failure stops every city. It wins while one outage for all cities is acceptable.
- Splitting by order id hash: even, but every city query asks every database. It wins when no query is per city.
- A queue in front of order writes: smooths the evening, but the customer waits for a confirmation anyway. It wins for work nobody watches.

## The six lenses, one line each

- Operational excellence: a dashboard per database and a city-move runbook rehearsed on a small city.
- Security: the shard map is writable only by the move tool; couriers write only their own positions.
- Reliability: each database has a standby in another zone; one failure touches a quarter of the cities.
- Performance efficiency: the cache and copies take the reads, so the order databases carry about 111 operations a second between them, not 4,377.
- Cost optimization: tracking points are kept for days, so the 876 GB a year is orders only.
- Sustainability: the cache and copies cut the primary's work from 4,377 to about 111 operations a second, so four small databases are enough.

## Referee

Q04Queue simulates one first-come first-served server and checks that the time in system grows with load and matches 1 / (μ − λ), which is why 90 percent busy is the line to stay under. D08Hashing checks that hashing spreads distinct keys evenly while a skewed mix does not, which is why couriers spread and a big city does not. The menu hit rate and the city counts are proposed: sums.
