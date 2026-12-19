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
