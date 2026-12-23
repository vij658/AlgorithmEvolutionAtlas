<!-- V2 · 2026-12-23 08:52 CST -->
# DS-052 · Cache stampede

## The ask

The front page of a news site is built from a database query and cached. Ten thousand readers a second ask for it. When its cache entry expires, every reader who misses runs the same query at once and the database falls over. Keep the database alive, on ordinary days and on the day the cache is lost. The figures are invented and each is worked out.

- 10,000 requests a second for one entry; rebuilding it takes a 200 ms query.
- The database has 50 workers for this kind of query: 50 / 0.2 = 250 rebuilds a second at most.
- There are 1,000 such hot entries, each with a 60 s lifetime.
- A page up to a minute old is fine; an error page is not.

DR-119 is the same sum as step 2, rate × rebuild time, at 5,000 a second: 1,000 callers.

## Version 1: one machine

The application reads the database on every request. At 10,000 a second and 200 ms each, 10,000 × 0.2 = 2,000 queries would be in flight against 50 workers. It does not work even on a quiet day; the cache is what makes this site possible at all, and that is why its failure is so sharp.

## Then, one pressure at a time

### Step 1 · Cache the page

**Pressure.** 2,000 queries in flight against 50 workers.
**Block.** B-cache-aside: look in the cache; on a miss read the database and fill the cache with a 60 s lifetime. On an ordinary second nearly every request is a hit, and the database rebuilds each entry once a minute.
**Cost.** The page may be a minute old, and the database is now protected only as long as the entry exists.
**Next.** At the moment of expiry, every reader misses together.

### Step 2 · One rebuild, not two thousand

**Pressure.** During the 200 ms rebuild, 10,000 × 0.2 = 2,000 readers miss and each runs the query. The database, at 250 a second, falls behind; the query slows to 2 s, and now 10,000 × 2 = 20,000 readers miss. Each slower rebuild lets more in (F510).
**Block.** B-stampede-guard: the first reader to miss takes a short-lived marker and rebuilds; every other reader is given the old page, kept a little past its lifetime, and does not touch the database. The marker itself expires after 1 s, in case its holder dies.
**Cost.** Readers see the old page for up to 200 ms longer, and the cache must keep entries past their nominal lifetime.
**Next.** One entry is safe; a thousand entries can still fall due together.

### Step 3 · Spread and renew before expiry

**Pressure.** The 1,000 hot entries were filled together when the cache started, so they all expire in the same second: 1,000 rebuilds against 250 a second is a 1,000 / 250 = 4 s queue, and readers of every hot page wait.
**Block.** B-eviction-ttl: add a random spread of plus or minus 10 percent, 6 s, to each lifetime, so the 1,000 rebuilds fall across 12 s, 1,000 / 12 = 83 a second, inside the 250. B-stampede-guard's early refresh: a reader may rebuild an entry shortly before it expires, with a chance that rises as expiry nears (F511), so most entries are renewed before anyone misses. The refresh load stays bounded at 1,000 / 60 = 17 rebuilds a second.
**Cost.** Some rebuilds happen a few seconds earlier than strictly needed: wasted but cheap work.
**Next.** All of this assumes the cache exists. A lost cache node is a stampede on every key at once.

### Step 4 · Refuse what the database cannot take

**Pressure.** A cache node is replaced and comes back empty: every hot entry misses at once, and the guards each let one rebuild through, 1,000 rebuilds plus every other key, against 250 a second.
**Block.** B-load-shedding: cap the rebuilds in flight at what the database can finish in time, 250 × 0.2 = 50 at once, and refuse the rest at the front with a clear busy answer, which the application turns into the last good page from a small local copy or a plain fallback page (F109). Warm a replaced node with the 1,000 hot entries before it takes traffic (F021).
**Cost.** For a minute after the loss, some readers get an older or plainer page. Refusal must happen before the costly query, not after.
**Next.** Nothing more: the ask is one store and one cache; splits, queues and agreement are not needed.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| the database sees about one rebuild per entry per minute | B-cache-aside | ElastiCache |
| one rebuild while the others get the old page | B-stampede-guard | ElastiCache with a short-lived marker key |
| hot entries do not expire together | B-eviction-ttl | ElastiCache lifetimes with a random spread |
| the database is never handed more than it can finish | B-load-shedding | the application's own limit in front of RDS |

On the worst expected day, a cache node lost at peak, the warm-up loads the hot entries first, the guards allow one rebuild per entry, the shed limit holds the database at 50 queries in flight, and readers meet an older page for about a minute rather than an error.

## Alternatives not taken

- Never expire: a background job rebuilds every hot entry on a timer. No reader ever misses, but the job must know which entries are hot, and the cold ones still stampede. It wins when the hot set is fixed and small.
- A longer lifetime: fewer rebuilds, but the page is older and the stampede, when it comes, is as large. It wins when freshness barely matters.
- A bigger database: survives one stampede, but the next one is bigger. It wins only when traffic is flat.

## The six lenses, one line each

- Operational excellence: alarm on the database's rebuild rate and on shed requests, not on cache memory.
- Security: the cached page holds nothing personal, so every reader may share it.
- Reliability: one rebuild per entry, spread expiry, a shed limit and a warm-up after a lost node.
- Performance efficiency: about 17 rebuilds a second serve 10,000 readers a second of each hot page.
- Cost optimization: the database is sized for rebuilds, not for readers.
- Sustainability: early refresh avoids rebuilding the same page two thousand times.

## Referee

Q04Queue runs a first-come first-served server under seeded random arrivals and shows waits climbing without bound near full load, which is the spiral of step 2. Q03Little checks that the number inside equals rate times time, which gives the 2,000 and 20,000 missing readers and the cap of 50. The spread and refresh figures are proposed: sums.
