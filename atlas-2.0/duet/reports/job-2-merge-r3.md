# Job 2-merge: Settle the parents where pass A and pass B disagree

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-merge-r3`, made from `atlas-2-0` at `be9cc5e`.

**Result:** settled +180 ideas (2 with no parents)

## What changed

- What the code did before round 1 (both passes agreed):

```
in both 529; same parents 443 (84%); different 86; only in the first 0; only in the second 0
  I-A0029 Meeting rooms sweep line: first [I-A0027] second [I-A0027 I-A0111]
  I-A0032 Interval list intersection: first [I-A0030] second [I-A0019]
  I-A0036 Skyline sweep line: first [I-A0029 I-A0861] second [I-A0029 I-A0872]
  I-A0038 Prefix XOR queries: first [I-A0021] second [I-A0021 I-A0803]
  I-A0042 Find missing number by index marking: first [] second [I-A0041]
  I-A0046 Reverse in place: first [] second [I-A0001]
  I-A0063 Upper bound: first [I-A0062] second [I-A0061]
  I-A0071 Binary search on answer (capacity): first [I-A0061] second [I-A0062]
  I-A0078 Find K closest elements: first [I-A0062] second [I-A0062 I-A0001]
  I-A0079 Binary search on real numbers: first [I-A0061] second [I-A0071]
  I-A0084 Merge sort: first [] second [I-A0019]
  I-A0086 Quick sort (Hoare): first [I-A0085] second [I-A0085 I-A0001]
  I-A0097 Bitonic sort: first [] second [I-A0084]
  I-A0098 Pancake sort: first [I-A0046] second [I-A0046 I-A0083]
  I-A0110 Merge K sorted arrays: first [I-A0861] second [I-A0019 I-A0861]
  I-A0113 Sort characters by frequency: first [I-A0643] second [I-A0643 I-A0111]
  I-A0116 Relative sort order: first [I-A0111] second [I-A0090]
  I-A0117 Meeting scheduling by sorting: first [] second [I-A0032]
  I-A0120 Minimum swaps to sort: first [] second [I-A0096]
  I-A0122 Reverse list recursively: first [] second [I-A0121]
  I-A0128 Nth node from end: first [] second [I-A0002]
  I-A0131 Sort list with merge sort: first [I-A0084 I-A0127 I-A0129] second [I-A0084 I-A0127]
  I-A0140 Flatten multilevel list: first [] second [I-A0261]
  I-A0167 Jump game VI with deque: first [I-A0387 I-A0012] second [I-A0012]
  I-A0178 Perfect squares BFS: first [I-A0161] second [I-A0277]
  ... and 61 more in data/proposals/needs-disputed.csv
applied 443 agreed idea(s); 86 disputed idea(s) wait for a decision (next skeleton lists them)
```

- Disputed ideas decided: 180 ideas settled in all, 2 of them with no parents

Ideas with no parents (the foundations this job settled):

- I-A0378 Line graph
- I-A0381 Fibonacci with memo

## Checks

- Paths: every changed path is allowed for job 2-merge
- Gate: 1000 ideas, 1914 links, 49 cards (6 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-merge-r3)
- [data/ideas.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge-r3/atlas-2.0/data/ideas.csv)
- [data/pipeline.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge-r3/atlas-2.0/data/pipeline.csv)
- [data/proposals/needs-disputed.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge-r3/atlas-2.0/data/proposals/needs-disputed.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0477 | parent I-A0217 Unique BSTs (Catalan), kept as two ideas | looks like the same idea as I-A0217; did not merge, a merge is the supervisor's call (Q4) |
| I-A0516 | parent I-A0489 Can I win game | same name as I-A0489, likely a duplicate; linked as parent rather than merged |
| I-A0521 | parent I-A0433 Paths count modulo prime | likely duplicate of I-A0433; linked as parent rather than merged |
| I-A0519 | parent I-A0470 Predict the winner (pass A) | coins in a line is close to predict the winner; may be the same idea |
| I-A0484 | parents I-A0416 + I-A0809 | may be the same idea as I-A0416 Partition into K subsets |
| I-A0428 | parents I-A0152 + I-A0039 (pass A), not I-A0153 | I-A0153 Maximal rectangle (stack chapter) may be the same idea as this DP version |
| I-A0375 | parents I-A0958 hill climbing + I-A0264 connected components | neither pass fit well; dropped A's condensation DAG (that is for strongly connected parts) |
| I-A0401 | parent I-A0383 House robber (pass B) | take-or-skip choice reads closer than plain memo; pass A said I-A0381 |
| I-A0404 | parent I-A0401 0/1 knapsack (pass B) | subset sum is often taught before knapsack; the other order is defensible |
| I-A0407 | parent I-A0408 Multi-dimensional knapsack (pass B) | ones and zeroes is a two-capacity knapsack |
| I-A0453 | parent I-A0461 Matrix chain multiplication (pass B) | scramble string is a split-point interval DP |
| I-A0512 | parent I-A0803 Single number via XOR (pass B) | Nim's answer is the XOR of the piles; pass A gave no parents |
| I-A0499 | parent I-A0809 Subsets via bitmask (pass A) | the idea's name is vague; could instead build on I-A0818 Counting bits |
| I-A0438 I-A0439 | parent I-A0039 Running max/min arrays (pass A) | both are directional run-length arrays; I-A0021 prefix sums would also fit |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-merge done". Read the list of foundation ideas in the report. Then run job 3.
