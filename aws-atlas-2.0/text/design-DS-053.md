<!-- V4 · 2026-12-23 08:52 CST -->
# DS-053 · Hot partition

## The ask

A social app stores posts and their like counts in a table split over shards. A celebrity posts, and that one post draws most of the traffic: everyone reads it and thousands like it each second. Keep its shard alive without slowing everyone else. The figures are invented and each is worked out.

- The app takes 12,000 writes a second at the peak, the celebrity's likes included; a shard takes 1,000, planned at 70 percent.
- The celebrity's post draws 30,000 reads a second and 10,000 likes a second, all on one key.
- Ordinary posts must not slow down, and a like may show in the count a second or two late.

DR-019 is the same sum as step 1: ceil(12,000 / (1,000 × 0.7)) = 18 shards. DR-126 is the same sum as step 3: 15 sub-keys.

## Version 1: one machine

One database holds every post and its count; a like adds one to the post's row. It works for a small app. What breaks first is the total: 12,000 writes a second against 1,000 on one machine. Splitting the table fixes that, and splitting is where the celebrity problem begins.

## Then, one pressure at a time

### Step 1 · Split the table by hash

**Pressure.** 12,000 writes a second against 1,000 per machine.
**Block.** B-hash-partition: hash each post's id to one of ceil(12,000 / 700) = 18 shards, about 667 writes a second each when the load spreads.
**Cost.** A single key cannot be spread by any hash: the celebrity's post lives on one shard, which now faces 10,000 likes plus its ordinary (12,000 − 10,000) ÷ 18 = 111, more than ten times its limit (D08). A key with 30 percent of the traffic over 10 shards already makes the hottest one 3.7 times the average (DR-050).
**Next.** The reads are the larger flood, and the easier one.

### Step 2 · Serve the reads from a cache

**Pressure.** 30,000 reads a second of one post land on one shard that takes 1,000.
**Block.** B-cache-aside: put the post and its count in a cache with a 1 s lifetime. The shard then sees one read of that key a second, however many readers there are.
**Cost.** The count shown can be a second old, inside the ask. A cache node holding one very hot key is itself a hot spot; keep a copy of that entry on each application server for the same second.
**Next.** The likes are writes; a cache does not absorb them.

### Step 3 · Split the hot key into pieces

**Pressure.** 10,000 likes a second add to one row on one shard.
**Block.** B-hot-key-split: split the post's counter into k = ceil(10,000 / 700) = 15 sub-keys, post#0 to post#14. Each like adds one to a sub-key chosen at random, about 10,000 / 15 = 667 a second each. The count is the sum of the 15, read through the 1 s cache.
**Cost.** A read of the true count costs 15 lookups, and the list of hot keys must be kept current, since splitting every key would multiply every read by 15.
**Next.** Fifteen pieces are only useful if they land on fifteen different shards.

### Step 4 · Put the pieces on separate shards

**Pressure.** Hashing 15 sub-keys over 18 shards puts them on only about 18 × (1 − (17/18)^15) = 10.4 shards on average, so some shards get two pieces, 1,333 a second, over their limit.
**Block.** B-shard-map: for the keys on the hot list, a small versioned map places each sub-key on a named shard, 15 pieces on 15 different shards; clients cache the map and refresh it when a shard answers "not mine".
**Cost.** The map is one more store that every move depends on, and it must be updated within seconds of a new celebrity being found. Each of the 15 shards also carries its own ordinary 111 a second, so a piece sees 667 + 111 = 778, above the 700 planned and inside the 1,000 limit; 17 pieces of 588 would keep it at 699.
**Next.** Detection takes a minute or two; the next celebrity's first minute is unprotected.

### Step 5 · A ceiling on any single key

**Pressure.** A new hot key appears before the metrics name it: for those minutes its shard takes 10,000 a second again, and every other post on that shard slows with it.
**Block.** B-quota-throttle: each shard gives every key a token bucket of 700 writes a second; past it, the write is refused with a clear "slow down". The app keeps the like on the phone and resends it with a random backoff, so the count catches up once the key is split. DynamoDB now tracks a table's capacity use centrally as tokens that its request routers refill from every few seconds, replacing a scheme that raised a hot partition's share only after the table had been throttled, and it keeps per-partition token buckets as a second guard (F319). The ceiling here is per key, on purpose.
**Cost.** For a minute or two, some likes are delayed and counts lag; the client must hold and resend them.
**Next.** Nothing more: the reads are cached, the writes spread, and the ask needs no queue, agreement or second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 12,000 writes a second over many shards | B-hash-partition | DynamoDB |
| 30,000 reads of one post | B-cache-aside | ElastiCache, or DAX |
| 10,000 likes on one post | B-hot-key-split | DynamoDB items post#0 to post#14 |
| pieces on separate shards | B-shard-map | a small DynamoDB table holding the map |
| no single key sinks a shard | B-quota-throttle | the application's per-key token bucket |

When the next celebrity posts, the per-key ceiling protects the shard within a second, the metrics add the key to the hot list within minutes, the map spreads its 15 pieces, and the delayed likes arrive. Ordinary posts on that shard never see more than 700 a second from the hot key.

## Alternatives not taken

- Count likes in a stream and write the total once a second: one write a second instead of 10,000, but the stream adds a second part to run. It wins when every post's count is busy.
- More, smaller shards for everyone: lowers the average, not the hottest key, which stays on one shard. It wins when no single key dominates.
- A dedicated machine for celebrities: simple to explain, but the list of celebrities changes every hour. It wins when the hot set is fixed.

## The six lenses, one line each

- Operational excellence: a live list of the hottest keys per shard, and an alarm on throttled writes per key.
- Security: a bot that likes one post 1,000 times a second meets the same per-key ceiling.
- Reliability: no shard ever takes more than its limit from one key.
- Performance efficiency: reads cost one lookup a second per hot post; writes spread over 15 shards.
- Cost optimization: split only the keys on the hot list, not every key.
- Sustainability: the cached count spares 29,999 reads of every 30,000.

## Referee

D08Hashing checks that a good hash spreads a million distinct keys evenly while a skewed mix of requests does not, which is the whole problem here. Q08SpeedUp checks that serial work caps speed-up, so one key on one shard cannot gain from 18 shards. The sub-key count, the collision sum and the ceilings are proposed: sums.
