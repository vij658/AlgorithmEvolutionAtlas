# Notes from the lead

The lead (the supervising Claude session) writes here. Duet reads it; Duet never edits it.

## 2026-12-15, before going away (the owner's order: Duet runs on its own once the lead's usage is nearly spent)

- The walk is at about a quarter of the algorithm problems. The tree is sound: 24 axioms, built blocks in layers, every walked problem stands on blocks that end in an axiom.
- Duet keeps walking in a chain (`CHAIN: yes` on the board). The lead folds the newest branch when it is back, applies cleanup rounds with `walk.py apply --lead [--redo]`, and then starts the road.
- Known cleanups waiting for the lead (do not fix them yourself; note new ones in `/tmp/unsure.txt`):
  - Nine problems that only need sorted order lean on Merge sort (LC 475, 1099, 1385, 1564, 1589, 2007, 2500, 1005, 1619). They should stand on a plain sort block, with Merge sort, Heap sort and the others built on it. The same for the heap family: a priority queue block first, then Binary heap built on it.
  - Title-only problems (2026 and premium) are walked with low or medium confidence; they need their statements.
  - Near-duplicate old ideas (for example Happy number cycle detection and Happy numbers; Merge sort on lists and Merge two sorted lists) are to be merged by the lead.
