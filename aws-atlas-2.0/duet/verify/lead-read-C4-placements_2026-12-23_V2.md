<!-- V2 · 2026-12-23 15:41 CST -->
# The lead's read of what C4 questioned: eleven blocks, four steps, three types

Written by the lead on 2026-12-23 (V2 corrects one sentence of section 2: the second try is the one retry of the AR-07 page, not a hedged call), after C4's report (`duet/verify/C4-ladder-read.md`, sections 2 and 3). It answers the open item of `lead-read-duet-second-reads_2026-12-23_V2.md`. Two tests were used. First, the tables: in `rungs.csv` (column `adds`) and `blocks.csv` (column `needs`) a block must stand on the rung of the last block it needs or later, and on the rung of the first block that needs it or earlier; no block stands before one of its needs today (0 violations of 80 placed blocks). Second, the rung pages: for each block, the sentence in which its own rung page introduces it, because C4 judged the block pages and the rung pages give each block a reason of their own.

## 1. The eleven blocks

| block | now | C4 proposes | the tables allow it | how the rung page introduces it | the lead's call |
|---|---|---|---|---|---|
| B-least-privilege | AR-01 | AR-09 or off | yes | with the network boundary: two parts now talk, so each gets only the access it needs | keep; AR-09 uses it again for tenants |
| B-encryption-keys | AR-01 | AR-09 or off | yes | in the same sentence: data and keys kept apart, the keys under audit | keep with B-least-privilege |
| B-autoscaling | AR-02 | AR-06 | no: B-capacity-floor on AR-04 needs it, and it needs B-stateless-fleet on AR-02 | the fleet follows the day, once servers are stateless behind a balancer | keep |
| B-recovery-objectives | AR-04 | AR-01 | yes | "the targets become numbers": mechanisms first (backups on AR-01, zone failover on AR-04), then the objectives that say how much loss and downtime is acceptable | keep; the order mechanism first, objective second is a choice, and the owner may prefer the objective with the backups |
| B-range-partition | AR-05 | off the ladder | yes (no block needs it) | the alternative to the hash cut, named at the moment the cut is chosen | keep |
| B-hot-key-split | AR-05 | AR-06 | yes | hashing cannot help a famous author, whose key stays on one shard: the limit of the hash cut itself | keep |
| B-fan-out-read | AR-06 | AR-05 | yes | the few authors with a million followers are not copied: a reader's feed load adds their recent posts at read time (the hybrid half of fan-out on write) | keep; AF-18 lists it for the same reason |
| B-change-stream | AR-06 | AR-05 | no: it needs B-append-only-log, which stands on AR-06 | the fix for "store the post, then queue it, and a crash between the two loses the copies" | keep |
| B-delayed-work | AR-06 | off the ladder | yes | the page gives the product a post scheduled for tomorrow, stored with its due time | keep |
| B-outbox | AR-08 | AR-06 | yes | the general way to publish an event exactly when the data changed, beside atomic commit and saga | keep: AR-06 already solves the same two-step problem with the change stream, and AR-08 teaches the technique that works when the store has no stream |
| B-lease-fencing | AR-08 | AR-04 | no: it needs B-leader-election, which stands on AR-08 | an old leader that only paused must be refused by a rising token | keep |

Result: no placement changes. Three of C4's proposals cannot be carried out without changing the `needs` of a block or the placement of another (B-autoscaling, B-change-stream, B-lease-fencing). For the other eight, C4 asked where a block is first needed by a number of the walk, and the rung pages answer where the block is first taught: the two differ on purpose, and the pages say why. C4's reading stays useful where it points at a choice (the objectives after the mechanisms, the security pair on the first two-tier rung): those are for the owner's review of chapter 2.

One forward reference that the check does not see: the page of B-secondary-index (AR-05) says the index is usually updated from the change feed, but B-change-stream stands on AR-06 and is not among the `needs` of the index. The page explains the feed in a clause of its own, so it reads on its own; a stricter rule would drop the clause. Left as it is.

## 2. The four steps that C4 calls not forced

The steps are AR-00 to AR-01, AR-07 to AR-08, AR-08 to AR-09 and AR-09 to AR-10. Each is forced by a number, but not by the number that the rung before ended on: the availability target from 10,000 users (a business input of the model), a failover about once a month across the 33 shards of AR-06, the blast radius of one release, and distance with the loss of a whole Region. The `limit` of each rung gives its number and each page says in its opening section what is new. The honest statement now stands in `DESIGN-CH2.md` V10, section 6, beside the equal alternative that C4 found at AR-05 to AR-06 (one retry, with the arithmetic of the AR-07 page, would leave a feed load over 3 shards with a part missing 0.03 percent of the time instead of 2.97 percent slow, at the price of one more deadline for the loads that retried; so the write path is chosen for the cost of a feed load, not forced by the tail alone). Section 4 of the same file now has the inputs that only AR-10 uses (a user 8,000 km away, the 200 ms target, no rate for losing a Region), which C4 found missing.

## 3. The three types

- AF-18, Separate read model: B-fan-out-read stays in its blocks. The page of AR-06 uses read-time fan-out for the few famous authors inside the same design, so it is part of the type, and the `instead` (computing the answer at read time for everyone) is a different thing.
- AF-20, Leader and followers: `enters_at` stays AR-02. The pair exists there; its reads from followers come with the replicas of AR-03 and its safety with B-leader-election and B-lease-fencing on AR-08, as the `costs` already say. C4's point is fair for a reader who expects the whole shape at AR-02; a note in the row is the cheaper fix, left to the owner.
- AF-23, Merge-based multi-writer: B-versioned-store is one of the ten blocks off the ladder while the type enters at AR-10. No ladder block needs it, so the check is silent. Placing it on AR-10 would add a sentence to a page that has 52 words of room; left to the owner.

## 4. The seven missing types

Workflow orchestrator, gateway and backend for frontend, sidecar and service mesh, pooled or siloed tenancy, purpose-built stores, stateful partitioned actors, and offline-first client sync: none of them is added. Each would need a row in `families.csv`, blocks that exist, an `enters_at` and a picture, and the map of 24 types is checked against its pictures and counts in several places. They are a list for the owner, who decides whether the map grows.
