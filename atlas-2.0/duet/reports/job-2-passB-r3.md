# Job 2-passB: Parents of each idea, pass B

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-passB-r3`, made from `atlas-2-0` at `1ff8b00`.

**Result:** proposed +180 ideas (2 with no parents)

## What changed

- Ideas proposed by this pass: 180
- Of them with no parents: 2
- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.

## Checks

- Paths: every changed path is allowed for job 2-passB
- Gate: 1000 ideas, 1914 links, 49 cards (6 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-passB-r3)
- [data/proposals/needs-passB.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-passB-r3/atlas-2.0/data/proposals/needs-passB.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0362 | I-A0361 | three TSP or Hamiltonian ideas (I-A0362, I-A0481, I-A0497) may be one idea with I-A0361; possible merge |
| I-A0516 | I-A0514, I-A0809 | looks like the same idea as I-A0489 (Can I win); possible duplicate |
| I-A0518 | I-A0470 | Predict winner on intervals looks like a duplicate of I-A0470 |
| I-A0521 | I-A0421 | Count paths modulo prime looks like a duplicate of I-A0433 |
| I-A0477 | I-A0201, I-A0381 | Unique BST count overlaps I-A0217 (Unique BSTs, Catalan); avoided making a duplicate its parent |
| I-A0415 | I-A0393 | Coin change II overlaps I-A0393 Coin change (ways); possible duplicate |
| I-A0512 | I-A0803 | Nim needs XOR; I-A0803 is the nearest XOR idea but is about single number, not nim-sums |
| I-A0375 | I-A0264 | Louvain also needs greedy local moves and modularity, which have no idea of their own |
| I-A0438 | I-A0421 | Largest plus sign uses four direction run-length tables; no closer parent in the index |
| I-A0378 | none | Line graph is a construction; left with no parents |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-passB done". Pass A must be a different task. After both, run job 2-merge.
