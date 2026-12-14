# Job 1 report: resolve

Branch `duet-job-1`, made from `atlas-2-0` at a36fd49 ("Add Atlas 2.0 tree"). No commits on `atlas-2-0` were newer than that when the job started (2026-12-14). Every change was made with `python3 -I tools/atlas.py`; scratch files stayed in `/tmp`.

## Counts

| | D02 technique tags | D09 chapters and variants |
|---|---|---|
| open at the start | 210 | 271 |
| items linked to at least one idea | 117 | 162 |
| links added | 182 | 291 |
| items set aside (`link --none`) | 93 | 109 |
| open at the end | 0 | 0 |

Ideas with at least one link: D02 49 → 171, D09 49 → 287. Total links 1316 → 1789. Roles used: `names` where the item is about the idea, `uses` where the idea relies on the item's technique, `part-of` where the idea is one piece of a chapter.

Why items were set aside:

- D02: broad families that name no single idea (Array, DP, Greedy, Math, String, Sort, Graph, Tree, Backtracking, Bit Manipulation, Number Theory and similar), site labels (CTCI, Tricky, Case Works, Promise, Recursive CTE, Window Function) and named results the idea list has no entry for (Chicken McNugget Theorem, Fast Walsh–Hadamard Transform, Welzl's Algorithm, Small-to-Large Merging, Coordinate Compression and similar).
- D09: all of Part 0 (0.1 to 0.20 and the four loop variants), history chapters (Babylonian maths through Von Neumann, except where a chapter plainly carries an idea, such as the sieve and Euclid), broad overviews (Arrays, Strings, Recursion, Tree Foundations, Graph Theory, Dynamic Programming, The Evolution of Sorting, Number Theory), and topics with no idea in the list (Link-Cut Trees, DSU on Tree, Gale-Shapley, SVMs, CNNs, RNNs, reinforcement learning, generative models, quantum computing, ternary search, binary GCD, Lehmer's algorithm, Momentum, Adam, RMSProp).

## Merges (12)

Each pair is one concept listed twice; the kept idea keeps its id and links, and nothing was deleted.

| duplicate | kept | why |
|---|---|---|
| I-A0895 2D binary indexed tree | I-A0257 2D Fenwick tree | one structure under two names |
| I-A0884 Fenwick tree prefix sums | I-A0256 Fenwick tree | prefix sums are what a Fenwick tree is for |
| I-A0172 0-1 BFS with deque | I-A0288 0-1 BFS | 0-1 BFS is always run with a deque |
| I-A0527 Catalan counting | I-A0764 Catalan numbers | counting Catalan objects is the Catalan idea |
| I-A0477 Unique BST count | I-A0217 Unique BSTs (Catalan) | both count unique BSTs on n keys |
| I-A0652 LRU via hash and list | I-A0901 LRU cache | same cache; kept the entry in the cache group |
| I-A0653 LFU cache | I-A0902 LFU cache | same name twice; kept the cache group |
| I-A0873 Two-heap median | I-A0106 Median maintenance with two heaps | same running-median method |
| I-A0056 Product of array except self | I-A0037 Prefix product excluding self | same prefix and suffix product idea |
| I-A0952 Treap random priorities | I-A0243 Treap | a treap is defined by its random priorities |
| I-A0362 Travelling salesman bitmask | I-A0481 Travelling salesman DP | same subset DP |
| I-A0118 Interval scheduling sorted by end | I-A0601 Activity selection | earliest-end greedy under another name |

Likely duplicates left alone, because no item needed both and the right one to keep is a judgment for Job 2: sparse table (I-A0258, I-A0886); segment tree (I-A0252, I-A0881) and lazy propagation (I-A0253, I-A0883); interval tree (I-A0251, I-A0896); persistent segment tree (I-A0255, I-A0891); merge sort tree (I-A0254, I-A0890); fast power (I-A0753, I-A0782, I-A0829, I-A0835); randomized quicksort (I-A0087, I-A0944, I-A0948); skip list (I-A0249, I-A0951); task scheduler (I-A0606, I-A0170, I-A0850); Fisher-Yates (I-A0057, I-A0941); egg drop (I-A0476, I-A0966); knight's tour (I-A0585, I-A0967); can I win (I-A0489, I-A0516); flood fill (I-A0266, I-A0963); happy number (I-A0650, I-A0979); count and say (I-A0715, I-A0977); game of life (I-A0052, I-A0964); Tower of Hanoi (I-A0828, I-A0961); pancake sort (I-A0098, I-A0971); consistent hashing (I-A0667, I-A0939, I-A0918); PageRank (I-A0373, I-A0999); random walk (I-A0372, I-A0955); Miller-Rabin (I-A0749, I-A0949); heapify (I-A0841, I-A0842); offline connectivity (I-A0329, I-A0334).

## Gate and tests

- `python3 -I tools/atlas.py gate --all`: 0 errors. 1000 ideas, 1789 links, 2 cards. Warnings: the two draft cards (I-A0008, I-A0009) are now stale because their packs gained links, as expected after a resolve (I-A0009's pack hash moved from 59707f74cda8 to 655f3df42a5c); the crosswalk warning that LeetCode 460 is reached from A1000 items 0653 and 0902 is the LFU pair merged above, so it is now one idea.
- `python3 -I tools/test_atlas.py`: 54 of 54 passed.
- `python3 -I tools/dims.py check`: 0 errors.

## The ten judgments I was least sure of

| item | idea | why unsure |
|---|---|---|
| tag:Hungarian Bipartite Matching | I-A0349 Bipartite matching (Kuhn) | read as the unweighted augmenting-path method because a separate weighted tag exists; it could mean I-A0351 |
| tag:Cantor Ordering | I-A0770 Permutation rank, I-A0771 Kth permutation by factorials | assumed it means the Cantor expansion of a permutation |
| tag:Ordered Set | I-A0250 Order statistic tree | the tag may mean any balanced ordered set, not one with rank queries |
| tag:Sorted List | I-A0250 Order statistic tree | read as an indexable sorted container; could be plain sorted-order problems |
| tag:Persistent Union Find, tag:Versioned Union Find | I-A0338 Union-find with rollback | rollback is the usual offline route, but true persistence is a different structure |
| tag:Fast Subset Transform | I-A0498 Sum over subsets (SOS DP) | assumed it means the subset zeta transform |
| tag:Hash Table | I-A0654 Design hash map | a usage tag mapped to the idea of building a hash map |
| tag:Multiplicative Order | I-A0759 Primitive roots (uses) | primitive roots rest on the order of an element; the tag's problem may not need them |
| variant 31.4.4 First True / Last True | I-A0062 Lower bound | predicate search is wider than lower bound |
| Ch.137 Euler Tour Trees | I-A0237 Euler tour flattening | the chapter is about dynamic trees; the idea is the static flattening |
