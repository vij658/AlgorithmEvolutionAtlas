<!-- V2 · 2026-12-23 09:05 CST -->
# DS-100 · Fast reads worldwide with one write Region

## The ask

Users are on four continents. Reads must take under 100 milliseconds everywhere, while writes, 5 percent of traffic, may all go to one Region. Choose the least complex design that does it. The figures are invented and each is worked out.

- 20,000 requests a second worldwide: 19,000 reads and 1,000 writes (B-sizing).
- Light in fibre covers about 200 km a millisecond; a user 16,000 km from the one Region waits at least 2 × 16,000 ÷ 200 = 160 ms for a round trip, before any work (Q02).
- About 60 percent of reads are the same for everyone (catalogue pages, images); 40 percent are personal (a user's own orders).
- Reads under 100 ms at the 99th percentile; a user must see their own write at once.

DR-114 does the distance sum: 2 × 16,000 km at 200 km a millisecond = 0.16 s.

## Version 1: one machine

Everything runs in one Region near the company. Nearby users get answers in tens of milliseconds. What breaks first is distance, not load: a user on the far side of the world pays 160 ms for the round trip alone, so no amount of faster servers can bring their read under 100 ms.

## Then, one pressure at a time

### Step 1 · Shared reads from the edge

**Pressure.** 60 percent of reads, 11,400 a second, ask for the same public pages from 16,000 km away.
**Block.** B-edge-cache and B-dns: a name lookup sends each user to a nearby cache location, which answers from its copy while fresh and fetches from the Region on a miss; new versions get new names, so nothing needs removing.
**Cost.** A page meant for one user must never be stored there, or it leaks; the cache key must include language and device where the page changes with them. A miss from a far user pays up to 160 ms, and misses are 0.6 × (1 − hit rate) of all reads; the 99th percentile allows 1 percent, so the hit rate on public pages must be above 98.3 percent even if nothing else is slow, and it must be measured.
**Next.** The other 40 percent, 7,600 personal reads a second, still cross the world.

### Step 2 · Read copies on each continent

**Pressure.** 7,600 personal reads a second, a quarter of them 160 ms away from the data.
**Block.** B-multi-region and B-read-replica: the one write Region ships its changes to read copies in three other Regions, which apply them in the same order; each continent reads its nearest copy, 7,600 ÷ 4 = 1,900 a second each, and writes still go to the one Region.
**Cost.** Copies are behind by the lag, about a second; three more Regions of databases to pay for. A far user's write still pays 160 ms, which the ask allows.
**Next.** Users must reach the right copy, and leave a Region that fails.

### Step 3 · Send each user to the nearest healthy Region

**Pressure.** A user in Sydney sent to Europe pays the long trip again; a failed Region must be left within minutes.
**Block.** B-global-routing: route by measured latency to the nearest healthy Region; three failed checks 10 s apart drop a Region after 30 s, and a 60 s lifetime on the answer moves users within about 90 s.
**Cost.** The next-nearest Region is further, so during a failure some users read in more than 100 ms; the check must test the app's own path, not a shared dependency.
**Next.** A user who just wrote may read from a copy that has not yet seen the write.

### Step 4 · See your own write

**Pressure.** A user saves a change in Sydney, the write goes to the home Region in 160 ms, and the next read hits a Sydney copy a second behind: the change seems lost.
**Block.** B-read-replica: after a write, the reply carries the write's version; that user's reads for the next few seconds go to the home Region unless the local copy has reached that version. Only the 5 percent who just wrote pay the long trip; their reads can pass 100 ms and count against the same 1 percent, so the share of reads right after a write must be measured too.
**Cost.** The version token must travel with the user; a device that loses it falls back to the long read for a few seconds.
**Next.** Each regional copy takes 1,900 reads a second, mostly repeats.

### Step 5 · A cache beside each copy

**Pressure.** 1,900 personal reads a second per Region, many of the same few hot accounts, all on the copy's disk.
**Block.** B-cache-aside: look in an in-Region cache first, read the copy on a miss and fill the cache; at 90 percent hits, with 1 ms for a hit and 5 ms for a miss, the mean is 0.9 × 1 + 0.1 × 5 = 1.4 ms, and each copy sees 190 reads a second. A write deletes the entry in every Region's cache.
**Cost.** A missed delete leaves a stale entry until its lifetime ends, so entries live 60 s at most.
**Next.** Nothing more: one write Region needs no conflict resolution, and 1,000 writes a second fit one database, so no splitting.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| shared pages near every user | B-edge-cache, B-dns | CloudFront, Route 53 |
| personal reads on each continent | B-multi-region, B-read-replica | Aurora Global Database or DynamoDB global tables, read in each Region |
| nearest healthy Region | B-global-routing | Route 53 latency-based routing with health checks |
| see your own write | B-read-replica | version token checked by the app |
| fast repeat reads per Region | B-cache-aside | ElastiCache in each Region |

If a reading Region fails, its users move to the next nearest within 90 s and read more slowly but correctly. If the write Region fails, reads continue everywhere from the copies while writes stop until a copy is promoted, the price of the simple one-writer choice.

## Alternatives not taken

- Writes in every Region: writes become fast too, but two Regions can change the same record and need conflict rules. It wins when writes must be fast for everyone.
- Edge cache only: simplest, but personal reads still cross the world. It wins when almost every read is public.
- One Region with faster servers: no new parts, but 160 ms of distance cannot be engineered away. It wins when all users are on one continent.

## The six lenses, one line each

- Operational excellence: alarms on copy lag per Region and on the 99th percentile per continent.
- Security: private pages never cached at the edge; each Region holds the same access rules.
- Reliability: four Regions read, one writes, with a tested promotion of a copy.
- Performance efficiency: the edge and regional caches answer most reads within the continent.
- Cost optimization: three read Regions cost money; start with the busiest continents and add the rest as users grow.
- Sustainability: shared pages are served near users instead of crossing oceans.

## Referee

Q02Distance checks that a signal through a chain of fibre links takes at least the distance divided by about 200 km a millisecond, which gives the 160 ms. D04SameOrder checks that copies applying the same changes in the same order end equal. The cache and split sums are proposed: sums.
