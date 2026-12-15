---
layer: 5
title: Tools stacked two deep
---

## Model card

- Picture: a kitchen where a finished dish becomes an ingredient. The stock made this morning goes into tonight's sauce, and the sauce goes onto the plate without anyone opening the stock recipe again.
- Rule: a block on this layer calls at least one layer-4 block, and nothing above layer 4 except earlier blocks of this layer, always by name.
- Cost: the outer tool sets the price and the inner one multiplies it. A halving search over a window costs log of the range times one pass. A table over subsets costs two to the n times the work per subset. The blocks that only look fast, such as the aliens trick and the monotone queue, say which part of the work they remove.
- Breaks when: a question needs a layer-5 block inside another layer-5 block, such as shortest paths whose edges come from a table over subsets, or a tree table whose nodes carry a whole search structure. Those wait for layer 6.
- Unlocks: 106 blocks and 328 problems, the layer where hard interview questions become two familiar moves in a row.

## In hand

Everything from [layer 0](#layer-0) to [layer 3](#layer-3): arithmetic, scans, sorting, heaps, union-find, prefix sums, two pointers, binary search, stacks, queues, lists, trees, graphs, tries, memo, the fixed window, the deque, the monotonic stack, the segment tree, Bellman-Ford, Kruskal, the hash table and tabulation.

Everything from [layer 4](#layer-4): the window that grows and shrinks, halving on the answer, the heap of the k best, merge sort with counts, stack evaluation, Floyd's cycle finder, breadth-first distances from many starts, tree diameter and lowest common ancestor, rerooting, balanced search trees, depth-first orders and components, all-pairs distances, Prim, the 0/1 knapsack row, two-sum by lookup, the Fenwick tree, the border table, binomials from Pascal's triangle, the recency cache and minimax with memo.

## The new move

Layer 4 put a rule on top of one tool. Layer 5 puts a layer-4 tool inside another. The growing window becomes the question that a halving search asks at each guess. Breadth-first distances become the first stage of a word ladder. The memo that answered Fibonacci now answers who wins from each position of a game, and the 0/1 knapsack row grows a second axis, a group rule or a tree shape.

The flow is king here. Each block reads as a sentence with two verbs: halve on the speed, then count the hours; sort by end, then jump to the last job that fits. Once both verbs are blocks already written, the new block is a few lines of glue, and its check calls the older block to prove the two agree.

The wall layer 4 hit was that one tool with one rule could not see far enough. The longest stretch with k kinds of value needs a window and a count table. The fewest coins needs the knapsack row walked the other way. Layer 5 is where each of those pairings is written once.

## The blocks

Each block says what it is, what it is built from and the glue that joins the parts, and, where a first source is known, how people came to need it. The code sits in Layer5.java in the order you meet the blocks here.

### I-A0007 Four-sum via two-sum reduction

**What it is.** Find quadruples with a given sum: sort, fix the first value, and solve three-sum on the rest, skipping repeated values at every level.

**Built from.** Three-sum sorted scan (layer 4). [label: folklore]

### I-A0010 Longest subarray with at most K distinct

**What it is.** The longest stretch with at most k different values: grow the window on the right with a count table and shrink it on the left whenever a (k plus 1)-th value appears.

**Built from.** Variable-size sliding window (layer 4), Frequency counting (layer 3). The glue: hash counts of values in the window tell when there are too many distinct ones and the left end must move. [label: folklore]

### I-A0011 Minimum window containing target

**What it is.** The shortest stretch of a row that holds every needed letter with its count: grow the right end until it does, then pull the left end in as far as it still does.

**Built from.** Variable-size sliding window (layer 4), Frequency counting (layer 3). The glue: count how many required characters are covered; shrink from the left while all stay covered. [label: folklore]

### I-A0014 Subarrays with product less than K

**What it is.** Count the stretches whose product stays under k: grow the right end, and while the product is too big pull the left end in, since shrinking only lowers it.

**Built from.** Variable-size sliding window (layer 4). [label: folklore]

### I-A0015 Max consecutive ones with K flips

**What it is.** The longest stretch of ones when up to k zeros may be turned into ones: a window that shrinks from the left whenever it holds more than k zeros.

**Built from.** Variable-size sliding window (layer 4). [label: folklore]

### I-A0017 Longest repeating character replacement

**What it is.** The longest stretch that can be made all one letter with at most k changes: a window whose length minus the count of its most common letter stays at most k.

**Built from.** Variable-size sliding window (layer 4), Frequency counting (layer 3). The glue: window stays valid while its length minus the top character count is at most K. [label: folklore]

### I-A0660 Longest substring without repeats

**What it is.** The longest stretch of a string with no letter twice: grow the right end, and when a letter repeats move the left end past its earlier copy.

**Built from.** Variable-size sliding window (layer 4), Frequency counting (layer 3). The glue: the window is valid while every letter in it is counted once, and a repeat is fixed by moving the left end. [label: folklore]

### I-A0705 Anagram search with sliding window

**What it is.** Find every place a pattern's letters appear in any order: slide a window as long as the pattern, keeping letter counts, and report each start where the counts match.

**Built from.** Fixed-size sliding window (layer 3), Anagram check (layer 4). The glue: the window keeps letter counts, adding the letter that enters and removing the one that leaves, and compares its counts with the pattern's. [label: folklore]

### I-A0022 Prefix sum with hash map

**What it is.** Count or find stretches with a given sum in one pass: keep a table of how often each running total has occurred, and look up the running total minus the target.

**Built from.** Prefix sum array (layer 3), Two sum with hash map (layer 4). The glue: keep earlier prefix sums in a map and look up the one that differs from the current sum by the target. [label: folklore]

### I-A0028 Car pooling via difference array

**What it is.** Can a car with fixed seats carry every trip: add each trip's riders over its stretch with a difference array, and check that the running total never goes past the seats.

**Built from.** Difference array range update (layer 4). [label: folklore]

### I-A0029 Meeting rooms sweep line

**What it is.** The most intervals open at one time: sort the start and end points and sweep them, adding one at a start and taking one away at an end.

**Built from.** Difference array range update (layer 4), Sort by custom comparator (layer 2). The glue: sort start and end events by time and keep a running count of open meetings. [label: folklore]

### I-A0166 Shortest subarray with sum at least K

**What it is.** The shortest subarray whose sum is at least K when items can be negative: keep a deque of prefix sums in increasing order and pop from the front while the current prefix beats it by K.

**Built from.** Prefix sum array (layer 3), Sliding window maximum (monotonic deque) (layer 4). The glue: keep prefix sums in a monotonic deque and pop from the front while the gap reaches K. [label: folklore]

### I-A0043 Find duplicate via Floyd cycle

**What it is.** Find the one repeated value in a row of n plus 1 values from 1 to n: read each value as a pointer to a place, and the repeat is where the chain's loop begins.

**Built from.** Find cycle start (layer 4). [label: folklore]

### I-A0064 First and last position

**What it is.** Where a target first and last appears in a sorted row that may repeat values: the lower bound, and the upper bound minus one.

**Built from.** Lower bound (layer 3), Upper bound (layer 4). The glue: the lower bound gives the first position and the upper bound minus one gives the last. [label: folklore]

### I-A0065 Search in rotated array

**What it is.** Find a value in a sorted row that was rotated around a hidden turning point: find the turning point by halving, then search the right piece as an ordinary sorted row.

**Built from.** Minimum in rotated array (layer 4), Classic binary search (layer 2). The glue: find where the rotation starts, then run the ordinary search on the one piece that can hold the target. [label: folklore]

### I-A0072 Koko eating bananas

**What it is.** The slowest eating speed that finishes every pile within the hours allowed: halve on the speed, and a speed works if the hours its piles need add up to no more than the limit.

**Built from.** Binary search on answer (capacity) (layer 4). [label: folklore]

### I-A0073 Split array largest sum

**What it is.** Cut a row into at most m pieces so that the largest piece sum is as small as possible: halve on that largest sum, and a value works if a left-to-right greedy cut needs at most m pieces.

**Built from.** Binary search on answer (capacity) (layer 4). [label: folklore]

### I-A0075 Kth smallest in sorted matrix

**What it is.** The k-th smallest value in a grid sorted along rows and columns: binary search on the value, counting entries at or below it with a staircase walk.

**Built from.** Binary search on answer (capacity) (layer 4), Search sorted 2D matrix staircase (layer 2). The glue: binary search the value and count entries not above it with a staircase walk. [label: folklore]

### I-A0076 Aggressive cows placement

**What it is.** Place items as far apart as possible: binary search the smallest allowed gap and check each guess by placing greedily from the left.

**Built from.** Binary search on answer (capacity) (layer 4). [label: folklore]

### I-A0079 Binary search on real numbers

**What it is.** Binary search over a range of real numbers: halve the range by testing its middle until it is narrower than the accuracy needed.

**Built from.** Binary search on answer (capacity) (layer 4), floating-point number (layer 0). The glue: the answer is a real number, so the halving stops after a fixed number of rounds or once the range is narrower than the tolerance. [label: folklore]

### I-A0105 Kth smallest pair distance

**What it is.** The k-th smallest gap among all pairs of numbers: sort, then binary search on the gap, counting pairs within it by a sliding window.

**Built from.** Binary search on answer (capacity) (layer 4), Variable-size sliding window (layer 4). The glue: binary search the distance and count pairs within it by a sliding window over the sorted values. [label: folklore]

### I-A0104 Top K frequent elements

**What it is.** Find the k values that occur most often: count each value, then keep the k with the largest counts in a small heap.

**Built from.** Frequency counting (layer 3), Kth largest via heap (layer 4). The glue: count each value with a hash map then keep the K most frequent in a heap of size K. [label: folklore]

### I-A0843 K largest elements

**What it is.** Find the k largest items of a row: keep a heap of the k largest seen so far with the smallest on top, and push the top out whenever a larger item arrives.

**Built from.** Kth largest via heap (layer 4). The glue: the heap that finds the k-th largest holds all k largest once every item has passed through it. [label: folklore]

### I-A0846 K closest points

**What it is.** Find the k points nearest a centre: keep a heap of the k nearest seen so far with the farthest on top, comparing squared distances so no square root is needed.

**Built from.** Kth largest via heap (layer 4), Pythagorean theorem (layer 1). The glue: keep the k nearest in a heap with the farthest on top, comparing squared distances. [label: folklore]

### I-A0108 Reverse pairs

**What it is.** Count pairs where an earlier item is more than twice a later one: while merge sorting, count across the two halves with a second pointer before merging.

**Built from.** Count inversions with merge sort (layer 4). [label: folklore]

### I-A0109 Count smaller numbers after self

**What it is.** For each item, how many later items are smaller: count while merge sorting, or add items from the right into a Fenwick tree over values.

**Built from.** Count inversions with merge sort (layer 4). [label: folklore]

### I-A0115 H-index

**What it is.** The h-index is the largest h such that at least h papers have h or more citations each; counting papers by citation level finds it in one sweep.

**Built from.** Counting sort (layer 4), compare (layer 0). The glue: count papers by citations, capping at n, then add counts from the top down until the count reaches the citation level. [label: folklore]

### I-A0116 Relative sort order

**What it is.** Sort one row by the order of a second row, with the leftover values after them in increasing order: count each value, then write them out in the second row's order.

**Built from.** Counting sort (layer 4). [label: folklore]

### I-A0140 Flatten multilevel list

**What it is.** Flatten a linked list whose nodes may hang child lists: splice each child list in right after its node, depth first, and keep the links both ways.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0146 Basic calculator

**What it is.** Work out an expression with plus, minus and brackets: keep the running total and sign, and push them on a stack at an opening bracket to resume at the closing one.

**Built from.** Infix to postfix (shunting-yard) (layer 4). [label: folklore]

### I-A0152 Largest rectangle in histogram

**What it is.** The largest rectangle under a bar chart: for each bar, the nearest smaller bar on each side gives the widest rectangle at that height.

**Built from.** Next smaller element (layer 4). [label: folklore]

### I-A0155 Remove K digits

**What it is.** Delete k digits to leave the smallest number: whenever a digit is followed by a smaller one, drop it, which is a monotonic stack of digits.

**Built from.** Next smaller element (layer 4). [label: folklore]

### I-A0160 Sum of subarray minimums

**What it is.** The sum of the minimum of every subarray: each item is the minimum of its reach to the left times its reach to the right subarrays, found with the next smaller item on each side.

**Built from.** Next smaller element (layer 4). [label: folklore]

### I-A0177 Generate binary numbers with queue

**What it is.** List the binary forms of 1 to n in order with a queue: take the front string and put it back with a 0 and with a 1 added.

**Built from.** BFS queue template (layer 4). [label: folklore]

### I-A0200 Binary tree maximum path sum

**What it is.** The largest sum of any path in a binary tree: each node returns its best downward path to its parent and tries the path that bends through it.

**Built from.** Diameter of tree (layer 4). [label: folklore]

### I-A0202 BST delete

**What it is.** Remove a key from a search tree: a node with at most one child is replaced by that child, and one with two takes the next larger key and that key's node is removed instead.

**Built from.** BST insert (layer 3), Inorder successor (layer 4). The glue: a node with two children is replaced by its inorder successor, which is then removed. [label: folklore]

### I-A0212 Recover BST swapped nodes

**What it is.** Fix a search tree where two values were swapped: an in-order walk finds where the sorted order breaks, which names the two nodes to swap back.

**Built from.** Validate BST (layer 4). [label: folklore]

### I-A0213 BST iterator

**What it is.** Hand out a search tree's values in sorted order one at a time, keeping only the left spine of what is still to come on a stack.

**Built from.** Iterative traversal with stack (layer 4), BST insert (layer 3). The glue: hold the left edge of the tree on a stack so each next call yields the following key in order. [label: folklore]

### I-A0222 LCA by binary lifting

**What it is.** Jump up a tree in powers of two: store each node's 2^k-th ancestor, lift the deeper node to the same depth, then lift both while their ancestors differ.

**Built from.** LCA by recursion (layer 4), Sparse table RMQ (layer 4). The glue: precompute ancestors at powers of two then jump both nodes up to their meeting point. [label: folklore]

### I-A0225 Longest univalue path

**What it is.** The longest path in a tree whose nodes all share one value: each node returns its longest same-value arm, and two arms joined at a node make a path.

**Built from.** Diameter of tree (layer 4). [label: folklore]

### I-A0228 Sum root-to-leaf numbers

**What it is.** Add up the numbers spelled by the digits on every root-to-leaf path: carry the value down, times the base plus the node, and add it at each leaf.

**Built from.** Path sum (layer 4). [label: folklore]

### I-A0232 Sum of distances in tree

**What it is.** The sum of distances from every node to all others: compute it for one root, then move the root across each edge, adjusting by the subtree sizes.

**Built from.** Subtree sums with rerooting (layer 4). [label: folklore]

### I-A0239 Tree knapsack DP

**What it is.** A knapsack on a tree: each node merges its children's tables of best value per budget one child at a time, bounded by subtree sizes so the total work stays small.

**Built from.** 0/1 knapsack (layer 4), Postorder traversal (layer 3). The glue: merge the children's knapsack tables at each node, bounded by subtree sizes. [label: folklore]

### I-A0250 Order statistic tree

**What it is.** A balanced search tree whose nodes also count their subtree sizes, so it can find the kth smallest item or the rank of an item in about log n steps.

**Built from.** AVL rotations (layer 4), Kth smallest in BST (layer 4). The glue: store subtree sizes in a balanced BST so rank and select take logarithmic time. [label: folklore]

### I-A0253 Segment tree with lazy propagation

**What it is.** A segment tree that changes a whole range at once by leaving a pending note on the nodes that cover it and passing it down only when a child is needed.

**Built from.** Segment tree (layer 3), Difference array range update (layer 4). The glue: hold range updates as pending tags on nodes and push them down only when visited. [label: folklore]

### I-A0263 BFS by levels

**What it is.** Breadth-first search taken one layer at a time: everything at distance d leaves the queue before anything at distance d plus 1.

**Built from.** BFS queue template (layer 4). [label: folklore]

### I-A0264 Connected components

**What it is.** Count the separate clusters of a graph: start a search from every unmarked node and count how many searches it takes to mark everything.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0267 Clone graph

**What it is.** Make a deep copy of a graph: walk it and keep a map from each original node to its copy, so every edge is copied once.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0269 Cycle detection (undirected)

**What it is.** Whether an undirected graph has a cycle: during a search, meeting a marked node that is not the one you came from shows a cycle; union-find shows it when an edge joins two nodes already in one group.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0270 Cycle detection (directed, colors)

**What it is.** 

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0271 Path existence

**What it is.** Whether two nodes of a graph are joined by some path: explore from one and see if the other is reached.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0272 All paths source to target

**What it is.** List every path from the source to the target in a graph without cycles: DFS that saves a copy of the path on reaching the target and undoes each step.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0280 Grid DFS with visited set

**What it is.** Depth-first search on a grid: the neighbours of a cell are the cells beside it, and a table of marks stops any cell being entered twice.

**Built from.** DFS recursive (layer 4), grid of boxes (layer 1), index arithmetic (layer 1). The glue: the neighbours of a cell are the cells beside it, found by index arithmetic on its row and column. [label: folklore]

### I-A0974 Minesweeper reveal

**What it is.** Reveal a minesweeper click: show the count of touching mines, and when it is zero, spread to the neighbours by search.

**Built from.** DFS recursive (layer 4), grid of boxes (layer 1). The glue: open a cell; if no mine touches it, open its neighbours the same way, otherwise show the count. [label: folklore]

### I-A0300 Reachability by transitive closure

**What it is.** Which nodes can reach which: a yes-or-no table filled by the Floyd-Warshall loop, or by one search from every node.

**Built from.** Floyd-Warshall (layer 4). [label: folklore]

### I-A0301 Kahn's algorithm

**What it is.** Order a graph's nodes so every edge points forward: repeatedly take a node with no incoming edge left and remove its edges.

**Built from.** BFS queue template (layer 4). [label: folklore]

### I-A0302 DFS topological sort

**What it is.** Order a graph's nodes so every edge points forward: run DFS and list each node when it finishes, then read the list backward.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0327 Accounts merge

**What it is.** Merge accounts that share any email: union the emails of each account, then list each group's emails in sorted order under its name.

**Built from.** Union-find with path compression (layer 1), Two sum with hash map (layer 4). The glue: map each address to the first account that has it so union-find can join accounts sharing one. [label: folklore]

### I-A0331 Min cost to connect points

**What it is.** Join all points with the least total distance: a minimum spanning tree on the full graph of points, by Prim or Kruskal.

**Built from.** Prim MST (layer 4). [label: folklore]

### I-A0335 Bridges in graph

**What it is.** The edges whose removal splits a graph: in one DFS, an edge to a child is a bridge when nothing below the child climbs back above it.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0336 Articulation points

**What it is.** The nodes whose removal splits a graph: in one DFS, a node is a cut point when some child's subtree cannot climb above it by a back edge.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0359 Eulerian path (Hierholzer)

**What it is.** A path that uses every edge once: walk unused edges until stuck, add the stuck node to the path, and back up, which gives the path in reverse.

**Built from.** DFS recursive (layer 4). [label: folklore]

### I-A0727 Longest word in dictionary

**What it is.** The longest word that can be built one letter at a time from other words in the list: a trie searched only through nodes that end a word.

**Built from.** Trie insert and search (layer 2), DFS recursive (layer 4). The glue: put every word in a trie, then search it moving only through nodes where a word ends, keeping the longest and smallest. [label: folklore]

### I-A0361 Hamiltonian path DP

**What it is.** Does a path visit every node exactly once: a table over the set of nodes visited so far and the node where the path stops, grown one edge at a time.

**Built from.** Subsets via bitmask (layer 2), Fibonacci with memo (layer 4). The glue: dP over the visited-set mask and the last vertex; extend the path one edge at a time.

**How people came to need it.** Richard Bellman, and separately Michael Held and Richard Karp, published the table over subsets and a last stop in 1962 for the travelling salesman. [label: documented] [src: Held and Karp, Journal of the Society for Industrial and Applied Mathematics, 1962]

### I-A0382 Climbing stairs

**What it is.** Count the ways to climb n stairs taking one or two at a time: ways(n) = ways(n-1) + ways(n-2), the Fibonacci rule again.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0387 Jump game DP

**What it is.** Mark each place reachable when some earlier reachable place can jump to it, filling the table from the left.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0390 Longest increasing subsequence O(n^2)

**What it is.** The longest rising subsequence: the best length ending at each item is one more than the best among earlier smaller items, and the answer is the largest of them.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0395 Word break

**What it is.** Can a string be cut into words from a list: a prefix can be cut if a shorter prefix that can be cut is followed by a piece that is in the word set.

**Built from.** tabulation (layer 3), Design hash set (layer 4). The glue: a prefix can be split if some shorter split prefix is followed by a word that is in the set. [label: folklore]

### I-A0397 Integer break

**What it is.** Split a whole number into parts with the largest product: use as many threes as possible, with a two or two twos for the leftover.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0399 Tribonacci

**What it is.** Each term is the sum of the three before it, so keep the last three and roll them forward.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0402 Unbounded knapsack

**What it is.** A knapsack where each item may be taken any number of times: fill the capacities from small to large so an item can be added again on top of itself.

**Built from.** 0/1 knapsack (layer 4). [label: folklore]

### I-A0404 Subset sum

**What it is.** Can some of the numbers add up to exactly the target: the knapsack table with yes-or-no boxes, where a total is reachable if it was reachable without this number or from the total less this number.

**Built from.** 0/1 knapsack (layer 4). [label: folklore]

### I-A0408 Multi-dimensional knapsack

**What it is.** A knapsack with two or more limits at once, such as money and coupons: the table has one axis per limit, and each item is skipped or taken on every axis.

**Built from.** 0/1 knapsack (layer 4). [label: folklore]

### I-A0409 Group knapsack

**What it is.** A knapsack where items come in groups and at most one choice from each group may be taken: for each group, try every choice against the table of the groups before it.

**Built from.** 0/1 knapsack (layer 4). [label: folklore]

### I-A0435 Paint house

**What it is.** Paint a row of houses so no two neighbours share a colour at the least cost: each house's best cost per colour adds the cheapest other colour of the house before.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0445 Longest palindromic substring DP

**What it is.** A table of which stretches read the same both ways: a stretch does when its two ends match and the stretch just inside it does.

**Built from.** Valid palindrome (layer 3), Fibonacci with memo (layer 4). The glue: a range is a palindrome when its ends match and the inner range is one; fill by length. [label: folklore]

### I-A0461 Matrix chain multiplication

**What it is.** The cheapest order to multiply a chain of matrices: a table over stretches where each stretch tries every last split and adds the cost of joining the two sides.

**Built from.** Fibonacci with memo (layer 4).

**How people came to need it.** Sadashiv Godbole wrote up the table over stretches for the cheapest order of matrix products in 1973. [label: documented] [src: Godbole, IEEE Transactions on Computers, 1973]

### I-A0476 Egg drop

**What it is.** With a few eggs and many floors, the fewest drops that always find the breaking floor: try each first drop and take the worse of the two outcomes, remembered per state.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0483 Assign tasks to workers

**What it is.** Give each worker one task at least total cost when there are few tasks: decide workers in order, with the set of tasks already taken kept as a bitmask.

**Built from.** Subsets via bitmask (layer 2), Fibonacci with memo (layer 4). The glue: place people in order and record which tasks are already taken as a mask. [label: folklore]

### I-A0492 Ways to wear different hats

**What it is.** Count ways to give each person a different hat they like: go through the hats one by one, keeping which people already have one as a bit set.

**Built from.** Subsets via bitmask (layer 2), Fibonacci with memo (layer 4). The glue: go hat by hat and keep a mask of people already wearing one. [label: folklore]

### I-A0498 Sum over subsets (SOS DP)

**What it is.** For every mask, combine the values of all its submasks in about 2^n times n steps, by folding in one bit at a time instead of listing every submask.

**Built from.** Subset enumeration 3^n (layer 3), 2D prefix sum (layer 4). The glue: treat each bit as a dimension and take prefix sums one bit at a time. [label: folklore]

### I-A0505 Stock with two transactions

**What it is.** Best profit from at most two buy-then-sell trades, keeping four running best values for after the first buy, first sell, second buy and second sell.

**Built from.** Stock buy-sell I (layer 4). [label: folklore]

### I-A0506 Stock with infinite transactions

**What it is.** Most profit when you may buy and sell as often as you like: add up every rise from one day to the next.

**Built from.** Stock buy-sell I (layer 4). [label: folklore]

### I-A0508 Student attendance record

**What it is.** Count attendance records of length n with few absences and no long late streak, by tabulating over length with the absences and current late run as state.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0509 Dice roll with constraints

**What it is.** Count dice sequences that meet a rule, such as reaching a target sum: a table over rolls made and the running state, adding the ways for each face.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0510 Flip game

**What it is.** A two-player flipping game on a string of plus and minus signs: a position is won when some flip leaves the other player a lost position, remembered per string.

**Built from.** Minimax with memo (layer 4). [label: folklore]

### I-A0511 Stone game II

**What it is.** Two players take piles from the front, up to twice the most taken so far: the best haul from each place and limit, saved, using running totals of what is left.

**Built from.** Minimax with memo (layer 4), Prefix sum array (layer 3). The glue: memo on (start index; M); suffix sums give what the mover can still collect. [label: folklore]

### I-A0513 Sprague-Grundy

**What it is.** Give each game position a number, the smallest one that no move reaches; a sum of separate games is lost exactly when the xor of these numbers is zero.

**Built from.** Nim game theory (layer 1), Minimax with memo (layer 4). The glue: a position's value is the smallest number no move reaches; separate games combine by XOR.

**How people came to need it.** Roland Sprague in 1935 and Patrick Grundy in 1939 each showed that every fair game of this kind acts like one Nim heap. [label: documented] [src: Grundy, Eureka, 1939]

### I-A0520 Divisor game

**What it is.** Two players take turns subtracting a proper divisor of n; the first player wins exactly when n is even, since an odd n has only odd divisors and leaves an even n.

**Built from.** Minimax with memo (layer 4). [label: folklore]

### I-A0522 Digit DP

**What it is.** Count the numbers up to a limit that meet a rule on their digits: fill digits from the left, carrying only what the rule needs and whether the prefix still equals the limit, and remember each state.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0527 Catalan counting

**What it is.** Count the ways to split a sequence into a first block and the rest, where both sides are counted the same way: the Catalan numbers, each the sum of products of two earlier ones.

**Built from.** Fibonacci with memo (layer 4).

**How people came to need it.** Eugene Catalan studied these numbers in 1838 while counting ways to bracket a product; Euler had met them earlier with polygon cuts. [label: documented] [src: Catalan, Journal de Mathematiques Pures et Appliquees, 1838]

### I-A0528 Stirling numbers

**What it is.** The number of ways to split n labelled items into k non-empty unlabelled groups, built by placing the last item in an old group or a new one.

**Built from.** nCr with Pascal's triangle (layer 4).

**How people came to need it.** James Stirling set out these numbers in 1730 in his book on series and differences. [label: documented] [src: Stirling, Methodus Differentialis, 1730]

### I-A0530 Derangements

**What it is.** Count orders where no item stays in its own place: with n items, the first goes to one of n-1 places, giving D(n) = (n-1)(D(n-1) + D(n-2)).

**Built from.** Fibonacci with memo (layer 4).

**How people came to need it.** Pierre Remond de Montmort posed the matching problem in 1708 in his book on games of chance, and the count of derangements came out of it. [label: documented] [src: Montmort, Essay d'analyse sur les jeux de hazard, 1708]

### I-A0532 Dice probability

**What it is.** The chance of each total after rolling dice: a table where each total adds up the chances of the totals one roll before it, each times the chance of that face.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0536 Count vowel permutations

**What it is.** Count strings of n vowels where each vowel may only be followed by certain vowels: keep a count per last vowel and step it forward n times.

**Built from.** Fibonacci with memo (layer 4). [label: folklore]

### I-A0545 Monotone queue optimization

**What it is.** Speed up a table where each entry takes the best of the entries in a sliding range behind it: keep those candidates in an ordered deque so each step costs about one.

**Built from.** tabulation (layer 3), Sliding window maximum (monotonic deque) (layer 4). The glue: the best earlier entry within a moving range of the table is kept in a deque of falling or rising values. [label: folklore]

### I-A0547 Aliens trick (lambda optimization)

**What it is.** Drop the limit on how many pieces a DP may use by charging a penalty per piece, then halve on the penalty until the best answer uses the wanted count.

**Built from.** tabulation (layer 3), Binary search on answer (capacity) (layer 4). The glue: add a fixed penalty for each piece, solve the table with no limit on pieces, and halve on the penalty until the best answer uses exactly the wanted number of pieces. [label: folklore]

### I-A0605 Weighted job scheduling contrast

**What it is.** Pick jobs that do not overlap to earn the most: sort by end, and each job either is skipped or is taken on top of the best answer for the jobs that end before it starts.

**Built from.** choose or skip (layer 3), Upper bound (layer 4), sort the row (layer 1). The glue: sort the jobs by end, and for each job jump straight to the last job that ends before it starts. [label: folklore]

### I-A0642 Group anagrams

**What it is.** Put words into groups of anagrams: each word's letter counts, or its letters sorted, make a key that all its anagrams share, so a hash map collects each group.

**Built from.** Anagram check (layer 4), hash table (layer 3). The glue: the anagram test's letter counts become a key, and the hash map gathers the words under each key. [label: folklore]

### I-A0644 Longest consecutive sequence

**What it is.** The longest run of consecutive whole numbers among unsorted values: put them in a set and count upward only from values that start a run.

**Built from.** Design hash set (layer 4), current run (layer 2), amortized cost (layer 1). The glue: start counting only at values whose one-smaller value is missing, so each value is stepped over once. [label: folklore]

### I-A0656 Time-based key-value store

**What it is.** A key-value store that keeps every value with the time it was set and answers what a key held at a given time by halving over that key's times.

**Built from.** hash table (layer 3), Upper bound (layer 4). The glue: each key holds its values in time order, and a lookup halves for the last time not after the one asked. [label: folklore]

### I-A0694 Shortest palindrome with KMP

**What it is.** Make a word a palindrome by adding the fewest letters in front: find its longest palindromic start with the KMP border table, then mirror the rest.

**Built from.** KMP (layer 4), Reverse in place (layer 3). The glue: a prefix that is a palindrome equals a suffix of the reversed word, so the border table of word, separator and reverse finds the longest one. [label: folklore]

### I-A0763 Lucas theorem

**What it is.** For a prime p, find n choose k mod p by writing n and k in base p and multiplying the small binomial coefficients of their digits.

**Built from.** nCr with Pascal's triangle (layer 4), divide with remainder (layer 0). The glue: write n and k in base p by repeated division; the binomial mod p is the product of the small binomials of their matching digits.

**How people came to need it.** Edouard Lucas gave the digit-by-digit rule for binomial coefficients modulo a prime in 1878. [label: documented] [src: Lucas, American Journal of Mathematics, 1878]

### I-A0766 Stars and bars

**What it is.** Count the ways to share n like items among k boxes: line up the items with k-1 dividers and choose the dividers' places.

**Built from.** nCr with Pascal's triangle (layer 4). The glue: lay the n like items in a row and choose where the k-1 dividers go among the n+k-1 places, one binomial coefficient.

**How people came to need it.** William Feller gave the picture of stars and bars its name in his 1950 probability textbook. [label: documented] [src: Feller, An Introduction to Probability Theory and Its Applications, 1950]

### I-A0895 2D binary indexed tree

**What it is.** A two-level Fenwick tree for a grid, so a single cell change and a rectangle sum both take about log squared steps.

**Built from.** Fenwick tree prefix sums (layer 4), 2D prefix sum (layer 4). The glue: a Fenwick tree whose boxes are themselves Fenwick trees over the columns, so a rectangle sum is four prefix sums. [label: folklore]

### I-A0902 LFU cache

**What it is.** A cache that, when full, drops the key used fewest times, and among those the least recent, with every step taking about one move.

**Built from.** LRU cache (layer 4), hash table (layer 3), running best (layer 2). The glue: keep one recency list per use count and a table from key to node, and track the smallest count so eviction takes the oldest key there. [label: folklore]


## The problems

Layer 5 carries 328 problems. Many are the classic hard ones: the smallest window that holds every letter of a pattern, the largest rectangle of ones, the kth smallest distance between pairs, the word ladder, the critical connections of a network, the egg drop and the cheapest way to multiply a chain of matrices. Each one is two layer-4 moves in a row, and the block it leans on names both.

The code for the problems sits in Layer5Problems.java, written by the problems lanes.

## Where it leads

Layer 6 stacks once more, and its blocks read as named problems built on layer-5 tools. Islands, flood fill, surrounded regions and the bipartite check reuse the grid search with a visited set. Course schedules, the alien dictionary and parallel courses reuse the two topological orders, and Tarjan's strongly connected pieces grow out of the low links behind bridges and cut points. The tables multiply too: the rising subsequence gets its halving search, the interval tables reach burst balloons and the strange printer, the subset table becomes the travelling salesman, the stock trades gain a cooldown and a limit of k, and the digit table learns to count numbers without repeated digits.
