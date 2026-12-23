<!-- V4 · 2026-12-23 09:05 CST -->
# DS-090 · Embedding index outgrows one machine

## The ask

An index of 500 million text embeddings no longer fits in one machine's memory. Spread it out so that a nearest-neighbour search still answers in 50 milliseconds. The figures are invented and each is worked out.

- 500,000,000 vectors × 768 numbers × 4 bytes = 1,536 GB of raw vectors; the search graph around them adds about half again: 1,536 × 1.5 = 2,304 GB (B-sizing).
- A machine has about 200 GB of memory to give the index.
- 3,000 searches a second at the peak, each wanting the 10 nearest vectors.
- 50 ms at the 99th percentile; a lost machine must not lose vectors or stop search.

proposed: shards = ceil(500000000 × 768 × 4 × 1.5 / 1000000000 / 200) = 12 (Q01; DR-019 is the same kind of ceiling sum).

## Version 1: one machine

One large machine keeps every vector in memory with a search graph over them, and a query walks the graph to its ten nearest. Up to a few tens of millions of vectors this is fast and simple. What breaks first is memory: 2,304 GB will not fit in 200 GB, and pushing the graph onto disk turns each step of the walk into a disk read, far past 50 ms.

## Then, one pressure at a time

### Step 1 · Count the machines

**Pressure.** 2,304 GB against 200 GB per machine.
**Block.** B-sizing: shards = ⌈2,304 ÷ 200⌉ = 12, each holding about 42 million vectors and 192 GB.
**Cost.** Twelve machines where there was one, and every number above rests on the 1.5 overhead of the graph; measure it on a real slice before buying.
**Next.** Which vector goes on which machine?

### Step 2 · Spread vectors by a hash of their id

**Pressure.** Placing vectors by topic would make some shards far fuller and busier than others.
**Block.** B-hash-partition: shard = hash of the vector's id mod 12 (the remainder after dividing by 12); a good hash puts 500 million ids almost evenly, about 41.7 million each (D08).
**Cost.** Neighbours of a query can sit on any shard, so no query can be sent to just one; and changing 12 to 16 by plain mod would move three quarters of the vectors.
**Next.** Every search must ask every shard.

### Step 3 · Ask all, merge the best ten

**Pressure.** The ten nearest could be anywhere among 12 shards; if each shard is slow 1 percent of the time, 1 − 0.99¹² = 11.4 percent of searches wait on a slow one (Q07).
**Block.** B-scatter-gather and B-ranked-index: send the query to all 12 shards in parallel, each returns its own ten, and a heap keeps the best ten of 120. If a shard has not answered by its 95th percentile time, ask its copy too and take whichever comes first.
**Cost.** The hedge adds about 5 percent load, and the whole cluster can take only as many searches a second as one shard can. The hedge shortens the slow end but does not remove it, so the 50 ms at the 99th percentile must be measured on a real slice before it is promised.
**Next.** One shard takes about 1,500 searches a second; the peak is 3,000.

### Step 4 · Copies for the read rate

**Pressure.** 3,000 searches a second, each reaching every shard, against 1,500 a shard.
**Block.** B-read-replica: each shard gets copies that apply the same additions in the same order (D04); copies per shard = ⌈3,000 ÷ (1,500 × 0.7)⌉ = 3, so 12 × 3 = 36 machines, and a search goes to any one copy of each shard.
**Cost.** A new vector reaches the copies a little later, so a just-added document may be missed for a few seconds; 36 machines is three times the memory bill.
**Next.** The index keeps growing; 12 shards will not be enough next year.

### Step 5 · Grow by moving slices, not everything

**Pressure.** Going from 12 to 16 shards by plain mod moves 75 percent of the vectors, about 1,728 GB, while searches continue.
**Block.** B-shard-map: the ids hash into 1,024 slices, and a small strongly consistent map says which shard holds each slice, with a version. Adding 4 shards moves a quarter of the slices: 2,304 × 4 ÷ 16 = 576 GB, about 144 GB to each new shard, 720 s each at 200 MB a second for the first copy of each shard, and 3 × 576 = 1,728 GB written in all once the two copies of Step 4 are filled; copy, catch up, switch the map, then delete.
**Cost.** The map is one more thing that must be right; a client with an old map asks the wrong shard and must refresh when told "not mine".
**Next.** Nothing more: no second Region is asked for, and search needs no agreement between shards.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 2.3 TB over machines of 200 GB | B-sizing, B-hash-partition | OpenSearch Service with the k-NN plugin |
| ten nearest from all shards | B-scatter-gather, B-ranked-index | OpenSearch Service shards |
| 3,000 searches a second | B-read-replica | OpenSearch Service replica shards |
| growth without a full reshuffle | B-shard-map | OpenSearch Service index settings |

When one machine fails, its shard is still served by two other copies, and search capacity drops by a third for that shard until a replacement copies 192 GB back. Spreading the three copies over three zones keeps a zone loss from taking a whole shard.

## Alternatives not taken

- Compress each number to one byte: the vectors fall from 1,536 GB to 384 GB, and with the graph taken as unchanged at 768 GB the total is 1,152 GB, so ⌈1,152 ÷ 200⌉ = 6 shards instead of 12, a little less accurate. It wins when recall (the share of the true ten nearest that a search finds) can drop slightly; it can also be added to this design.
- Place vectors by topic, in cells as B-location-index cuts a map, so a query asks a few shards: less fan-out, but busy topics make hot shards. It wins when queries carry a clear topic filter.
- Keep the graph on fast disks: far less memory, slower walks. It wins with a budget of hundreds of milliseconds.

## The six lenses, one line each

- Operational excellence: alarm on the slowest shard's 99th percentile, not only on the average.
- Security: vectors are derived from text and can leak it, so the index has the same access rules as the documents.
- Reliability: three copies per shard over three zones; a missing shard gives a marked partial answer.
- Performance efficiency: shards sized to memory, copies sized to the read rate, hedges for the tail.
- Cost optimization: try one-byte numbers before buying more memory.
- Sustainability: 36 machines run all day, so remove vectors of deleted documents promptly.

## Referee

Q07FanOut checks that waiting on n parallel calls is slow with chance 1 − (1 − p)ⁿ, which gives the 11.4 percent. D08Hashing checks that a good hash spreads distinct keys evenly. The memory and move sums are proposed: sums.
