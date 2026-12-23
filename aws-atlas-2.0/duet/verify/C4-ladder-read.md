<!-- V2 · 2026-12-23 14:14 CST -->
# C4: a second reader for the skeleton of chapter 2 (report only)

Seat C4, branch `duet-aws-C4-20261223-1410`. I read `DESIGN-CH2.md` sections 4 and 5 first and worked every figure below with `python3 -c` from the model's inputs, before I opened `data/rungs.csv` (limit and note), the drills `DR-300` to `DR-327` or the header of `referee/ArLadder.java`. Nothing in the repository was changed except this file.

## 1. The numbers, derived blind

Conventions I used: GB = 1,000 MB; a year 365 days (8,760 hours, 525,600 minutes) and a month 730 hours (43,800 minutes), as the drills do; peak budget 2.4 core-seconds a second times 86,400, divided by 3 for the peak.

| quantity | my figure | row or drill figure | verdict |
|---|---|---|---|
| calls a second per DAU at the peak | 0.003472 | 0.003472 (section 4) | agrees |
| program CPU per DAU-day | 1.000 core-s | 1.000 (section 4) | agrees |
| database CPU per DAU-day | 0.376 core-s (288 + 72 + 16 ms) | 0.376 (DR-301) | agrees |
| DAU one program server carries | 69,120 | 69,120 (DR-302, header) | agrees |
| DAU the database carries | 183,829.8, so 183,829 | 183,829 (AR-02, DR-307) | agrees |
| DAU one box carries, processor only | 50,232.6, so 50,232 | 50,232 (DR-303, header); "about 50,000" (AR-00 note) | agrees |
| program servers at the database limit | 3 (they carry 207,360) | 3, 207,360 (AR-02, DR-308) | agrees |
| photo MB per DAU-year | 219 (0.3 x 365 x 2) | 219 (section 4) | agrees |
| DAU whose photos and rows fill 800 GB in a year | 3,645.07, so 3,645 | 3,645 (AR-00, DR-300) | agrees |
| DAU whose rows alone fill 800 GB in a year | 1,685,985.2, so 1,685,985 | 1,685,985 (AR-04, DR-313) | agrees |
| DAU whose rows fill two shards | 3,371,970 | 3,371,970 (AR-05, DR-318) | agrees |
| availability of one box (machine and volume) | 0.998001; 17.5 h a year, 87.6 min a month | 0.998001, 17.5 h (header) | agrees, but see finding F3 on the zone factor |
| program machine, database machine and volume in series | 0.997003; 131.3 min a month (2.2 h) | 0.997003, 131.27 min (AR-01, DR-304, DR-305) | agrees with the rows; the rung table of `DESIGN-CH2.md` section 5 calls it "two machines in series", which give 0.998001 (finding F2) |
| minutes a month a 99.9 percent target allows | 43.8 | 43.8 (DR-306) | agrees |
| a pair of each tier in one zone | 0.9996950; 2.67 h a year | 0.999695, 2.67 h (AR-03, DR-309, DR-310) | agrees, when each database side is a machine and its volume; with the volume as its own pair the figure is 0.999697, 2.66 h (same verdict) |
| minutes a year a 99.99 percent target allows | 52.56 | 52.6 (AR-03) | agrees |
| program servers in three zones, database pair in two | 0.99999472; 2.78 min a year | 0.9999947152, 2.78 min (AR-04 note, DR-314, DR-315) | agrees; I also listed all eight zone states with the shared zone events, and the two ways differ by about 1e-10 |
| DAU the database carries with 90 percent cache hits | 1,329,230 (52 ms a DAU-day) | 1,329,230 (AR-03 note, DR-311) | agrees |
| most the primary can carry with replicas taking every read | 4,320,000 (16 ms) | 4,320,000 (AR-03 note, DR-312) | agrees |
| smallest whole hit percentage for 500,000 DAU | 67 (66.04 needed) | 67 (header) | agrees |
| chance a feed load is slow, S = 1, 2, 3, 8 | 1.00, 1.99, 2.97, 7.73 percent | the same (AR-05, AR-07, DR-316, DR-323) | agrees |
| most S that keeps slow feed loads at 2 percent | 2 | 2 (DR-317) | agrees |
| cost of a user-day with feeds filled on write | cannot be derived from section 4 (missing input, F1); with my assumption (200 inserts at 1 ms, the post's own write at 4 ms, 3 reactions at 4 ms, 96 one-row reads at 1 ms with 10 percent missing the cache) 0.2256 core-s | 0.2216 (DR-319) | differs by 0.004 core-s (1.8 percent): DR-319 drops the 4 ms write of the post itself (finding F4); I think 0.2256 is right if the post row is still written |
| DAU a shard carries, feeds filled on write | 306,383 with my cost | 311,913 (AR-06, DR-320) | differs by 1.8 percent, from F4; 32.6 shards still round to 33, so nothing downstream moves |
| shards at 10 million DAU | 33 (either cost) | 33 (DR-321) | agrees |
| program servers at 10 million DAU | 145 (144.68 up) | 145 (AR-06) | agrees |
| machines with a standby for each shard | 211 (145 + 66) | 211 (AR-06) | agrees |
| days between machine failures across 211 | cannot be derived: section 4 gives availability, not a failure rate (missing input, F5); with one failure in 1,000 days each, 4.74 | 4.7 (AR-06, DR-322) | cannot tell |
| days between failovers across 33 shards | cannot be derived (missing input, F5); with the 1,000-day machine rate of DR-322, a primary fails over once in 1,000 days, so 30.3 days; with one failover a shard a year, 11.06 | 11.06 (AR-08, DR-324) | differs: the two invented rates disagree with each other by a factor of 2.7 (finding F6) |
| share of users one release reaches with 10 cells | 10 percent | 10 (AR-09, DR-325) | agrees |
| round trip over 8,000 km, and four trips | 80 ms, 320 ms (200 km per ms, from axiom Q02, not from section 4) | 80, 320 (AR-10, DR-326, DR-327) | agrees |

Findings from Part 1:

- F1 `missing input`: section 4 has no cost for a feed insert, no rule for what a feed load costs once feeds are filled on write, and no statement that the cache still applies on rung AR-06. The rung and DR-319 assume 1 ms an insert, one-row reads at 1 ms and 10 percent misses. I used the same, so the only gap is F4.
- F2 `wording`: the rung table in `DESIGN-CH2.md` section 5 says two machines in series give 0.997. Two parts give 0.998001; it is the program machine, the database machine and its volume (three parts) that give 0.997003, as `rungs.csv` and DR-304 say.
- F3 `model choice, small`: the one box and the two-tier series leave out the zone factor (0.9997) that the pair design multiplies in. With it, the series is 0.996704 (144.5 minutes a month) and the one box 0.997702. The verdicts do not change, but the zone is only counted from AR-03 on.
- F4 `differs`: DR-319 counts 200 feed inserts, 3 reactions and the read misses, but not the 4 ms write of the post itself, which the model's day still contains (4 writes: 1 post, 3 reactions). With it: 0.2256 core-s, 306,383 DAU a shard; 33 shards, 211 machines and 4.74 days stay as they are.
- F5 `missing input`: section 4 gives each part's availability (99.9 percent) but no failure rate or repair time. One failure in 1,000 days (DR-322) fits 99.9 percent only if a repair takes about a day; that link is not written anywhere.
- F6 `differs, inside the model`: DR-322 says each machine fails once in 1,000 days; DR-324 says each shard fails over once a year. A shard fails over when its primary fails, so the first rate gives about 0.37 failovers a shard-year and one somewhere every 30.3 days, not 11.06. Either number makes failover routine, so the force of AR-08 stands; the lead should pick one rate and use it in both drills.

## 2. The order

| step | forced by the one before? | note |
|---|---|---|
| AR-00 to AR-01 | no | The full disk at 3,645 forces the photos out to object storage, and the single copy forces backups. It does not force the second tier: one box with object storage carries 50,232 by processor and 1,685,985 by rows, and the split makes availability worse (0.998001 to 0.997003). The split is chosen for AR-01's target, which AR-00 does not end on. |
| AR-01 to AR-02 | yes | The 99.9 percent target at 10,000 is missed by the series design (131 against 43.8 minutes a month); pairs in one zone give 0.999695, about 13.4 minutes a month, so copies are the forced answer. |
| AR-02 to AR-03 | yes | The database processor ends it at 183,829; a cache with 90 percent hits moves that to 1,329,230 and replicas to 4,320,000. A bigger database machine would be an equal answer that the model rules out by fixing one machine size. |
| AR-03 to AR-04 | yes | The 99.99 percent target at 500,000 is missed by one zone (2.67 hours against 52.6 minutes); three zones give 2.78 minutes. |
| AR-04 to AR-05 | yes | The rows fill the primary at 1,685,985 and replicas add no room. Moving old notes to object storage, or a larger volume (the what-if drills show 2 TB carries 4,214,963), would delay the split; the model's fixed 800 GB is what makes sharding forced. |
| AR-05 to AR-06 | yes, with an equal alternative | Three shards make 2.97 percent of feed loads slow. Filling feeds on write is one answer; hedged calls (the second try the AR-07 rung adds) are another: with one hedge a call is slow 0.0001 of the time and 8 shards give 0.08 percent. So AR-07's retry tools before AR-06 would be just as forced by the tail number alone; the write path is chosen for read cost, which the rung does not state as its force. |
| AR-06 to AR-07 | yes | 211 machines with a failure every 4.7 days make partial failure routine. But the 8 stores per feed load that AR-07 counts are not derived from the AR-06 design, which brings a feed load back to one shard; the 8 is asserted. |
| AR-07 to AR-08 | no | The need for one leader per shard comes from the 33 shards of AR-06, and the danger of two primaries already exists at AR-02's standby and AR-04's zone failover. Nothing in AR-07's number (slow calls) forces agreement; AR-08 could sit before AR-07. |
| AR-08 to AR-09 | no | A bad release reaching all users is true from AR-00 on. Cells are forced by fleet size and blast radius, not by anything AR-08 ends on. |
| AR-09 to AR-10 | no | The 8,000 km user and the lost Region are new inputs, absent from section 4 (no share of far users, no Region failure rate). The step is driven by a product decision, not by AR-09's number. |
| AR-10 to AR-11 | yes | A second live Region doubles the machines (540 against 244 in the referee), so the bill and the per-Region quotas become design inputs. |

| block | rung it is on | where I think it belongs | why |
|---|---|---|---|
| B-least-privilege | AR-01 | AR-09, or off the ladder | Its rule counts permissions per role to shrink a leak's reach; no number of the walk forces it, and many roles first appear when services split by owner. |
| B-encryption-keys | AR-01 | off the ladder, or AR-09 | Its page is about wrapped keys and a lost master key; nothing in the ladder's pressures (disk, availability, load, tail) calls for it. |
| B-autoscaling | AR-02 | AR-06 | Its page breaks on load that jumps faster than machines start; at AR-02 three program servers carry the database's limit, while at AR-06 there are 145. |
| B-recovery-objectives | AR-04 | AR-01 | Its rule says the recovery point equals the gap between backups, and AR-01 already sets that gap with B-backup-restore. |
| B-range-partition | AR-05 | off the ladder, or with the time features | Notes are placed by author by hash; its page breaks on keys that grow in order, a time-ordered feature the walk does not have. |
| B-fan-out-read | AR-06 | AR-05 | Asking every followed account's store and merging is the AR-05 design itself (the feed load that asks every shard); AR-06 is where it is replaced. |
| B-hot-key-split | AR-05 | AR-06 | Its page's pressure is a celebrity key; in the walk that first bites with fan-out on write (a 1,000,000-follower post is 5,000 times an average one). |
| B-change-stream | AR-06 | AR-05 | B-secondary-index, added on AR-05, is fed from the change feed by its own rule. |
| B-delayed-work | AR-06 | off the ladder | Its rule stores work with a due time; nothing in the product is due later, and the delayed retries of AR-07 use B-retry-jitter instead. |
| B-outbox | AR-08 | AR-06 | The post saved and its event put on the queue is the two-write problem its page solves, and that pair first exists on AR-06. |
| B-lease-fencing | AR-08 | AR-04 | Its page guards against an old leader still writing; the standby that the zone failover promotes on AR-04 is the first place two primaries can both write. |

## 3. The types

| type | verdict | what is wrong or unfair |
|---|---|---|
| AF-01 Single server | small | `instead` says two tiers once the data outgrows the disk; the ladder fixes that disk with object storage, and a second tier is not what the disk asks for. |
| AF-02 Two-tier client and server | small | `costs` says two machines in series; the ladder's 0.997 is three parts (two machines and a volume). B-least-privilege and B-encryption-keys sit in every type, not inside this one. |
| AF-03 Three-tier with a stateless tier | small | `pressure` says one program server is too small, but in the model it carries 69,120 and the step to this rung is forced by the availability target at 10,000. |
| AF-04 Read-scaled | ok | |
| AF-05 Edge-served | ok | |
| AF-06 Multi-zone | small | `shape` says every tier runs in three zones; the ladder's figure puts the database pair in two. |
| AF-07 Shared-nothing shards | ok | |
| AF-08 Cell-based | ok | |
| AF-09 Multi-Region with a standby | ok | |
| AF-10 Multi-Region active in both | ok | |
| AF-11 Monolith | ok | |
| AF-12 Services | ok | |
| AF-13 Serverless | ok | |
| AF-14 Request and response | ok | |
| AF-15 Queue and workers | ok | |
| AF-16 Publish and subscribe | ok | |
| AF-17 Log-centred | ok | |
| AF-18 Separate read model | small | B-fan-out-read is listed inside it, but computing the feed at read time is this type's `instead`, not part of it. |
| AF-19 Batch and stream pipelines | ok | |
| AF-20 Leader and followers | small | `enters_at` AR-02, but at AR-02 the standby serves no reads and B-leader-election and B-lease-fencing arrive only on AR-08; the shape is complete only from AR-03 (replicas) and its safety from AR-08. |
| AF-21 Quorum store without a leader | ok | |
| AF-22 Consensus-replicated log | ok | |
| AF-23 Merge-based multi-writer | small | B-versioned-store is one of its blocks and is one of the ten blocks off the ladder, though the type enters at AR-10. |
| AF-24 Peer to peer | ok | |

Missing types:

1. Workflow orchestrator (flow): one coordinator runs a long multi-step process, keeps its state and drives retries and compensations, instead of services reacting to each other's events. Pressure: a business process that spans several stores and must finish or undo cleanly. First shows up at AR-08, beside the saga.
2. Gateway and backend for frontend (topology): one front door, or one per client kind, that handles sign-in, limits and the shape of answers before calls reach the services. Pressure: many services and many kinds of client. AR-09.
3. Sidecar and service mesh (topology): a proxy beside every service instance applies timeouts, retries, encryption and signals the same way everywhere. Pressure: dozens of services each re-implementing the AR-07 tools. AR-09.
4. Pooled or siloed tenancy (split): tenants share one stack, or each gets its own, or a mix. Pressure: isolation, per-tenant cost and noisy neighbours. AR-09, beside B-tenant-isolation (cells cover only part of it).
5. Purpose-built stores (state): each access pattern gets its own kind of store (search index, key-value, graph, time series), fed from the system of record. Pressure: search, trending and nearby, the features the ten off-ladder blocks serve. None on the ladder; the branches of phase 2.
6. Stateful partitioned actors (state): each entity is owned by one live process that holds its state in memory and is moved on failure. Pressure: chatty per-entity state, such as live sessions or counters, where a store round trip per change is too slow. None.
7. Offline-first client sync (state): the device holds a copy and works without the network, and changes merge on reconnect. Pressure: a notes product used on phones with poor signal. AR-10 at the earliest (it reuses B-conflict-resolution), or none.

counts: figures 27 agree, 3 differ, 1 cannot tell; steps 7 forced, 4 not; blocks 11 flagged; types ok 17, small 7, big 0; missing 7
