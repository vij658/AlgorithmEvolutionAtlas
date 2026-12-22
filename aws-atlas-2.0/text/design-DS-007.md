<!-- V1 · 2026-12-21 21:47 CST -->
# DS-007 · Web crawler

## The ask

Fetch pages from the open web politely, keep them, and never fetch the same page twice in one pass. The figures are invented and each is worked out.

- One billion pages every ten days is 1,000,000,000 ÷ (10 × 86,400) = 1,157 pages a second.
- A fetch takes 2 s on average, because many sites are slow.
- A page is about 100 KB, so one pass stores 1,000,000,000 × 100 KB = 100 TB.
- Each page links to about 10 others, so 10 billion links are checked against what was already seen.
- Never ask one site for more than one page a second.

proposed: fetches in flight = 1000000000 ÷ (10 × 86400) × 2 = 2315 (Q03).

## Version 1: one machine

One program keeps a list of addresses to visit, takes the first, fetches it, saves it to disk, adds its links to the end of the list, and repeats. For a site of a few thousand pages it works. It breaks on time: one fetch at a time at 2 s each is half a page a second, and a billion pages would take 2,000,000,000 s, 63 years.

## Then, one pressure at a time

### Step 1 · Many fetchers, one line

**Pressure.** 1,157 pages a second at 2 s each means 2,315 fetches waiting on the network at once.
**Block.** B-queue and B-worker-pool: the addresses to visit form a queue, the frontier, and a pool of 2,315 workers, a few hundred per machine, each takes an address, fetches and reports back. Workers needed = rate × time held, 1,157 × 2.
**Cost.** If sites slow to 4 s a page, the same pool fetches half as much; watch the time per fetch, not only the queue length.
**Next.** The pages need a home.

### Step 2 · Keep the pages as objects

**Pressure.** 100 TB per pass will not fit on the fetchers, and a fetcher that dies would take its pages with it.
**Block.** B-object-storage: each page is put as one object under a key made from a hash of its address and the pass number; the fetcher keeps nothing of its own.
**Cost.** A page cannot be edited in place, only replaced; the indexer downstream reads whole objects.
**Next.** The same address arrives from many links.

### Step 3 · Fetch each address once

**Pressure.** 10 billion links a pass, most of them to pages already queued or fetched. Without a check, popular pages are fetched hundreds of times.
**Block.** B-idempotent-consumer: before an address enters the frontier, look up a fixed 8-byte hash of its cleaned form in a seen set and record it in the same step. A billion addresses at 8 bytes is 8 GB of hashes.
**Cost.** Two addresses that differ only in tracking tags are different strings; cleaning them is a rule we must write. Two different addresses with the same 8-byte hash would skip a page; the chance is tiny but not zero.
**Next.** 10 billion checks and a growing frontier do not fit one machine.

### Step 4 · Split by site

**Pressure.** 10 billion lookups in ten days is 11,574 a second against the seen set, and the frontier holds hundreds of millions of addresses.
**Block.** B-hash-partition: place both the frontier and the seen set by a hash of the site's name, not of the full address. All addresses of one site live on one partition.
**Cost.** A giant site is one partition, and its share of the frontier can be large. A link found on partition A for a site on partition B must be sent across.
**Next.** Having each site in one place makes politeness a local matter.

### Step 5 · One page a second per site

**Pressure.** 2,315 workers could all hit one site at once; a small site would fall over and block us.
**Block.** B-quota-throttle: a token bucket per site at one request a second, held on the site's own partition. A worker takes a token before fetching; a site with no token left goes back in line, and the worker takes another site.
**Cost.** A site with one million pages takes one million seconds, 11.6 days, longer than the ten-day pass, so big sites finish in the next pass. The frontier must interleave many sites, or workers sit idle.
**Next.** Nothing more of our own: the ask has no ranking and no ten-day freshness promise per page, so no scheduling by change rate and no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 1,157 pages a second | B-queue, B-worker-pool | SQS and an EC2 fleet of fetchers |
| 100 TB per pass | B-object-storage | S3 |
| each address fetched once | B-idempotent-consumer | DynamoDB seen set keyed by address hash |
| room for billions of links | B-hash-partition | DynamoDB partitioned by site |
| polite to every site | B-quota-throttle | a bucket per site in the partition's own store |

When a fetcher machine dies, its addresses go back to the queue because they were never marked done, and another worker takes them; the seen set makes that second try the only fetch. The weak spot is a giant site, whose politeness limit sets the length of the pass.

## Alternatives not taken

- A probabilistic seen set in memory: a fraction of the size, but a few new pages are wrongly skipped. It wins when missing one page in a million is acceptable.
- Partition by full address: perfect spread, but politeness then needs a shared counter per site across all partitions. It wins when no site is fetched twice in a second anyway.
- Rent a ready crawl: no fleet at all. It wins when freshness of a month is enough.

## The six lenses, one line each

- Operational excellence: watch pages a second, time per fetch and the share of sites waiting on a token.
- Security: fetchers run in their own network with no route to internal systems, since every page is untrusted.
- Reliability: a dead fetcher costs a few seconds; work returns to the queue.
- Performance efficiency: workers sized by rate × time, not by machine count.
- Cost optimization: store pages compressed and move last pass's pages to a colder class.
- Sustainability: skip pages whose content hash matches last pass and keep only one copy.

## Referee

Q03Little checks that the number in flight equals the arrival rate times the time each item stays, which gives the 2,315 workers. D08Hashing checks that distinct keys spread evenly while one heavy key cannot, which is why sites spread over partitions and a giant site stays one. The pass length for big sites is a proposed: sum.
