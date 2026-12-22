<!-- V2 · 2026-12-22 03:54 CST -->
# DS-018 · Live leaderboard

## The ask

Rank millions of players as their scores change, show the top of the board, and tell any one player where they stand, at once. The figures are invented and each is worked out.

- 10 million players, each with one score.
- 50,000 score changes a second at the peak of an evening.
- 20,000 requests a second for "my rank" and 20,000 for the top 100: with the 50,000 score changes, 90,000 operations a second at the peak (B-sizing).
- A score is never lost; a rank may be a second behind; an answer comes in under 50 ms.

proposed: steps a second on one ranked structure = 50000 × ⌈log2 10000000⌉ = 50000 × 24 = 1200000.

## Version 1: one machine

One database table holds player and score. The top 100 is a sort; a player's rank is a count of players with a higher score. For a club ladder it is perfect. It breaks on the count: "how many of 10 million are above me" scans millions of rows, 20,000 times a second.

## Then, one pressure at a time

### Step 1 · Keep the scores in order

**Pressure.** A rank is a count over 10 million rows; at 20,000 rank requests a second no scan can keep up.
**Block.** B-ranked-index: keep the players in a structure sorted by score, where each node counts what lies below it. A change costs about ⌈log2 10,000,000⌉ = 24 steps; the top 100 is a walk of 100 steps from the end; a player's rank is one walk down the counts. At 32 bytes a player, 10 million fit in 320 MB of memory.
**Cost.** The structure lives in memory, so a restart loses it. Ties need a rule, such as the earlier score first.
**Next.** Memory alone is not a safe home for scores.

### Step 2 · Durable first, ranked second

**Pressure.** A player's new high score must survive the loss of the ranking machine, which holds 320 MB that vanish on restart.
**Block.** B-write-policy: write-through in one order, store first, then the ranked structure. The score row is durable before the change is answered; the structure is a copy that can be rebuilt from the store.
**Cost.** Each change is two writes, and a rebuild of 10 million rows takes minutes during which ranks are missing. Two writers using two orders would leave the copies unequal, so every path uses the same one.
**Next.** The top of the board is asked for far more often than it changes.

### Step 3 · Cache the top of the board

**Pressure.** 20,000 requests a second for the same top 100, each a 100-step walk on the busy structure.
**Block.** B-cache-aside: keep the rendered top 100 in a cache with a lifetime of one second; the first request after it expires rebuilds it. The structure sees about one walk a second for the top instead of 20,000.
**Cost.** The top of the board is up to a second old. A player who just took first place sees it a moment late.
**Next.** 1.2 million steps a second still land on one structure.

### Step 4 · Split the players

**Pressure.** 50,000 changes × 24 steps = 1.2 million steps a second on one sorted structure, which must stay in one order on one machine.
**Block.** B-hash-partition: place each player on one of 10 shards by a hash of the player id; each shard keeps its own ranked structure for about a million players and takes 5,000 changes a second.
**Cost.** No shard knows a global rank any more: a player's rank is the sum of the counts above their score on every shard.
**Next.** Global answers now need every shard.

### Step 5 · Ask every shard, merge

**Pressure.** The top 100 and every player's rank now depend on all 10 shards.
**Block.** B-scatter-gather: the top 100 is each shard's top 100 merged, 1,000 candidates, cached as in step 3. A rank asks each shard how many players are above a score and adds the answers, with a deadline; a late shard gives an approximate rank, marked so.
**Cost.** Each rank request is 10 shard calls, 200,000 a second, and the capacity of scatter queries is that of one shard. When that is not enough, rank requests are served from a second copy of each shard.
**Next.** Nothing more of our own: one game, one Region, no seasons that reset, so no time windows and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| rank in about 24 steps | B-ranked-index | ElastiCache sorted sets |
| no score lost | B-write-policy | DynamoDB first, then the cache |
| a top 100 asked 20,000 times a second | B-cache-aside | ElastiCache |
| 50,000 changes a second | B-hash-partition | ElastiCache with 10 shards |
| global ranks from shards | B-scatter-gather | service code with a deadline |

When a shard's machine fails, its million players are missing from ranks until the shard is rebuilt from the store; answers meanwhile are marked partial. The weak spot is a rebuild during the evening peak.

## Alternatives not taken

- Rank in score bands: count players per band of 100 points and answer with a band, far cheaper, but "about rank 41,000" instead of 41,213. It wins when an exact rank does not matter below the top.
- Recompute ranks every minute in a batch: simple, but a minute late. It wins for a daily ladder.
- Shard by score range instead of player: the top lives on one shard, but a changing score moves a player between shards, and the top shard is hot. It wins when scores rarely change.

## The six lenses, one line each

- Operational excellence: watch the age of the cached top 100 and the share of partial ranks.
- Security: only the game servers may write scores; players may only read.
- Reliability: scores are durable in the store; the ranked copies can always be rebuilt.
- Performance efficiency: 24 steps per change and one cached walk a second for the top.
- Cost optimization: 320 MB of memory holds 10 million players; no disk on the read path.
- Sustainability: inactive players can drop out of the live board and be ranked on request.

## Referee

Q07FanOut checks that a request waiting on n parallel calls is slow more often as n grows, which is why the rank request has a deadline and marks late shards. D08Hashing checks that players spread evenly over shards. The step count and shard sums are proposed: sums.
