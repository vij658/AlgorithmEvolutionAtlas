# Job 2-passB: Parents of each idea, pass B

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-passB-r2`, made from `atlas-2-0` at `4fa238b`.

**Result:** proposed +177 ideas (12 with no parents)

## What changed

- Ideas proposed by this pass: 177
- Of them with no parents: 12
- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.

## Checks

- Paths: every changed path is allowed for job 2-passB
- Gate: 1000 ideas, 1914 links, 42 cards (4 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-passB-r2)
- [data/proposals/needs-passB.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-passB-r2/atlas-2.0/data/proposals/needs-passB.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0240 | I-A0193 | Diameter via DP looks like the same idea as Diameter of tree; may be a merge candidate rather than a child |
| I-A0283 | none | Bellman-Ford given no parents; relaxation is basic, but some would put unweighted shortest path first |
| I-A0285 | none | Floyd-Warshall given no parents; it is a DP over intermediate nodes and needs no earlier graph idea |
| I-A0324 | I-A0861 | Prim needs a heap only for speed; the plain version needs no parent at all |
| I-A0217 | I-A0201 | Unique BSTs could instead hang from Catalan numbers (I-A0764 or I-A0527); kept BST only to avoid guessing the math chain |
| I-A0249 | I-A0061 | Skip list as binary search over linked levels; a sorted linked list idea would fit better if one existed |
| I-A0252 | I-A0021 | Segment tree under prefix sums; it may be better treated as a foundation with no parents |
| I-A0342 | I-A0335 | Tarjan SCC linked to bridges for the shared low-link idea; could equally sit under plain DFS |
| I-A0349 | I-A0261 | Kuhn matching under DFS rather than Ford-Fulkerson; it came first historically |
| I-A0260 | none | Quadtree given no parents; it could sit beside K-d tree as a sibling |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-passB done". Pass A must be a different task. After both, run job 2-merge.
