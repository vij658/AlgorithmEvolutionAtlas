# Job 2-merge: Settle the parents where pass A and pass B disagree

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-merge-r2`, made from `atlas-2-0` at `8429a59`.

**Result:** settled +177 ideas (11 with no parents)

## What changed

- What the code did before round 1 (both passes agreed):

```
in both 349; same parents 293 (84%); different 56; only in the first 0; only in the second 0
  I-A0029 Meeting rooms sweep line: first [I-A0027] second [I-A0027 I-A0111]
  I-A0032 Interval list intersection: first [I-A0030] second [I-A0019]
  I-A0036 Skyline sweep line: first [I-A0029 I-A0861] second [I-A0029 I-A0872]
  I-A0038 Prefix XOR queries: first [I-A0021] second [I-A0021 I-A0803]
  I-A0042 Find missing number by index marking: first [] second [I-A0041]
  I-A0046 Reverse in place: first [] second [I-A0001]
  I-A0063 Upper bound: first [I-A0062] second [I-A0061]
  I-A0071 Binary search on answer (capacity): first [I-A0061] second [I-A0062]
  I-A0078 Find K closest elements: first [I-A0062] second [I-A0062 I-A0001]
  I-A0079 Binary search on real numbers: first [I-A0061] second [I-A0071]
  I-A0084 Merge sort: first [] second [I-A0019]
  I-A0086 Quick sort (Hoare): first [I-A0085] second [I-A0085 I-A0001]
  I-A0097 Bitonic sort: first [] second [I-A0084]
  I-A0098 Pancake sort: first [I-A0046] second [I-A0046 I-A0083]
  I-A0110 Merge K sorted arrays: first [I-A0861] second [I-A0019 I-A0861]
  I-A0113 Sort characters by frequency: first [I-A0643] second [I-A0643 I-A0111]
  I-A0116 Relative sort order: first [I-A0111] second [I-A0090]
  I-A0117 Meeting scheduling by sorting: first [] second [I-A0032]
  I-A0120 Minimum swaps to sort: first [] second [I-A0096]
  I-A0122 Reverse list recursively: first [] second [I-A0121]
  I-A0128 Nth node from end: first [] second [I-A0002]
  I-A0131 Sort list with merge sort: first [I-A0084 I-A0127 I-A0129] second [I-A0084 I-A0127]
  I-A0140 Flatten multilevel list: first [] second [I-A0261]
  I-A0167 Jump game VI with deque: first [I-A0387 I-A0012] second [I-A0012]
  I-A0178 Perfect squares BFS: first [I-A0161] second [I-A0277]
  ... and 31 more in data/proposals/needs-disputed.csv
applied 293 agreed idea(s); 56 disputed idea(s) wait for a decision (next skeleton lists them)
```

- Disputed ideas decided: 177 ideas settled in all, 11 of them with no parents

Ideas with no parents (the foundations this job settled):

- I-A0181 Inorder traversal
- I-A0182 Preorder traversal
- I-A0183 Postorder traversal
- I-A0191 Maximum depth
- I-A0194 Invert tree
- I-A0196 Same tree
- I-A0198 Path sum
- I-A0261 DFS recursive
- I-A0283 Bellman-Ford
- I-A0285 Floyd-Warshall
- I-A0321 Union-find with path compression

## Checks

- Paths: every changed path is allowed for job 2-merge
- Gate: 1000 ideas, 1914 links, 49 cards (6 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-merge-r2)
- [data/ideas.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge-r2/atlas-2.0/data/ideas.csv)
- [data/pipeline.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge-r2/atlas-2.0/data/pipeline.csv)
- [data/proposals/needs-disputed.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge-r2/atlas-2.0/data/proposals/needs-disputed.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0240 | kept Diameter via DP as its own idea with parent I-A0193 Diameter of tree, no merge | pass B flagged a possible duplicate; the DP version reads as a technique for the same question, so I left both and let the parent link show the tie |
| I-A0222 | used B: LCA by recursion plus sparse table | binary lifting builds the same powers-of-two jump table, though it is not range minimum |
| I-A0223 | used B: Euler tour plus sparse table, dropped LCA by recursion | the tour and range minimum are what one must know first; plain LCA is not required |
| I-A0251 | used B: AVL rotations plus merge intervals | an interval tree is an augmented balanced tree; A's BST insert alone missed the interval part |
| I-A0252 | used A: prefix sums plus binary search as divide and conquer | the halving structure matters as much as the range-sum motivation |
| I-A0260 | used A: binary search as divide and conquer | B gave no parent; recursive quartering is a divide and conquer split |
| I-A0293 | used A: Dijkstra on grid over Dijkstra with heap | the problem is a grid search, and the grid idea already rests on the heap one |
| I-A0294 | used A: Dijkstra on grid | same reasoning as I-A0293 |
| I-A0296 | used A: Kahn's algorithm over DFS topological sort | either order works; chose Kahn's for both DAG path ideas to stay consistent |
| I-A0316 | used A: Kahn's algorithm | consistent with I-A0296 |
| I-A0320 | used A: build order with dependencies | install order is a direct use of that idea, which already rests on Kahn's |
| I-A0341 | used B: DFS topological sort only | finish order is the key prerequisite and that idea already implies recursive DFS |
| I-A0342 | used B: bridges in graph | Tarjan's low-link values come straight from the bridge idea |
| I-A0343 | combined: Kosaraju plus condensation DAG | needs one SCC method and the component DAG for the reverse-order assignment |
| I-A0344 | used A: path existence | augmenting means finding any path with spare capacity |
| I-A0268 | used B: BFS by levels | two-colouring by levels is the plainest explanation; DFS would also work |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-merge done". Read the list of foundation ideas in the report. Then run job 3.
