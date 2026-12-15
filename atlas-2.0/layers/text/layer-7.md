---
layer: 7
title: Searches over states and weights
---

## Model card

- Picture: a delivery map. The roads now have lengths, some are free, and a stop may be a whole situation (where the van is and what it still carries), not just a place.
- Rule: a block on this layer calls at least one layer-6 block, and nothing above layer 6 except earlier blocks of this layer, always by name.
- Cost: Dijkstra costs about the edges times log of the nodes; the 0-1 search and the two-ended search cost one pass over the edges they touch. The grid tables cost one step per cell, and the profile sweep two to the rows per column.
- Breaks when: the state itself must grow, such as a shortest path that also tracks keys collected, or a table over two strings with a third rule. Those wait for layer 8.
- Unlocks: 23 blocks and 77 problems.

## In hand

Everything from [layer 0](#layer-0) to [layer 5](#layer-5), and from [layer 6](#layer-6): the island count, flood fill, the bipartite check, multi-source and unweighted shortest paths, shortest paths in a graph with no cycles, the course orders, strong groups, the robbers, decode ways, the halving rising run, coin change, partitions, the paths grid, the palindrome counts, the interval tables, the travelling salesman, the stock rules, digit counts, word search.

## The new move

Every search before this layer counted steps. Layer 7 lets a step cost something. When costs differ, a heap decides which node to settle next, and the breadth-first levels become Dijkstra's settled order. When costs are only 0 or 1, a deque is enough. When both ends are known, two searches meet in the middle.

The same move happens to the tables. The paths grid gets a price on each cell and becomes the minimum path sum. Give it a second string and it becomes the longest common subsequence. Sweep it in time and it counts the ways out of the board.

The flow is king: a rotting orange is a multi-source search, a word ladder is an unweighted search over words, and a lock is the same search over four wheels. Each block names the search it rides on.

## The blocks

Each block says what it is, what it is built from and the glue that joins the parts, and, where a first source is known, how people came to need it. The code sits in Layer7.java in the order you meet the blocks here.

### I-A0171 Rotting oranges multi-source BFS

**What it is.** How long until every fresh orange rots: start BFS from all rotten oranges at once, and each BFS level is one minute.

**Built from.** Multi-source BFS (layer 6). [label: folklore]

### I-A0179 Word ladder BFS

**What it is.** The fewest one-letter changes from one word to another through a word list: BFS where each word links to words one letter away.

**Built from.** Shortest path in unweighted graph (layer 6). [label: folklore]

### I-A0180 Open the lock BFS

**What it is.** The fewest wheel turns to open a lock while avoiding dead codes: BFS over codes, each linked to the codes one turn of one wheel away.

**Built from.** Shortest path in unweighted graph (layer 6). [label: folklore]

### I-A0224 House robber III

**What it is.** Rob a binary tree with no parent and child both taken: each node returns its best with itself taken and without, combined from the children up.

**Built from.** House robber (layer 6), Postorder traversal (layer 3). The glue: each node returns its best total with and without itself robbed, combined bottom-up. [label: folklore]

### I-A0226 Tree diameter by two BFS

**What it is.** The longest path in a tree: BFS from any node to the farthest node, then BFS from there; the second distance is the diameter.

**Built from.** Diameter of tree (layer 4), Shortest path in unweighted graph (layer 6). The glue: the farthest node from any start is one end of a longest path so a second search measures it. [label: folklore]

### I-A0279 Bidirectional BFS

**What it is.** Shortest path between two known ends: grow a BFS from each end, the smaller side first, and stop when they meet.

**Built from.** Shortest path in unweighted graph (layer 6). [label: folklore]

### I-A0281 Dijkstra with heap

**What it is.** Shortest distances when edges have costs: always settle the unsettled node with the smallest distance so far, taken from a heap, then improve its neighbours.

**Built from.** Shortest path in unweighted graph (layer 6), Binary heap (layer 3). The glue: settle nodes in order of distance, using a min-heap to pick the closest unsettled node.

**How people came to need it.** Edsger Dijkstra published the method in 1959, after working it out in about twenty minutes at a cafe in Amsterdam. [label: documented] [src: Dijkstra, Numerische Mathematik, 1959]

### I-A0288 0-1 BFS

**What it is.** Shortest paths when every edge costs 0 or 1: a deque where a 0 edge puts the node at the front and a 1 edge at the back.

**Built from.** Shortest path in unweighted graph (layer 6). [label: folklore]

### I-A0306 Longest path in DAG

**What it is.** The heaviest route from one start in a graph with no cycles: flip the sign of every cost and the shortest-route table over a topological order gives it.

**Built from.** Shortest path in DAG (layer 6). The glue: negate the costs and reuse the shortest path over a topological order. [label: folklore]

### I-A0349 Bipartite matching (Kuhn)

**What it is.** Pair nodes on two sides as much as possible: for each left node, look by DFS for a path that frees a partner by re-pairing others, and take it when found.

**Built from.** DFS recursive (layer 4), Bipartite check (layer 6). The glue: from each unmatched left node search for an alternating path and flip it when it reaches an unmatched right node.

**How people came to need it.** Harold Kuhn built the assignment method on augmenting paths in 1955 and named it after the Hungarian mathematicians Konig and Egervary. [label: documented] [src: Kuhn, Naval Research Logistics Quarterly, 1955]

### I-A0384 House robber circular

**What it is.** Rob houses along a circle: the first and last are neighbours, so solve the straight row twice, once without the first house and once without the last, and keep the better.

**Built from.** House robber (layer 6). [label: folklore]

### I-A0393 Coin change (ways)

**What it is.** The number of ways to make an amount from coins when the order does not matter: coins outside, amounts inside, adding the ways where the fewest-coins table took a minimum.

**Built from.** Coin change (min coins) (layer 6). The glue: the fewest-coins table with a sum in place of the minimum, coins in the outer loop. [label: folklore]

### I-A0416 Partition into K subsets

**What it is.** Split numbers into k groups of equal sum: each group must reach the total divided by k, so fill groups one at a time and undo choices that overflow.

**Built from.** Partition equal subset sum (layer 6), Subsets via bitmask (layer 2). The glue: mark used items in a mask and fill one bucket of the target sum at a time. [label: folklore]

### I-A0422 Unique paths with obstacles

**What it is.** Count grid routes moving right or down when some cells are blocked: each open cell sums the routes from above and from the left, and a blocked cell holds zero.

**Built from.** Unique paths (layer 6). [label: folklore]

### I-A0423 Minimum path sum

**What it is.** The cheapest path from the top left to the bottom right moving right or down: each box is its own cost plus the cheaper of the box above and the box to the left.

**Built from.** Unique paths (layer 6). [label: folklore]

### I-A0427 Maximal square

**What it is.** The largest square of ones in a grid: a box holds one more than the smallest of the squares ending above, to the left and diagonally above.

**Built from.** Unique paths (layer 6). [label: folklore]

### I-A0431 Out of boundary paths

**What it is.** Count the ways a ball moved up to a set number of times leaves a grid: step a table of ways per cell, and add to the answer every move that crosses the edge.

**Built from.** Unique paths (layer 6). The glue: one table of ways per move count, filled from the last, like the paths grid stepped in time. [label: folklore]

### I-A0441 Longest common subsequence

**What it is.** The longest run of letters that appear in both texts in the same order, not necessarily side by side: a grid of prefix pairs filled from the corner.

**Built from.** Unique paths (layer 6), compare (layer 0). The glue: the same grid fill, but a cell takes the diagonal plus one when the two letters match and otherwise the better of left and above. [label: folklore]

### I-A0469 Stone game

**What it is.** Two players take stones from either end of a row of piles; with an even count of piles the first player can always win, and the interval game confirms it.

**Built from.** Predict the winner (layer 6). [label: folklore]

### I-A0471 Minimum score triangulation

**What it is.** The cheapest way to cut a convex polygon into triangles: a table over stretches of corners, each trying every third corner for the triangle on its base.

**Built from.** Polygon triangulation (layer 6). [label: folklore]

### I-A0496 Domino tiling profile

**What it is.** Count the ways to tile a board with dominoes: sweep column by column, carrying a mask of cells in the next column already covered by flat dominoes.

**Built from.** Tiling a 2xn board (layer 6), Subsets via bitmask (layer 2). The glue: sweep column by column with a mask of cells the previous column already covered. [label: folklore]

### I-A0517 Cat and mouse

**What it is.** Who wins a chase game on a graph with perfect play: mark the decided end states, then spread wins and losses backward, counting each state's moves still open.

**Built from.** Minimax with memo (layer 4), Multi-source BFS (layer 6). The glue: label known end states then spread wins and losses backward with BFS counting each state's open moves. [label: folklore]

### I-A0584 Word search II with trie

**What it is.** Find every word from a list on a letter grid: one backtracking search per cell guided by a trie of all the words, so dead prefixes stop at once.

**Built from.** Trie insert and search (layer 2), Word search (layer 6). The glue: grow the word search from every cell while the letters walked so far stay a path in the trie of wanted words; a trie node that ends a word records it. [label: folklore]


## The problems

Layer 7 carries 77 problems. About a quarter lean on Dijkstra, from network delays to the cheapest flights; others are grid tables of costs, the common-subsequence family, and searches where each state is a lock, a board or a word. The code sits in Layer7Problems.java, written by the problems lanes.

## Where it leads

Layer 8 widens the state. Dijkstra runs on grids, on graphs that are never written down, and on states that carry extra facts such as stops used. The common-subsequence grid grows into edit distance, wildcard matching, distinct subsequences and interleaving, and the profile sweep breaks into a cell-by-cell profile.
