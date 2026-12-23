<!-- V7 · 2026-12-22 22:03 CST -->
# B-edge-cache · Edge cache

Layer 3 · level 4 · lenses: perf, cost · keep or derive: DERIVE

## The pressure

A user 16,000 km from the origin pays 2 × 16,000 ÷ 200,000 = 0.16 s for every round trip (Q02), and a page that needs three takes about half a second before anything is shown. No tuning of the origin removes that. The only cure is to have the answer nearby. A copy 1,000 km away costs 10 ms a trip.

## The block

**Picture.** Newsagents all over the country that each keep today's paper. Readers buy at the corner shop, and the printing works only supplies the shops.

**Rule.**
- a name lookup (B-dns) sends the user to a nearby cache location
- the location returns a stored response if it is still fresh by the response's own lifetime; if not, it fetches from the origin, stores, and returns
- the origin sees only the misses: at 20,000 requests a second and a 95 percent hit rate, 20,000 × 0.05 = 1,000 a second reach it
- to change a stored object either wait for its lifetime, ask all locations to drop it, or, best, give each new version a new name, so nothing needs removing

**Cost.** Staleness for the length of the lifetime, an invalidation that is slow and may be billed, and the risk of storing what must not be shared.

**Breaks when.** A response meant for one user is stored and served to others, which leaks it. Or the cache key leaves out something that changes the response, such as language or device, and one version is shown to everybody.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Distance is a floor on latency (Q02), so the only way to go below it is to move the data closer. A cache at the edge is cache-aside with the cache placed by geography.

**Fact** (AWS, dated). F435: CloudFront keeps an object in an edge cache for the origin's max-age or Expires time, held between the minimum and maximum TTL of the cache policy. When the origin sends neither, the default TTL applies, 24 hours if no cache policy is used. After the TTL passes, CloudFront asks the origin whether its copy is current: a 304 reply keeps it, a 200 reply replaces it. A rarely requested file may be dropped sooner.

**Story** `[label: documented]` `[src: src-akamai-2010]`. A July 2010 paper by Nygren, Sitaraman and Sun says Akamai pioneered content delivery networks more than a decade earlier, because the Internet was not built for the speed and reliability commercial sites need. No single network carries most of the access traffic, so Akamai put servers inside many networks near users (F512).

## On AWS

Pointers only: Amazon CloudFront (how long it keeps an object: F435). Look up how it keys its cache and how invalidation is billed.

## In numbers

DR-114: round trip = 2 × 16,000 ÷ 200,000 = 0.16 s; at 1,000 km 2 × 1,000 ÷ 200,000 = 0.01 s. Origin load = 20,000 × (1 − 0.95) = 1,000 a second, by the same sum as DR-018.

## Referee

Q02Distance sends packets over fibre links in an event simulation and checks that no round trip beats the distance floor (Q02). BkEdgeCache plays the fresh-or-fetch rule request by request: for steady traffic the lifetime fixes the hit ratio, 95 percent and 1,000 origin requests a second in the page's case. Staleness stays below the lifetime, a drop leaves a short window, a new file name none, and a key without the language or user serves one person's answer to others.
