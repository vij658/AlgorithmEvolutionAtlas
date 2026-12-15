# Job 3: Put each algorithm problem under an idea

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-3-r2`, made from `atlas-2-0` at `53202d8`.

**Result:** placed +672 (anchor 32, combo 76, constraint 196, structure 368; high 416, medium 256) · set aside +328 · taken back 0

## What changed

- Placements added: 672 on 257 ideas
- By what the problem adds: anchor 32, combo 76, constraint 196, structure 368
- By confidence: high 416, medium 256
- Set aside: 328; taken back: 0

## Checks

- Paths: every changed path is allowed for job 3
- Gate: 1000 ideas, 1914 links, 16 cards (12 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-3-r2)
- [data/link-none.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-3-r2/atlas-2.0/data/link-none.csv)
- [data/placements.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-3-r2/atlas-2.0/data/placements.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| 1307 | I-A0597 structure | cryptarithm treated as a constraint search; the idea is broader than this puzzle |
| 1335 | I-A0073 structure | day-split DP only shares the partition shape with split array largest sum |
| 1548 | I-A0994 structure | shortest path through a word graph read as Viterbi; could also be plain DP |
| 1563 | I-A0518 structure | stone game V interval DP; idea match is loose |
| 1588 | I-A0160 structure | odd-length subarray sums via contribution counting, not monotone stack |
| 1861 | I-A0004 combo I-A0048 | gravity drop then rotate; move-zeroes link is a stretch |
| 1987 | I-A0449 structure | distinct subsequence counting variant; idea counts occurrences instead |
| 2111 | I-A0390 combo I-A0061 | needs the n log n LIS; the idea is the quadratic version |
| 2152 | I-A0809 structure | bitmask DP over covered points; no line-cover idea exists |
| 2167 | I-A0040 structure | prefix and suffix cost DP read as Kadane-like |
| 2172 | I-A0809 structure | slot bitmask DP; Hungarian matching would also fit |
| 2184 | I-A0809 structure | brick wall rows as bitmask states; no profile DP idea |
| 2188 | I-A0402 structure | race laps as unbounded knapsack over precomputed runs |
| 2263 | I-A0861 structure | heap trick for slope DP; no slope-trick idea |
| 2267 | I-A0549 structure | balance-set DP on grid; bitset is one way, not required |
| 2289 | I-A0631 structure | steps counted with a monotone stack plus DP |
| 2360 | I-A0261 structure | longest cycle in a functional graph; no functional-graph idea |
| 2430 | I-A0442 structure | LCP table DP; idea is longest common substring |
| 1320 | none | two-finger typing DP had no matching idea |
| 1924 | none | geometry enclosing circle had no matching idea |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 3 done". Then run job 4, the card pilot.
