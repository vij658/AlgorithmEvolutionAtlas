# Job 2-passA: Parents of each idea, pass A

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-passA-r2`, made from `atlas-2-0` at `4fa238b`.

**Result:** proposed +177 ideas (12 with no parents)

## What changed

- Ideas proposed by this pass: 177
- Of them with no parents: 12
- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.

## Checks

- Paths: every changed path is allowed for job 2-passA
- Gate: 1000 ideas, 1914 links, 42 cards (4 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-passA-r2)
- [data/proposals/needs-passA.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-passA-r2/atlas-2.0/data/proposals/needs-passA.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0217 | I-A0201, I-A0527 | Catalan counting may itself be taught through this BST count, so the arrow could run the other way |
| I-A0249 | I-A0061 | No basic linked-list idea exists; binary search stands in for the sorted-layers intuition |
| I-A0229 | I-A0224 | Cameras uses three states and a greedy reading; house robber III is the nearest two-state tree DP |
| I-A0349 | I-A0261, I-A0268 | Kuhn could equally hang under Ford-Fulkerson; chose the simpler DFS route |
| I-A0358 | I-A0324 | Stoer-Wagner's phase looks like Prim, but it may stand alone with no parent |
| I-A0313 | I-A0301 | Leaf trimming resembles Kahn on an undirected tree; diameter centres are another valid route |
| I-A0191 | none | Maximum depth treated as basic recursion with no parent |
| I-A0235 | I-A0183 | Decomposition itself needs only subtree sizes; segment tree left to I-A0238 |
| I-A0324 | I-A0861 | Prim needs a heap; the cut property idea is not its own node here |
| I-A0322 | I-A0321 | Union by rank and path compression are independent refinements; chose path compression as the base |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-passA done". Pass B must be a different task. After both, run job 2-merge.
