# Job 3: Put each algorithm problem under an idea

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-3-r4`, made from `atlas-2-0` at `b44e21b`.

**Result:** placed +397 (combo 150, constraint 38, structure 209; high 126, low 29, medium 242) · set aside +124 · taken back 0

## What changed

- Placements added: 397 on 112 ideas
- By what the problem adds: combo 150, constraint 38, structure 209
- By confidence: high 126, low 29, medium 242
- Set aside: 124; taken back: 0

## Checks

- Paths: every changed path is allowed for job 3
- Gate: 1000 ideas, 1914 links, 25 cards (18 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-3-r4)
- [data/link-none.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-3-r4/atlas-2.0/data/link-none.csv)
- [data/placements.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-3-r4/atlas-2.0/data/placements.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| 3609 | I-A0741 structure | backward walk read as Euclid-like; may not be the core idea |
| 3686 | I-A0551 structure | stable subsequences DP; the state is unclear |
| 3717 | I-A0551 structure | beautiful array ops; DP shape is a guess |
| 3743 | I-A0551 structure | cyclic partition score; general DP only |
| 3752 | I-A0632 structure | negated permutation to target; greedy reason is thin |
| 3763 | I-A0632 structure | threshold sum; greedy order not checked |
| 3766 | I-A0809 structure | precomputed binary palindromes; bitmask link is loose |
| 3802 | I-A0001 structure | paint sheets counting; two pointers may be secondary |
| 3806 | I-A0632 combo I-A0111 | bitwise AND after increments; bit-by-bit greedy |
| 3834 | I-A0141 structure | merge adjacent equal is a stack simulation, not brackets |
| 3864 | I-A0551 combo I-A0021 | binary string partition; may be divide and conquer |
| 3923 | I-A0161 structure | generations to target may be pure math |
| 3950 | I-A0801 structure | consecutive set bits; simple bit check |
| 3989 | I-A0809 combo I-A0111 | consistent columns; approach unclear |
| 4005 | I-A0643 structure | equal array via bit ops; frequency link loose |
| 4059 | I-A0632 combo I-A0111 | largest power array; greedy order is a guess |
| 4060 | I-A0522 structure | evenly good integers counted by digits; not checked |
| 4066 | I-A0643 structure | equal adjacent pairs after one change; may be plain scan |
| 4109 | I-A0643 combo I-A0021 | needs a Z-function idea the atlas does not have |
| 3704 | I-A0525 structure | digit DP placed under digit-sum counting, not I-A0522 Digit DP |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 3 done". Then run job 4, the card pilot.
