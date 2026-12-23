<!-- V3 · 2026-12-23 08:41 CST -->
# DS-049 · Search engine

## The ask

Index billions of web documents and answer a keyword query with the ten best matches in under a second. New and changed documents should appear within a few hours. The figures are invented and each is worked out.

- 5,000,000,000 documents × 10 KB of text = 50 TB; the word index is about 30 percent of that, 15 TB.
- 50,000,000 searches a day is 50,000,000 / 86,400 = 579 a second, and 1,736 at three times the average.
- 10,000,000 documents change a day, 10,000,000 / 86,400 = 116 a second on average, but the crawler delivers them in bursts of 2,000 a second.
- Answer in under 1 s at the 99th percentile; survive the loss of any one machine.

DR-128 is the same sum as step 3: with 50 shards each fast 99 times in 100, 100 × (1 − 0.99^50) = 39.5 percent of searches wait for a slow one.

## Version 1: one machine

One server stores every document and, for a query, reads them all. It works for a few thousand pages. What breaks first is the reading: at 1 GB a second, one pass over 50 TB takes 50,000 s, almost 14 hours, for every search.

## Then, one pressure at a time

### Step 1 · Index by word

**Pressure.** A query that scans 50 TB takes 14 hours; it must take milliseconds.
**Block.** B-inverted-index: for each word keep the list of documents that contain it, so a query reads a few lists and merges them. B-secondary-index names its nature: it is a second arrangement of the same documents, built after each write, so it lags behind them.
**Cost.** 15 TB more to store, and a new document is not findable until the index has taken it in.
**Next.** The index is right, but 15 TB does not fit on one machine.

### Step 2 · Split the index by document

**Pressure.** 15 TB against, say, 400 GB of fast storage per machine, filled to 75 percent (invented), which is 300 GB: 15,000 / 300 = 50 machines' worth.
**Block.** B-hash-partition: hash each document's id to one of 50 shards, so each shard holds the full word index for its own 1 TB of documents (50 TB ÷ 50), which is 300 GB of index (15 TB ÷ 50), and the load spreads evenly (D08).
**Cost.** Every query now concerns every shard, because any shard may hold a match. Cutting by word instead would send a query to few shards, but common words would make a few shards enormous and hot.
**Next.** A query must ask all 50.

### Step 3 · Ask every shard, merge the best

**Pressure.** 1,736 searches a second × 50 shards = 86,800 shard requests a second, and the slowest shard sets each answer's time: 39.5 percent of searches meet one.
**Block.** B-scatter-gather: send the query to all 50 shards in parallel, take the top 10 from each, merge the 500 candidates into a final 10. Set a deadline of 300 ms; if a shard has not answered by its 95th percentile time, send the same query to a second copy and take the first answer (F311).
**Cost.** About 5 percent more load for hedging, and an answer that may say it is partial when a shard is very late.
**Next.** Hedging needs a second copy of each shard, and the load needs more.

### Step 4 · Copies of every shard

**Pressure.** Each shard sees every query, 1,736 a second. If a copy answers 1,000 a second, one copy per shard cannot keep up, and one machine's loss blinds a fiftieth of the web.
**Block.** B-read-replica: each shard runs ceil(1,736 / 700) = 3 copies at 70 percent, spread over zones, all built from the same index updates in the same order. 50 shards × 3 = 150 machines.
**Cost.** Three times the machines, and a fresh document can appear on one copy seconds before another.
**Next.** Many searches repeat; the shards answer them again and again.

### Step 5 · Remember popular answers

**Pressure.** The same few thousand queries make a large share of traffic, and each costs 50 shard requests.
**Block.** B-cache-aside: look in a cache of query → top 10 first. At an invented 40 percent hit rate, 1,736 × 0.6 = 1,042 searches a second reach the shards, which ceil(1,042 / 700) = 2 copies could carry. Keep 3 anyway, because a lost cache sends the full 1,736 back.
**Cost.** A cached answer misses documents indexed after it was stored; a lifetime of a few minutes bounds that.
**Next.** The read side holds; the write side arrives in bursts.

### Step 6 · A buffer for the crawler

**Pressure.** The crawler sends 2,000 documents a second for an hour; if the indexers take 500, the shards are swamped or documents are dropped.
**Block.** B-queue: the crawler adds to a queue and indexers take from it at their own pace. One hour leaves (2,000 − 500) × 3,600 = 5,400,000 waiting, which drains at 500 − 116 = 384 a second in about 3.9 hours, inside "a few hours". The age of the oldest message is the index's freshness.
**Cost.** A document waits up to 3.9 hours after a burst, and the indexer must cope with the same document twice, which simply re-indexes it.
**Next.** Nothing more: ranking quality is outside this ask, and no agreement is needed because each document has one owner shard.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| keyword lookup without scanning | B-inverted-index, B-secondary-index | OpenSearch Service |
| 15 TB spread over many machines | B-hash-partition | OpenSearch shards |
| every shard asked, answers merged | B-scatter-gather | OpenSearch Service |
| capacity and copies per shard | B-read-replica | OpenSearch replica shards over three zones |
| popular answers kept | B-cache-aside | ElastiCache |
| crawler bursts absorbed | B-queue | SQS |

When one machine fails, each of its shards still has two copies, which take its third of the load at about 1,736 / 2 = 868 a second each, above the 700 target but below the 1,000 limit.

## Alternatives not taken

- Split the index by word: a query touches only the shards of its words, but common words make a few shards hot. It wins for rare-word lookups such as product codes.
- One copy per shard and no hedging: a third of the machines, but 39.5 percent of searches wait on a slow shard. It wins for internal search where a slow answer is fine.
- Rebuild the index nightly: simple, but news a day late. It wins for an archive.

## The six lenses, one line each

- Operational excellence: watch the 99th percentile per shard and the age of the oldest queued document.
- Security: the index respects each document's visibility; private documents go to a separate index.
- Reliability: three copies per shard across zones, a deadline, and partial answers labelled as such.
- Performance efficiency: hedging after the 95th percentile cuts the tail for about 5 percent more load.
- Cost optimization: the cache is what would let a third copy go, once the cold-cache day is planned for.
- Sustainability: drop documents nobody has found in a year from the hot index.

## Referee

Q07FanOut checks that a request waiting for n parallel calls is slow with probability one minus (1 − p) to the n, which gives the 39.5 percent. D08Hashing checks that a good hash spreads a million keys evenly over buckets, which is why document ids, not words, cut the index. The shard sizes, cache hit rate and drain time are proposed: sums.
