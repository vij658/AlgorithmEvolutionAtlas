# Job 2-passA: Parents of each idea, pass A

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-passA`, made from `atlas-2-0` at `d66c506`.

**Result:** proposed +172 ideas (61 with no parents)

## What changed

- Ideas proposed by this pass: 172
- Of them with no parents: 61
- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.

## Checks

- Paths: every changed path is allowed for job 2-passA
- Gate: 1000 ideas, 1914 links, 2 cards (2 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-passA)
- [data/proposals/needs-passA.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-passA/atlas-2.0/data/proposals/needs-passA.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0084 Merge sort | none | could take a merge step as parent (I-A0019 or I-A0129) but merge is usually taught inside merge sort |
| I-A0029 Meeting rooms sweep line | I-A0027 | sweep line could stand alone; difference array chosen because it is the same +1/-1 counting |
| I-A0110 Merge K sorted arrays | I-A0861 | left out a two-way merge parent; heap is the new piece |
| I-A0057 Fisher-Yates shuffle array | none | looks like the same idea as I-A0941 Fisher-Yates shuffle; possible merge candidate |
| I-A0179 Word ladder BFS | I-A0161 | looks like the same idea as I-A0276 Word ladder graph; possible merge candidate |
| I-A0042 Find missing number by index marking | none | could hang under I-A0041 cyclic sort since both map value to index |
| I-A0096 Cycle sort | none | related to I-A0041 cyclic sort but cyclic sort is the special case so no edge set |
| I-A0074 Median of two sorted arrays | I-A0061 | I-A0831 Kth element of two arrays is a possible second parent |
| I-A0128 Nth node from end | none | a gap two-pointer; could take I-A0002 as parent |
| I-A0070 Square root by binary search | I-A0061 | could equally sit under I-A0071 binary search on answer |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-passA done". Pass B must be a different task. After both, run job 2-merge.
