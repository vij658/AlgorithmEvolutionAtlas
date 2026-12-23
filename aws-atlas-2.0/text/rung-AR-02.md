<!-- V4 · 2026-12-23 10:07 CST -->
# AR-02 · A pair behind a balancer

## How we got here

At 10,000 users the 99.9 percent target allows 43.8 minutes a month, and the chain of a program machine, a database machine and its volume gives 131.3 (Q05). Only a second copy of each part mends a chain, not a bigger part. With copies, the force that binds is load: the work must be shared, and something must decide which copy answers.

## The design

The program machine becomes identical servers behind a balancer, two at first and three at the limit (**B-load-balancer**): a three-tier design with a stateless middle. Clients keep one name and the balancer picks a server for each request. It sits in every request's path, so it costs a hop and needs copies of its own; on AWS it is Elastic Load Balancing (F714).

Any server must be able to answer any request, so a server keeps nothing between requests (**B-stateless-fleet**). Servers run one image, the photos already sit in the object store, and a user's session moves into a database row, which costs a read per call. In return servers can be lost, replaced and added at will, and a failure becomes routine.

The balancer cannot see a dead server, only probe it: every 10 seconds, dropping one after 3 misses in a row (**B-health-check**). So a dead server keeps its share of the traffic for up to 30 seconds. The fleet follows the day (**B-autoscaling**): servers are added as the busy share passes the plan and removed as it falls. A new one takes minutes to start, so the plan of 60 percent busy (Q04) is the room that pays for the wait.

The database gets a standby copy that follows the first and can take over, the plainest leader-and-followers setup. It costs a second machine, and the copy may lag, so a takeover can lose the newest writes; AR-08 decides who takes over. What is new is that two servers can read one row and both write it back, and the second write erases the first. So a write says "only if nothing changed since I read it" (**B-conditional-write**): the store checks and writes in one step, and the loser is refused, reads again and decides. DynamoDB offers this as a write condition (F702).

## The numbers

These figures are assumptions of the walk, not facts about AWS. The model charges no read for the session row and treats the balancer as always up, so they are generous.

- One program server carries 69,120 users at the peak (AR-00), so three carry 3 × 69,120 = 207,360.
- The database costs 0.376 core-seconds per user a day. At the peak, 3 times the average, its 2.4 core-seconds a second cover 2.4 × 86,400 / (0.376 × 3) = 183,829.8, so 183,829 users (DR-307).
- For that crowd the program tier needs 183,829 × 3 × 1.000 / (4 × 0.6 × 86,400) = 2.66, so 3 servers (DR-308).

The database, not the program tier, sets the breaking point: 183,829 users.

A dead server still gets its share until the probe drops it. Each user makes 100 calls a day, so the peak is 183,829 × 100 × 3 / 86,400 = 638.295 calls a second; one of three servers gets 212.765, and 30 s of that is 212.765 × 30 = 6,383 calls at worst (DR-328).

A pair is down only when both copies are; a database copy needs machine and volume (down 0.001999). Both pairs up = (1 − 0.001²) × (1 − 0.001999²) = 0.999995004, down 0.000004996 × 43,800 = 0.22 minutes a month against 43.8 allowed (DR-329). A zone event is not in the sum: both pairs share one zone. At the limit three servers are needed, so one spare makes the program tier 3 of 4 up: 0.999⁴ + 4 × 0.001 × 0.999³ = 0.999994, still only 0.26 minutes down a month for that tier (DR-330).

What if: a milder peak (DR-369), a longer feed (DR-370).

## What breaks next

Q08 says work that cannot be split caps the speed-up. Every server asks one database, so that machine is the serial part: a fourth server or a tenth leaves the limit at 183,829 users. The fix also brought troubles: the session rows add reads to the machine that is the limit, the standby shares the zone of the primary, and a hot row piles up refused writes. Reads are 96 of every 100 calls, so AR-03 keeps copies of them near the servers: a cache, replicas and an edge cache for photos.

## Alternatives and skips

- Buy a bigger database machine. Its limit (DR-307) grows with the cores, so doubling them doubles it with no new moving part, until the biggest machine is the limit.
- Run the program as functions on a platform that scales them (the serverless type). It skips the balancer and fleet blocks, but the database stays the serial part, so the limit does not move.
- Skip this rung. A product with a hard availability target from its first day, such as a bank, starts here.

## Referee

ArLadder finds by search, not division, the crowd that one program server (69,120) and the database (183,829) carry, and checks that three program servers carry the database limit while two do not. DR-328 to DR-330 are the same sums as drills.
