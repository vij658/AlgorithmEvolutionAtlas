# Job 2-passB: Parents of each idea, pass B

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-passB`, made from `atlas-2-0` at `d66c506`.

**Result:** proposed +172 ideas (52 with no parents)

## What changed

- Ideas proposed by this pass: 172
- Of them with no parents: 52
- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.

## Checks

- Paths: every changed path is allowed for job 2-passB
- Gate: 1000 ideas, 1914 links, 2 cards (2 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-passB)
- [data/proposals/needs-passB.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-passB/atlas-2.0/data/proposals/needs-passB.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0074 | I-A0061 | the partition search may be better taught after I-A0831 kth element of two arrays |
| I-A0057 | none | looks like the same idea as I-A0941 Fisher-Yates shuffle; a merge may be due |
| I-A0118 | none | looks like the same idea as I-A0601 Activity selection; a merge may be due |
| I-A0155 | I-A0150 | looks like the same idea as I-A0630 Remove K digits greedy; a merge may be due |
| I-A0170 | I-A0861 + I-A0643 | overlaps I-A0606 and I-A0850; the counting formula needs no heap at all |
| I-A0179 | I-A0277 | looks like the same idea as I-A0276 Word ladder graph |
| I-A0020 | none | could take I-A0085 Lomuto partition as a parent instead of standing alone |
| I-A0030 | none | sorting by start is assumed basic, as in I-A0006 and I-A0029 |
| I-A0086 | I-A0085 + I-A0001 | Hoare's scheme came first historically; making it a child of Lomuto is a teaching order only |
| I-A0129 | none | could take I-A0019 merge of sorted arrays as its parent |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-passB done". Pass A must be a different task. After both, run job 2-merge.
