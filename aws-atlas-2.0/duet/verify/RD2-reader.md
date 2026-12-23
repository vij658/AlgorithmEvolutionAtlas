<!-- V1 · 2026-12-23 14:25 CST -->
# RD2: a newcomer's read of the block pages of layers 4 and 5

The reader knows ordinary arithmetic and web applications, has read the 24 axiom statements once and the Rule bullets of layers 1 to 3, and reads the 24 pages below in order. No page was changed. Quotes are at most 12 words.

## Verdicts

text/4-B-hash-partition.md | small
text/4-B-range-partition.md | small
text/4-B-consistent-hashing.md | small
text/4-B-hot-key-split.md | small
text/4-B-shard-map.md | small
text/4-B-secondary-index.md | small

not read yet: 18 pages, from text/4-B-fan-out-write.md on (this is a checkpoint)

## Issues

| page | kind | where | quote | why a newcomer stops | a fix in your own words (40 words at most) |
|---|---|---|---|---|---|
| 4-B-hash-partition | TERM | header line | "level 3 · lenses: perf · keep or derive: KEEP" | The header words level, lens, KEEP and DERIVE appear on every page, and no axiom or page says what they mean, so the reader cannot use them. | Explain the four header fields once, for example in a short key on the first block page or the reading guide, and point to it. |
| 4-B-hash-partition | TERM | Story | "give the item to the next node clockwise" | The ring and "clockwise" are first explained two pages later, on B-consistent-hashing; here the page has only taught hash mod n, so the Story describes a different scheme than the Rule. | Say that Dynamo used the ring of the next block but one, or move this Story to B-consistent-hashing and give this page a story about hash mod n. |
| 4-B-hash-partition | TERM | Fact | "an MD5 hash of the key picks the shard" | The page says store everywhere, then the Fact and DR-019 switch to shard; a newcomer may not see that a shard is one of the stores. | Add once that a shard, like a partition, is one of the n stores of the Rule. |
| 4-B-hash-partition | VAGUE | Breaks when | "within 5 percent of the mean in 96 runs of 100" | Runs of what? The page has not said that these figures come from repeated random placements, so the reader cannot check them. | Say that the figure comes from 100 simulated placements of the keys with random hashes, as the Referee does. |
| 4-B-hash-partition | VAGUE | Cost | "a cross-key promise is dearer" | Promise is not tied to anything; the reader has to guess that it means a transaction or a join across stores, and dearer by how much is never said. | Name it: a transaction or join that touches two stores needs both to answer (Q05) and is no longer one local step. |
| 4-B-range-partition | CLASH | Fact | "DynamoDB splits a table into partitions by key range" | The page before says DynamoDB places each item by a hash of its key; this Fact says by key range. Both can be true, but a newcomer reads a contradiction. | Add that the ranges are ranges of the hashed key, so DynamoDB hashes first and then cuts the hash space into ranges. |
| 4-B-range-partition | TERM | In numbers | "proposed: stores visited by a one-week query = 1" | The word proposed: is not explained, and the line is not a drill like the others, so the reader cannot tell whether it is checked. | Turn the line into a drill row or say what proposed means. |
| 4-B-range-partition | VAGUE | Referee | "10.4 times a limit of 5,000" | No limit of 5,000 writes per store appears anywhere on the page, so this figure comes from nowhere. | Give the 5,000 per store as a given in the Rule or the pressure, or drop it from the Referee line. |
| 4-B-range-partition | LEAP | Breaks when | "a few ranges are far more popular than others" | The Rule already says to split a range that is too hot, so the reader cannot see why popular ranges still break it. | Say that a split helps until the popular part is one key or one instant of time, which no split can cut. |
| 4-B-consistent-hashing | LEAP | Rule | "the spread falls to roughly 1 ÷ √100 = 10 percent" | The bullet before measures the largest share (2.9 times the average); this one measures a spread that is not defined, and the square root is not derived, so the reader cannot compare the two. | Say which measure (the typical gap from the average share) and give the largest share at 100 points too, so both lines use one yardstick. |
| 4-B-consistent-hashing | LEAP | Rule | "about 1 ÷ 10, so 1 TB moves instead of 9 TB" | With one point per store the same Rule says shares are very uneven, so the new store's share is a tenth only on average, or with many points. | Add that the tenth holds with many points per store; with one point the new store may take far more or far less. |
| 4-B-hot-key-split | TERM | Fact | "adaptive capacity applies to both on-demand and provisioned tables" | Adaptive capacity, on-demand and provisioned are not explained, and the Story leans on provisioned throughput to make its point. | One clause each: provisioned means the owner sets a rate in advance, on-demand means AWS follows the load; adaptive capacity is AWS moving spare rate to a busy partition. |
| 4-B-hot-key-split | VAGUE | Breaks when | "Fifty sub-keys break the 70 percent plan 15 times in 100" | The sentence packs two measures and two odds into one line, and the reader cannot tell how 50 sub-keys of 200 a second break a plan of 700. | Spell out that 4 of 50 sub-keys in one store make 800 a second, over 700, and that this happens in 15 of 100 placements. |
| 4-B-hot-key-split | VAGUE | Rule | "a list of them is kept and updated from the metrics" | Which metric, and what rate makes a key hot? The page gives the store limit but no threshold, so the reader cannot apply the rule. | Use the page's own givens: a key is hot when it alone takes more than 70 percent of one store's 1,000 writes a second. |
| 4-B-hot-key-split | TERM | Rule | "stored wherever its hash sends it" | Four pages now use store, shard, bucket and partition for one thing; this page uses bucket in the pressure and partition in the Fact. | Pick one word and say once that the others mean the same here. |
| 4-B-shard-map | FLOW | Rule | "a small store that is strongly consistent (B-quorum-store or B-replicated-log)" | The safety of the whole move leans on that store, and the reader meets it only later; strongly consistent has been seen only as a kind of DynamoDB read (M08). | Say in one line what the map store must promise (every read sees the newest version) and that a later block shows how to build one. |
| 4-B-shard-map | TERM | Logic | "at a point in the log that everyone agrees on" | No log has been introduced on this page or before it; the Rule talks of a versioned map, not a log. | Speak of the version number: the switch is one version change that every client and store sees in the same order (D04). |
| 4-B-shard-map | TERM | Breaks when | "or a lease with a fencing token" | The fencing token gets a gloss, but the lease does not, and the fix depends on both. | Add a clause: a lease is ownership for a fixed time that must be renewed, so an owner who goes silent loses it. |
| 4-B-shard-map | FLOW | Fact | "Each DynamoDB partition is designed for at most 3,000 read units" | The Fact is the same as on the page before and says nothing about maps, versions or moves, so the reader gains nothing here. | Use a Fact about how a store reports or handles moving partitions, or drop the Fact from this page. |
| 4-B-shard-map | TERM | Story | "a Chubby (lock service) file names the root tablet" | Chubby, root tablet and METADATA tablets arrive at once; lock service has been met but a lock service holding files has not. | Say that a small, always-agreed store holds the address of the first table, which is all the reader needs. |
| 4-B-secondary-index | TERM | Fact | "not available on global secondary indexes or on streams" | Global is explained only later, under On AWS, and streams are not explained at all. | Move the On AWS gloss of global and local before the Fact, and say that a stream here is the change feed of the Rule. |
| 4-B-secondary-index | TERM | Story | "or ran scatter-gather queries that slowed as data grew" | Scatter-gather is a block three pages later; here it carries the reason the old way failed. | Add a clause: ask every store and wait for all of them, so the cost grows with the number of stores. |
| 4-B-secondary-index | VAGUE | Rule | "it is usually updated from the base data's change feed" | Usually carries the claim that the index lags; the reader cannot tell when it does not lag. | Say when it is not: an index written in the same step as the base (a local index or a transaction) does not lag. |

counts: ok 0, small 6, big 0, issues 23
