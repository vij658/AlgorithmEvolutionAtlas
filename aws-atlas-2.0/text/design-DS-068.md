<!-- V3 · 2026-12-22 03:54 CST -->
# DS-068 · Product search index kept fresh

## The ask

Keep a search index of 50 million products fresh: a change of price or stock shows in results within 30 seconds, and a full rebuild still runs once a week. The figures are invented and each is worked out.

- A tenth of the products change each day: 0.1 × 50,000,000 / 86,400 = 57.9 changes a second; on a sale day ten times that, 579.
- A product document of about 2 KB: 50,000,000 × 2,000 = 100 GB of index.
- 2,000 searches a second at the peak.
- A shopper must never see a sold-out product as in stock for long, and a change must never be lost.

proposed: changes a second on a sale day = 10 × 0.1 × 50000000 / 86400 = 579.

## Version 1: one machine

One database holds the products and answers searches with a text match on the name. With 50 million rows each search scans far too much, and every search competes with the price updates on the same machine. The first thing to break is the search time.

## Then, one pressure at a time

### Step 1 · A second shape for search

**Pressure.** 2,000 searches a second by words cannot be answered from a table organised by product id.
**Block.** B-secondary-index and B-inverted-index: the search index is a second organisation of the same products, by words (each word lists its products) and filters, kept in its own store and updated after the product store.
**Cost.** The index lags the product store, so a search can show the old price for a moment; the product page reads the store itself.
**Next.** The update must reach the index, and a crash between the two writes loses it.

### Step 2 · Never lose a change

**Pressure.** The product service writes the database and then tells the index; if it crashes between the two, the index keeps a wrong price until the weekly rebuild.
**Block.** B-outbox: in one local transaction the service writes the change and an outbox row; a relay reads the outbox, or the database's own change stream (B-change-stream), and publishes it, so the change and its message succeed or fail together.
**Cost.** A relay to run; the message may be published twice when the relay crashes after publishing.
**Next.** The index is not the only reader of these changes.

### Step 3 · One change, several readers

**Pressure.** The index, the product cache and the recommendation feed all need each change, and each fails on its own.
**Block.** B-pub-sub: the relay publishes each change to a topic; each reader has its own queue and its own pace.
**Cost.** A slow reader's queue grows; watch its age against the 30-second promise.
**Next.** Messages arrive twice and sometimes out of order.

### Step 4 · Apply only what is newer

**Pressure.** At 579 changes a second, two changes to one product can arrive in the wrong order, and the older price wins.
**Block.** B-versioned-store: every change carries the product's version number, which only rises. B-idempotent-consumer: the indexer applies a change only if its version is above the one indexed, so repeats and late arrivals are ignored.
**Cost.** The indexer reads the current version before each write; one extra lookup per change.
**Next.** 100 GB and 2,000 searches a second are too much for one index node.

### Step 5 · Split the index, ask every part

**Pressure.** One node holds all 100 GB with no room to grow and no copy, and every one of the 2,000 searches a second reads it.
**Block.** B-hash-partition: products go to 8 shards by a hash of the product id, 12.5 GB each. B-scatter-gather: a search goes to all 8 in parallel, takes the best few from each and merges them, with a deadline.
**Cost.** Every search becomes 8 requests, 2,000 × 8 = 16,000 shard requests a second, and waits for the slowest of 8 shards (Q07). Each shard still sees all 2,000 searches a second, so more shards do not add search capacity: copies of each shard do, and they let a search ask another when one is slow.
**Next.** The weekly rebuild must not lose the changes made while it runs.

### Step 6 · Rebuild beside the live index

**Pressure.** A full rebuild takes hours, and in that time about 57.9 × 3,600 = 208,440 changes arrive each hour.
**Block.** B-versioned-store again: build a new index from a snapshot taken at a known version, then replay the changes after that version from the topic, then switch searches to the new index by name.
**Cost.** Two full indexes for a few hours. The replay must use the same version rule as Step 4.
**Next.** Nothing more of our own: no Region failover or agreement between writers is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| search by words and filters | B-secondary-index | OpenSearch Service |
| no change lost | B-outbox | an outbox table in Aurora, read by a relay |
| several readers per change | B-pub-sub | SNS with SQS, or EventBridge |
| newer wins, repeats ignored | B-versioned-store, B-idempotent-consumer | version field in each document |
| 8 shards searched together | B-hash-partition, B-scatter-gather | OpenSearch shards and replicas |

If the indexer stops, searches keep answering from the last indexed state and the queue holds the changes; when it returns it catches up within minutes, and the version rule keeps the order right.

## Alternatives not taken

- Rebuild the whole index every 30 seconds: always consistent with the store, but 100 GB cannot be rebuilt that fast. It wins for a catalogue of a few thousand products.
- The service writes to the index directly after the database: no relay, but a crash between the writes loses changes. It wins when a wrong price for a week is harmless.

## The six lenses, one line each

- Operational excellence: alarm when the age of the oldest unindexed change passes 20 seconds, ahead of the 30-second promise.
- Security: the indexer may write the index and read the topic, nothing else; searches are read-only.
- Reliability: each shard has a copy in another zone; the weekly rebuild repairs any drift.
- Performance efficiency: 8 shards of 12.5 GB each answer in parallel; search capacity grows with the copies, not with more shards.
- Cost optimization: two indexes only during the rebuild; size the shards by the search peak.
- Sustainability: index only the fields searches use.

## Referee

Q07FanOut checks that a request waiting for n parallel calls is slow far more often than any one call, which is the price of asking all 8 shards. D04SameOrder checks that copies fed the same operations in the same order end equal and in different orders may not, which is why the version rule decides the order. The change rates are proposed: sums.
