# Job 2-passA: Parents of each idea, pass A

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-passA-r4`, made from `atlas-2-0` at `736cd1a`.

**Result:** proposed +178 ideas (22 with no parents)

## What changed

- Ideas proposed by this pass: 178
- Of them with no parents: 22
- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.

## Checks

- Paths: every changed path is allowed for job 2-passA
- Gate: 1000 ideas, 1914 links, 49 cards (6 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-passA-r4)
- [data/proposals/needs-passA.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-passA-r4/atlas-2.0/data/proposals/needs-passA.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0601 Activity selection | I-A0118 | looks like the same idea as I-A0118 Interval scheduling sorted by end; possible merge |
| I-A0549 Bitset DP | I-A0404 | I-A0420 Bitset knapsack optimization is a special case; chose not to make it a parent to avoid an inverted link |
| I-A0556 DP on broken sequences | I-A0383 | the name is vague; read it as take-or-skip DP that resets at breaks |
| I-A0663 Double hashing | I-A0675 | could mean the probing scheme or two hashes for strings; read it as the probing scheme |
| I-A0574 Next lexicographic arrangement | I-A0045 | repeats I-A0045 Next permutation; possible merge |
| I-A0629 I-A0630 I-A0638 I-A0645 I-A0657 I-A0680 I-A0714 I-A0717 | earlier twin as parent | each repeats an earlier idea (I-A0112, I-A0155, I-A0858, I-A0022, I-A0104, I-A0236, I-A0681, I-A0646); possible merges |
| I-A0669 Locality-sensitive hashing | I-A0670 | LSH is the general family and MinHash one member; ordered for teaching, could be reversed |
| I-A0599 Dancing links | I-A0598 | there is no doubly linked list idea to name for the O(1) unlink and relink |
| I-A0588 Graph coloring backtracking | I-A0363 | depends on how I-A0363 Graph coloring is defined; may be the same idea |
| I-A0697 Lyndon factorization | none | Duval's scan needs no listed prerequisite; I-A0696 Booth was put under KMP instead |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-passA done". Pass B must be a different task. After both, run job 2-merge.
