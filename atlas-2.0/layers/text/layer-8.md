---
layer: 8
title: States that carry more than a place
---

## Model card

- Picture: the same delivery map, but the van now has a story. Where it stands is not enough; you also need how many stops it has made, which keys it holds, or how two vans move side by side.
- Rule: a block on this layer calls at least one layer-7 block, and nothing above layer 7 except earlier blocks of this layer, always by name.
- Cost: a search over (place, fact) pairs costs the plain search times the number of facts; the two-string tables cost one step per pair of letters; the cell-by-cell profile costs two to the rows per cell.
- Breaks when: the cost of a path is not a sum but a largest step, or the pattern grows a rule that reaches back, like a star that repeats the mark before it. Those wait for layer 9.
- Unlocks: 23 blocks and 57 problems.

## In hand

Everything from [layer 0](#layer-0) to [layer 6](#layer-6), and from [layer 7](#layer-7): Dijkstra with a heap, the 0-1 search, the search from both ends, the longest path with no cycles, matching, the tree robber, the coin ways, the minimum path sum, the maximal square, the out-of-bounds sweep, the longest common subsequence and its table, and the domino profile.

## The new move

Layer 7 taught a search to weigh its steps and a table to compare two strings. Layer 8 changes what a state is. When the place alone cannot tell two situations apart, the state becomes a pair: the place and the extra fact. Each pair is visited once, so the old search runs untouched on a bigger map. Sometimes the map is never written down at all, and the neighbours are made as each state leaves the heap.

The tables do the same. The common-subsequence grid keeps its shape and changes its rule: count edits, reset on a mismatch, let a star swallow letters, count ways instead of length. Two walkers on one grid become one walker with a wider state.

The flow is king: network delay is one Dijkstra and a maximum, the critical path is the longest path with a start added, and edit distance is the common-subsequence table with a price on each move. Each block names the block it grows from.

## The blocks

Each block says what it is, what it is built from and the glue that joins the parts, and, where a first source is known, how people came to need it. The code sits in Layer8.java in the order you meet the blocks here.

### I-A0229 Binary tree cameras

**What it is.** The fewest cameras to watch every node of a tree: post-order, place a camera at a parent of any unwatched leaf, giving each node one of three states.

**Built from.** House robber III (layer 7). The glue: the post-order walk returns one of three states instead of the robber's two, and a counter outside the walk adds a camera whenever a child is unwatched. [label: folklore]

### I-A0282 Dijkstra on grid

**What it is.** Dijkstra where the nodes are grid cells and each step to a neighbour has a cost read from the cells.

**Built from.** Dijkstra with heap (layer 7). The glue: each cell becomes a node and each step an edge priced by the cell it enters; the heap search runs unchanged. [label: folklore]

### I-A0292 Network delay time

**What it is.** The time for a signal from one node to reach every other in a weighted directed graph: the largest shortest distance, or impossible if some node is never reached.

**Built from.** Dijkstra with heap (layer 7). The glue: renumber the nodes from zero, run the heap search once, and read the largest distance or report a node never reached. [label: folklore]

### I-A0298 Shortest path with extra state

**What it is.** A shortest path where the place alone is not enough: search over (place, extra fact) pairs, such as keys held or the last move, so each pair is visited once.

**Built from.** Dijkstra with heap (layer 7). The glue: copy each node once per value of the extra fact, so the plain search runs on the copies; the keys grid does the same with the unweighted search. [label: folklore]

### I-A0308 Critical path method

**What it is.** The shortest time to finish every task when tasks have durations and must follow their prerequisites: the longest path through the task graph.

**Built from.** Longest path in DAG (layer 7). The glue: add a start that points to every task, price each edge by the task it enters, and read the longest distance from the start.

**How people came to need it.** James Kelley and Morgan Walker described critical-path planning in 1959, for scheduling plant work at DuPont. [label: documented] [src: Kelley and Walker, Eastern Joint Computer Conference, 1959]

### I-A0380 Dijkstra on implicit graph

**What it is.** Dijkstra on a graph that is never built in full: the neighbours of a state are made when it is taken from the priority queue.

**Built from.** Dijkstra with heap (layer 7). The glue: the heap search keeps its distances in a map and asks for neighbours only when a state leaves the heap. [label: folklore]

### I-A0413 Combination sum IV

**What it is.** Count the ordered ways to make a total from numbers that may repeat: loop over the totals first and the numbers second, so every order is counted.

**Built from.** Coin change (ways) (layer 7). The glue: the ways table with its two loops swapped, totals outside and numbers inside. [label: folklore]

### I-A0415 Coin change II

**What it is.** Count the ways to make an amount from coins that may repeat: loop over the coins first and the amounts second, so each set of coins is counted once whatever the order.

**Built from.** Coin change (ways) (layer 7). The glue: the ways table as it stands, coins outside and amounts inside. [label: folklore]

### I-A0424 Triangle minimum path

**What it is.** The cheapest path from the top of a number triangle to its base: work up from the bottom row, each cell adding the smaller of the two below it.

**Built from.** Minimum path sum (layer 7). The glue: the paths table run from the base upward on a triangle, keeping one row. [label: folklore]

### I-A0425 Dungeon game

**What it is.** Least starting health to cross a grid moving right or down when cells add or take health, filled from the end backwards since the need at each cell depends on what comes after.

**Built from.** Minimum path sum (layer 7). The glue: the paths table run backwards from the goal, with a floor of one on every box. [label: folklore]

### I-A0426 Cherry pickup

**What it is.** Most cherries from a round trip on a grid, solved as two walkers moving forward together so a shared cell is counted once.

**Built from.** Minimum path sum (layer 7). The glue: the paths table over two walkers at once, indexed by step and the two rows. [label: folklore]

### I-A0429 Falling path sum

**What it is.** The cheapest path from the top row to the bottom row of a grid, stepping down to the same or a neighbouring column: each box adds its cost to the cheapest of the boxes above it.

**Built from.** Minimum path sum (layer 7). The glue: the paths table with three boxes above each box instead of two. [label: folklore]

### I-A0432 Knight probability on board

**What it is.** The chance a knight stays on the board after k random moves: a table of the chance of being on each square, spread an eighth to each jump at every step.

**Built from.** Out of boundary paths (layer 7). The glue: the out-of-bounds sweep with chances in place of counts and eight jumps in place of four steps. [label: folklore]

### I-A0436 Count square submatrices

**What it is.** Count all-ones squares in a grid: each one cell is the corner of as many squares as one plus the smallest of its top, left and top-left values.

**Built from.** Maximal square (layer 7). The glue: the maximal square table, adding every box value instead of keeping the largest. [label: folklore]

### I-A0442 Longest common substring

**What it is.** The longest stretch two rows share: a table where each pair of places holds one more than the pair before when the items match, and zero when they do not.

**Built from.** Longest common subsequence (layer 7). The glue: the common-subsequence table where a mismatch resets the box to zero, keeping the best box seen. [label: folklore]

### I-A0443 Edit distance

**What it is.** The fewest insertions, deletions and replacements that turn one word into another: each box of the table is the best for two prefixes, built from the box above, to the left, or diagonal.

**Built from.** Longest common subsequence (layer 7). The glue: the common-subsequence table with three moves, each costing one, and a free diagonal on a match.

**How people came to need it.** Vladimir Levenshtein defined the distance in 1965, and Wagner and Fischer gave the table method in 1974. [label: documented] [src: Wagner and Fischer, Journal of the ACM, 1974]

### I-A0444 Longest palindromic subsequence

**What it is.** The longest subsequence that reads the same both ways: a table over stretches, matching end letters add two and otherwise one end is dropped.

**Built from.** Longest common subsequence (layer 7). The glue: the common-subsequence table read over one string and its reverse, or over stretches of one string. [label: folklore]

### I-A0448 Wildcard matching

**What it is.** Match a text against a pattern with ? for any letter and * for any run: a table over prefixes where a star takes nothing or one more letter.

**Built from.** Longest common subsequence (layer 7). The glue: the common-subsequence table with yes or no boxes and a star that may take a letter or nothing. [label: folklore]

### I-A0449 Distinct subsequences

**What it is.** Count the ways a target string appears as a subsequence of a source string, with a table over prefixes where a matching letter may be used or skipped.

**Built from.** Longest common subsequence (layer 7). The glue: the common-subsequence table counting ways instead of length, kept in one row filled from the right. [label: folklore]

### I-A0450 Interleaving string

**What it is.** Decide whether a third string is formed by merging two strings while keeping each one's own letter order, with a table over prefixes of the two.

**Built from.** Longest common subsequence (layer 7). The glue: a yes or no table over prefixes of the two strings, each box fed from the box above or to the left. [label: folklore]

### I-A0451 Shortest common supersequence

**What it is.** The shortest string that holds both texts as subsequences: walk the longest common subsequence table back, writing shared letters once and the rest from each side.

**Built from.** Longest common subsequence (layer 7). The glue: the common-subsequence table walked back from its corner. [label: folklore]

### I-A0452 Minimum ASCII delete sum

**What it is.** The cheapest way to make two strings equal by deleting letters, each costing its letter code: the common-subsequence table counting cost instead of length.

**Built from.** Longest common subsequence (layer 7). The glue: the common-subsequence table adding letter codes instead of one per match. [label: folklore]

### I-A0495 Broken profile tiling

**What it is.** Fill a grid one cell at a time, keeping as state only the cells along the edge between the filled part and the rest, coded as a mask, so the table stays small.

**Built from.** Domino tiling profile (layer 7). The glue: the column-by-column profile cut into single cells, so each step looks at one bit of the mask. [label: folklore]


## The problems

Layer 8 carries 57 problems. Many are searches with an extra fact in the state, from cheapest flights with few stops to grids of keys and locks; the rest are the two-string tables, grid tables with a twist, and the coin counts. The code sits in Layer8Problems.java, written by the problems lanes.

## Where it leads

Layer 9 is the last and smallest layer. Dijkstra on a grid learns to price a path by its steepest step, the falling path is read back to name the columns of one cheapest fall, wildcard matching grows into regular expressions where a star repeats the mark before it, and the longest palindromic subsequence leads to counting distinct palindromes and to the fewest insertions that make a palindrome.
