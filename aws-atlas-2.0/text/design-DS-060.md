<!-- V5 · 2026-12-23 15:00 CST -->
# DS-060 · Game leaderboard with friends and seasons

## The ask

A mobile game has 30,000,000 players. Show each player their rank among everyone and among their friends, update it within 5 seconds of a match, and start everyone from zero each season. The figures are invented and each is worked out.

- 30,000,000 players at about 64 bytes an entry is 30,000,000 × 64 = 1.92 GB: one machine's memory.
- Each player finishes 10 matches a day: 300,000,000 score changes, 3,472 a second, and 10,417 at three times the average.
- Each player has about 100 friends; friends boards are opened 4,000 times a second.
- At the end of a tournament, 300,000 results arrive within 10 s.

DR-061 is the same sum as step 1: ceil(log₂ 30,000,000) = 25 steps to place one score; DR-062 sizes the same kind of board at 10,000,000 players.

## Version 1: one machine

One database table holds player and score; a player's rank is "count the players with a higher score". It works for a game with a few thousand players. What breaks first is the count: each rank request scans up to 30,000,000 rows, and players ask for their rank after every match.

## Then, one pressure at a time

### Step 1 · Keep players sorted by score

**Pressure.** Counting 30,000,000 rows per request, thousands of times a second.
**Block.** B-ranked-index: keep entries in a structure sorted by score where each node counts what lies under it. Placing a new score takes about 25 steps, a player's rank is one lookup, and the top 100 is a walk of 100 steps from the end.
**Cost.** Every score change pays the 25-step move, and the board is a second copy of every score beside the player's record.
**Next.** The board answers fast; the player records behind it are 30,000,000 rows of their own.

### Step 2 · Split the player records

**Pressure.** 10,417 score writes a second plus friend lists and season history, against one database that takes 1,000 writes.
**Block.** B-hash-partition: player records, with season score and friend list, are spread by a hash of the player id over ceil(10,417 / 700) = 15 stores, 694 writes a second each, so a player's own data is one read on one store.
**Cost.** Anything across players, such as a friends board, now asks many stores.
**Next.** The sorted board is still one structure on one machine.

### Step 3 · Split the board and add up the ranks

**Pressure.** Each change moves through one ordered structure; if one board node keeps up with 4,000 updates a second (invented), the peak of 10,417 needs more than one. Players also ask for their rank after every match, so up to 10,417 rank requests a second arrive as well.
**Block.** B-hash-partition again, for the board: ceil(10,417 / 2,800) = 4 board shards by player hash, 2,604 updates a second each. B-scatter-gather: a global rank is the sum, over the 4 shards, of the players above that score in each; the top 100 merges each shard's top 100, 400 candidates.
**Cost.** Each rank request asks 4 shards and waits for the slowest, and an answer is only as fresh as the slowest shard. Splitting shares the updates, not the ranks: every rank request reaches all 4 shards, so each shard sees up to 10,417 lookups a second beside its 2,604 updates, 2,604 + 10,417 = 13,021 operations against the 4,000 a node takes. Each shard therefore keeps a copy that applies its updates in the same order and answers the lookups. A lookup reads one path and changes nothing, so say a copy answers 20,000 a second (invented): 10,417 is 52 percent of that, under the 70 percent a node is planned at, and the primary keeps only its updates. A copy is a moment behind its primary, well inside the 5 seconds.
**Next.** Ranks among friends are a different question.

### Step 4 · Friends boards by reading, cached for 5 seconds

**Pressure.** A friends board needs 100 friends' scores: 4,000 boards a second × 100 = 400,000 lookups a second.
**Block.** B-fan-out-read: read the 100 friends' scores from their stores in parallel and sort them; with only 100 entries the sort is trivial. The 400,000 lookups spread over the 15 stores are 400,000 / 15 = 26,667 a second each, 53 percent of an invented 50,000 reads a second a store (reads are far cheaper than the 1,000 writes). B-cache-aside: keep each player's friends board for 5 s, the freshness the ask allows, so a player who refreshes ten times pays for one build.
**Cost.** A friends board can be 5 s old, and one slow store delays the whole board; show what has arrived when a short deadline passes.
**Next.** Updates arrive smoothly on most days, but not at the end of a tournament.

### Step 5 · A buffer for result bursts

**Pressure.** 300,000 results in 10 s is 30,000 a second against 4 × 4,000 = 16,000 the board shards take.
**Block.** B-queue: results go into a queue and the shards take them at their own pace. The burst leaves (30,000 − 16,000) × 10 = 140,000 waiting, cleared in 140,000 / 16,000 = 8.75 s, so the last players of a tournament see their rank about 9 s late.
**Cost.** On that one minute the 5-second promise slips to about 9; the age of the oldest result is the number to watch. Rank lookups follow the results: a player asks once their result is applied, so each shard's copy sees the drain rate, 16,000 lookups a second, 80 percent of its 20,000, over the 70 percent plan but under the limit, for those 19 seconds or so.
**Next.** Then the season ends.

### Step 6 · Season reset at a stored time

**Pressure.** Resetting 30,000,000 entries at midnight, and telling every player their final rank at once, is 30,000,000 messages in one instant.
**Block.** B-delayed-work: the season's end is stored as a time in universal time. At that moment the game starts a new, empty board under a new season key, so nothing is deleted at midnight; the final-rank messages are spread over 10 minutes, 30,000,000 / 600 = 50,000 a second, and the old board is archived later.
**Cost.** For a few seconds around midnight some players see the old season, and the scheduler must cope with firing twice: a second start of the same season key changes nothing.
**Next.** Nothing more: no Region failover or cheat detection is in this ask.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| rank and top 100 without scanning | B-ranked-index | ElastiCache sorted sets |
| player records spread out | B-hash-partition | DynamoDB |
| a board in 4 shards, ranks summed | B-scatter-gather | the game service's own code over ElastiCache, a replica per shard for lookups |
| friends boards within 5 s | B-fan-out-read, B-cache-aside | DynamoDB reads, ElastiCache |
| tournament bursts absorbed | B-queue | SQS |
| a clean start each season | B-delayed-work | EventBridge Scheduler |

If the primary of one board shard fails, its copy still answers ranks and takes over the updates; if both are lost, a quarter of players have no rank and every other rank misses those players until the shard is rebuilt from the player records; friends boards, read from the records, keep working.

## Alternatives not taken

- Recompute every rank once a minute in a batch: simple, but the 5-second promise breaks. It wins for daily boards.
- Friends boards written on each match: reads are cheap, but one score goes to 100 lists. It wins when boards are opened far more than matches end.
- Approximate global ranks in score buckets ("top 3 percent"): one counter per bucket, but no exact rank. It wins below the top 10,000, where nobody checks.

## The six lenses, one line each

- Operational excellence: watch queue age and the 99th percentile of rank requests per shard.
- Security: scores come only from the game server, never from the phone.
- Reliability: player records are the truth; any board shard can be rebuilt from them.
- Performance efficiency: 25 steps per change and one lookup per rank.
- Cost optimization: 1.92 GB of board fits in memory, so the nodes are small; the peak sets their number, 4 shards with a copy each.
- Sustainability: archive old seasons to cheaper storage instead of keeping them in memory.

## Referee

Q07FanOut checks that a request waiting for n parallel calls is slow with probability one minus (1 − p) to the n, which is why a friends board has a deadline. Q04Queue shows waits climbing near full load, which is why the burst waits in a queue rather than at the shards. The shard count, the lookups per copy, drain time and reset rate are proposed: sums.
