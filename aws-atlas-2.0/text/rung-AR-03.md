<!-- V5 · 2026-12-23 10:07 CST -->
# AR-03 · Copies nearby

## How we got here

At 183,829 users the one database is full: every server asks it (Q08), and reads are 360 of its 376 milliseconds a user-day. So the next design keeps copies of what is read close to the servers. They would carry the load past a million users, but a different limit comes first.

## The design

Beside the program servers sits a cache, memory that holds the records read most (**B-cache-aside**): look there first; on a miss read the database, keep the value and return it; on a write change the database and delete the entry. The cache is smaller than the data, so it forgets what was used least recently, and each entry has a lifetime that bounds how old an answer can be (**B-eviction-ttl**). When a hot entry expires, many callers find it gone at once; one rebuilds it and the rest wait or take the old value (**B-stampede-guard**). The price is one more part in every read's path, answers that can be old, and the day a cold cache sends everything to the database at once (F021).

Reads that miss go to read replicas, copies that apply the primary's changes in the same order a moment later (**B-read-replica**). Read capacity grows with the copies and write capacity does not, and a user who has just written reads from the primary for a while, because a replica may be a little old. A write can treat the copies three ways (**B-write-policy**): write both and wait, write the database and drop the entry, or write the cache now and the database later. Notes drops the entry, in one order everywhere, because the third loses whatever was not yet flushed if the cache dies.

Photos change rarely, and a changed photo can get a new name, so caches near the users keep them and the object store sees only the misses (**B-edge-cache**); on AWS that is CloudFront, which keeps an object for the lifetime the origin sets, within its cache policy (F435). Sessions leave the database row for the cache, with an expiry equal to the idle timeout (**B-session-state**). Together this is a read-scaled design with an edge-served front.

## The numbers

These figures are assumptions of the walk, not facts about AWS. A user-day costs the database 24 page loads at 12 ms, 72 small reads at 1 ms and 4 writes at 4 ms: 24 × 12 + 72 × 1 = 360 ms of reads and 4 × 4 = 16 ms of writes, 376 in all (AR-00).

- With 90 percent of the reads answered by the cache the database sees 0.1 × 360 + 16 = 52 ms, so its limit moves to 2.4 × 86,400 / (0.052 × 3) = 1,329,230.8: 1,329,230 users (DR-311).
- With replicas taking every read the primary does only the writes: 2.4 × 86,400 / (0.016 × 3) = 4,320,000 users (DR-312), a cap that no hit ratio can pass.

For 500,000 users the database may cost at most 2.4 × 86,400 / (500,000 × 3) = 0.13824 s, or 138.24 ms; each point of misses costs 3.6 ms, so 3.6 × (100 − hits) + 16 ≤ 138.24 gives hits ≥ 66.04 (DR-331), and the cache must hit 67 percent.

At 500,000 users load is no longer the trouble; availability is. A pair of each tier in one zone is up (1 − 0.001²) × (1 − 0.001999²) × (1 − 0.0003) = 0.999695 (DR-309); the 0.0003 for a whole zone is an invented figure, and the sum leaves out the cache and the edge, which only add parts to the path (Q05). That is down 2.67 hours a year (DR-310), or 160 minutes. The 99.99 percent target allows 0.0001 × 525,600 = 52.6 minutes, about a third of that, and it begins at 500,000 users. That is the breaking point: 500,000 users.

What if: DR-367.

## What breaks next

Q06 says copies multiply unavailability only if they fail independently, and M01 names the catch: a zone is one failure domain, a group of data centres that can lose power or network together. The servers, the cache, the replicas and the standby all sit in one zone, so one zone event takes every copy at once, and more copies there buy nothing. The caches also brought troubles of their own: answers as old as their lifetime, replicas that lag, and a cache in every request's path. The next rung, AR-04, spreads the copies over zones.

## Alternatives and skips

- Buy a bigger database machine. It wins when reads are few but heavy, because a cache helps only repeat reads, and it needs no new part.
- Precompute the answer when millions ask for the same thing (feeds filled on write, AR-06); a cache wins while the hot part fits in memory.
- Skip the edge cache. One origin is right while users sit near the Region; the edge pays when distance, not load, is the cost (Q02).

## Referee

ArLadder lists every up and down state of the seven parts and finds 2.67 hours a year. It finds the limits 1,329,230 and 4,320,000 by search, checks that no hit ratio from 0 to 100 passes the writes-only cap, and finds the 67 percent by trying each ratio in turn. DR-331 is recomputed by the check.
