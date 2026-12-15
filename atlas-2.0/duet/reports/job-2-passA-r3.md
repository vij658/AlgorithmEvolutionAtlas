# Job 2-passA: Parents of each idea, pass A

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-passA-r3`, made from `atlas-2-0` at `1ff8b00`.

**Result:** proposed +180 ideas (3 with no parents)

## What changed

- Ideas proposed by this pass: 180
- Of them with no parents: 3
- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.

## Checks

- Paths: every changed path is allowed for job 2-passA
- Gate: 1000 ideas, 1914 links, 49 cards (6 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-passA-r3)
- [data/proposals/needs-passA.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-passA-r3/atlas-2.0/data/proposals/needs-passA.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0362 | I-A0361 | Travelling salesman bitmask looks like the same idea as I-A0481 Travelling salesman DP; may be a merge, not a parent link |
| I-A0415 | I-A0393 | Coin change II and Coin change (ways) look like one idea; may be a merge |
| I-A0418 | I-A0239 | Knapsack on tree and Tree knapsack DP look like one idea; may be a merge |
| I-A0477 | I-A0217 | Unique BST count duplicates Unique BSTs (Catalan); see the earlier possible-duplicate question |
| I-A0484 | I-A0416 | Partition into K subsets and its mask version may be one idea (also I-A0590 in backtracking) |
| I-A0516 | I-A0489 | Can I win appears twice (I-A0489 and I-A0516); likely one idea |
| I-A0518 | I-A0470 | Predict winner on intervals repeats Predict the winner; also I-A0475 vs I-A0464 and I-A0430 vs I-A0429 and I-A0521 vs I-A0433 |
| I-A0499 | I-A0809 | name is vague; could not tell which technique it means, so gave only bitmask basics |
| I-A0510 | I-A0514 | Flip game as one-move listing needs no game theory; the game version does; chose the game reading |
| I-A0378 | none | Line graph is a construction with no listed prerequisite; there is no basic graph-representation idea to point to |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-passA done". Pass B must be a different task. After both, run job 2-merge.
