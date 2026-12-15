# Job 1: Link tags and chapters to ideas

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-1-r3`, made from `atlas-2-0` at `25e6ae9`.

**Result:** links +602 (D02 251, D09 351) · set aside +154 · merged +7

## What changed

- Links added: 602 (D02 251, D09 351), on 345 ideas
- Set aside (they name no idea): 154 (D02 64, D09 90)
- Merged: I-A0106 into I-A0873
- Merged: I-A0172 into I-A0288
- Merged: I-A0256 into I-A0884
- Merged: I-A0257 into I-A0895
- Merged: I-A0258 into I-A0886
- Merged: I-A0652 into I-A0901
- Merged: I-A0653 into I-A0902

## Checks

- Paths: every changed path is allowed for job 1
- Gate: 1000 ideas, 1914 links, 2 cards (2 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-1-r3)
- [data/idea-links.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-1-r3/atlas-2.0/data/idea-links.csv)
- [data/ideas.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-1-r3/atlas-2.0/data/ideas.csv)
- [data/link-none.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-1-r3/atlas-2.0/data/link-none.csv)
- [data/pipeline.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-1-r3/atlas-2.0/data/pipeline.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| merge I-A0257 into I-A0895 | kept 2D binary indexed tree | sure they are one structure; chose the range-query entry over the tree entry |
| merge I-A0258 into I-A0886 | kept Sparse table RMQ | sparse table and its RMQ use read as one idea; owner may want them apart |
| merge I-A0256 into I-A0884 | kept Fenwick tree prefix sums | same structure; the kept name is narrower than plain Fenwick tree |
| merge I-A0172 into I-A0288 | kept 0-1 BFS | same algorithm; kept the shortest-paths entry over the deque entry |
| merge I-A0652 into I-A0901 | kept LRU cache | LRU via hash and list is the usual LRU design; kept the cache entry |
| merge I-A0653 into I-A0902 | kept LFU cache | same name listed twice |
| merge I-A0106 into I-A0873 | kept Two-heap median | same technique; I-A0848 Median from data stream may also be the same idea and was left alone |
| tag:Bit Manipulation, tag:Graph, tag:Tree, tag:Number Theory | three representative ideas each | broad tags covering a whole family; picked typical members rather than all |
| D09 broad chapters (18 Arrays, 46 Tree Foundations, 57 Graph Theory, 71 DP) | part-of to typical ideas | chapter text not read, only titles; links are representative |
| D09 73.4.5 Multiple Knapsack | I-A0403 Bounded knapsack | read multiple knapsack as bounded knapsack; it can also mean several knapsacks |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 1 done". Then run jobs 2-passA and 2-passB, two separate tasks.
