<!-- V6 · 2026-12-22 22:44 CST -->
# B-ranked-index · Ranked index

Layer 3 · level 3 · lenses: perf · keep or derive: KEEP

## The pressure

A game has 10,000,000 players and shows the top 10 after every match. A record store (B-record-store) keyed by player id answers "what is my score" in one read, but "who is tenth" means reading all 10,000,000 and sorting them. At thousands of matches a second that full scan never finishes before the next one starts.

## The block

**Picture.** A ladder with a rung for every score. A player moves to a new rung when the score changes, so the top is always the top rung and the tenth place is ten rungs down.

**Rule.**
- keep the items in a structure sorted by score: a balanced tree, a skip list (LC-1206) or a heap when only one end matters (LC-0703)
- insert, remove and move cost about log₂ n steps: ⌈log₂ 10,000,000⌉ = 24
- the top k is a walk of k steps from the end; the k-th item is a lookup when each node counts what is under it
- a median is two heaps, a low half and a high half, kept within one item of each other (LC-0295)

**Cost.** Every score change pays the log n move, and the index holds a second copy of every item beside the record itself.

**Breaks when.** Scores change faster than one ordered structure can absorb. At 50,000 updates a second × 24 steps = 1,200,000 steps a second, all on one structure that must stay in one order. Split it over m shards and each shard's top k is cheap, but the global top k then needs a merge of m × k candidates.

**Unlocks.** Nothing stands on it in the tree yet; LC-0295, LC-0347, LC-0432, LC-0703, LC-1244, LC-1834, LC-1912, LC-2353 and six more problems stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Order costs a little on every write so that reads by rank cost almost nothing. When reads by rank are rare, sorting on demand is cheaper.

**Fact** (AWS, dated). F457: The ElastiCache guide says Valkey and Redis OSS sorted sets keep each element unique and in order: every added element is re-ranked at once and placed in its numeric position, so the leaderboard's work moves from the application to the cluster. Its example adds players with ZADD, which overwrites a score if the player exists, lists them from the highest score with ZREVRANGEBYSCORE, and finds a rank with ZREVRANK, which counts from zero.

**Story** `[label: documented]` `[src: src-skip-lists-pugh]`. Pugh's skip list answers a problem with search trees: plain binary trees do badly on some insertion orders, and balanced trees avoid that only by rearranging themselves on every insert and delete. A skip list is a sorted linked list whose nodes get a random number of forward pointers, so randomness keeps the expected search cost logarithmic with simpler code (F513).

## On AWS

Pointers only: Amazon ElastiCache (sorted sets keep members ordered by a score) and Amazon DynamoDB (a secondary index whose sort key is the score, read in order inside one partition).

## In numbers

proposed: steps per update = ⌈log₂ n⌉, with n = 10,000,000 items, gives 24; at 50,000 updates a second that is 1,200,000 steps a second.

More drills: DR-061, DR-062.

## Referee

BkRankedIndex checks a tree with counts, a heap and two heaps against sorting everything. A randomised tree visits about 1.3 times log₂ n nodes. A score change must remove the old entry or the top 10 goes wrong. Each shard must keep k, not k ÷ m, or the global top k loses items.
