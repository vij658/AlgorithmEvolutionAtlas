<!-- V6 · 2026-12-23 08:30 CST -->
# DS-001 · URL shortener

## The ask

Turn long web addresses into short ones and send each visitor to the right page. Reads outnumber writes a hundred to one, and there will be hundreds of millions of links. The figures are invented and each is worked out.

- 100 million new links a month is 100,000,000 / (30 × 86,400) = 38.6 a second, 116 at three times the average (B-sizing).
- Reads are a hundred times that: 3,858 redirects a second, 11,574 at the peak.
- 300 million links at about 200 bytes each is 60 GB.
- Seven characters from 62 letters and digits give 62^7 = 3.5 trillion codes; 300 million use one in 12,000.
- Redirect in under 50 ms at the 99th percentile, lose no saved link, survive the loss of one Availability Zone (M01).

proposed: peak reads per second = 100 × 100000000 / (30 × 86400) × 3 = 11574; in flight at 1 ms each = 11574 × 0.001 = 12 requests (Q03; DR-005 is the same sum).

## Version 1: one machine

One server holds a program and a two-column table, code and address. A request for a code looks it up and redirects; creating a link stores a new pair. What breaks first is not speed, since 12 in flight is small, but that there is one machine: its disk or power fails and every link dies at once, and each deploy takes the site down (Q05).

## Then, one pressure at a time

### Step 1 · Many machines, two zones

**Pressure.** One machine is one failure, and the ask names the loss of a zone.
**Block.** B-stateless-fleet and B-zone-spread: the program keeps nothing between requests, so any machine answers, in at least two zones.
**Cost.** A load balancer in front (B-load-balancer) with health checks; all state now sits in one table.
**Next.** Many machines now mint codes at once.

### Step 2 · Make the codes

**Pressure.** Two machines must never issue the same code, and a shared counter makes every write wait.
**Block.** B-unique-ids: a code is a machine number (10 bits) and that machine's count (31 bits) in base 62; 2^41 is below 62^7, so seven characters hold it. B-conditional-write for custom names: store the name only if it is not taken.
**Cost.** A machine claims its number with a conditional write and must never reuse a count; one machine's codes run in order, so a visitor can guess the next.
**Next.** Writes need no coordination; the reads, a hundred times busier, come next.

### Step 3 · Copy the hot rows

**Pressure.** 11,574 lookups a second hit the table, mostly for the same popular links.
**Block.** B-cache-aside: look in a cache first, read the table on a miss and fill the cache. At 95 percent hits, 579 a second reach the table. B-stampede-guard: when an entry is missing, one caller rebuilds it and the others wait or take the old value.
**Cost.** A changed link stays stale until its entry expires. A cold cache would send all 11,574 a second to the table, so warm it first or limit the work in flight (F021).
**Next.** The visitor is still far from the cache.

### Step 4 · Copy near the visitor

**Pressure.** A redirect across 8,000 km pays about 80 ms there and back (Q02).
**Block.** B-edge-cache: keep a popular redirect near the visitor for a short lifetime, 60 seconds. At 90 percent hits, 1,157 a second pass on and 58 reach the table.
**Cost.** A link removed for abuse lives on for the lifetime; answers that depend on the visitor must not be stored there. At 90 percent hits the other 10 percent still pay about 80 ms, so for a far visitor the 99th percentile stays near 80 ms until fewer than 1 percent of redirects miss.
**Next.** The table must outgrow one machine.

### Step 5 · Split the table

**Pressure.** The table is still one node: its loss loses every link, and ten times the links (600 GB) would all have to fit on it.
**Block.** B-hash-partition: place each row by a hash of its code, which spreads evenly (D08). B-quorum-store: each row has three copies and a write is acknowledged once two have it, so a saved link survives the loss of one copy (F317).
**Cost.** Listing one owner's links needs a second index. A viral link is one key on one partition; the cache and the edge absorb it.
**Next.** Nothing more of our own: the managed store supplies the copies and the agreement, and the ask has no click counts and no second Region, so no queue for counting and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| any machine answers, in two zones | B-stateless-fleet, B-zone-spread | EC2 Auto Scaling or Lambda behind a load balancer |
| codes that never repeat | B-unique-ids | a small DynamoDB table of machine numbers |
| custom names claimed once | B-conditional-write | DynamoDB condition expression |
| 11,574 lookups a second, cold starts | B-cache-aside, B-stampede-guard | ElastiCache |
| fast from anywhere | B-edge-cache | CloudFront |
| growth, node loss, no lost link | B-hash-partition, B-quorum-store | DynamoDB, which keeps copies in several zones (F317) |

When a zone fails, the load balancer stops sending to its machines and the rest carry the load. The weak spot is a cold cache: the table must survive the refill. For a far visitor the 50 ms goal at the 99th percentile holds only if fewer than 1 percent of redirects miss the edge, a hit rate of 99 percent or more; at 90 percent it is missed, so the edge hit rate is the number to raise.

## Alternatives not taken

- One relational table with an auto-increment code: simplest, but every write goes through one machine and codes run in order. It wins at a few hundred writes a second in one zone.
- The code is a hash of the address: the same address gets the same code, but two can collide. It wins when one address must map to one code.
- Everything from the edge, no cache layer: fewer parts, but a removed link lives on. It wins when links never change.

## The six lenses, one line each

- Operational excellence: alarms on the 99th percentile of redirect time and on errors; a dashboard for the hit rate.
- Security: creating a link needs a signed-in caller, a rate limit and a scan of the address; random codes if links are private.
- Reliability: two zones, a cache that may fail (the table answers, slower), a table with copies in several zones.
- Performance efficiency: the cache and the edge answer almost every read; the table sees about half of one percent.
- Cost optimization: edge hits are cheapest and 60 GB is small, so the hit rate is the number to watch.
- Sustainability: expire unused links and answer from the nearest copy.

## Referee

Q03Little checks that the average number inside a system equals the arrival rate times the time in it, which gives the 12 in flight. D08Hashing sends a million keys to buckets and checks that distinct keys spread evenly while a skewed mix of requests does not, which is why the cache and the edge sit in front of a viral link. No class checks the base-62 sums or the hit rates; those are proposed: sums.
