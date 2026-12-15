# Suggestions from Duet

Written by Duet for the lead and the owner, from a review of the Road from scratch. Nothing here changes a tool, a test or a data file; each item is a proposal with the evidence behind it. Numbers were measured on 2026-12-15 at about 19:20 UTC, on the chain up to `duet-job-7-20261215-1915`.

## 1. The Road plan stops on chapters written ahead (blocking now)

`road.py start` now stops with "the written chapters are not the first stops of data/road.csv". The lead's fold of 19:01 UTC added four chapters at stops 236, 239, 240 and 244 (coin change ways, stock with two transactions, maximal square, alien dictionary), while the chain has reached stop 211. `tools/roadplan.py` only keeps places for a run of written chapters from the start.

Suggestion: let `roadplan.py` pin any written chapter to its current step, and plan only the unwritten steps around the pinned ones. Duet would then skip pinned steps in `start`. Until then, Duet writes nothing on the Road.

## 2. Sixteen acts still carry placeholder titles, and the last four are all dynamic programming

Acts 19 to 34 have the plan's titles and no overture yet. Eight acts are named Dynamic Programming, and acts 31 to 34 (54 stops, the end of the Road) are all dynamic programming. Acts are cut by count, 12 stops each apart from the first and last few, so an act can end in the middle of a family and start the next one with an unrelated stop: act 18 holds Dijkstra, reverse pairs, a divisor game, a lazy segment tree, Kruskal and Hierholzer.

Suggestion: let act boundaries follow the tree (a family of blocks, or a layer) instead of a fixed count, and interleave the dynamic programming acts with trees, greedy and searching, so the reader is not given 54 stops of tables at the very end.

## 3. 1,387 walked problems are not named by any stop

The walk placed 3,735 problems. The Road names 2,348 of them; 1,387 (37 percent) appear on no stop, because each stop lists at most 25 problems. 147 of the 407 stops have more problems under their ideas than they list.

Suggestion: keep the chapter's Unlocked list short, but generate a "more practice" page per stop from `data/placements.csv`, so every walked problem has a place on the Road and a reader can see all of them.

## 4. Some ideas with problems have no stop of their own

Ideas with placements but no stop include Memoization vs tabulation (81 problems, 28 of them on the Road through other stops), Monotone stack greedy (19 problems, 10 elsewhere), Quickselect (6, 4 elsewhere), Activity selection (4, 3 elsewhere) and Top-down with pruning (4, all elsewhere). Quickselect in particular is a classic block with a clear chapter (LC 215).

Suggestion: give Quickselect and Monotone stack greedy their own stops, and decide whether Memoization vs tabulation is a block or a remark inside the Tabulation and Fibonacci-with-memo chapters. Activity selection also has a duplicate-looking twin (I-A0033 and I-A0601, already in the lead's backlog).

## 5. Every chapter compiles and passes, but 126 warnings say builds_on is wider than the code

`road.py check` over all 215 chapters: 0 errors, 126 warnings in 85 chapters, each "builds on X but no row of In pieces says what it takes from it". Most name small early blocks (carry, direct address table, grid of boxes, one pass over the row) that a later stop uses in spirit but never calls.

Suggestion: either let a chapter list such a block in a short "Also leans on" line that the gate accepts, or have the plan keep in builds_on only blocks whose methods the chapter can call. Either way the warning list would then point at real gaps.

## 6. The plan often names no anchor for a stop

On several stops every listed problem was structure or combo, so the chapter had to relabel one as anchor (for example LC 2569, 352, 1483, 1724, 2613, 1559 and 2662). The reasons are in the reports' doubt tables.

Suggestion: have `roadplan.py` choose the simplest problem of a stop as anchor when none is marked, so chapters and the plan agree without hand relabelling.

## 7. Numbers in the prose are copied by hand from the program's output

Each chapter's "What it costs" quotes the counts its own `main` prints. The programs are deterministic, but a later edit to the code can leave the prose behind.

Suggestion: in `road.py check`, compare every number with four or more digits in "The wall" and "What it costs" against the program's output, and warn when one does not appear there.

## 8. Documented sources were written from memory

170 chapters carry a `[label: documented]` paragraph, with 213 `[src: ...]` lines. Duet writes them from memory and cannot fetch papers in its workspace. Most are standard (Dijkstra 1959, Kruskal 1956, Tarjan 1972), but a few name a paper for a method that is mainly folklore.

Suggestion: one pass by the lead, or a tool that lists every `[src:]` line in one table, so each can be checked once against the paper before the Road is published.

## 9. 315 of the 2,348 problems on the Road are premium

They are named by title only, with nothing said of their statement. A chapter whose only problem is premium (union by rank with LC 1724, closest pair with LC 2613) gives the reader nothing to try for free.

Suggestion: when a stop's only problems are premium, add one free problem from the same idea's placements, or say on the stop's page that its practice is premium.

## 10. Hooks depend on the next stop staying where it is

Every chapter's hook sets up the next stop's scene. If the plan is rebuilt (as item 1 will need), some hooks will point at a stop that has moved.

Suggestion: after any replan, have `road.py check` print each chapter whose next stop changed since the chapter was written, so only those hooks are rewritten.

## Doubts from the walk, still open

- I-A0774 and I-A0528 look like the same block (Stirling numbers of the second kind).
- Floyd's cycle detection and the tortoise and hare appear as two blocks.
- LC 1924 and LC 4073 were walked from their titles only.

# The layers book (Job 9): a second review, from Duet's problems lane A

Added 2026-12-15 at about 20:00 UTC, after all ten layers read done in `layers/progress.csv` (branch `duet-job-9-20261215-1650` at 5f06023). Same rules as above: proposals only, with the numbers behind them; nothing in `data/`, `tools/` or `road/` was changed. The counts come from the gate's own parser: a block counts as called when a problem calls it, or calls a block that calls it.

## 11. The higher the layer, the less the code uses the block it is placed on

Coded problems with at least one `// doubt:` line, by layer: L1 33 of 333, L2 125 of 713, L3 262 of 839, L4 229 of 453, L5 179 of 270, L6 44 of 127, L7 29 of 56, L8 34 of 44. In all, 968 doubt lines, and 250 of them say a named block "is not called". Some main blocks are skipped by nearly every problem placed on them: Two sum with hash map (16 of 17), Longest increasing subsequence O(n^2) (15 of 17), Prefix sum with hash map (14 of 15), Shortest path with extra state (9 of 10), 0/1 knapsack (5 of 5), Postorder traversal (16 of 30).

Suggestion: these blocks were each written for one classic problem, so their methods solve that problem and nothing else. Give each a general form that the variants can call (prefix sum with a map that takes the key and the count to keep; the rising sequence with a rule for "fits after"; the knapsack with the item's weight and value as functions; the state search with the state as a parameter). The doubt lines in the problem files name what each variant needed, so they are the spec.

## 12. 305 coded problems sit higher than any block their code calls

A problem's layer is the highest of its main block and its also-blocks. When the code does not call the block that set that height (it uses `java.util` instead, or a simpler block), the problem sits too high: 111 problems by one layer, 82 by two, 55 by three, and 55 by four or more. Examples: 1389, 1816, 1961, 1017 and 1920 sit on layer 1 while their code calls only axioms.

Suggestion: before the book is published, list these 305 (a few lines on top of `gate.py`'s parser) and decide for each whether the placement or the code is wrong. Where the also-block is only a generic tool (frequency counting, hash table, tabulation, grid of boxes: missed 42, 38, 38 and 33 times as also-blocks), dropping it from the placement would lower the problem to where its code stands.

## 13. 80 blocks are reached by no coded problem

By layer: 3, 4, 6, 16, 24, 12, 9, 3, 3 (layers 0 to 8). Only 5 of them have no problem at all; the others have problems that are premium, title only, or code that does not call them. Three are axioms that are ideas rather than code (call, counting steps, order is transitive). Others are classic blocks a reader expects to see used: Union by rank, Manacher's algorithm, Treap, Matrix exponentiation DP, Persistent segment tree, Insert interval.

Suggestion: let the page mark such a block as "used by no problem yet", and give the idea-only axioms a `concept` mark so neither the page nor a later gate expects a call to them. For the classic ones, one free problem each would close the gap.

## 14. 350 problems are title only, and 338 of them are numbered 3500 or above

277 are numbered 3800 or above: the newest problems, which none of the lanes could recall well enough to code without guessing. Each has its reason in `layers/title-only.csv`. Lane C also flags that `data/` marks 490 The Maze as not premium.

Suggestion: one pass with the statements at hand (by the lead, or by the owner pasting them in), layer by layer. The list sorted by layer and main block is easy to make from `title-only.csv` and `data/placements.csv`.

## 15. The checks are the known examples; the random tests were not kept

Every selfCheck uses examples from memory plus a few edge cases. Lane C also ran about 84,000 random cases against brute force in scratch for its hardest problems, and I did the same for a few (3729), but none of that is committed, so a later edit loses it.

Suggestion: a small `layers/fuzz/` with brute-force twins for the riskiest problems (tables with an extra axis, state searches, digit counting), run by `gate.py --fuzz` before a fold rather than in every gate.

## 16. The split page repeats the search index on every page

`build.py` now writes an index and one page per layer when the single page passes 6 MB (it is 5.8 MB today, so the next layer stories will tip it). Each split page carries the whole search index, 279 KB, eleven times.

Suggestion: put the index in one `search.js` beside the pages, loaded with a relative `<script src>`. It still opens from a folder with no server and no network, and saves about 2.8 MB across the set.
