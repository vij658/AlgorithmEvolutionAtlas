<!-- V3 · 2026-12-23 08:52 CST -->
# DS-056 · Concert ticketing outgrows one server

## The ask

A small ticketing site runs on one server. A popular concert goes on sale: 200,000 buyers in the first ten minutes for 40,000 seats. Grow the site so that it stays up, every buyer gets a fair answer, and no seat is ever sold twice. The figures are invented and each is worked out.

- 200,000 buyers in 600 s is 333 a second on average; half arrive in the first minute, 100,000 / 60 = 1,667 a second.
- Each buyer makes about 10 requests (page, seat map, hold, pay): 16,667 requests a second in that first minute.
- Each buyer takes 2 seats, so 40,000 seats serve 20,000 buyers; the other 180,000 must be told so, quickly.
- A held seat is the buyer's until they pay or the hold ends.

DR-053 is the same sum as step 4: seats on hold at once = holds a second × hold time.

## Version 1: one machine

One server runs the program and the database. A buyer picks a seat, the program checks it is free and marks it sold. It works for a club night of 300. What breaks first is the opening minute: 16,667 requests a second on a server that does perhaps 1,000, and the check-then-mark lets two buyers who arrive together both see seat 14C free.

## Then, one pressure at a time

### Step 1 · Size the rush, not the day

**Pressure.** The ten-minute average says 333 buyers a second; the first minute brings five times that.
**Block.** B-sizing: plan for the peak, 1,667 buyers × 10 requests = 16,667 requests a second, not the average.
**Cost.** Capacity that sits idle for the rest of the week.
**Next.** One server cannot carry 16,667.

### Step 2 · Many servers behind one name

**Pressure.** 16,667 requests a second against 1,000 per server.
**Block.** B-stateless-fleet and B-load-balancer: ceil(16,667 / 700) = 24 identical servers at 70 percent, started before the sale opens because the jump is faster than new servers can start.
**Cost.** All 24 now share one database, and each wants its own connections to it.
**Next.** The database is swamped by connections before it is swamped by queries.

### Step 3 · A small pool of connections

**Pressure.** If each server opens 100 connections, 24 × 100 = 2,400 arrive at a database that allows, say, 1,000 (invented).
**Block.** B-resource-pool: connections held = queries a second × time each; say 3,000 queries a second reach the database, 20 ms each (invented): 3,000 × 0.02 = 60 in all; a pool of 4 per server, 96 in total, covers it with room.
**Cost.** If queries slow to 0.5 s, the same 3,000 a second needs 1,500 connections and callers wait for the pool; this is why the next steps keep queries short.
**Next.** Queries are short and few; two buyers can still take the same seat.

### Step 4 · Hold a seat only if it is still free

**Pressure.** Two buyers read seat 14C as free in the same 50 ms and both mark it. For a front-row seat wanted by 10 buyers a second, the chance someone else writes inside your 0.05 s is 1 − e^(−10 × 0.05) = 39 percent.
**Block.** B-conditional-write: "hold 14C for buyer B only if its version is still 7"; the store checks and writes in one step, the loser gets a clear refusal and is offered the next free seat. A hold lasts 2 minutes. With 200 seats held a second (100 buyers a second at 2 seats each, the rate Step 5 sets), 200 × 120 = 24,000 are on hold at once, under 40,000; at 5 minutes it would be 60,000, more than the hall.
**Cost.** On the most wanted seats most attempts lose, and a buyer who wanders off keeps two seats from others for 2 minutes.
**Next.** Correct, but 100,000 buyers in a minute still pound the seat map.

### Step 5 · A waiting room in front of the sale

**Pressure.** Letting all 100,000 first-minute buyers in turns every popular seat into a 39 percent contest and the database into the bottleneck.
**Block.** B-queue: buyers join a line in arrival order and are let in at 100 a second, the rate the sale can serve cleanly; each sees their place and an estimate. 40,000 seats at 200 a second sell in 200 s, so after about 20,000 admitted buyers the line is told the concert is sold out for now, minutes after joining instead of after half an hour; those who stay in line are offered the seats that come back when holds expire.
**Cost.** A buyer late in the line waits, and the line itself must survive restarts and be fair; held seats that expire are offered to the line again.
**Next.** One database is fine for this concert, but the site sells other events at the same time.

### Step 6 · Split the seat store by event and section

**Pressure.** The other events on sale add 4,000 writes a second. This concert adds 200 holds a second, each followed by a sale or a release, about 3 writes for each seat (assumed): 200 × 3 = 600. Together that is 4,600 against 1,000 per store.
**Block.** B-hash-partition: hash (event, section) to one of ceil(4,600 / 700) = 7 stores. A hold touches one seat, so each conditional write stays on one store.
**Cost.** A list across events now asks every store, and this concert's busiest section is still one store's load, which the waiting room keeps small.
**Next.** Nothing more: payment and refunds are another design, and no Region failover is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| capacity for the first minute | B-sizing, B-stateless-fleet, B-load-balancer | EC2 Auto Scaling scheduled before the sale, Application Load Balancer |
| a bounded number of database connections | B-resource-pool | RDS Proxy |
| no seat held or sold twice | B-conditional-write | DynamoDB condition expression |
| a fair line at the rate the sale can serve | B-queue | SQS, behind a waiting-room page |
| many events on sale at once | B-hash-partition | DynamoDB |

If a server fails during the rush, the balancer drops it and the line keeps admitting at 100 a second to the rest. If a seat store fails, its sections stop selling until its copy takes over, while the other six keep going.

## Alternatives not taken

- A lottery instead of a line: buyers register for a day and winners are drawn; no rush at all, but buyers cannot pick seats live. It wins for the very largest tours.
- No holds, pay at once: no seats tied up, but most payments then race for the same seats. It wins for unreserved standing tickets.
- One huge database: fewer parts, but the opening minute still crowds one machine. It wins for small venues.

## The six lenses, one line each

- Operational excellence: watch the line's length, the admit rate and refused holds per section.
- Security: one line place per signed-in buyer, and bots meet a check before they join.
- Reliability: the line, not the database, absorbs the first minute.
- Performance efficiency: 24 servers for the rush, scaled back after it.
- Cost optimization: buy the rush capacity for one hour, not all week.
- Sustainability: sold-out news reaches 180,000 buyers in minutes, so they stop refreshing.

## Referee

Q03Little checks that the number inside equals rate times time, which gives the 60 connections and the 24,000 held seats. D04SameOrder checks that a store applying writes in one order gives every reader one history, the rule a conditional write rests on. The contention, line and shard sums are proposed: sums.
