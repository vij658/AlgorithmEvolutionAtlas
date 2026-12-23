<!-- V2 · 2026-12-22 19:46 CST -->
# Job BR4: block referees for layer 4 (10 blocks)

**CLOSED on Tue 2026-12-22 at 19:47: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/4-B-*.md

## Why

Four blocks have a referee (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker); the other 86 have none. A referee is a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. This job writes the ten other blocks of layer 4 (splits). `BkConsistentHashing` is already there: read it first, because hash-partition and shard-map use the same ideas.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`.
3. For each block below, its page `text/4-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-fan-out-read | `BkFanOutRead` | A seeded follower graph with posts; the feed built at read time by merging the lists of the people followed | The feed equals a brute-force merge sorted by time; the cost of one read grows with the number followed, the cost of one write is 1 (count store operations); the page's amplification numbers (20 million and 2 million a second: read what they are) come out of rate × fan-out |
| B-fan-out-write | `BkFanOutWrite` | The same graph; each post copied into every follower's feed when it is written | The feeds equal those of `BkFanOutRead` on the same seeded data (two ways to one answer); the cost of one write = the number of followers, so a post by a very popular account is a very large burst (count it); a hybrid that copies for ordinary accounts and reads for popular ones gives the same feeds |
| B-hash-partition | `BkHashPartition` | One million seeded keys hashed into n lanes, then a skewed (Zipf-like) mix | Even spread: the busiest lane is within the mean + 6 standard deviations of a binomial; the least lane count whose busiest lane is under the limit is ⌈12,000 ÷ 700⌉ = 18 (page), by sweeping; going from 9 to 10 lanes by key mod n moves 90 percent of the keys, exactly (page); a skewed mix leaves the hottest lane far above the mean for two different hash functions |
| B-hot-key-split | `BkHotKeySplit` | One key taking most of the traffic, split into k sub-keys by a random suffix | Load per sub-key = rate ÷ k, and the least k that puts every part under the limit is the page's 15 (read its numbers); the parts add up to the total in every interleaving of writes; a read must gather all k parts (count them); the spread of writes over the parts is inside mean ± 6 standard deviations |
| B-location-index | `BkLocationIndex` | A grid of cells (geohash-like) over a seeded set of points; a search of the query's cell and its 8 neighbours; exact distance by the haversine formula | The cell width the page states (4.892 km at its precision) comes out of the grid you built; a search of 9 cells finds every point within one cell width of the query, with no miss, and an exact distance filter removes the false positives; searching only the query's own cell misses points near the edge (the broken variant). Do not touch placements (open question about DS-089) |
| B-range-partition | `BkRangePartition` | An ordered key space cut into ranges, a table of boundaries, and a split at a middle key | A one-week range query visits 1 store under range partitioning and 52 under hash (page); every key belongs to exactly one range after any sequence of seeded splits (exhaustive over the key universe); ranges stay contiguous and disjoint; time-ordered keys put all new writes on the newest range, one store, while hash spreads them (count writes per store) |
| B-scatter-gather | `BkScatterGather` | A query sent to n shards and merged; each shard slow with probability p; a hedged request after a delay | The chance that at least one of 50 shards is slow = 1 − 0.99⁵⁰ = 39.5 percent (page): exact by enumeration for small n and by simulation for 50 within bounds; hedging lowers the tail (closed form against a simulation); the merged top k equals the answer from one big store; every query touches every shard, so the capacity of the tier is one shard's capacity |
| B-secondary-index | `BkSecondaryIndex` | A base table by primary key and an index by another attribute, written together and written later | A write costs 1 + k writes with k indexes (count them); an index query equals a scan; with an index that lags, a query can miss a new row or return a deleted one, for at most the lag (bound it exactly); updating the attribute must remove the old index entry (broken variant: leaves a stale entry) |
| B-shard-map | `BkShardMap` | A map from key to shard; moving a shard by copying it while writes continue, then catching up | The page's move time (5,000 s) and catch-up time (25 s) come out of a copy model: size ÷ copy rate, and the backlog written during the copy ÷ (copy rate − write rate); at every tick of a move each key has exactly one owner; a reader with an old map is redirected or refused, never given a wrong answer |
| B-unique-ids | `BkUniqueIds` | A generator of 41 + 10 + 12 bit ids (time, machine, sequence) with a clock you can step | 4,096 ids per millisecond per machine; 2⁴¹ ms ≈ 69.7 years (page); ids from one machine strictly increase; ids from many machines with different machine numbers never collide; when the clock steps back, a generator without a check repeats an id and the one with the check waits or refuses (the broken variant); ids sort by time across machines to within the clock skew |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR4`, then `start BR4` again). Write `/tmp/unsure.txt` and run `finish BR4`.
