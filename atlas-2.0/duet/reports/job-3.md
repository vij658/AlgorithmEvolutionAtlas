# Job 3: Put each algorithm problem under an idea

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-3`, made from `atlas-2-0` at `3075af9`.

**Result:** placed +702 (anchor 256, combo 28, constraint 220, structure 198; high 426, low 3, medium 273) · set aside +298 · taken back 0

## What changed

- Placements added: 702 on 343 ideas
- By what the problem adds: anchor 256, combo 28, constraint 220, structure 198
- By confidence: high 426, low 3, medium 273
- Set aside: 298; taken back: 0

## Checks

- Paths: every changed path is allowed for job 3
- Gate: 1000 ideas, 1914 links, 2 cards (2 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-3)
- [data/link-none.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-3/atlas-2.0/data/link-none.csv)
- [data/placements.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-3/atlas-2.0/data/placements.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| 156 | I-A0121 anchor | low confidence; reverse-list fit is loose |
| 390 | I-A0962 | low confidence placement |
| 1105 | I-A0454 structure | partition DP shape only; no linear-partition idea exists |
| 149 | combo | combo pairing unsure |
| 222 | combo | combo pairing unsure |
| 616 | I-A0030 combo | second idea may not be needed |
| 758 | I-A0030 combo | second idea may not be needed |
| 36 | I-A0643 | frequency counting may be too generic |
| 217 | I-A0643 anchor | anchor may be too strong |
| 1001 | I-A0643 | frequency counting may be too generic |
| 700 | I-A0201 anchor | anchor may be too strong |
| 957 | I-A0650 structure | happy number idea may be duplicated by I-A0979 |
| 1178 | I-A0482 structure | submask enumeration, but a trie or bitmask-count idea might fit better |
| 1157 | I-A0054 combo with I-A0252 | many valid approaches; segment tree of candidates is one |
| 1250 | I-A0742 constraint | Bezout fit; plain Euclid I-A0741 may be the better anchor |
| 1284 | I-A0298 structure | BFS over masks; lights-out I-A0980 is another fit |
| ideas | I-A0217 vs I-A0477, I-A0179 vs I-A0276, I-A0650 vs I-A0979, I-A0476 vs I-A0966 | look like duplicate ideas |
| sim | many easy simulation and math problems | set aside as fitting no idea |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 3 done". Then run job 4, the card pilot.
