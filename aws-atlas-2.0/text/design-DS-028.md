<!-- V4 · 2026-12-23 08:41 CST -->
# DS-028 · Distributed cache

## The ask

Spread a cache over many machines so that adding a machine, or losing one, costs only a small share of what is cached. The figures are invented and each is worked out.

- 100 million keys of about 1 KB: 100,000,000 × 1,000 = 100 GB, far more than one machine holds.
- 200,000 reads a second at the peak; the database behind can take about 20,000.
- 20 cache nodes of 5 million keys each; each node takes about 20,000 reads a second, planned at 70 percent, 14,000.
- At a 95 percent hit rate, 200,000 × 0.05 = 10,000 reads a second reach the database.

DR-018 is the same sum: reads that reach the store = rate × (1 − hit rate) = 200,000 × 0.05 = 10,000.

## Version 1: one machine

One cache server in front of the database, read by cache-aside: look in the cache, and on a miss read the database and fill the cache. What breaks first is size: 100 GB does not fit, and 200,000 reads a second is ten times what one node takes. And when that node restarts, all 200,000 reads fall on a database built for 20,000.

## Then, one pressure at a time

### Step 1 · Cut the keys by hash

**Pressure.** 100 GB and 200,000 reads a second need about 20 nodes.
**Block.** B-hash-partition: node = hash of the key mod 20 (the remainder after dividing the hash by 20), so each node holds about 5 million keys and takes 10,000 reads a second (D08), under its 14,000.
**Cost.** Adding a 21st node changes the answer for 20 ÷ 21 = 95 percent of keys. Almost the whole cache turns cold at once and the database gets about 190,000 misses a second.
**Next.** The cluster must be able to grow without forgetting.

### Step 2 · A ring instead of mod n

**Pressure.** Growing from 20 to 21 nodes empties 95 percent of the cache.
**Block.** B-consistent-hashing: keys and nodes sit on a ring and a key belongs to the next node clockwise, so a new node takes only 1 ÷ 21 = 4.8 percent of the keys, and a lost node hands only its own share to its neighbour (F300, F309). Each node sits at 100 points on the ring, which keeps the shares within about 10 percent of each other.
**Cost.** A lost node still turns its share cold: its 10,000 reads a second miss, adding 9,500 to the usual 10,000 at the database, 19,500 in all, just under its 20,000.
**Next.** Every client must place keys on the same ring.

### Step 3 · One map, with a version

**Pressure.** A client with an old view of the ring sends a key to the wrong node, misses, and fills a second copy that nobody will ever delete.
**Block.** B-shard-map: the ring is kept in a small, strongly consistent store with a version number; a node that is asked for a key it does not own answers "not mine, map version 18", and the client fetches the new map.
**Cost.** One more small store to run, and a short window after each change when some reads miss.
**Next.** Even with a perfect ring, one key can outgrow its node.

### Step 4 · Split the hot keys

**Pressure.** The front-page item is read 30,000 times a second, all on one node rated at 14,000.
**Block.** B-read-replica applied to cache keys: each key on the hot list is stored under k copies, key#0 to key#(k−1), each on its own node, with k = ceil(30,000 ÷ 5,500) = 6, because the other 170,000 reads leave each node about (200,000 − 30,000) ÷ 20 = 8,500 and a node planned for 14,000 has 5,500 to give; a reader picks one copy at random, and a write deletes all six. A split of the key into sub-keys is for a key written hot; this one is read hot.
**Cost.** Six copies to keep in step, and a hot list that must follow the traffic; a new hot key hurts until it is detected.
**Next.** The nodes fill up.

### Step 5 · Evict and expire

**Pressure.** Each node has room for its 5 million keys and no more; new keys arrive all day, and stale values must not live forever.
**Block.** B-eviction-ttl: a full node drops the least recently used key; every entry has a lifetime of 300 seconds plus a random few seconds, so entries filled together do not all expire together.
**Cost.** A value can be up to 300 seconds old, and a single bulk scan through the cache can push out the useful keys.
**Next.** Nothing more of our own: the cache holds no data that cannot be rebuilt, so it needs no copies that agree and no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| read path with the database behind | B-cache-aside | ElastiCache |
| 100 GB over 20 nodes | B-hash-partition | ElastiCache cluster with shards |
| growth and loss move little | B-consistent-hashing | client library with a hash ring |
| every client sees the same ring | B-shard-map | cluster topology kept by the service |
| one item read 30,000 times a second | B-read-replica | six copies of the key under different names |
| full nodes, bounded staleness | B-eviction-ttl | the cache's eviction policy and lifetimes |

When a node fails, 1 in 20 reads misses until its neighbour fills up, and the database rises from 10,000 to 19,500 reads a second. Losing two nodes at once would pass 20,000, so nodes are spread over zones and the database gets a guard against stampedes.

## Alternatives not taken

- Replicate every node: no cold share on loss, twice the memory. It wins when the database cannot take even 19,500 a second.
- A cache inside each application server: no network hop, but 20 copies that disagree and a tiny hit rate. It wins for a few thousand very hot keys.
- No cache, a bigger database: one truth, no staleness, at a much higher price for 200,000 reads a second.

## The six lenses, one line each

- Operational excellence: alarm on hit rate and on database reads, not on cache CPU.
- Security: the cache sits in a private network and requires authentication.
- Reliability: a lost node costs a twentieth of the keys, and the database is sized for it.
- Performance efficiency: memory answers 95 percent of reads.
- Cost optimization: hit rate is the number that pays; watch it before adding nodes.
- Sustainability: lifetimes and eviction keep only what is read.

## Referee

D08Hashing checks that distinct keys spread evenly over buckets while a skewed mix of requests does not, which is why Step 1 works and Step 4 is still needed. The miss and node sums are proposed: sums.
