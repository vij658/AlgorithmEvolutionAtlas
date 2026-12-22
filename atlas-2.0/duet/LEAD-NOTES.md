<!-- V20 · 2026-12-22 03:31 CST -->
# Notes from the lead

The lead (the supervising Claude session) writes here. Duet reads it; Duet never edits it.

## 2026-12-15, before going away (the owner's order: Duet runs on its own once the lead's usage is nearly spent)

- The walk is at about a quarter of the algorithm problems. The tree is sound: 24 axioms, built blocks in layers, every walked problem stands on blocks that end in an axiom.
- Duet keeps walking in a chain (`CHAIN: yes` on the board). The lead folds the newest branch when it is back and applies cleanup rounds with `walk.py apply --lead [--redo]`. When the walk is complete the chain goes straight on to the road (`tools/road.py start`), six chapters a session, with no wait for the lead.
- Known cleanups waiting for the lead (do not fix them yourself; note new ones in `/tmp/unsure.txt`):
  - Nine problems that only need sorted order lean on Merge sort (LC 475, 1099, 1385, 1564, 1589, 2007, 2500, 1005, 1619). They should stand on a plain sort block, with Merge sort, Heap sort and the others built on it. The same for the heap family: a priority queue block first, then Binary heap built on it.
  - Title-only problems (2026 and premium) are walked with low or medium confidence; they need their statements.
  - Near-duplicate old ideas (for example Happy number cycle detection and Happy numbers; Merge sort on lists and Merge two sorted lists) are to be merged by the lead.

## The road, while the lead is away

- The stops of the Road come from the finished tree (`tools/roadplan.py`, run by the first `road.py start`); `data/road.csv` holds them, the six hand-made Act I stops first. Duet writes a chapter per stop (`duet/ROAD.md` is the guide). Each chapter passes the gate before it is pushed (`road.py done`). The gate checks the shape, the words, the closure rule and the labels, and compiles the Java if `javac` exists where Duet runs.
- If `javac` is not there the chapters are written blind. The lead compiles every chapter at the fold (`fold.py`, then `roadfix.py`) and lists the broken ones in `data/road-fixes.csv`; the road serves those first.
- When the lead is back: fold the newest tip of the chain with `foldpush.py`, read the doubts in `duet/reports/job-7-*.md`, republish the tree and the Road pages, then judge the voice of the first chapters before more are written (hold the road with `HOLD: 7` while deciding).
- Ideas for the credit once the Road is done: a worked problem for every problem a stop unlocks (the solution in pieces, with the Java of the earlier stops), then the A1000 cards.
- Act headers: when every stop of an act has its chapter, the road serves the act itself (title, question, overture; `road.py act N ...`) before the next stop. Until then an act carries the plan's placeholder title ("Array Manipulation (2)"). The overtures are the narrative between the chapters, so read the first ones and send word through the board if the voice is wrong.
- Cleanup window that was planned for the end of the walk (hold the walk with `HOLD: 8` and fold the newest tip with a lead round): the sort and heap family still has placements made before the "tool first" rule. About 25 problems carry Merge sort as their main or also block where `sort the row` (I-W0036) is meant, and Merge sort, Heap sort and Binary heap should be REVISEd to stand on `sort the row` and `priority queue` (I-W0037). The 1,300 placements by `duet-job-3` are walked again by the walk, so they sort themselves out. Doing it before the Road starts keeps the Road from teaching the same idea twice.

## 2026-12-15, the cleanup backlog for after job 9

Do these only when job 9 (the layers book) has finished. The layers are written from the tree: a changed parent moves a block to another layer, and the Layer files of every affected layer must then be redone and run through the layers gate again.

- Sort and heap family (tool first, the inside later): blocks that only use a tool stand on the black-box block. I-A0006, I-A0111, I-A0114 and I-W0034 move from merge sort to the sort block I-W0036; I-A0103, I-A0110, I-A0119, I-A0130, I-A0170, I-A0281 and I-A0310 move from binary heap to the priority queue I-W0037. The lead's cleanup script (kept outside the repo) writes the two round files; regenerate them on the final tree, dry-run each with `walk.py apply FILE --lead --redo --dry`, then apply.
- A block for dynamic programming over subset masks is missing: LC 1986, 2152, 2174, 2992, 3376.
- Duplicate-looking blocks to merge or tell apart: I-A0033 and I-A0601 (activity selection), I-A0590 and I-A0416 (partition to k subsets), I-A0618 and I-A0851 (reorganize string), and the kind of wildcard matching.
- Duet's placement doubts from the layers work are listed under Doubts in `duet/reports/job-9-*.md` (about 30 problems in layer 1 alone). Duet was asked to add the missing small methods (bitwise AND, a 64-bit bit method) inside the existing bit block, not as new tree blocks.
- Title-only problems (premium, or too new to state reliably) carry a number and a title and no code. They need statements, which the lead's workspace cannot fetch.
- How the pieces fold: the Road with the lead's fold script for job 7 and 8 branches; the layers with a second script that merges the newest tip of each lane (no suffix, `-blocks`, `-c`), runs the layers gate, scans for private words, and pushes. The gate regenerates `layers/progress.csv`, so a conflict there is always resolved by regenerating it. The layers page is built by `layers/build.py` and is not committed.

## 2026-12-15, 19:00 UTC: the lead's parallel jobs

Nine helper agents worked for six minutes in their own worktrees. Kept: four Road chapters from the later acts (coin-change-ways, stock-with-two-transactions, maximal-square, alien-dictionary), each checked with `road.py check` before the fold. Left out: a layer 3 story and 111 layer 4 problem methods. Lane A had already written layer-3.md and reached chunk 6 of the layer 4 problems by the time they finished, so merging them would have doubled its work and clashed with its next chunks. Rule for next time: read the newest lane tips before giving a helper a layers task, and give helpers only Road stops far from where the Road session is working (it reads the Road from the front).

## 2026-12-19: the premium problems (the lead's handover to job 12)

- The owner has no LeetCode Premium. In the list 810 problems are premium; 512 of them are on the tree (123 numbered below 1,000; 125 from 1,000 to 1,999; 117 from 2,000 to 2,999; 62 from 3,000 to 3,499; 85 from 3,500). Each stands on blocks like any other problem. In the book each is a number and a title, because rule 6 of `CLAUDE.md`, `layers/README.md` and the gate (`layers/gate.py`: a premium problem has no code) say so. The other 350 title-only problems are free ones that are too new to state reliably.
- Done by the lead: `layers/build.py` adds, under each premium problem, a line naming up to 3 free problems with code that use the same block (same block first, same step, nearest difficulty). 469 of 512 have some; 43 have none, because no free problem with code uses their blocks, so the block's own code is the practice. New: `layers/premium.py` (status, list, check) and `layers/premium-practice.csv` (header only). A row that has practice replaces the mechanical default in the book. The layers gate passed with 0 errors; the page has 0 private-word hits and 0 external addresses.
- Given to Duet: job 12 on the board, one lane, 512 rows in number order. Its rows say which free problems are closest by idea, and whether Duet could state the premium problem from its title alone (`recall`). No statement and no code.
- The lead's review of job 12: `premium.py check` passes; read 40 rows spread over the layers and judge whether each practice problem is the nearest idea; read the recall counts (well, partly, no); fold with a script that allows only `layers/premium-practice.csv` and `duet/reports/job-12-`; leak scan; rebuild and update the layers page.
- Not decided, the owner's call: whether premium problems may ever get an own-words ask line and code written from memory. That needs the lead to change rule 6, the gate's premium check and the README, and it needs the owner's yes. The recall column of job 12 will say how many could be done reliably. Until then: titles only.
- Lead's tests, seen on 2026-12-19 and not caused by job 12: `tools/test_roadjob.py` passes 8 of 11 (the same 3 failed at commit 6b26d4e, before job 12; cause not looked into), and `tools/test_road.py` runs past its own time limit. `tools/test_atlas.py` (76 of 76), `tools/test_walk.py` (23 of 23) and the layers gate pass. Look into the two Road test files when the lead has time.

## 2026-12-19, later: job 12 folded, and the locks the upstream table misses

- Job 12 is folded (343ded1): 512 rows, `premium.py check` passed, recall 337 well, 114 partly, 61 no. The book shows the why sentence only for a `well` row. A `partly` row shows its practice list marked as a looser match. A `no` row keeps the mechanical default.
- Found while reviewing: the upstream table (`kamyu104`) leaves the lock off some problems that LeetCode shows as locked. Four were looked at on LeetCode's own pages (one page each, 2026-12-19) and fixed: 490 The Maze, 499 The Maze III, 505 The Maze II, 1245 Tree Diameter. Their ask lines and code are out of the book (rule 6). `LOCK_FIX` in `tools/extract_leetcode_index.py` keeps the fix on a rebuild and `data/ATTRIBUTION.md` says so. Now 814 problems are premium here (810 upstream), 516 of them on the tree; coded 2,869, title only 866. These four have no row in `layers/premium-practice.csv` yet (`premium.py status` shows it) and show the mechanical default.
- Left undone on purpose: no sweep of every flag through LeetCode's site or its list endpoint. One page for one suspect is fine; thousands of pages are not. The rest of the audit is job 13 on the board (`layers/locks.py`, `layers/lock-suspects.csv`), proposals only: from memory, for each coded problem, Duet writes locked, likely, free or unsure with a short note. Review plan for the lead: look at about ten `locked` rows, one LeetCode page each. If nine or more are locked, set all `locked` rows to premium (a wrong flip costs a free problem its code, it leaks nothing). Look at the `likely` rows one page at a time, a few at a time. Put the confirmed ones in `LOCK_FIX`, make the entries title-only, add rows to `layers/premium-practice.csv`, run the gate, rebuild, update the page. The fold script for job 13 (path check: `layers/lock-suspects.csv` and `duet/reports/job-13-`) is `fold13.sh`, kept outside the repo. Until then any coded problem could still turn out to be a locked one.
- LintCode (the owner's question): of eight premium titles tried, six opened there without signing in; two were not found by a guessed address. LintCode's version can differ from LeetCode's (its Alien Dictionary asks for more) and its numbers differ. The book says in one plain sentence that many premium problems can be found there by title. No links, no per-problem mapping.
- Duet's block proposals from job 12 (the owner and the lead decide on the tree; nothing was changed): 244 fits the merge-two-sorted-lists block better; 271 belongs on the serialize and deserialize block, not "assemble from digits"; 1564 wants a plain sort of the row, not a merge sort; 2098 likewise (main block merge sort → sort the row); 1099 and 1885 are in the report with their reasons: `duet/reports/job-12-20261219-1055.md`.

## 2026-12-19, later still: job 13 folded, 32 more locks

- Job 13 (the lock audit) is folded (2da71a4): 2,869 rows, locked 31, likely 1, free 995, unsure 1,842. The `free` rows are every coded problem up to number 1300 that is not a suspect; above 1300 the answer is `unsure`, apart from 1554. So the audit says little about the problems above 1300.
- All 32 suspects (31 locked, 1 likely) were opened on LeetCode, one page each, and all 32 are locked, Duet's least sure ones (742, 750) included. With the four found earlier, 36 problems are now title-only: 490, 499, 505, 544, 555, 681, 683, 716, 723, 734, 737, 742, 750, 751, 755, 760, 772, 774, 1176, 1228, 1229, 1230, 1231, 1243, 1244, 1245, 1246, 1256, 1257, 1258, 1259, 1271, 1272, 1273, 1274, 1554. `LOCK_FIX` in the extractor holds the list and `data/ATTRIBUTION.md` says so. In the list 846 problems are premium, 548 of them on the tree; coded 2,837, title only 898 (548 locked, 350 too new).
- Pattern: the early biweekly contests (1228 to 1274 here) are locked, and so are a number of problems in the 500s and 700s that the public table misses. A guess for where more may hide: numbers 1300 to 1700 (the 2020 contests) and the rows the audit marked `unsure`. A second look can start there, one page at a time.
- Done by the lead in the same step: `layers/locks.py` accepts a row for a problem that has since become title-only; row 644 of `layers/premium-practice.csv` lost practice problem 774 (locked); two title typos in the list fixed (306, 1888); the card row of 1176 got the Premium prefix; the asks, methods and checks of the 32 left `layers/java/Layer*Problems.java` (gate passes, 0 errors).
- Open: 36 locked problems have no row in `layers/premium-practice.csv` (`premium.py status` lists them): run job 12 again with the same prompt. The idea cards are stale against the registry (47 of 49 fail the pack check, at the pushed commit before this change as well as after): old, not caused by the lock fix.
- Duet's job 13 report also asks whether 2877 to 2891 belong on the tree: it says they are Pandas exercises (a data frame study plan) that sit there as coded algorithm problems. Not looked at yet. Its other data proposals (old titles, some levels) are cosmetic.

## 2026-12-19: job 12 rerun folded, Pandas question closed

- Job 12 rerun folded (f984de1): 548 rows, every locked problem has a practice row. Layers page updated.
- Problems 2877-2891 (the Pandas exercises) are coded in Layer 1 as table exercises over a grid and placed on the tree. They read fine as table practice, so they stay. The owner can move them out later; nothing depends on them.
- Still open: locks above number 1300 (flag means at least these), jobs 10 and 11 (not started), Duet's six block proposals, the release PR (owner opens it).

## 2026-12-19: the layers page redesigned (build.py only)

- Full-width page. Every axiom, block and problem is a box in columns that fill the screen; one light hue per layer, strong heading bars, a Dark button.
- An axiom's code is open. Every other code box folds. All code boxes have Copy (it works while folded).
- Expand all and Collapse all: page, each layer, each section (axioms or blocks, and the problems that stand on it), each group of problems. Expand all opens everything under it; Collapse all closes the code boxes. A heading folds on click.
- One page up to 12 MB (SPLIT_AT), so the default build is the single page. Tested in headless Chrome at phone and desktop widths: no script errors, no sideways scroll, copy gives the exact code.
- No ideas, data or Java changed. The gate was not rerun (nothing it reads changed); premium and lock checks pass.

## 2026-12-20: the axioms and Layer 1 reworded; the first EPUB and PDF (book V1)

- The owner's review comments (`layers/review-comments.md`, V11) are applied to Layer 0 and Layer 1 only: the model card, the compare axiom as a plain if and else, the Rhind doubling and the Ariane 5 story in numbers, Fact and Logic boxes, a story on every axiom, a tint per box.
- One tree change, through `walk.py apply --lead`: the long larger and smaller moved from Layer 0 to the accumulator block in Layer 1, so I-L0025 now needs compare. 41 call sites in Layers 1 to 5 follow. The gate passes with 0 errors.
- Do not edit `layers/text/layer-0.md`, `layers/text/layer-1.md` or the Layer 0 and Layer 1 Java; the owner is still reviewing them. Do not rebuild the page or the book; the owner says when.
- `layers/book.py` is the book builder. Duet jobs do not run it and do not touch `layers/book-versions.csv`.

## 2026-12-21: job 10, lane r1 folded

- Merged `duet-job-10-20261219-1822-r1` with `--no-ff`. It adds the referees for layers 0 to 2 (`layers/referee/Layer0Referee.java`, `Layer1Referee.java`, `Layer2Referee.java`): 1,066 coded problems and 473,680 random checks, and it fixes two methods (1515 in `Layer1Problems.java`, 3614 in `Layer2Problems.java`). No block was changed.
- Checked on the merged tree, not only on the branch: the gate passes with 0 errors, and the three referees print 0 wrong for 32, 331 and 703 problems. Compile line: `javac --release 11 -d OUT layers/java/*.java layers/referee/*.java`, then `java -cp OUT Layer2Referee`.
- Still open from its doubts: 18 problems have fewer than 50 checks; the four thread problems (1114 to 1117) are checked only by repeated runs; the 1515 fix is a local descent that passed every random case but is not a proof; and the references are not fully independent where they use the list helpers of `Layer1` or the design classes of `Layer2` (Trie, RunningMedian), which are the thing under test.
- Lanes r2 to r5 and job 11 have not come back yet. Fold each the same way: look at the changed paths, run the gate, compile and run its referees on the merged tree, then push.

## 2026-12-21 23:18: AWS Atlas, fuel for the new week (after the Tuesday 13:00 refill)

- Done and folded at 00:17 (merge commits d7e69f4 to 91e430d): the six report-only audit seats AD1 to AD3, V4, V5 and V6. All six reached the $499 stop at 00:04 and checked in. Their non-ok rows were re-checked by the lead and the real errors fixed in commit 1f2cd66 (17 design pages, 9 drill rows, two block lines, placements for DS-004 and DS-028). Left alone on purpose: the placement-only weak items DR-007 and DR-037 (on B-request-response; they also stand on B-slo-error-budget) and DR-011 (on B-worker-pool; it also stands on B-hot-key-split; the reader suggested B-thread-coordination). Still open from V6: the lesson text of outage rows OU-002, OU-005, OU-012 and OU-014, to be re-read against the AWS summaries.
- Cards S10 (layer 1: B-sizing, Fact ids F800 to F829), S11 (layer 3: B-write-policy, F830 to F879) and S13 (layers 7 and 8, five blocks, F930 to F979) are on the board and in LEAD-ORDERS since 00:21, together with AD4 (second reader for the 15 design pages that AD1 and AD2 left unread: DS-030 to DS-034 and DS-058 to DS-067). They open only after the refill. They exist because 7 block pages still say `[label: unknown]`: sizing, write-policy, global-routing, multi-region, alarm, capacity-planning and tenant-isolation (83 of 90 pages have a documented story and none is folklore; the saga paper `src-sagas-1987` was read and its row says checked yes). Fact ids for the lead: F400 to F499 are used up and F980 to F997 of the overflow; left are F998 and F999, plus F880 to F929 (the S12 card was removed, so that range is free: use it as a second lead overflow range). Each seat card carries hints from memory for where to look.
- At N1 (13:05): LEAD-ORDERS item 6 holds a pre-signed GO (AD4 only since 02:05 on 12-22, when the lead closed S10, S11 and S13 after writing their seven stories itself; the credit used must show under $50). When a seat is folded the lead writes the Story lines from its `story | B-id | F###` lines, labels them documented only with a `[src: id]` whose row says `checked` yes, and leaves the label unknown where nothing was read.
- Next (the S seats are closed): second readers in the shape of V3 for the new facts (cards V7 to V10, to be written), then rebuild the reading edition.

## 2026-12-22 01:50: block B3 begins; the 5-hour limit and the fix batch

- The lead's own 5-hour limit was hit at about 00:28 (the message said it resets 1:40 AM). Everything was pushed first (`1f2cd66`, working tree clean); only the outage re-read stopped. Block B3 began at 01:50, after the reset. The backup wakes 'Retry B3 a' and 'Retry B3 b' should find this line and end without doing anything.
- Design changes of 2026-12-22 (all checked): DS-004 and DS-028 now place B-read-replica (round file `lead-20261222-01.txt`; the old B-hot-key-split rows were dropped by a lead script, because `apply` cannot drop), since the hot key there is read often and written rarely; B-autoscaling now says a floor of one per zone and enough that losing a zone still carries the quietest hour (it said two per zone).
- Duet is idle at its $499 stop until the refill (Tue 13:00). The routine 'Atlas lead-orders watch (hourly)' belongs to another session; its 00:58 run failed on the usage limit. The Duet branch baseline for the next checks is `/tmp/lead-s7/heads-0148.txt` (205 names, written 01:49).
- Reading edition: V17 was live at this point; V18 (01:55) and V19 (with the seven stories) follow, see the last section.

## 2026-12-22 02:05: all 90 block stories documented; seats S10, S11 and S13 closed

- The seven pages that still said `[label: unknown]` (sizing, write-policy, global-routing, multi-region, alarm, capacity-planning, tenant-isolation) now carry a documented Story, each from a page the lead read on 12-22. Added: 9 sources and 15 facts (F880 to F894). Documented 90 of 90, folklore 0, unknown 0. Write-policy rests on the DAX blog post and the abstract of Smith 1982 (its section on write-through versus copy-back was not readable, so nothing is claimed from it). Fact ids left for the lead: F896 to F929, F998, F999 (F895 was used at 02:10).
- Seats S10, S11 and S13 are closed: their cards say so, the board shows `done`, and LEAD-ORDERS item 6 now names only AD4. Duet stays idle until the refill (Tue 13:00).
- Outage rows OU-002, OU-003, OU-005, OU-012 and OU-014 were re-read against AWS's own summaries and corrected (commit 47c67c7); the date of OU-012 (2011-08-07) was confirmed from the weekdays on the page.
- Reading edition V18 went live at 01:55; V19, with the seven stories, is next.

## 2026-12-22 02:27: reset plan V4, axioms ok, Duet check 20

- The owner asked at 02:11 for an accurate plan for the free reset. The lead read the official pages (the Holiday 2026 promotion and the Duet credit article) and wrote `aws-atlas-2.0/duet/LEAD-USAGE-PLAN_2026-12-22_V4.md`: no press before Tue 13:00; press at 95% weekly on any day, or at the Thu 21:00 last call whatever the bar shows; deadline Fri 01:59 CST. V4 replaces the reset parts of V3. The weekly points that one 5-hour window costs are still unmeasured; the readings on Wed 09:00, Wed 21:00 and Thu 09:00 will give them.
- The stored wake "New week N1 launch" was rewritten (it said to paste prompts; the lead guides Duet through the files). The Week 3 wake still says to start Duet tasks: use the same no-paste wording. The other reset wakes still name plan V1; V4 wins.
- Commit f4e4db7 (02:10): all 16 Logic axioms are now `ok` (all 24 ok), nine statements tightened, fact F895 added. The reading edition V19 predates these edits; V20 is still to be built.
- Duet check 20 (02:24): 205 branch names, none new; the newest Duet commit is 00:04. Check 21 is due 02:37.
- The owner asked at 02:17 for a prior-art survey: do books, papers, talks or video series exist that do what the two Atlases do (axioms, blocks, layers) for algorithms and for system design on AWS, partial approaches included? Done at 02:47: see the next section.

## 2026-12-22 02:47: prior-art survey written, Duet check 21

- Duet check 21 (02:39): 205 branch names, none new; the newest Duet commit is still 00:04; Duet stays idle until the refill. Check 22 is due 02:52.
- The prior-art survey the owner asked for at 02:17 is written as a private Claude Docs doc titled "Atlas prior-art survey 2026-12-22 V1": nine sections and a drawing of 15 works against eight traits. It is not in the repo; the owner has the link in chat.
- Verdict: no single work found has the Atlas combination for either subject, and for AWS none derives services from stated principles. Nearest partial matches: Nand2Tetris (layers with a supplied checker, other subject), Cachin and colleagues (blocks from earlier blocks, with code), the Educative Grokking course (building blocks in dependency order), USACO Guide (problems attached to ordered modules), and Stepanov and Rose (a history thread that starts from the same Rhind-papyrus doubling as our multiplication axiom story).
- Found nowhere: stories labelled by evidence, facts kept apart from logic with recheck dates, and a stated memorize-versus-derive split. Caveat: a web search only; no book read in full, no video watched; the doc lists what was not checked.
- Ideas worth borrowing, with authors to cite, are in section 6 of the doc: derived-from links between blocks (Merritt), prerequisites and progress per module (USACO Guide), ordering by need (Joshi), an implication map (Jepsen), simulation drills (MIT 6.5840). Open for the owner: cite Stepanov and Rose beside the doubling story, and record the surveyed works as unchecked sources.

## 2026-12-22 03:09: six seats queued, survey V2, check procedure V2, Duet checks 22 and 23

- Six seats are queued for the refill (commit 8e7bcb3; board V24, orders V20): AD4 (design pages DS-030 to DS-034 and DS-058 to DS-067), V7 to V10 (second readers for 162 Fact rows that nobody had double-checked) and S14 (source reader for the 14 axiom stories that still say unknown). None has a branch yet; they start only after the refill (Tue 13:00).
- Reading edition V20 (02:48) is built, browser-tested and live in the artifact; it shows all 24 axioms ok and the 90 documented block stories.
- Duet checks 22 (02:52) and 23 (03:06) found the same 205 branch names as the 02:39 baseline; the newest Duet commit is still 00:04, so Duet is idle until the refill. Check 24 is due 03:21.
- The prior-art survey is now V2 (03:06). Every work that was listed by title only has a link, marked as opened or as seen only in search results. Two of the lead's own claims were corrected: the catalog of Joshi's patterns is alphabetical, so "each pattern answers a failure of the one before" is not supported (the contents show an ordered replication part, nothing more); and the second edition of Kleppmann's book has a co-author, Riccomini. No rating in the survey's drawing changed. The survey is not in the repo.
- Check procedure V2 replaces V1: the baseline is `heads-0239.txt`, and the stale bullet is rewritten (no block story says unknown; the 14 axiom stories wait for S14, then the lead writes them from the Fact rows, at most 60 words each).
- Open: the 14 axiom Story lines after S14 is folded; the verdicts of V7 to V10 and AD4 after the refill; one design walkthrough each for B-request-response and B-thread-coordination.

## 2026-12-22 03:19: reading edition V21, three reader seats, quiet-hour scans

- Reading edition V21 (03:15) is live in the artifact. The builder (`awsbuild.py` V10) now tags a pointer from an early layer to a block of a later layer with a small "layer N" tag: 18 pointers on 13 pages, none on the Unlocks lines. The contents order already follows each block's needs (no block is listed before a block it needs). No page text changed.
- Three newcomer-reader seats are queued for the refill, after the six listed above: RD1 (layers 1 to 3, 34 pages), RD2 (layers 4 and 5, 24 pages) and RD3 (layers 6 to 8, 32 pages). Report only: each writes `duet/verify/RDn-reader.md` and says, page by page, where a first-time reader would stop (an unexplained term, a vague claim, a missing step, a picture that misleads, a cost or a break that does not fit the rule, a clash). The lead decides the fixes. Commit 86cd298; board V25 and orders V21 (item 6 names nine seats).
- Scans that found nothing to fix: vague wording across the 90 block pages (every hit carries a figure or a source); the one open number doubt on the unique-ids page (already fixed); every block has at least one drill. Two blocks, B-request-response and B-thread-coordination, still have no design walkthrough placed on them; that stays open.
- Duet check at 03:17: the same 205 branch names. The next full check is due 03:21.

## 2026-12-22 03:31: technical read of the block pages, reading edition V22

- I read the rule, cost, breaks-when and logic parts of all 90 block pages as a technical reviewer and recomputed every number in them. Most pages hold. Seven small corrections went in. B-hot-key-split now opens on a write-heavy counter (its rule is the write split, and the three designs that use it are counters). B-fan-out-read sends hot reads to a cache or copies, not to the split. B-append-only-log says to save the position after handling and cope with repeats. B-eviction-ttl says the refresh bound holds when one caller at a time rebuilds an entry. B-write-policy says write-back risks up to rate times interval, just before a flush. B-bulkhead has 120 workers so that the 105 needed fit. B-network-boundary no longer applies the IAM deny rule to network rule lists. DR-120's note says "at most".
- Left as they are: DR-154 counts the chance that a write is followed within the lag by a write from the other Region (one side of each conflicting pair); the key-wrapping drill uses the 32-byte plain key, and a wrapped key is somewhat larger, but the ratio to the data still holds.
- Reading edition V22 is built (90 blocks, 90 pages). The nine seats queued for the refill are unchanged; the three newcomer readers will read the corrected pages. Phone-width test of V21 at 390 px: no sideways overflow, nothing to fix.
