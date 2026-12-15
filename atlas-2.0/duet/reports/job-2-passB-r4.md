# Job 2-passB: Parents of each idea, pass B

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-passB-r4`, made from `atlas-2-0` at `736cd1a`.

**Result:** proposed +178 ideas (29 with no parents)

## What changed

- Ideas proposed by this pass: 178
- Of them with no parents: 29
- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.

## Checks

- Paths: every changed path is allowed for job 2-passB
- Gate: 1000 ideas, 1914 links, 49 cards (6 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-passB-r4)
- [data/proposals/needs-passB.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-passB-r4/atlas-2.0/data/proposals/needs-passB.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0556 DP on broken sequences | I-A0551 | name is vague; could not tell which technique it means |
| I-A0574 Next lexicographic arrangement | I-A0045 | looks like the same idea as Next permutation; maybe merge |
| I-A0575 Kth permutation | I-A0771 | looks like the same idea as Kth permutation by factorials; maybe merge |
| I-A0601 Activity selection | I-A0118 | same idea as Interval scheduling sorted by end; maybe merge |
| I-A0603 Minimum meeting rooms | I-A0029 | repeats Meeting rooms sweep line; I-A0620 Minimum platforms is the same count too |
| I-A0629 and I-A0630 | I-A0112 and I-A0155 | greedy copies of Largest number and Remove K digits; maybe merge |
| I-A0638 Smallest range covering K lists | I-A0858 | same idea as I-A0858; maybe merge |
| I-A0663 Double hashing | I-A0675 | read as an open-addressing probe; it could mean two hashes against collisions |
| I-A0669 Locality-sensitive hashing | I-A0670 | LSH is broader than MinHash (SimHash is LSH too); parent may be backwards |
| I-A0632 Exchange argument | none | a proof technique; I-A0118 activity selection could be its first example |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-passB done". Pass A must be a different task. After both, run job 2-merge.
