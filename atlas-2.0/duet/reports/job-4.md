# Job 4: Ten cards, to learn what a card costs

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-4`, made from `atlas-2-0` at `bac26b9`.

**Result:** cards ok +10 · failed +0

## What changed

- Cards written: 10: I-A0008 (redo), I-A0009 (redo), I-A0001 (new), I-A0002 (new), I-A0019 (new), I-A0020 (new), I-A0018 (new), I-A0022 (new), I-A0038 (new), I-A0086 (new)
- Cards that failed the gate three times: 0

## Checks

- Paths: every changed path is allowed for job 4
- Gate: 1000 ideas, 1914 links, 10 cards (1 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-4)
- [I-A0001 Opposite-end two pointers](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0001.md)
- [I-A0002 Fast and slow pointers](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0002.md)
- [I-A0008 Fixed-size sliding window](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0008.md)
- [I-A0009 Variable-size sliding window](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0009.md)
- [I-A0018 Trapping rain water two-pointer](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0018.md)
- [I-A0019 Merge two sorted arrays in place](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0019.md)
- [I-A0020 Dutch national flag partition](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0020.md)
- [I-A0022 Prefix sum with hash map](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0022.md)
- [I-A0038 Prefix XOR queries](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0038.md)
- [I-A0086 Quick sort (Hoare)](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/ideas/I-A0086.md)
- [data/pipeline.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-4/atlas-2.0/data/pipeline.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0008 | "out-of-date cards come first" | redid it first, but writing its parent I-A0001 afterwards changed its pack again, so it is stale once more; next card job should write parents before children |
| I-A0038 | "Problems: only ones the pack lists" | the pack lists no XOR range problem (the D09 list is the chapter's shared list), so the table is left empty rather than adding an unlisted problem |
| I-A0022 | the anchor #560 also names the sibling idea "Subarray sum equals K" | used #560 as anchor because nothing placed is the plain case; a checker may want it moved to the sibling |
| I-A0002 | History label for the tortoise-and-hare credit to Floyd | labelled folklore with no source, since the credit is common but the pack gives no primary source |
| I-A0086 | History label documented with sources not in the pack | cited Hoare's 1961 CACM algorithm and 1962 Computer Journal paper from general knowledge; a checker should confirm the citations |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 4 done" and the two Usage numbers. Then run job 6 on these cards, in a different task.
