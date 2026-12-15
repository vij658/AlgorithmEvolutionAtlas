---
layer: 6
title: Problems with a name of their own
---

## Model card

- Picture: a set of house dishes. Each has a name on the menu, and each is one finished sauce from yesterday plus one more step today: the same stock, a different garnish.
- Rule: a block on this layer calls at least one layer-5 block, and nothing above layer 5 except earlier blocks of this layer, always by name.
- Cost: most blocks keep the price of the layer-5 block under them and add one pass. The interval tables cost the cube of the length, the subset tables two to the n times n squared, and Tarjan's groups a single walk.
- Breaks when: the next step needs a weighted shortest path, a matching, or a table whose states carry a whole path. Those wait for layer 7, where Dijkstra and the 0-1 search arrive.
- Unlocks: 63 blocks and 159 problems. Many of the blocks are themselves well-known problems, so a reader meets the problem and its building block at once.

## In hand

Everything from [layer 0](#layer-0) to [layer 4](#layer-4), and from [layer 5](#layer-5): the window with k kinds, running-total lookups, the meeting-room sweep, rotated search, the histogram rectangle, the digit stack, the BST iterator, Catalan counts, the grid search with a visited set, components, breadth-first levels, both topological orders, colour cycle checks, bridges and cut points, the stairs and jump tables, the rising subsequence, word break, the knapsack family, the palindrome and matrix-chain tables, the assignment table over masks, the stock trades, paint house, the digit table and the dice table.

## The new move

Layer 5 stacked two tools. Layer 6 mostly adds one rule to a layer-5 block and gives the result its own name. Count the searches that the grid walk starts and you have the number of islands. Peel leaves round by round as Kahn peels sources and you have the centres of a tree. Read the matrix-chain table with a maximum and a pair of walls and you have burst balloons.

The flow is king, so each block here is short and says which older block does the work. Where a block has a slow twin, the check compares them, so a reader can trust the fast one.

The wall layer 5 hit was that each pairing answered one shape of question. A named problem usually asks for that shape with one twist: a circle of houses, a cooldown day, a letter that must not repeat. Layer 6 writes each twist once.

## The blocks

Each block says what it is, what it is built from and the glue that joins the parts, and, where a first source is known, how people came to need it. The code sits in Layer6.java in the order you meet the blocks here.

### I-A0016 Fruit into baskets

**What it is.** The longest stretch of a row that holds at most two different values: a sliding window with a count for each value inside it.

**Built from.** Longest subarray with at most K distinct (layer 5). [label: folklore]

### I-A0023 Subarray sum equals K

**What it is.** Count the stretches of a row whose items add up to k, negative items allowed, by looking up earlier running totals that are exactly k less than the current one.

**Built from.** Prefix sum with hash map (layer 5). [label: folklore]

### I-A0024 Subarray sum divisible by K

**What it is.** Count the stretches whose sum is divisible by k: two running totals with the same remainder bound such a stretch, so count how often each remainder has appeared.

**Built from.** Prefix sum with hash map (layer 5), modular arithmetic (layer 1). The glue: keep remainders of the running totals instead of the totals themselves, so equal remainders stand for a divisible stretch. [label: folklore]

### I-A0036 Skyline sweep line

**What it is.** Outline of overlapping buildings: sweep their left and right edges in order and, at each edge, report the tallest building still standing from a max-heap that drops finished ones late.

**Built from.** Meeting rooms sweep line (layer 5), Lazy deletion heap (layer 4). The glue: at each event report the tallest active height from a max-heap with lazy removal. [label: folklore]

### I-A0066 Rotated array with duplicates

**What it is.** Search a rotated sorted row that may hold repeats: when the middle and both ends are equal the sorted half cannot be told, so drop one item from each end and go on.

**Built from.** Search in rotated array (layer 5). [label: folklore]

### I-A0153 Maximal rectangle

**What it is.** The largest all-ones rectangle in a 0/1 grid: treat each row as the floor of a bar chart of column heights and solve the largest rectangle in that histogram row by row.

**Built from.** Largest rectangle in histogram (layer 5). [label: folklore]

### I-A0156 Remove duplicate letters

**What it is.** Keep each letter once, in the smallest possible order: pop a larger letter off the stack when it appears again later and a smaller letter arrives.

**Built from.** Remove K digits (layer 5), Frequency counting (layer 3). The glue: keep an increasing stack but pop a letter only when counts show it appears again later. [label: folklore]

### I-A0167 Jump game VI with deque

**What it is.** Best score on reaching the end when each jump moves up to k places: each place adds its value to the best of the last k places, kept by a sliding maximum deque.

**Built from.** Jump game DP (layer 5), Sliding window maximum (monotonic deque) (layer 4). The glue: each score is its value plus the best of the previous K scores, kept in a monotonic deque. [label: folklore]

### I-A0199 Path sum III with prefix sums

**What it is.** Count downward paths in a tree that add up to a target: carry running sums down the path and count earlier sums that differ by the target, from a hash map.

**Built from.** Path sum (layer 4), Prefix sum with hash map (layer 5). The glue: keep prefix-sum counts along the current root path, removing each count when the walk backtracks. [label: folklore]

### I-A0214 Two sum in BST

**What it is.** Find whether two keys in a search tree add up to a target: walk the keys in order from both ends at once and move the end that the sum says to move.

**Built from.** BST iterator (layer 5), Opposite-end two pointers (layer 2). The glue: forward and reverse BST iterators act as two pointers over the sorted keys. [label: folklore]

### I-A0217 Unique BSTs (Catalan)

**What it is.** The number of search trees on n keys: try each key as the root and multiply the counts for the keys left of it and right of it, which gives the Catalan numbers.

**Built from.** BST insert (layer 3), Catalan counting (layer 5). The glue: picking each key as the root splits the rest into left and right counts that multiply. [label: folklore]

### I-A0265 Number of islands

**What it is.** Count the groups of land cells joined side to side: start a grid search at every unvisited land cell and count the searches.

**Built from.** Grid DFS with visited set (layer 5), Connected components (layer 5). The glue: each unvisited land cell starts one grid search that marks a whole island. [label: folklore]

### I-A0266 Flood fill

**What it is.** Change a joined region of same-coloured cells to a new colour: start at one cell and spread to every neighbour of the old colour.

**Built from.** Grid DFS with visited set (layer 5). [label: folklore]

### I-A0268 Bipartite check

**What it is.** Whether a graph's nodes can be split into two sides with every edge crossing: colour by BFS or DFS, giving each neighbour the other colour, and fail on a clash.

**Built from.** BFS by levels (layer 5). [label: folklore]

### I-A0273 Surrounded regions

**What it is.** Capture every region of O cells that cannot reach the border: mark the border-connected cells by DFS first, then flip all the others.

**Built from.** Grid DFS with visited set (layer 5). [label: folklore]

### I-A0274 Pacific Atlantic water flow

**What it is.** Cells from which water can reach both oceans: search uphill from each ocean's edge and keep the cells both searches reach.

**Built from.** Grid DFS with visited set (layer 5). [label: folklore]

### I-A0275 Course schedule detection

**What it is.** Whether every course can be finished: the prerequisite graph must have no cycle, checked by DFS colours or by Kahn's order.

**Built from.** Cycle detection (directed, colors) (layer 5). [label: folklore]

### I-A0277 Shortest path in unweighted graph

**What it is.** When every edge costs the same, breadth-first search reaches each node first by a shortest path, so its layer number is its distance.

**Built from.** BFS by levels (layer 5). [label: folklore]

### I-A0278 Multi-source BFS

**What it is.** BFS that starts from many sources at once by putting them all in the queue first, so each cell learns its distance to the nearest source.

**Built from.** BFS by levels (layer 5). [label: folklore]

### I-A0296 Shortest path in DAG

**What it is.** The cheapest routes from one start in a graph with no cycles: relax each node's edges in a topological order, so every distance is final before it is used.

**Built from.** Kahn's algorithm (layer 5). The glue: take the nodes in Kahn's order and relax each node's out-edges once. [label: folklore]

### I-A0303 Course schedule II

**What it is.** An order to take every course so each comes after its prerequisites: a topological order of the graph, or none if it has a cycle.

**Built from.** Kahn's algorithm (layer 5). [label: folklore]

### I-A0304 Alien dictionary

**What it is.** Recover a letter order from words already sorted by it: each first difference between neighbouring words gives an edge, and a topological order of the letters is the answer.

**Built from.** Kahn's algorithm (layer 5). [label: folklore]

### I-A0305 Parallel courses

**What it is.** The fewest terms to take every course when a term may hold any courses whose prerequisites are done: the number of layers in a topological order.

**Built from.** Kahn's algorithm (layer 5). [label: folklore]

### I-A0309 Cycle detection via toposort

**What it is.** Decide whether some steps can be put in an order that respects every before-after rule: repeatedly take steps with nothing left before them; if some never free up, there is a loop.

**Built from.** Kahn's algorithm (layer 5). [label: folklore]

### I-A0312 Sequence reconstruction

**What it is.** Whether one order is the only order that fits a set of short sequences: run Kahn's algorithm and check that the queue never holds more than one node.

**Built from.** Kahn's algorithm (layer 5). [label: folklore]

### I-A0313 Minimum height trees

**What it is.** The roots that give a tree its smallest height: remove the leaves layer by layer, and the one or two nodes left last are the centers.

**Built from.** Kahn's algorithm (layer 5). [label: folklore]

### I-A0315 Eventual safe states

**What it is.** Nodes from which every path ends at a dead end: drop nodes with no way out again and again, or find the nodes that cannot reach a cycle.

**Built from.** Cycle detection (directed, colors) (layer 5). [label: folklore]

### I-A0342 Tarjan SCC

**What it is.** Find the strongly connected groups of a directed graph in one DFS: track each node's lowest reachable discovery time and pop a group from the stack when a node is its own lowest.

**Built from.** Bridges in graph (layer 5).

**How people came to need it.** Robert Tarjan published the one-walk method with low links in 1972, alongside other uses of depth-first search. [label: documented] [src: Tarjan, SIAM Journal on Computing, 1972]

### I-A0383 House robber

**What it is.** The most money from a row of houses when no two neighbours may be robbed: each entry is the better of skipping this house or taking it plus the entry two back.

**Built from.** Climbing stairs (layer 5), choose or skip (layer 3). The glue: look back one or two places as climbing stairs does, and at each house take the better of robbing it or skipping it. [label: folklore]

### I-A0385 Min cost climbing stairs

**What it is.** The cheapest way up a staircase taking one or two steps at a time: each step's best cost is its own cost plus the cheaper of the two steps below.

**Built from.** Climbing stairs (layer 5). [label: folklore]

### I-A0386 Decode ways

**What it is.** Count the ways to read a digit string as letters: like climbing stairs, a place can be reached by one digit if it is valid or by two digits if they form 10 to 26.

**Built from.** Climbing stairs (layer 5). [label: folklore]

### I-A0391 LIS with binary search

**What it is.** Find the longest rising subsequence in n log n: keep the smallest possible last item for each length and place each new item by binary search.

**Built from.** Longest increasing subsequence O(n^2) (layer 5), Lower bound (layer 3). The glue: keep the smallest tail for each length and place each value with a lower-bound search.

**How people came to need it.** Michael Fredman analysed the halving method for the longest rising subsequence in 1975. [label: documented] [src: Fredman, Discrete Mathematics, 1975]

### I-A0392 Coin change (min coins)

**What it is.** The fewest coins that make an amount: one plus the fewest coins for what is left, taking the best over every coin that could come last.

**Built from.** Climbing stairs (layer 5), running best (layer 2). The glue: each table entry takes the best over every coin that could be the last one, so the running best joins the stair rule. [label: folklore]

### I-A0396 Partition equal subset sum

**What it is.** Split a row of numbers into two groups with equal sums: that needs a subset adding up to half the total, so it is subset sum on the half.

**Built from.** Subset sum (layer 5). [label: folklore]

### I-A0405 Target sum

**What it is.** Put a plus or minus before each number to reach a target: the plus group and the minus group split the total, so count the subsets that add up to half of the total plus the target.

**Built from.** Subset sum (layer 5). [label: folklore]

### I-A0406 Last stone weight II

**What it is.** Smash stones until at most one is left, with the smallest leftover: split the stones into two piles as equal as possible by subset sums.

**Built from.** Subset sum (layer 5). [label: folklore]

### I-A0414 Rod cutting

**What it is.** Cut a rod of length n into pieces to earn the most: the best for each length is the best over every first piece price plus the best for what is left.

**Built from.** Unbounded knapsack (layer 5). [label: folklore]

### I-A0420 Bitset knapsack optimization

**What it is.** Keep the set of reachable sums as the bits of one big number, so adding an item is one shift and one or over the whole set.

**Built from.** Subset sum (layer 5), Bitset DP (layer 4). The glue: store reachable sums as bits and add an item by OR with a shifted copy. [label: folklore]

### I-A0421 Unique paths

**What it is.** Count the routes from the top-left to the bottom-right of a grid moving only right or down: each cell holds the sum of the cell above it and the cell to its left.

**Built from.** Climbing stairs (layer 5), grid of boxes (layer 1), tabulation (layer 3). The glue: the stair rule again on a grid: each cell adds the cell above and the cell to its left, filled row by row. [label: folklore]

### I-A0437 Longest increasing path in matrix

**What it is.** The longest strictly rising path in a grid: a DFS from each cell with its answer remembered, since rising moves can never loop back.

**Built from.** Grid DFS with visited set (layer 5), Fibonacci with memo (layer 4). The glue: dFS from each cell with memo; strictly rising moves cannot loop so each answer is reused. [label: folklore]

### I-A0446 Count palindromic substrings

**What it is.** Count all palindromic substrings of a text, for example by expanding around each of the 2n-1 centres and counting each successful step.

**Built from.** Longest palindromic substring DP (layer 5). [label: folklore]

### I-A0453 Scramble string

**What it is.** Decide whether one string can come from another by splitting into two parts, maybe swapping them, and doing the same inside each part, checking every split with saved answers.

**Built from.** Matrix chain multiplication (layer 5). [label: folklore]

### I-A0454 Palindrome partitioning min cuts

**What it is.** Fewest cuts so every piece of a string is a palindrome: mark which stretches are palindromes, then each prefix takes the best cut before a palindrome ending there.

**Built from.** Longest palindromic substring DP (layer 5), Word break (layer 5). The glue: precompute which ranges are palindromes then cut the string with a 1D DP over end positions. [label: folklore]

### I-A0462 Burst balloons

**What it is.** Burst balloons for the most coins: think of the last balloon burst in each stretch, so the two sides are independent, and fill a table over stretches.

**Built from.** Matrix chain multiplication (layer 5). [label: folklore]

### I-A0465 Strange printer

**What it is.** The fewest turns for a printer that prints runs of one letter: a table over stretches, where the first letter may share a turn with a later equal letter.

**Built from.** Matrix chain multiplication (layer 5). [label: folklore]

### I-A0466 Remove boxes

**What it is.** Remove runs of equal boxes for points squared: a table over (stretch, how many boxes equal to its last are waiting to join it).

**Built from.** Matrix chain multiplication (layer 5). [label: folklore]

### I-A0470 Predict the winner

**What it is.** Two players take numbers from either end of a row; for each stretch keep the best lead the player to move can get, so the first player wins when the whole row gives a lead of zero or more.

**Built from.** Matrix chain multiplication (layer 5), Minimax with memo (layer 4). The glue: best score lead on a range: take either end minus the opponent's best lead on the rest. [label: folklore]

### I-A0473 Cutting sticks

**What it is.** Cut a stick at given marks where each cut costs the current length: a table over pairs of marks, trying each mark between them as the first cut.

**Built from.** Matrix chain multiplication (layer 5). [label: folklore]

### I-A0478 Polygon triangulation

**What it is.** The least total score for cutting a convex polygon into triangles: the side between the first and last corner belongs to one triangle, which splits the rest into two smaller polygons.

**Built from.** Matrix chain multiplication (layer 5). The glue: the matrix-chain table over stretches of corners, with each triangle scored by its three corners. [label: folklore]

### I-A0481 Travelling salesman DP

**What it is.** The shortest tour through every city: DP over (set of cities visited, city you are in), each state built from a set one smaller.

**Built from.** Hamiltonian path DP (layer 5).

**How people came to need it.** Michael Held and Richard Karp, and Richard Bellman separately, gave the table over subsets for the travelling salesman in 1962. [label: documented] [src: Held and Karp, Journal of the Society for Industrial and Applied Mathematics, 1962]

### I-A0486 Maximum compatibility score

**What it is.** Pair each student with one mentor to maximise the total score: DP over the mask of mentors already taken, with students assigned in order.

**Built from.** Assign tasks to workers (layer 5). [label: folklore]

### I-A0487 Beautiful arrangements

**What it is.** Count orders of 1 to n where each value and its place divide one another: place values one position at a time, tracking the used values as a bitmask.

**Built from.** Assign tasks to workers (layer 5). [label: folklore]

### I-A0493 Minimum XOR sum pairing

**What it is.** Pair each item of one row with one item of another so the sum of XORs is least: with few items, a table over the set of second-row items already used.

**Built from.** Assign tasks to workers (layer 5). [label: folklore]

### I-A0502 Stock with cooldown

**What it is.** Buy and sell as often as you like but rest one day after each sale: track the best money while holding, just sold, and resting.

**Built from.** Stock with infinite transactions (layer 5). [label: folklore]

### I-A0503 Stock with fee

**What it is.** Most profit from many trades with a fee on each: two running bests, holding a share and not holding one, the fee taken at each sale.

**Built from.** Stock with infinite transactions (layer 5). [label: folklore]

### I-A0504 Stock with at most K transactions

**What it is.** Buy and sell with at most k trades: keep the best money for each trade count while holding and while not holding, updated day by day.

**Built from.** Stock with two transactions (layer 5). [label: folklore]

### I-A0507 Paint house K colors

**What it is.** Cheapest way to paint a row of houses with k colours, no two neighbours alike: each house adds its cost to the best earlier total of another colour, kept as best and second best.

**Built from.** Paint house (layer 5), Running max/min arrays (layer 3). The glue: keep the best and second best of the previous row so each new cell takes O(1). [label: folklore]

### I-A0523 Numbers without repeated digits

**What it is.** Count numbers up to some bound whose digits are all different, by choosing digits place by place from the ones not yet used.

**Built from.** Digit DP (layer 5), Subsets via bitmask (layer 2). The glue: digit DP that also carries a mask of the digits already used. [label: folklore]

### I-A0524 Numbers at most N from digit set

**What it is.** Count the numbers up to N that use only digits from a given set: shorter numbers are counted by powers, and same-length ones digit by digit while the prefix equals N's.

**Built from.** Digit DP (layer 5). [label: folklore]

### I-A0525 Count integers by digit sum

**What it is.** Count the numbers up to a limit whose digits add to a given sum: go digit by digit, carrying the sum so far and whether the prefix still equals the limit's.

**Built from.** Digit DP (layer 5). [label: folklore]

### I-A0526 Tiling a 2xn board

**What it is.** Count the ways to tile a 2 by n board: the last column is one upright tile or the last two hold two flat ones, so the count follows a stairs-like rule.

**Built from.** Climbing stairs (layer 5). [label: folklore]

### I-A0533 Soup servings

**What it is.** Two amounts shrink by one of four fixed serving pairs, each equally likely; memo the chance on the pair of amounts left, and for large amounts the answer is all but one.

**Built from.** Dice probability (layer 5). [label: folklore]

### I-A0583 Word search

**What it is.** Decide whether a word can be traced through a grid by steps to side neighbours, using no cell twice: a depth-first walk from every cell that keeps only the current path marked.

**Built from.** Grid DFS with visited set (layer 5), backtracking (layer 2), stop early (layer 0). The glue: step only to a neighbour holding the next letter, mark a cell while it is on the path and unmark it when the walk backs up. [label: folklore]


## The problems

Layer 6 carries 159 problems. Most are the named problems of the blocks themselves and their close cousins: more island counts, more course schedules, more robbers, more stock rules and more interval tables. The code sits in Layer6Problems.java, written by the problems lanes.

## Where it leads

Layer 7 brings weights and pairs. Breadth-first search grows into Dijkstra's heap, the 0-1 search and the search from both ends. The rotting oranges, the word ladder and the open lock become searches over states. The grid tables grow into minimum path sums, maximal squares and the longest common subsequence, and matching appears for the first time with Kuhn's augmenting paths.
