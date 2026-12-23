<!-- V10 · 2026-12-23 15:41 CST -->
# DESIGN-CH2: chapter 2, the architecture ladder

Plan for the second chapter of the AWS Atlas. Written by the lead on 2026-12-22 at the owner's request. Read `DESIGN.md` first: this chapter stands on its axioms, blocks, layers and designs and changes none of them.

## 1. The ask

The owner, Tue 2026-12-22 08:52: "I also want to add major types of system design solution and architecture types. May be a second chapter? This will also form the basis. Think of simple client server architecture moving towards million of users and then think of all layers that come into picture the axioms and the issues that raises are solved by these architecture solutions. Think first and do."

Four things follow from it:

1. A catalogue of the major architecture types (the map).
2. One system that grows from a plain client and server to millions of users (the ladder), where every step is forced by a number.
3. At each step, the axiom behind the limit, the issue it raises, the blocks that answer it, and the type that results.
4. All of it is the basis for the designs: each design can say which rungs it climbs and which it skips.

## 2. The idea

Chapter 1 is a parts list. Axioms first, then blocks layer by layer, each block alone. Chapter 2 is the film: one product that keeps growing. At each step you see the design as it stands, the number at which it stops working, the rule that says so, the blocks that fix it, and the new trouble the fix brings. Blocks are the words; the ladder is the sentence. After chapter 2 a reader can look at any design and say which rung it stands on, which rungs it skipped, and why that was fair.

The ladder is a different cut from the layers. A layer groups blocks by the pressure that forces them. A rung groups blocks by the moment a growing system needs them together. So a block can appear on a rung earlier than its layer suggests when everything it needs is already there (backup and restore is a layer 6 block, but a system that holds data needs it on rung 1).

## 3. Seven forces, not one

A system does not climb because of load alone. Seven forces push it up, and each rung is labelled with the one that binds:

| Force | What runs out | Axioms |
|---|---|---|
| load | a machine's capacity at the planned utilisation | Q01, Q03, Q04, Q08 |
| data | a disk, or durability of what sits on it | Q01, M02 |
| availability | the target, once copies or series arithmetic say it cannot be met | Q05, Q06, M01 |
| failure | the number of parts, so something is always failing, and silence is ambiguous | D01, D02, D07, Q07 |
| distance | the speed of light between user and Region | Q02 |
| change | people and releases: the blast radius of one mistake | Q05, D01 |
| cost | what the metered bill says | M06 |

Load is the loudest force and the least often the first one. Reading the ladder this way is the lesson: ask which force binds before you reach for a block.

## 4. The reference product and its assumptions

One product runs through the ladder: short notes with an optional photo, people follow people, a home feed shows the latest notes of the accounts you follow. It is invented, in our own words, and it touches most blocks: heavy reads, media, fan-out, hot items, background work.

Every figure below is an assumption of the walk, not a fact about AWS, and not a measurement. The reader can change any of them and recompute; the order of the rungs may change with them (section 6). Rule 3 and rule 4 of `CLAUDE.md` apply: where a real AWS number is needed it is a Fact row with a source; where none is read it is `unverified`.

| Assumption | Value |
|---|---|
| Calls per daily active user (DAU) per day | 100: 96 reads (24 feed loads, 72 light reads) and 4 writes (1 post, 3 reactions) |
| Peak against the daily average | 3 times (as in DR-002) |
| Reference machine | 4 vCPU, planned to run at 60 percent (Q04), so 2.4 core-seconds per second; 800 GB of usable disk |
| CPU per call | application 10 ms; database 12 ms per feed load (it reads the recent notes of 200 followed accounts), 1 ms per light read, 4 ms per write |
| Media | 30 percent of posts carry a 2 MB photo: 219 MB per DAU-year. Rows: 0.4745 MB per DAU-year |
| Parts we run | machine 99.9 percent, volume 99.9 percent; a whole zone is down 0.03 percent of the time (invented; no source) |
| Targets | 99.9 percent a month from 10,000 DAU; 99.99 percent a year from 500,000 DAU; at most 2 percent of feed loads slow |
| Slow calls | each call to a store is slow 1 percent of the time (Q07) |
| Cache | 90 percent hits once a cache exists |
| Failures | each machine fails once in 1,000 days and takes about a day to repair, which is the 99.9 percent above (invented); a shard's primary is a machine |
| Feeds filled on write (from AR-06) | an insert into a feed costs 1 ms; a feed keeps 200 entries of about 40 bytes, 8 KB a reader (invented); a feed load is then a one-row read of 1 ms, and the post itself is still a write of 4 ms |
| A far user and a lost Region (AR-10 only) | a user 8,000 km from the Region: at least 80 ms there and back (Q02), so a page of four round trips takes at least 320 ms against a target of 200 ms; no share of far users and no failure rate for a whole Region is assumed, and the rung argues from one Region being one failure domain for every user |

From these: a DAU makes 100 × 3 ÷ 86,400 = 0.003472 calls a second at the peak; the application costs 1.000 core-seconds per DAU-day and the database 0.376.

The zone figure enters the availability sums from AR-03, where zones first matter; AR-00 to AR-02 count machines and volumes only (with the zone factor the series of AR-01 would be 0.9967). The two 200s of the model are one number in a closed follow graph, the average accounts followed and the average followers; a what-if that changes one (DR-370, DR-372) leaves the other at 200.

## 5. The ladder: twelve rungs

Each row is a design. "Breaks at" is the most daily users the design carries, rounded down, from the model; the force is what binds. Rungs whose limit is a target the business sets (AR-01, AR-03) carry that target.

| Rung | Design (type) | Breaks at | Force and the number | Axioms |
|---|---|---|---|---|
| AR-00 | One box: the client talks to one machine that holds the program, the database and the files | 3,645 | data: 800 GB ÷ (219 + 0.4745) MB a year | Q01, M02 |
| AR-01 | Two tiers and an object store: the database on its own machine with backups; photos in object storage; the database off the public network | 10,000 | availability: two machines and a volume in series give 0.997; 99.9 percent needs copies | Q05, D01 |
| AR-02 | A pair behind a balancer, one zone: stateless application servers, health checks, a standby database | 183,829 | load: the database needs 0.376 core-seconds per DAU-day, 2.4 × 86,400 ÷ (0.376 × 3) = 183,829.8 | Q03, Q04, Q08 |
| AR-03 | Copies nearby: cache, read replicas, an edge cache for media | 500,000 | availability: a pair of each tier in one zone is 0.999695, 2.67 hours a year, against 52.6 minutes allowed | Q06, M01 |
| AR-04 | Several zones | 1,685,985 | data: rows fill the primary's 800 GB disk, and every copy holds the same rows | Q01, D04 |
| AR-05 | Split the data: shards, a shard map, secondary indexes | 3,371,970 | load, the tail: a feed load asks every shard, so it is slow with chance 1 − 0.99^S; two shards give 1.99 percent, three 2.97 | Q07, D08 |
| AR-06 | Precompute what readers want: a queue, workers, feeds filled on write | none from users; the force becomes failure | write cost 200 inserts a post: 306,382 DAU a shard, 33 shards and 145 program servers at 10 million, 211 machines with a standby each, one failure every 4.7 days | Q04, D07 |
| AR-07 | Survive partial failure: deadlines, retries with jitter, breakers, bulkheads, shedding | n/a | failure: 8 dependencies per feed load, each 1 percent slow, give 7.7 percent slow | Q07, D01, D02 |
| AR-08 | Agree: leaders, leases, quorums, sagas, an outbox | n/a | failure: with dozens of shards a failover is routine, and two leaders must never both write | D02, D05, D06, D07 |
| AR-09 | Services and cells: split by owner; copies of the whole stack, each serving a slice of users | n/a | change: one bad release reaches 100 percent of users, with 10 cells at most 10 | Q05, D01 |
| AR-10 | A second Region | n/a | distance and availability: 8,000 km is 80 ms there and back at best; a Region can be lost | Q02, D06, M01 |
| AR-11 | Run it: objectives, capacity and quotas, cost, game days | n/a | cost and change: the bill and the limits become design inputs | M05, M06 |

Every figure for rungs 00 to 11 is recomputed by `referee/ArLadder.java` (268 checks, run at 03:07 on 2026-12-23) and, for rungs 00 to 11, by the drills `DR-300` to `DR-380`. Zones: with the program servers in three zones and the database pair in two, availability is 0.999995, 2.78 minutes a year, failover time not counted. Rungs 07 to 11 are triggered by counts and risks, not by users, so "breaks at" is `n/a` and the number sits in the page and its drills (8 stores: 7.73 percent slow; 33 shards: a failover every 30.3 days; 10 cells: a bad release reaches 10 percent; 8,000 km: 80 ms, four trips 320 ms).

`adds` per rung (every block is added once, by the rung where the system first needs it): rung 0 has 11 blocks, 1 has 6, 2 has 5, 3 has 7, 4 has 5, 5 has 8, 6 has 11, 7 has 6, 8 has 7, 9 has 7, 10 has 4, 11 has 3. That is 80 of the 90 blocks. The rule of need holds for all 80: every block a block needs is added on the same rung or an earlier one (tested at 09:22).

Ten blocks stand off the ladder because the product's growth never forces them: B-prefix-index, B-inverted-index, B-ranked-index, B-interval-index, B-location-index, B-random-choice, B-versioned-store, B-time-window, B-running-aggregate, B-dependency-order. They belong to features (search, trending, nearby, booking, history). Phase 2 hangs them as branches off the rung where their data first needs a split.

## 6. The order depends on the assumptions

Move the 99.99 percent target from 500,000 to 150,000 DAU and AR-03 (the availability break) arrives before AR-02's load break. Make photos 20 percent smaller and AR-00 holds longer. The ladder is a dependency order with numeric triggers, not a fixed script. The referee shows one such swap on purpose, so that a reader sees that the order comes from the numbers and is not memorised. Each design in chapter 1 follows its own path through these rungs: a bank climbs availability first, a game climbs load first.

Not every step is forced by the number that the rung before ended on. Four are forced by a number that comes from elsewhere, and the `limit` of each of those rungs gives it: AR-00 to AR-01 by the availability target from 10,000 DAU (a business input of section 4); AR-07 to AR-08 by a failover about once a month across the 33 shards of AR-06, with two leaders at once as the danger, which the tail number of AR-07 does not state; AR-08 to AR-09 by the blast radius of one release, true from the first rung and binding once there are many users and shards; AR-09 to AR-10 by distance and by the loss of a whole Region, inputs that no earlier rung uses. AR-05 to AR-06 has an equal alternative, which C4 named: one retry of a slow call, with the arithmetic of the AR-07 page (both tries slow with chance 0.01 × 0.01 = 0.0001), would leave a feed load over the 3 shards of AR-05 with a part missing 0.03 percent of the time instead of 2.97 percent slow, and the loads that retried would wait one deadline longer. So the write path is chosen for what it does to the cost of a feed load, not because the slow tail alone forces it.

## 7. The map of types

A second table, `data/families.csv`, lists the major architecture types, each as one row: the pressure that makes you choose it, its shape in one line, the blocks inside it, the axioms behind it, the rung where it first shows up (or none), what it costs, and what you would choose instead and when that wins. Five groups:

- **Topology:** single server; two-tier client and server; three-tier with a stateless tier; read-scaled; edge-served; multi-zone; shared-nothing shards; cell-based; multi-Region with a standby; multi-Region active in both.
- **Code split:** monolith; services; serverless.
- **Data flow:** request and response; queue and workers; publish and subscribe; log-centred (streaming, event sourcing); read model separate from write model; batch and stream pipelines.
- **State and agreement:** leader and followers; quorum without a leader; consensus-replicated log; merge-based multi-writer; peer to peer.

Twenty-four rows. Some types lie on the ladder and some are choices beside it (serverless is another way to climb rungs 2 to 6; peer to peer is a different tree).

## 8. Data and pages

- `data/rungs.csv`: `rung_id,name,family,adds,force,breaks_at,limit,axioms,issue,next,drills,referee,status,note`. Ids `AR-00` to `AR-11`, contiguous. `family` is an id from `families.csv`. `adds` is a `|` list of block ids. `force` is one of load, data, availability, failure, distance, change, cost. `breaks_at` is a whole number of DAU or `n/a`. `limit` is the binding limit with its number, in own words. `axioms` is a `|` list. `issue` is one sentence. `next` is the next rung or empty on the last. `drills` is a `|` list of `DR-` ids or empty. `referee` is a class name in `referee/` or empty. `status` is `seed`, `drafted` or `ok`.
- `data/families.csv`: `family_id,name,group,pressure,shape,blocks,axioms,enters_at,costs,instead,status,note`. Ids `AF-01` to `AF-24`. `group` is topology, split, flow or state. `enters_at` is a rung id or empty.
- `text/rung-AR-NN.md`, one page per rung, 400 to 900 words, from `templates/rung.md`. Headings in this order: `## How we got here`, `## The design`, `## The numbers`, `## What breaks next`, `## Alternatives and skips`, `## Referee`, optional `## Story`. The page must name every block of its `adds`, say `DR-` ids it uses or `proposed:`, name its `next` rung, and use an axiom of its row.
- Drills `DR-300` to `DR-379` are reserved for the ladder's numbers; `DR-300` to `DR-372` exist (rungs 00 to 11, and nine what-if drills `DR-364` to `DR-372`); `DR-373` to `DR-379` are free for further what-if drills. Fact ids F923 to F979 are free for sourced AWS claims the pages need.
- `referee/INDEX-rungs.csv`: `rung_id,class,checks,status`, filled by `python3 -I tools/awsatlas.py referee` like the other two indexes. A rung whose `referee` column is set must be listed here with status `ok`, and its page must name the class.

The reading edition gets a Chapter 2 part after the designs: a one-screen ladder table, the rung pages in order, the map of types, and two crosswalks (block to the rung that adds it; design to the rungs it climbs).

## 9. The checker's rules (`tools/awscheck.py`, written and negative-tested on 2026-12-22)

1. `rungs.csv`: columns exact; ids unique, `AR-00` upward with no gap; `next` is the following rung and empty on the last; `force` and `status` from their lists; `breaks_at` a whole number or `n/a`, rising from one numbered rung to the next.
2. Every `adds` block exists and is added by at most one rung. The rule of need holds across rungs: whatever an added block needs is added on the same rung or an earlier one, and a needed block that no rung adds is an error.
3. Every axiom, drill, type and referee class named exists. A type that a rung lists must enter the ladder at that rung, and a type's `enters_at` rung must list it.
4. A rung whose force is load or data and that lists drills has one drill that works out its `breaks_at` (rounded down). A claim without a sum behind it is allowed only while the row is `seed`.
5. Own words everywhere: no URL (the check looks for the letters of one), no quotation of 16 words or more, word limits per column.
6. `referee/INDEX-rungs.csv`: rung exists, class exists, status `ok`, and the class matches the row's `referee`.
7. Rung pages (`text/rung-AR-NN.md`, optional until the row says `drafted` or `ok`): the headings in order; 400 to 900 words; every block of `adds` named; no unknown block; The numbers names its drills (each drill the row lists, or `proposed:`), says in a plain word that it rests on assumptions and states the breaking point; What breaks next names an axiom of the row and the next rung; two alternatives; the Referee part names the row's class; Facts used are `ok` and fresh; a Story carries a label and, if documented or independent, read sources.
8. `families.csv`: columns, ids `AF-NN`, group, name, each block and axiom exists, `enters_at` exists or is empty.
9. `status` prints one ladder line with rungs by status, pages, blocks placed and types by group. Coverage (80 of 90 blocks, the other ten being feature blocks) is shown there and is not a warning.

## 10. The referee (`referee/ArLadder.java`, 268 checks)

The model of section 4 in whole tenths of a millisecond and whole units of 0.0001 MB, so every sum is exact. The hand figures are in its header and were written before the first run. Each limit is found a second way: the disk by filling it day by day (3,645 users last the year, one more fills it on day 365); the load by searching for the largest crowd that fits, not by dividing; availability by listing every up and down state of the parts (one box, two tiers, a pair in one zone, the zone design with its shared zone events: the listing and the product formula differ by 1.2e-10); the slow tail by listing every pattern of slow calls. It also checks that the disk limit comes first on one box, that no hit ratio passes the writes-only cap of 4,320,000, that the cache must hit 67 percent for 500,000 users, that both database nodes in one zone are 57 times worse than in two, and the order of the limits: with the 99.99 percent target moved to 150,000 the third and fourth swap. The first run caught one over-claim of the author (a figure called "three times" is 2.997). Rungs 07 to 11 got their fuller referee at V3 (15:02, written by the lead, 65 more checks, none failed except one precision slip of the lead's own, fixed): a retry storm replayed (one layer 3 calls for each original, two layers 9, a retry budget of 10 percent 1.1, by counting tokens over 100,000 calls); every pair of groups listed for majorities of 2 to 7 voters and for a write to 2 and a read from 2 of 3 copies; the machines of one fleet (244) and ten cells (27 each, 270); the users of the bad cell counted (10 percent) and the failing requests (1 percent); the burn of a 30-day budget replayed second by second (25,920 s, 2,592 s); the cell behind its router (8.03 minutes a year); the 1,000 km round trip, the writes at risk, the 50 percent ceiling and the counts 540 and 405; and, all invented, the bill, the lever, the quota month and the game day. At V4 (03:07 on 2026-12-23, written by the lead, 39 more checks) the referee also replays, by a second route, the sums the pages first proposed that it had not yet replayed, now the drills `DR-328` to `DR-330`, `DR-332` to `DR-337` and `DR-340`: the calls a dead server gets in 30 seconds counted one by one, both pairs and three of four servers up by listing the states, the servers over two, three and four zones by listing every placement (50, 38, 34), the failovers that fit in the minutes the year leaves, and the keys that move when two shards become three. It replays the nine what-if drills `DR-364` to `DR-372`, each with one input of the model changed: a photo of 1 MB (7,274 users), photos on one post in ten (10,888, past the target, so the order of the limits changes), a disk of 2 TB (4,214,963 rows, two disks 8,429,926), a cache that hits 80 percent (785,454), a target of 99.95 percent (102.49 minutes to spare), a peak of twice the average (275,744), 400 followed accounts (104,096), store calls slow 0.5 percent of the time (4 shards, 6,743,940 users) and a post copied to 400 followers (163,946 a shard, 61 shards). Six of the new expected values were each moved by one in a copy of the class and the referee failed on every one. A replication-lag run with a real queue is still not written; the lag figure is multiplication.

## 11. Crosswalks

- Block to rung: derived from `adds`; nothing to store.
- Design to rungs: a later optional column `ladder` in `designs.csv` (for example `AR-02|AR-03|AR-05`), filled from each design's steps by a script that matches the blocks of the steps to the rungs that add them, then read by a person. Not started.
- Outages to rungs: an outage row names axioms already; a rung page may cite one outage as its story.

## 12. Duet cards for chapter 2

Opened after the lead has written the model pages (AR-00, AR-01) and the referee. Same rules as every card: own words, one branch, `finish` only.

- **C1** rung pages AR-02, AR-03, AR-04. **C2** AR-05, AR-06, AR-07. **C3** AR-08 to AR-11. Each reads `templates/rung.md`, the model page, the rung's row, the pages of the blocks it adds, and writes only its pages and drills in its range.
- **C4** a second reader for `rungs.csv` and `families.csv`: report only, a verdict table.
- **C5** an independent number audit and, only for an input the nine do not cover, what-if drills in `DR-373` to `DR-379`; the drills `DR-328` to `DR-363` for the proposed sums and the nine what-if drills `DR-364` to `DR-372` were written by the lead on 2026-12-23.

## 13. Order of work

1. This plan (09:24, revised 09:42 on 2026-12-22). Done.
2. The data files, the checker rules, `status`, the template, drills `DR-300` to `DR-327`. Done and negative-tested (48 broken copies, all caught).
3. The model page AR-00 and `ArLadder`. Done. Next: AR-01, then the cards.
4. The cards C1 to C5, written before the Duet refill at 13:00 and opened on the board after AR-01 passes `check`.
5. `awsbuild.py`: the Chapter 2 part of the reading edition.
6. The `ladder` column on designs and the crosswalk.

## 14. Honest limits

- The numbers come from a model with invented inputs. A page says so in its first line of numbers. A real system measures its own: the model teaches which number to measure.
- The zone figure (0.03 percent) and the two availability targets are product choices, not facts. AWS publishes no such zone rate, and none is claimed.
- Code referees arithmetic and mechanisms. It does not referee whether the reader should choose the type.
- The model takes the balancer and the object store as always up, treats zone events as independent, and ignores failover time, which in a real system is seconds to minutes of downtime. A page that uses a figure from the zone model says so.
- A breaking point is the most daily users the design carries under these inputs, rounded down. It is a teaching number, not a forecast.
- Unknown is not zero: where a page needs an AWS limit or price that was not read, it writes `unverified`.
