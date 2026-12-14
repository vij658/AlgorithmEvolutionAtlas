# Job 1: Link tags and chapters to ideas

Run on 2026-12-14 by a Claude Duet task, on branch `duet-job-1-r2`, made from `atlas-2-0` at `13abf85`.

**Result:** links +474 (D01 1, D02 182, D09 291) · set aside +202 · merged +12

## What changed

- Links added: 474 (D01 1, D02 182, D09 291), on 318 ideas
- Set aside (they name no idea): 202 (D02 93, D09 109)
- Merged: I-A0056 into I-A0037
- Merged: I-A0118 into I-A0601
- Merged: I-A0172 into I-A0288
- Merged: I-A0362 into I-A0481
- Merged: I-A0477 into I-A0217
- Merged: I-A0527 into I-A0764
- Merged: I-A0652 into I-A0901
- Merged: I-A0653 into I-A0902
- Merged: I-A0873 into I-A0106
- Merged: I-A0884 into I-A0256
- Merged: I-A0895 into I-A0257
- Merged: I-A0952 into I-A0243

## Checks

- Paths: every changed path is allowed for job 1
- Gate: 1000 ideas, 1789 links, 2 cards (2 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-1-r2)
- [data/idea-links.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-1-r2/atlas-2.0/data/idea-links.csv)
- [data/ideas.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-1-r2/atlas-2.0/data/ideas.csv)
- [data/link-none.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-1-r2/atlas-2.0/data/link-none.csv)
- [data/pipeline.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-1-r2/atlas-2.0/data/pipeline.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| merge I-A0895I-A0257, I-A0884I-A0256, I-A0172I-A0288, I-A0527I-A0764 | kept the lower id with the seed links | Fenwick, 0-1 BFS and Catalan twins; for Fenwick the range-query group may fit the name better |
| merge I-A0477I-A0217, I-A0873I-A0106, I-A0056I-A0037, I-A0362I-A0481 | kept the one whose group fits the name | same problem or method listed twice; sure they are one, less sure which group should keep it |
| merge I-A0652I-A0901, I-A0653I-A0902, I-A0952I-A0243, I-A0118I-A0601 | kept the cache, tree and greedy entries | LRU, LFU, treap and earliest-end scheduling listed twice |
| tag:Hungarian Bipartite Matching | I-A0349 Bipartite matching (Kuhn) | read as unweighted because a weighted tag exists; could mean I-A0351 |
| tag:Cantor Ordering | I-A0770 Permutation rank, I-A0771 Kth permutation by factorials | assumed it means the Cantor expansion of a permutation |
| tag:Ordered Set and tag:Sorted List | I-A0250 Order statistic tree | may mean any balanced ordered container, not one with rank queries |
| tag:Persistent Union Find and tag:Versioned Union Find | I-A0338 Union-find with rollback | rollback is the offline route; true persistence is another structure |
| tag:Fast Subset Transform | I-A0498 Sum over subsets (SOS DP) | assumed it means the subset zeta transform |
| tag:Hash Table | I-A0654 Design hash map | a usage tag mapped to the idea of building a hash map |
| Ch.137 Euler Tour Trees | I-A0237 Euler tour flattening | the chapter is about dynamic trees; the idea is the static flattening |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 1 done". Then run jobs 2-passA and 2-passB, two separate tasks.
