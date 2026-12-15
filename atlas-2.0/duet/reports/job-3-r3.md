# Job 3: Put each algorithm problem under an idea

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-3-r3`, made from `atlas-2-0` at `8264775`.

**Result:** placed +761 (anchor 2, combo 265, constraint 143, structure 351; high 277, medium 484) · set aside +239 · taken back 0

## What changed

- Placements added: 761 on 150 ideas
- By what the problem adds: anchor 2, combo 265, constraint 143, structure 351
- By confidence: high 277, medium 484
- Set aside: 239; taken back: 0

## Checks

- Paths: every changed path is allowed for job 3
- Gate: 1000 ideas, 1914 links, 16 cards (13 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-3-r3)
- [data/link-none.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-3-r3/atlas-2.0/data/link-none.csv)
- [data/placements.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-3-r3/atlas-2.0/data/placements.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| 2436 | I-A0741 structure | GCD idea is used only as a side step; the main work is counting |
| 2448 | I-A0021 combo I-A0061 | prefix sums plus search, but the search may be a plain scan |
| 2503 | I-A0861 combo I-A0061 | heap and search pairing is a loose fit for this simulation |
| 2510 | I-A0423 structure | grid path DP shape matches, but the cost rule differs a lot |
| 2603 | I-A0313 structure | trimming leaves is shared, the goal is not minimum height |
| 2638 | I-A0383 structure | house-robber style choice on a sorted run, not adjacent houses |
| 2809 | I-A0401 combo I-A0111 | knapsack after sorting; could be read as plain greedy |
| 2826 | I-A0390 structure | LIS O(n^2) is the slow version of what this needs |
| 2863 | I-A0111 combo I-A0039 | sort plus running max is a loose reading of the task |
| 2902 | I-A0402 combo I-A0643 | bounded counts with a sliding window, unbounded knapsack is an approximation |
| 3091 | I-A0632 structure | mostly a closed-form math question; greedy reading is weak |
| 3209 | I-A0643 combo I-A0812 | AND-range counting by distinct values; frequency link is thin |
| 3292 | I-A0683 combo I-A0632 | Z-function plus greedy jump; DP reading also fits |
| 3334 | I-A0741 combo I-A0039 | GCD and LCM prefix and suffix arrays; LCM idea not linked |
| 3373 | I-A0268 combo I-A0161 | parity coloring of a tree read as a bipartite check |
| 3444 | I-A0482 combo I-A0743 | submask DP with LCM; matches but the cost part is extra |
| 3474 | I-A0683 combo I-A0632 | could equally be KMP; greedy fill is the larger part |
| 3495 | I-A0021 structure | prefix over powers of four; the counting is closer to math |
| 3534 | I-A0222 combo I-A0001 | binary lifting over a sorted jump table; two pointers builds it |
| 3595 | I-A0804 constraint | single-number bit counting with two different counts |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 3 done". Then run job 4, the card pilot.
