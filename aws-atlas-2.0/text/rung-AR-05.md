<!-- V4 · 2026-12-23 10:07 CST -->
# AR-05 · Split the data

## How we got here

At 1,685,985 users the rows fill the one primary, and a copy holds the same rows, so copies cannot help (D04). The data has to be cut into pieces, each on a pair of machines of its own that share nothing with the others. Notes places each note by its author, so a user's own page sits on one shard, and a feed, which gathers the notes of many authors, has to ask all of them.

## The design

The cut is a hash of the author's id (**B-hash-partition**): every client can work out the shard without asking anyone, a good hash spreads authors almost evenly (D08), and anything about one author goes to one shard. Cutting by ranges of ids instead (**B-range-partition**) would keep neighbours together, which Notes never asks for, and would send every new write to the newest range whenever the key grows with time. A hash mod n has a weakness: adding a shard moves most keys. So shards sit on a ring of positions and a new shard takes only its own share (**B-consistent-hashing**). Everyone must agree on who holds what, so a small versioned map lives in a strongly consistent store; clients keep a copy and refresh it when a shard answers "not mine", and a slice moves while the old shard still serves it (**B-shard-map**).

Placing by author has two costs. A note asked for by anything but its author, such as a tag, would need every shard, so a second copy of the rows is cut by that attribute and fed from the change feed; it lags, and every write costs more (**B-secondary-index**). A feed asks every shard in parallel and merges the best few, with a deadline and a partial answer in place of a long wait (**B-scatter-gather**). No single counter can hand out note ids now, so each machine builds one from the time, its own number and a count (**B-unique-ids**). Last, hashing cannot help a famous author, whose key stays on one shard however many exist; the key is split into sub-keys, written at random and read together (**B-hot-key-split**). On AWS, DynamoDB places items by a hash of the partition key and is designed for at most 1,000 write units a second in a partition (F443). Together this is the shared-nothing shard type.

## The numbers

These figures are assumptions of the walk, not facts about AWS. A call to a shard is slow one time in a hundred, which is invented.

- Rows: each shard holds 800 GB, so two hold 2 × 800,000 / 0.4745 = 3,371,970.5, the rows of 3,371,970 users (DR-318).
- Tail: a feed load calls each of S shards and is slow if any call is, so it is slow with chance 1 − 0.99^S: 1 − 0.99² = 0.0199 at 2 shards (DR-316) and 1 − 0.99³ = 0.029701 at 3, against the 2 percent allowed.
- The most shards that keep it within 2 percent, 0.99 to the power S ≥ 0.98: floor(ln 0.98 / ln 0.99) = floor(2.01) = 2 (DR-317).

So a third shard gives the rows room and breaks the tail. The breaking point is 3,371,970 users.

Shards add rows, not feeds. At the peak there are 3,371,970 × 24 × 3 / 86,400 = 2,810 feed loads a second; with 2 shards each asks both, 5,620 calls in all (DR-336), and each shard still answers 2,810, as one shard would.

Growth. Going from 2 shards to 3 by hash mod n, a key stays only if its hash mod 2 equals its hash mod 3, 2 residues of 6, so 4 of 6 keys, two thirds, move (DR-337); on a ring only the new shard's share, one third.

What if: store calls slow 0.5 percent of the time (DR-371).

## What breaks next

Q07 says a request that waits for n parallel calls is slow whenever any one is, so each shard added to hold more rows makes the feed load slower: 1.99 percent at two, 2.97 at three, 7.7 at eight. D08 says a hash cannot spread one key that carries much of the traffic, and a famous author is such a key. The way out is to stop asking every shard: AR-06 does the work when a post is written, so a feed load reads one shard again, and a post becomes about 200 inserts.

## Alternatives and skips

- A bigger machine, or a managed store that splits for you. A larger volume lifts the 1,685,985 of DR-313, and a managed store hides the map and the moves, at the price of its own limits (F443). Shard yourself when the numbers say one store cannot hold the load.
- Place each note by its reader instead, copying it to every follower's shard. A feed then reads one shard; that is AR-06.

## Referee

ArLadder lists every pattern of slow and quick calls for 1 to 16 shards and matches 1 − 0.99^S, finds that at most 2 shards keep slow loads within 2 percent, and counts the disk day by day to find two shards hold 3,371,970, twice one. The sums of DR-336 and DR-337 are drills that the check recomputes.
