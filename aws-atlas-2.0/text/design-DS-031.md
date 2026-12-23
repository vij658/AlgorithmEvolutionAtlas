<!-- V3 · 2026-12-23 03:59 CST -->
# DS-031 · Recommendation serving

## The ask

Show each user a list of suggested items in under 50 milliseconds, while the model that makes the suggestions is retrained and refreshed in the background. The figures are invented and each is worked out.

- 6 million requests a minute at the peak: 6,000,000 ÷ 60 = 100,000 a second.
- 50 million users, 100 suggested item ids each of 8 bytes: 50,000,000 × 100 × 8 = 40 GB.
- Scoring one user with the model takes about 200 ms on a large machine.
- Under 50 ms at the 99th percentile; a missing list must never become an error page.

DR-006 is the same sum: in flight = rate × ms ÷ 1000 = 100,000 × 200 ÷ 1,000 = 20,000 requests at once if each one scored live.

## Version 1: one machine

One server loads the model and scores the user on each request. It works for a handful of users. What breaks first is time: 200 ms is four times the budget before any network. Right behind it is size: 100,000 a second at 200 ms each means 20,000 requests inside the scorer at once.

## Then, one pressure at a time

### Step 1 · Score ahead of time

**Pressure.** Live scoring takes 200 ms against a 50 ms budget, and 20,000 requests in flight.
**Block.** B-delayed-work: a nightly batch scores every user and writes the top 100 for each; serving becomes a lookup. Spread over four hours, the batch scores 50,000,000 ÷ 14,400 = 3,472 users a second, on machines that exist only during the run.
**Cost.** Suggestions are up to a day old; a user's purchase this morning is not reflected until tonight, so serving must at least drop items already bought.
**Next.** 40 GB of fresh lists appears every night and must reach the servers.

### Step 2 · Each night's lists as one set of objects

**Pressure.** A batch that writes 50 million rows straight into the serving store competes with 100,000 reads a second, and a bad batch would overwrite the good one.
**Block.** B-object-storage: the batch writes its output as files under a new version name; a loader copies them into the serving store, and only then is the version pointer switched. Yesterday's version stays for a quick rollback.
**Cost.** Two copies exist for a while, and the loader must finish before the morning peak.
**Next.** The serving store must take 100,000 reads a second.

### Step 3 · Cut the lists by user

**Pressure.** 40 GB and 100,000 reads a second are more than one store node takes.
**Block.** B-hash-partition: list placed by a hash of the user id over 8 nodes, 5 GB and 12,500 reads a second each (D08). One request reads one node.
**Cost.** Adding nodes later moves most lists unless the store handles it; size for next year's users now.
**Next.** Something must turn a list into a page.

### Step 4 · A fleet of servers that filter and shape

**Pressure.** Each request needs the list read, bought items removed and item details joined: real work, at 100,000 a second.
**Block.** B-stateless-fleet: identical servers, none holding user state, behind a balancer. At 5,000 requests a second per server planned at 70 percent, ceil(100,000 ÷ 3,500) = 29 servers.
**Cost.** Every request now crosses the network to the store, a millisecond or so; the budget still has room.
**Next.** Many requests ask for the same few things.

### Step 5 · Keep the common answers in memory

**Pressure.** Item details and the lists of very active users are read again and again; the store and the item service see the same keys thousands of times a minute.
**Block.** B-cache-aside: each server keeps item details and a popular-items list in memory for 60 seconds. If 30 percent of list reads also hit, the store sees 100,000 × 0.7 = 70,000 a second, 8,750 a node.
**Cost.** Item prices in the cache can be a minute old; the price shown at checkout must come from the source.
**Next.** One slow node can still break the 50 ms promise.

### Step 6 · A deadline, and a default list

**Pressure.** One store node stalls; one request in eight waits, and the page waits with it.
**Block.** B-timeout: the server gives the store 30 ms; past that it returns the popular-items list it already holds in memory. F106 warns that fallback paths are rarely tested and can make outages worse; F108 adds that a fallback that must exist should be exercised as often as possible. So the default list is served to a small share of requests every minute, and its use is measured.
**Cost.** Users behind a slow node see generic suggestions; that is a quality loss, not an error.
**Next.** Nothing more of our own: lists are rebuilt nightly, so no copies need to agree and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| scoring off the request path | B-delayed-work | Amazon EventBridge Scheduler, AWS Batch |
| each night's lists as a version | B-object-storage | Amazon S3 |
| 100,000 list reads a second | B-hash-partition | DynamoDB |
| filtering and shaping | B-stateless-fleet | EC2 Auto Scaling or AWS Lambda behind a load balancer |
| repeated reads from memory | B-cache-aside | in-process cache, ElastiCache |
| 50 ms whatever happens | B-timeout | client timeouts in the server |

If the nightly batch fails, yesterday's version keeps serving; if a store node fails, its users get the default list until the store recovers.

## Alternatives not taken

- Live scoring with a small model: fresher, but 20,000 in flight needs a large fleet of scorers. It wins when freshness is worth that bill.
- Write the batch straight into the serving store: one copy fewer, but a bad batch damages serving. It wins for small sets loaded in minutes.
- Lists inside each server's memory: no store, but 40 GB in every server. It wins at a hundred thousand users.

## The six lenses, one line each

- Operational excellence: alarm on the batch's finish time and on the share of default lists served.
- Security: the lists hold user behaviour, so they are encrypted and readable only by the serving role.
- Reliability: two versions kept; a deadline on every read.
- Performance efficiency: a lookup instead of a 200 ms score.
- Cost optimization: scoring machines exist four hours a night.
- Sustainability: the batch runs where and when capacity is idle.

## Referee

Q03Little checks that the number in a system equals the arrival rate times the time in it, which gives the 20,000 in flight of Version 1. D08Hashing checks that user ids spread evenly over the 8 nodes. The cache and machine sums are proposed: sums.
