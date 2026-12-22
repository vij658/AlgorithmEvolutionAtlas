<!-- V1 · 2026-12-22 09:48 CST -->
# Rung pages: how to write one (cards C1, C2 and C3)

Read this file once at the start of every C1, C2 and C3 seat, then your card. The lead wrote it; you never change it. If a newer file `duet/RUNG-PAGES_*.md` with a higher V number exists on `origin/atlas-2-0`, read that one instead.

## What you are writing

Chapter 2 of the AWS Atlas follows one invented product, **Notes** (short posts with an optional photo, people you follow, a feed), from one machine to ten million daily users. The climb has twelve rungs, `AR-00` to `AR-11`. A rung is one design, the number where it stops working, the blocks that fix it, and the new trouble the fix brings; the next rung answers that trouble. The order comes from the numbers of a model with invented inputs, not from fashion. The lead wrote the first two pages as models, `text/rung-AR-00.md` and `text/rung-AR-01.md`. Yours must feel like the next chapters of the same story.

The reader knows arithmetic and has used web applications, but has never designed a distributed system and knows no AWS. He has read the 24 axioms (`data/axioms.csv`) and the pages before yours. He reads on a phone and wants to enjoy the climb. **The flow matters most**: each move is forced by the number before it, and no page is a list of patterns.

## Read, in this order

1. `DESIGN-CH2.md`, all of it: the model (section 4), the twelve rungs (section 5), what the checker holds a page to (sections 8 and 9).
2. `templates/rung.md`, then `text/rung-AR-00.md` and `text/rung-AR-01.md`, whole. Note the length, how every sum sits in the line, and how "What breaks next" hands the thread on.
3. For each of your rungs: `python3 -I tools/awsatlas.py show AR-NN` (the row, its blocks with their page names, its types), `show AF-NN` for each type, and `show DR-3NN` for each drill the row lists.
4. The page of each block the rung adds (`text/<layer>-B-name.md`): its Rule, Breaks when and Fact lines. A page may use a block's rule and must never contradict it.
5. The header comment of `referee/ArLadder.java` (the first 55 lines): the hand-worked figures. Your numbers must equal these.
6. The per-rung notes at the end of this file.

## The sections

The checker enforces the headings, their order, the word range (400 to 900; aim for 550 to 800) and the points marked ✔.

- **`# AR-NN · name`** ✔ the name from the row, as the first heading.
- **How we got here.** Two to four sentences. Open with the number and the axiom that ended the previous rung: take it from that rung's `limit` and `issue` in `data/rungs.csv` (its page may not exist yet, so read its row). Then say the design the reader already has and the force that now binds (load, data, availability, failure, distance, change or cost).
- **The design.** What the system looks like now, in steps a reader could draw on paper. Name every block of the row's `adds` by its id (`B-...`) ✔, each once, with the job it does here in a clause. Name the type of the design in plain words (the `show AF-NN` name). Say what the move costs: machines, new work for the program, a new way to fail. A block of a later rung is named only as a pointer in the last two sections, and a block you have no need for stays out.
- **The numbers.** Say in a plain word that these figures are assumptions of the walk, not facts about AWS ✔ (the check looks for the stem "assum"). Show each sum in the line (rate = users x calls / 86,400), name every drill the row lists ✔ (`DR-3xx`), and state the breaking point from `data/rungs.csv` as a whole number ✔ (commas are fine). A sum no drill does starts its own line with `proposed:` and the expression written out. Round only at the end.
- **What breaks next.** The limit that ends this design, naming one axiom of the row by id ✔ (for example Q04), and the new trouble the fix brings. End by naming the next rung ✔ (`AR-NN`). Write the trouble so the next page can start from it.
- **Alternatives and skips.** At least two bullets ✔. For each: the other thing one could do at this point and the scale where it wins, or the kind of system that skips this rung and why. Say "it depends" only with the figure it depends on.
- **Referee.** One honest sentence: the class that checks this rung (`ArLadder`) ✔ and what it checks, and which sums on the page are only proposed. A rung with no referee says `none: cited`.
- No `## Story` section. The lead adds stories later; the checker does not need one.

## The flow

- One thread. Every design move answers a number on the page: say "because" and give the figure.
- Do not list patterns. One new idea to a paragraph, short sentences, plain words, a term explained before it is used. A term is known if an axiom statement, an earlier rung page or a block page of this rung explains it.
- Make the cost of each move visible. A reader who sees what a move costs understands why the next one is forced.
- Never hide the number that breaks. A page that does not say where its design stops is not a rung.
- Do not point forward except with a rung id, and never lean the argument on a later rung.

## Numbers

- Work every sum out with `python3 -c` and write the working in the line. A figure that the referee header gives must match it to the last digit; if yours differs, write the page with the referee's figure and put `figure | what | how mine differs` in `/tmp/unsure.txt`. Never "fix" a row or a referee.
- **A breaking point is the most daily users the design carries, rounded down.** Rungs whose limit is a business target (the 99.9 and 99.99 percent targets) carry the number where the target begins.
- Every figure belongs to the model (`DESIGN-CH2.md`, section 4). Never present one as an AWS limit, price or quota. The model treats the balancer and the object store as always up, treats zone events as independent and ignores the time a failover takes; where a page leans on one of these, say so in a clause.

## AWS names and Facts

- Name a service only if the `aws` column of a block row of this rung names it, or a Fact row does. A sentence about what a service does, limits or guarantees needs a Fact id of status `ok` that says so (search `data/facts.csv`, and read the Fact lines of the block pages); without one, drop the sentence. A Fact on a page must be `ok` and not past its recheck date ✔.
- A service that AWS closed to new customers is not named; if one looks old, say so in `/tmp/unsure.txt`.
- Unknown is not zero: where you need a price, a quota or a limit you cannot cite, write `unverified` or leave the claim out.

## Own words, and what stays out

- Own words everywhere. No quotation of 16 words or more ✔, nothing copied from AWS pages, papers, courses or the owner's private inputs. Do not read `aws/keep-local/`.
- The check refuses any text that holds the four letters h, t, t, p in a row (it looks for web addresses) ✔. So never name the web protocol; say "a request".
- Every file you create starts with `<!-- V1 · YYYY-MM-DD HH:MM CST -->` and a real Chicago time: `TZ=America/Chicago date -d '-1 minute' '+%Y-%m-%d %H:%M'`. A stamp later than the clock fails ✔.

## Files

You write only `text/rung-AR-NN.md` for your rungs. You do not change `data/rungs.csv`, `data/families.csv`, `data/drills.csv`, a referee or any other page: the lead flips a row's status when it folds your branch. For that reason `check` prints one warning per page of yours ("the page exists, so rungs.csv should say drafted or ok ... not seed"). Leave it. Any other warning or error you fix.

## Doubts: `/tmp/unsure.txt`

`finish` needs this file. One line per doubt, in these shapes:

- `page | AR-NN | what you are least sure of`
- `figure | AR-NN | the figure | how yours differs from the referee header`
- `fact-gap | AR-NN | the claim you wanted | the block that needed it`
- `row | AR-NN | what in the row, the type or a neighbouring rung looks wrong`

Or the word `none`. The lead reads these first.

## Done when

Every page of your card exists, `python3 -I tools/awsatlas.py check` shows no error and no warning other than the one above, and `/tmp/unsure.txt` is written. After each page run `finish` and then `start` again (a checkpoint a page), because the credit order in `LEAD-ORDERS.md` can stop you at any moment. When the last page is done, run `finish` and stop.

## Notes for each rung

All figures here are the lead's pointers; the rows, the drills and the referee header are the authority.

**AR-02 · A pair behind a balancer.** Opens from AR-01: availability needs copies, and the database processor is the next wall. The program tier scales by adding servers (a stateless fleet behind a balancer with health checks and autoscaling); sessions leave the servers, because a server that remembers a user cannot be swapped; two servers may now write the same row, which is what the conditional write is for. The database pair is the plain version: one copy that takes over. Leader election and fencing arrive at AR-08, so do not claim them here. Numbers: DR-307 and DR-308; show that the database, not the program tier, sets the limit (three program servers carry 207,360, the database 183,829). Break: the serial part (Q04 or Q08) and AR-03.

**AR-03 · Copies nearby.** Opens from the database limit at AR-02. Of 100 calls a day, 96 are reads: a cache, replicas for the rest, an edge cache for the photos, a rule for what a write does to the copies, sessions moved to the cache. Numbers: DR-309 to DR-312. The page must make one thing plain: the load limit is now far away (1,329,230 with a 90 percent hit ratio, at most 4,320,000 when replicas take every read), and what ends the design is availability: the 99.99 percent target begins at 500,000 users, a pair in one zone gives 0.999695, which is 2.67 hours a year against 52.6 minutes allowed. The minimum hit ratio for 500,000 users is 67 percent (referee only: write it as a `proposed:` line). Break: Q06 with M01 (copies in one zone fail together) and AR-04.

**AR-04 · Several zones.** Opens from the zone limit. Program servers in three zones, the database pair in two, spare capacity so that one zone can be lost (work out how much extra three zones cost, as a `proposed:` line), nothing that must scale up in a hurry, and a stated recovery time. Numbers: DR-314 and DR-315 (0.999995, 2.8 minutes a year before failover time, which the model ignores: say so), and DR-313 for the break: rows (0.4745 MB per user a year) fill one 800 GB primary at 1,685,985 users, and every copy holds the same rows, so copies add reads and availability but not room. Break: Q01 and D04, AR-05.

**AR-05 · Split the data.** Opens from the rows that no longer fit. Notes are placed by author, so a user's own page is one shard and a feed (notes of many authors) asks every shard. Blocks: how to place keys, how to add shards while moving few of them, who knows the map, a way to find notes by something other than the author, ids no single counter hands out, and a famous author's hot partition. Numbers: DR-316 to DR-318: a feed load that waits for S shards is slow with chance 1 minus 0.99 to the power S (0.0199 at two, 0.029701 at three, 2 percent allowed); two shards hold the rows of 3,371,970 users, and a third shard breaks the tail. Break: Q07 and D08, AR-06.

**AR-06 · Precompute what readers want.** Opens from the tail. Do the work when a post is written (fan-out on write), so a feed load reads one shard again and the tail returns to 1 percent; the price is that a post becomes 200 inserts, delivered through a queue by workers, so items now arrive twice, late or out of order. Types: queue and workers, publish and subscribe, a log at the centre, a separate read model. Numbers: DR-319 to DR-322 (221.6 ms a user-day, 311,913 users a shard, 33 shards and 145 program servers at ten million users, 211 machines with a standby for each shard, one failure about every 4.7 days). The page must also say who loses: an author with millions of followers (the fan-out on read block). Break: D01 and AR-07.

**AR-07 · Survive partial failure.** Opens from 211 machines and a failure every 4.7 days: failures are now partial, and a feed load calls many parts. A deadline on every call, retries that spread out, a breaker that stops calling a sick part, a wall around each pool, shedding work when overloaded, a quota per caller. Numbers: DR-323 (8 stores, each slow 1 percent of the time, 7.73 percent of loads slow); add a `proposed:` line for how much load retries add at the worst moment. This rung does not change the type; it hardens it. `breaks_at` is `n/a`: do not invent one. Break: D02 (a timeout does not say whether the work happened), AR-08.

**AR-08 · Agree.** Opens from failures that are now routine (33 shards: a failover about every 11 days, DR-324) and from the question a timeout leaves open. Two leaders must never both write: election, leases with fencing, a replicated log, quorums (D05), an operation that spans stores either all done or all undone (atomic commit against a saga) and a way to publish an event exactly when the data changed (outbox). Add a `proposed:` line for quorum arithmetic (a majority of 3 and of 5). Break: the cost of agreement and the next trouble, change (AR-09). Types: quorum store without a leader, consensus-replicated log.

**AR-09 · Services and cells.** Opens from the fact that every release, poison request and noisy customer reaches everyone at once. Cells (10 cells: a bad release reaches 10 percent, DR-325), isolation of tenants, the three signals (measure, log, trace), an objective and an error budget, alarms, a safe way to deploy, infrastructure kept as code. Types: cell-based, services. Break: Q05 and D01, AR-10.

**AR-10 · A second Region.** Opens from distance and from the loss of a whole Region. 8,000 km is 80 ms there and back at best, 320 ms for four trips (DR-326, DR-327); a Region is one failure domain. A standby and an active pair are different rows of the recovery ladder; two writers need a rule for conflicts. Types: multi-Region with a standby, multi-Region active in both, merge-based multi-writer. Break: M01 and the bill, AR-11.

**AR-11 · Run it.** The last rung. The bill is price times quantity over everything metered, quotas are design inputs, capacity must be planned, and a design that was never broken on purpose is a guess. The row has no drill and no referee: The numbers starts a line with `proposed:` and writes the expression out, from the model's own counts (for example 211 machines at ten million users); every price or quota you cannot cite is `unverified`; the Referee part says `none: cited`. `next` is empty: What breaks next must still name one axiom of the row (M05 or M06) and, instead of a next rung, say what grows beside the ladder (the feature blocks that hang off it as branches later).
