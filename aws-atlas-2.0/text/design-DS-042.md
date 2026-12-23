<!-- V2 · 2026-12-23 08:41 CST -->
# DS-042 · Product catalogue

## The ask

Serve a page for every product in a large shop to shoppers everywhere while a pricing job changes prices every hour. A page may show a slightly old price; checkout must charge the current one. The figures are invented and each is worked out.

- 10,000,000 shoppers a day × 20 page views = 200,000,000 views, which is 200,000,000 / 86,400 = 2,315 a second, and 6,944 at three times the average (B-sizing).
- 5,000,000 products at about 4 KB each is 20 GB: one store holds it.
- Every price may change once an hour: 5,000,000 / 3,600 = 1,389 price writes a second if the job spreads them out.
- A page answers in under 200 ms, a shown price is never more than a minute old, and the loss of one Availability Zone is survived (M01).

DR-002 is the same sum: 10,000,000 × 20 / 86,400 × 3 = 6,944 views a second at the peak.

## Version 1: one machine

One server holds the program and the product table. Each view reads one record and fills a template; the pricing job writes into the same table. What breaks first is the read load: 6,944 views a second on one machine and one store, which is also a single point of failure.

## Then, one pressure at a time

### Step 1 · Many machines behind one name

**Pressure.** If one machine renders 1,000 pages a second (an invented figure), the peak needs ceil(6,944 / 700) = 10 machines run at 70 percent, and one machine cannot survive a zone.
**Block.** B-stateless-fleet and B-load-balancer: identical servers that keep nothing of their own, ten in each of two zones (20 in all) so that one zone alone carries the peak if the other is lost, behind one balancer name.
**Cost.** A balancer to run, twice the machines that the peak needs, and every server now asks the same table for every view.
**Next.** The fleet scales, but one table now takes 6,944 reads a second.

### Step 2 · Copies of the table for reading

**Pressure.** Say one store answers 2,000 operations a second, reads or writes (invented). The 1,389 price writes alone take 1,389 / 2,000 = 69 percent of one, and 6,944 reads are more than three times its whole 2,000.
**Block.** B-read-replica: the primary takes the 1,389 price writes and ships its log; four replicas apply it in the same order, so 6,944 reads become 6,944 / 4 = 1,736 each. B-record-store stays the one place a price is decided.
**Cost.** Each replica lags, so a page can show the old price for the lag. Checkout reads the primary, never a replica.
**Next.** Most views ask for the same small set of products, say 20,000 of the 5,000,000.

### Step 3 · Keep the popular products in memory

**Pressure.** Every view still costs a store read, although a small hot set of products takes most views.
**Block.** B-cache-aside: look in the cache, and on a miss read a replica and fill the cache. At 95 percent hits, 6,944 × 0.05 = 347 reads a second reach the replicas. B-eviction-ttl: each entry lives 60 s, which bounds staleness, and with 20,000 hot products the refresh load is at most 20,000 / 60 = 333 reads a second, however busy the shop is.
**Cost.** A shown price can be 60 s old. If the cache is lost the replicas take all 6,944 again, at 1,736 each, which is why step 2 stays.
**Next.** Far-away shoppers still wait.

### Step 4 · Copy pages near the shopper

**Pressure.** A shopper 8,000 km away pays 2 × 8,000 / 200 = 80 ms of round trip for light in fibre alone (Q02), before any work.
**Block.** B-edge-cache: a nearby location keeps each product page for 30 s. At 90 percent hits, 6,944 × 0.1 = 694 views a second reach the fleet, and after the cache only 694 × 0.05 = 35 reach a replica.
**Cost.** Anything personal, such as the cart, is fetched separately, or one shopper's page reaches another. The edge and the cache stack: a price can be 30 + 60 = 90 s old, past the one-minute rule.
**Next.** Copies must hear about a change instead of waiting it out.

### Step 5 · Announce each price change

**Pressure.** 1,389 price changes a second, and two layers of copies that would keep the old price for up to 90 s.
**Block.** B-pub-sub: the job publishes one "product changed" event per write. One subscriber deletes the cache entry so the next read refills it; others, such as the search index, take the same event without the job knowing. The edge keeps its 30 s life, since dropping 1,389 pages a second at every location would be slow and costly.
**Cost.** Say three subscribers, the cache delete, the search index and one more, make 1,389 × 3 = 4,167 deliveries a second. Delivery is at least once, and a second delete does no harm. A shown price is now at most the edge's 30 s plus the event's delay old, inside the minute; a lost event falls back to 30 + 60 = 90 s, so the age of the oldest event is alarmed.
**Next.** Nothing more of our own: 20 GB needs no split, the ask names no second Region, and the one store with replicas carries agreement.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 6,944 views a second, any server answers | B-stateless-fleet, B-load-balancer | EC2 Auto Scaling behind an Application Load Balancer |
| one place where a price is decided | B-record-store | Aurora or RDS primary |
| reads spread over copies | B-read-replica | Aurora replicas or RDS read replicas |
| popular products in memory, staleness bounded | B-cache-aside, B-eviction-ttl | ElastiCache |
| fast pages far away | B-edge-cache | CloudFront |
| copies told about price changes | B-pub-sub | SNS or EventBridge |

When a zone fails, the balancer stops sending to its servers, the other zone's replicas carry the reads and the primary fails over. The worst day adds a cold cache: four replicas carry all 6,944 views.

## Alternatives not taken

- Static pages rebuilt every hour: cheap to serve, but 5,000,000 pages an hour is a big rebuild. It wins when prices change daily.
- Replicas and no cache: fewer parts, more replicas. It wins when views spread over so many products that a cache would miss most of the time.
- A cache written by the pricing job: fresher, but the job then needs the cache up. It wins when staleness must be near zero.

## The six lenses, one line each

- Operational excellence: watch the hit rate, the replica lag and the age of the oldest price event.
- Security: only the pricing job may write prices; the edge stores no page that carries a shopper's data.
- Reliability: two zones for the fleet, replicas that can carry a cold cache, and a checkout that reads the primary.
- Performance efficiency: the edge and the cache answer nearly every view; the store sees about 35 a second.
- Cost optimization: replicas are sized for the cold-cache day: 6,944 / 2,000 = 3.5, so four, and three would not do.
- Sustainability: stop rendering products nobody viewed in a month.

## Referee

D04SameOrder checks that copies of a small ledger which apply the same operations in the same order end equal, even one that crashes and replays: the rule that lets a replica serve the catalogue. Q02Distance checks the fibre delay behind the 80 ms. The hit rates, the lifetimes and the staleness sums are proposed: sums.
