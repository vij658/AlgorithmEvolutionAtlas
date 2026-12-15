---
layer: 4
title: Tools that answer whole questions
---

## Model card

- Picture: a kitchen after the knives, pans and timers have all been bought. Nothing new is on the shelf; what changes is that a cook now runs three of them at once and serves a whole dish.
- Rule: a block on this layer calls at least one layer-3 block, and nothing above layer 3 except earlier blocks of this layer, always by name.
- Cost: most blocks still run in one or two passes, now with a window, a stack or a heap riding along. Halving searches cost log n per question, tables cost the number of states times the work per state, and the few backtracking blocks say plainly that they try many arrangements.
- Breaks when: the answer needs a whole family of layer-4 moves working together, such as a graph search whose edges are themselves found by a window, or a table whose states are trees. Those wait for layer 5.
- Unlocks: 145 blocks and 633 problems, the busiest layer for practice, where most interview questions first become answerable.

## In hand

Everything from [layer 0](#layer-0) to [layer 2](#layer-2): arithmetic and bits, the accumulator and scans, sorting, heaps, union-find, prefix sums, two pointers, binary search, stacks, queues, linked lists, trees, graphs, tries, memo and backtracking.

Everything from [layer 3](#layer-3): the fixed window, the deque and its window maxima, prefix sums in two dimensions, interval merging, reversal in place, majority voting, lower and upper bounds, merge sort with inversion counts, the monotonic stack and its next-greater family, the four tree walks and level order, search-tree insert and checks, the segment tree, Bellman-Ford and Kruskal, permutations and combination sums, the queens, frequency tables and the hash table, modular powers and the Fourier transform, the binary heap, tabulation and memoized recursion, the doubly linked list.

## The new move

Layer 3 gave each idea one clean shape. The fixed window slides at one width. The monotonic stack finds the next larger item. The level-order walk hands back a tree one level at a time. On their own they answer small questions.

The new move is to put a rule on top of a layer-3 tool and let the tool carry the work. Add a rule about when to shrink and the fixed window becomes the window that grows and shrinks. Read every second level backwards and the level walk becomes the zigzag. Ask the hash table for a partner instead of a value and two-sum falls out in one pass. Fill a table from the largest capacity down and the memoized knapsack becomes a single row of boxes.

The wall layer 3 hit was that each tool did one thing, and a real question asks two or three things at once: the longest stretch that obeys a rule, the cheapest route that uses few stops, every arrangement that leaves no equal neighbours. Layer 4 is where those combinations are written once, checked once and then reused by hundreds of problems.

## The blocks

Each block says what it is, what it is built from and the glue that joins the parts, and, where a first source is known, how people came to need it. The code sits in Layer4.java in the order you meet the blocks here.

### I-A0009 Variable-size sliding window

**What it is.** Grow a window one item at a time from the right, and pull its left end forward only while it breaks the rule, so each end passes over the row once.

**Built from.** Fixed-size sliding window (layer 3), monotone predicate (layer 1), amortized cost (layer 1). The glue: shrinking from the left can only turn an invalid window valid, so the left end only moves right and each end passes the row once. [label: folklore]

### I-A0012 Sliding window maximum (monotonic deque)

**What it is.** The maximum of every window of fixed width in one pass: keep a deque of positions whose values fall, dropping the front when it leaves the window and the back when a bigger value arrives.

**Built from.** Fixed-size sliding window (layer 3), Next greater element (layer 3), deque (layer 3). The glue: the monotonic stack popped from the back, plus a pop from the front when the oldest item slides out of the window. [label: folklore]

### I-A0013 Sliding window median

**What it is.** The median of every window of fixed width: keep the window's lower and upper halves in two queues or sorted sets, moving one item in and one out at each step.

**Built from.** Fixed-size sliding window (layer 3), Two-heap median (layer 2). The glue: two heaps hold the window halves; the leaving element is removed lazily as the window slides. [label: folklore]

### I-A0168 Moving average from stream

**What it is.** Report the average of the last k values of a stream: keep them in a queue and a running total that gains the newest value and loses the oldest.

**Built from.** Fixed-size sliding window (layer 3), queue (layer 2). The glue: the last k values wait in a queue, so the value leaving the window is known when a new one arrives. [label: folklore]

### I-A0006 Three-sum sorted scan

**What it is.** Find triples with a given sum: sort, fix each value in turn, and look for the other two among the values after it with two fingers moving inward.

**Built from.** Merge sort (layer 3), Opposite-end two pointers (layer 2). The glue: fix the first value, then look for the pair on the sorted rest with two fingers, skipping repeated values. [label: folklore]

### I-A0018 Trapping rain water two-pointer

**What it is.** Water trapped above each bar is the smaller of the tallest bars to its left and right minus its own height; two fingers from the ends find it without the extra rows.

**Built from.** Opposite-end two pointers (layer 2), Running max/min arrays (layer 3). The glue: move the side with the smaller running maximum because its water level is already settled. [label: folklore]

### I-A0026 2D prefix sum

**What it is.** Store at each cell the total of the rectangle from the top-left corner to it, so any rectangle's total comes from four stored corners.

**Built from.** Prefix sum array (layer 3), grid of boxes (layer 1). The glue: the corner total is the cell plus the total above plus the total to the left minus the overlap counted twice, and a rectangle is read back the same way. [label: folklore]

### I-A0027 Difference array range update

**What it is.** Add a value to a whole stretch in one step by adding it at the stretch's start and taking it away just past its end; a running total afterwards rebuilds the row.

**Built from.** Prefix sum array (layer 3). [label: folklore]

### I-A0038 Prefix XOR queries

**What it is.** Answer xor over any stretch from a table of running xors: xoring the value up to its end with the value just before it leaves only the stretch.

**Built from.** Prefix sum array (layer 3), Single number via XOR (layer 3). The glue: xOR undoes itself so two prefix values XORed give the range in between. [label: folklore]

### I-A0645 Subarray sum with hash map

**What it is.** Find stretches adding to a target, negatives allowed: look up the current running total minus the target among earlier running totals kept in a hash map.

**Built from.** Prefix sum array (layer 3), hash table (layer 3). The glue: keep running totals in a hash map as you go; a stretch ending here sums to the target when total minus target was seen before. [label: folklore]

### I-A0659 Brick wall counting

**What it is.** Draw a vertical line through a brick wall crossing the fewest bricks: count, over all rows, how many brick edges fall at each running width.

**Built from.** Prefix sum array (layer 3), Frequency counting (layer 3). The glue: add up brick widths row by row and count each edge position in a table; the line through the most edges crosses the fewest bricks. [label: folklore]

### I-A0438 Largest plus sign

**What it is.** The largest plus of ones in a grid: for each cell, the run of ones in each of the four directions; the plus there is limited by the shortest.

**Built from.** Running max/min arrays (layer 3). [label: folklore]

### I-A0044 Array rotation by reversal

**What it is.** Rotate a row by k places in place: reverse the whole row, then reverse the first k items and the rest separately.

**Built from.** Reverse in place (layer 3). [label: folklore]

### I-A0045 Next permutation

**What it is.** The next arrangement in dictionary order: find the last place that can grow, swap in the smallest larger value after it, and reverse the tail.

**Built from.** Reverse in place (layer 3). [label: folklore]

### I-A0048 Rotate image in place

**What it is.** Turn a square grid a quarter turn in place: swap every cell across the main diagonal, then reverse each row.

**Built from.** Reverse in place (layer 3), grid of boxes (layer 1), swap two boxes (layer 1). The glue: swap each cell with its mirror across the main diagonal, then reverse every row. [label: folklore]

### I-A0098 Pancake sort

**What it is.** Sort a row using only flips of a prefix: bring the largest unplaced item to the front with one flip, then to its place with a second.

**Built from.** Reverse in place (layer 3), Selection sort (layer 3). The glue: flip the largest remaining item to the top then flip it down into place. [label: folklore]

### I-A0055 Majority element n/3

**What it is.** Find every value filling more than a third of a row: keep two candidates with vote counts in one pass, then count again to confirm them.

**Built from.** Boyer-Moore majority vote (layer 3). [label: folklore]

### I-A0056 Product of array except self

**What it is.** Each place gets the product of all other items, without division: a left-to-right pass of products before it times a right-to-left pass of products after it.

**Built from.** Prefix product excluding self (layer 3). [label: folklore]

### I-A0640 Maximum swap

**What it is.** Make a number as large as possible with at most one swap of two digits: swap the first digit that has a larger one after it with the last copy of the largest later digit.

**Built from.** digit extraction (layer 1), Running max/min arrays (layer 3), swap two boxes (layer 1). The glue: find, from the right, the largest digit at or after each place; at the first place where a larger digit lies later, swap with its last copy. [label: folklore]

### I-A0031 Insert interval

**What it is.** Put a new interval into a sorted list of separate intervals: copy those ending before it, merge every one that overlaps it, then copy the rest.

**Built from.** Merge intervals (layer 3). [label: folklore]

### I-A0033 Non-overlapping intervals removal

**What it is.** Remove the fewest intervals so the rest do not overlap: keep the most possible by earliest end and remove all the others.

**Built from.** Interval scheduling sorted by end (layer 3). [label: folklore]

### I-A0034 Minimum arrows to burst balloons

**What it is.** The fewest points that hit every interval: sort by end and shoot at the end of the first interval not yet hit.

**Built from.** Interval scheduling sorted by end (layer 3). [label: folklore]

### I-A0117 Meeting scheduling by sorting

**What it is.** Plan with meetings by sorting them by start time, so overlaps and gaps show up between neighbours in one pass.

**Built from.** Interval list intersection (layer 3). [label: folklore]

### I-A0063 Upper bound

**What it is.** The first position in a sorted row whose value is greater than the target; with the lower bound it brackets every copy of the target.

**Built from.** Lower bound (layer 3). [label: folklore]

### I-A0068 Minimum in rotated array

**What it is.** The smallest value in a sorted row that was rotated by an unknown amount: halve on the test whether the middle is at most the last value, which says no left of the turning point and yes from it on.

**Built from.** Lower bound (layer 3). The glue: the test is whether a value is at most the last one, which is no before the turning point and yes from it on. [label: folklore]

### I-A0069 Search insert position

**What it is.** Where a target belongs in a sorted row, whether or not it is already there: the lower bound.

**Built from.** Lower bound (layer 3). [label: folklore]

### I-A0071 Binary search on answer (capacity)

**What it is.** Search over the possible answers instead of over a row: halve the range of candidates by asking whether the middle one is enough, and keep the smallest that is.

**Built from.** Lower bound (layer 3), monotone predicate (layer 1). The glue: the yes-or-no test is a whole check of whether a candidate is enough, and more budget never hurts, so the test flips once. [label: folklore]

### I-A0078 Find K closest elements

**What it is.** Find the k items of a sorted row nearest a target: find where the target would go, then widen a window on both sides toward whichever end is closer.

**Built from.** Lower bound (layer 3), Opposite-end two pointers (layer 2). The glue: find the insertion point then widen a window toward whichever side is closer. [label: folklore]

### I-A0090 Counting sort

**What it is.** Sort small whole numbers without comparing them: count how often each value occurs, then write each value out that many times, smallest first.

**Built from.** Frequency counting (layer 3), scan the row (layer 1). The glue: after the counts are taken, a scan over the possible values in order writes each value as many times as it was counted. [label: folklore]

### I-A0103 Kth largest via heap

**What it is.** Keep a heap of the k largest items seen so far; its smallest member sits on top and is the k-th largest once every item has passed through.

**Built from.** Binary heap (layer 3). [label: folklore]

### I-A0107 Count inversions with merge sort

**What it is.** Count the pairs that are out of order by merge sort: while merging, each item taken from the right half jumps over every item still waiting in the left half.

**Built from.** Merge sort (layer 3). [label: folklore]

### I-A0113 Sort characters by frequency

**What it is.** Reorder a string so the most frequent letters come first: count each letter, then sort the letters by their counts and write each out that many times.

**Built from.** Frequency counting (layer 3), Sort by custom comparator (layer 2). The glue: count each character then sort the characters by count from high to low. [label: folklore]

### I-A0114 Wiggle sort

**What it is.** Rearrange a row so it goes down, up, down, up: sort it, then deal the small half and the large half into alternate places.

**Built from.** Merge sort (layer 3), index arithmetic (layer 1). The glue: after sorting, the smaller half goes to the even places and the larger half to the odd places. [label: folklore]

### I-W0034 median minimizes total distance

**What it is.** The point with the smallest sum of distances to a set of numbers is their middle value once sorted, because any other point has more values on one side.

**Built from.** Merge sort (layer 3), subtract (layer 0). The glue: moving the meeting point one step changes the total by how many values lie on each side. [label: folklore]

### I-A0122 Reverse list recursively

**What it is.** Reverse a linked list by recursion: reverse the rest first, then hook the current node onto the end of the reversed rest.

**Built from.** Reverse list iteratively (layer 3). [label: folklore]

### I-A0123 Reverse in groups of K

**What it is.** Walk a linked list in blocks of k nodes, reverse each full block in place and stitch it to the block before; a short last block stays as it is.

**Built from.** Reverse list iteratively (layer 3). [label: folklore]

### I-A0124 Reverse between positions

**What it is.** Reverse only the part of a linked list between two positions: walk to the node before the part, reverse the part, and stitch both ends back.

**Built from.** Reverse list iteratively (layer 3). [label: folklore]

### I-A0126 Find cycle start

**What it is.** Find where a chain's loop begins: after the fast and slow walkers meet, walk one from the head and one from the meeting point at the same pace; they meet at the start.

**Built from.** Detect cycle (Floyd) (layer 3). [label: folklore]

### I-A0130 Merge K sorted lists

**What it is.** Merge k sorted chains into one: a heap holds the front node of each chain, so the smallest is always taken next and its successor takes its place.

**Built from.** Merge two sorted lists (layer 3), Binary heap (layer 3). The glue: a heap holds the current head of every list so the smallest node is always linked next. [label: folklore]

### I-A0131 Sort list with merge sort

**What it is.** Sort a linked list by merge sort: split it at the middle found by a slow and a fast walker, sort both halves the same way, and merge the two sorted chains.

**Built from.** Merge sort (layer 3), Middle node slow-fast (layer 3), Merge two sorted lists (layer 3). The glue: find the middle with slow and fast pointers, sort each half, then join them with a list merge. [label: folklore]

### I-A0137 Reorder list

**What it is.** Rearrange a list as first, last, second, second last and so on: find the middle, reverse the back half, then weave the two halves together.

**Built from.** Middle node slow-fast (layer 3), Reverse list iteratively (layer 3). The glue: find the middle and reverse the second half then weave the two halves together. [label: folklore]

### I-A0139 Copy list with random pointer

**What it is.** Make a deep copy of a linked list whose nodes also point to a random node: a table from each old node to its copy lets every pointer be copied.

**Built from.** linked list (layer 2), hash table (layer 3). The glue: a first pass makes a copy of every node and records old to new in a table, a second pass sets each copy's next and random through the table. [label: folklore]

### I-A0901 LRU cache

**What it is.** A store of limited size that throws out the item unused for longest: a table finds an item in one step and a list keeps the items in order of use.

**Built from.** hash table (layer 3), linked list (layer 2). The glue: the table finds the node at once, and the list keeps nodes in order of use so the oldest sits at one end. [label: folklore]

### I-A0143 Max stack

**What it is.** A stack that can also find and remove its largest item, kept beside a sorted structure so both ends of the job stay fast.

**Built from.** Min stack (layer 3). [label: folklore]

### I-A0145 Infix to postfix (shunting-yard)

**What it is.** Turn a formula with brackets into postfix order: pass numbers straight out and hold operators on a stack, popping those of higher or equal precedence first.

**Built from.** Evaluate reverse Polish notation (layer 3). [label: folklore]

### I-A0147 Decode string

**What it is.** Expand text where a count before brackets means repeat what is inside that many times, with brackets inside brackets.

**Built from.** Balanced parentheses (layer 3), assemble from digits (layer 1). The glue: an opener saves the text so far and the count on the stack, a closer repeats the inner text and appends it to what it saved. [label: folklore]

### I-A0150 Next smaller element

**What it is.** For each item, the first later item that is smaller: the same stack kept in the other order.

**Built from.** Next greater element (layer 3). [label: folklore]

### I-A0151 Daily temperatures

**What it is.** For each day, how many days until a warmer one: the next greater element of each temperature, counted as a distance.

**Built from.** Next greater element (layer 3). [label: folklore]

### I-A0154 Stock span

**What it is.** For each price in a stream, how many days back the price stayed at or below today's: pop the smaller prices and measure the distance to what remains.

**Built from.** Next greater element (layer 3). [label: folklore]

### I-A0157 132 pattern

**What it is.** A 132 pattern is three values where the last lies between the first two: scan from the right with a monotonic stack and remember the largest value popped.

**Built from.** Next greater element (layer 3). [label: folklore]

### I-A0158 Asteroid collision

**What it is.** Rocks move right or left along a line; when a right-mover meets a left-mover the smaller breaks, and both break if equal. Find what is left.

**Built from.** cancel neighbours on a stack (layer 3). The glue: right-movers wait on the stack; a left-mover breaks smaller right-movers on top until it meets one at least its size or none is left. [label: folklore]

### I-A0480 Minimum insertions to balance

**What it is.** The fewest brackets to add to balance a string: one pass counting open brackets still waiting, adding one whenever a closer comes with none open.

**Built from.** Balanced parentheses (layer 3). [label: folklore]

### I-A0161 BFS queue template

**What it is.** Visit a graph outward from a start: take the node at the front of a queue, and put each neighbour not yet marked at the back, marking it.

**Built from.** queue (layer 2), adjacency list (layer 3), direct-address table (layer 1). The glue: the queue decides who is next, the adjacency list says who is joined, and a table of marks stops any node entering twice. [label: folklore]

### I-A0174 Design snake game

**What it is.** Run a snake on a board: the head moves one cell per turn, the tail follows unless food was eaten, and the game ends when the head hits a wall or the body.

**Built from.** deque (layer 3), hash table (layer 3), step-by-step simulation (layer 2). The glue: the body is a deque with the head at one end, and a table of occupied cells answers in one step whether the new head hits the body. [label: folklore]

### I-A0185 Zigzag level order

**What it is.** Level order that reads every other level from right to left, by reversing those levels or filling them from the back.

**Built from.** Level order traversal (layer 3). [label: folklore]

### I-A0190 Right side view

**What it is.** The value seen from the right at each level of a binary tree: run level order and keep the last node of every level.

**Built from.** Level order traversal (layer 3). [label: folklore]

### I-A0188 Vertical order traversal

**What it is.** List a tree's nodes column by column from left to right, each column from top to bottom, by giving every node a column and a row while walking it.

**Built from.** Level order traversal (layer 3). [label: folklore]

### I-A0192 Minimum depth

**What it is.** The fewest nodes on a path from the root down to a leaf: search level by level and stop at the first leaf found.

**Built from.** Maximum depth (layer 3). [label: folklore]

### I-A0186 Morris traversal

**What it is.** Walk a binary tree in order with no stack: point the rightmost node of each left part back to its parent for the return trip, then undo the link on the way back.

**Built from.** Inorder traversal (layer 3).

**How people came to need it.** Joseph Morris published the threaded walk in 1979, a way to visit a tree in order with no stack at all. [label: documented] [src: Morris, Information Processing Letters, 1979]

### I-A0187 Iterative traversal with stack

**What it is.** Walk a tree without recursion by keeping the path in your own stack: push nodes going left, pop one to visit, then turn to its right child.

**Built from.** Inorder traversal (layer 3). [label: folklore]

### I-A0189 Boundary traversal

**What it is.** List a binary tree's outline anticlockwise: the left edge from the top, then all leaves left to right, then the right edge from the bottom.

**Built from.** Preorder traversal (layer 3). [label: folklore]

### I-A0193 Diameter of tree

**What it is.** The longest path between any two nodes of a tree: at each node add the depths of its two children and keep the largest sum.

**Built from.** Maximum depth (layer 3). [label: folklore]

### I-A0195 Symmetric tree

**What it is.** Decide whether a binary tree is its own mirror image: compare its left part with its right part, matching each left child against the opposite right child.

**Built from.** Same tree (layer 3). [label: folklore]

### I-A0197 Subtree of another tree

**What it is.** Decide whether one tree appears whole inside another: at every node of the big tree run the same-tree check against the small one.

**Built from.** Same tree (layer 3). [label: folklore]

### I-A0198 Path sum

**What it is.** Whether some root-to-leaf path adds up to a target: carry the running sum down and test it at the leaves.

**Built from.** Preorder traversal (layer 3), accumulator (layer 1). The glue: carry the sum of the path so far down the tree and check it at each leaf. [label: folklore]

### I-A0227 Count good nodes

**What it is.** Count the nodes that are at least as large as every node on the path above them: carry the largest value so far down the tree.

**Built from.** Preorder traversal (layer 3). [label: folklore]

### I-A0221 LCA by recursion

**What it is.** The lowest common ancestor of two nodes: a node whose left and right parts each hold one of them, found by asking both children recursively.

**Built from.** Postorder traversal (layer 3). [label: folklore]

### I-A0230 Distribute coins in tree

**What it is.** The fewest moves to give every node one coin: each subtree passes up its extra or missing coins, and every coin crossing an edge is one move.

**Built from.** Postorder traversal (layer 3). [label: folklore]

### I-A0203 Validate BST

**What it is.** Check that a binary tree is a search tree: every node must lie inside the range its ancestors allow, or equally the in-order visit must rise strictly.

**Built from.** BST insert (layer 3), Inorder traversal (layer 3). The glue: a binary search tree reads in strictly rising order when walked inorder. [label: folklore]

### I-A0204 Kth smallest in BST

**What it is.** The k-th smallest key of a search tree: walk it in order and stop at the k-th node visited.

**Built from.** Inorder traversal (layer 3), BST insert (layer 3). The glue: inorder walk of a BST yields keys in sorted order, so stop at the kth. [label: folklore]

### I-A0205 LCA in BST

**What it is.** The lowest common ancestor in a search tree: walk down from the root and stop at the first node whose value lies between the two targets.

**Built from.** BST insert (layer 3). [label: folklore]

### I-A0206 Inorder successor

**What it is.** The next larger value after a node in a search tree: the leftmost node of its right part, or else the last ancestor reached by going left.

**Built from.** Inorder traversal (layer 3), BST insert (layer 3). The glue: successor is the next inorder key, found by descending with comparisons. [label: folklore]

### I-A0207 Sorted array to balanced BST

**What it is.** Build a balanced BST from a sorted row: the middle item is the root, and each half becomes a subtree the same way.

**Built from.** BST insert (layer 3). [label: folklore]

### I-A0208 Build from preorder and inorder

**What it is.** Rebuild a binary tree from its node-first and left-node-right orders: the first item is the root, and its place in the in-order list splits the rest into the two subtrees.

**Built from.** Inorder traversal (layer 3), Preorder traversal (layer 3). The glue: preorder names the root; its spot in inorder splits left and right subtrees. [label: folklore]

### I-A0209 Build from inorder and postorder

**What it is.** Rebuild a binary tree from its inorder and postorder lists: the last postorder item is the root, and its place in the inorder list splits the two sides.

**Built from.** Inorder traversal (layer 3), Postorder traversal (layer 3). The glue: postorder names the root last; its spot in inorder splits the subtrees. [label: folklore]

### I-A0210 Build BST from preorder

**What it is.** Build a search tree from its preorder list in one pass by passing down the upper limit each subtree's values must stay under.

**Built from.** Preorder traversal (layer 3), BST insert (layer 3). The glue: consume preorder keys once, using value bounds to decide where each subtree ends. [label: folklore]

### I-A0211 Serialize and deserialize tree

**What it is.** Turn a binary tree into a line of text and back: write it in preorder with a marker for each missing child, and read it back in the same order.

**Built from.** Preorder traversal (layer 3). [label: folklore]

### I-A0215 Range sum of BST

**What it is.** The sum of BST values inside a range: walk the tree but skip a whole side when its values all fall outside the range.

**Built from.** BST insert (layer 3). [label: folklore]

### I-A0216 Trim BST

**What it is.** Cut a search tree down to the values in a range: a node outside the range is replaced by its trimmed child on the side toward the range.

**Built from.** BST insert (layer 3). [label: folklore]

### I-A0218 Closest value in BST

**What it is.** The BST value nearest a target: walk down from the root toward the target, keeping the closest value seen.

**Built from.** BST insert (layer 3). [label: folklore]

### I-A0219 Flatten tree to list

**What it is.** Turn a binary tree into a chain along right links in preorder, by hooking each left part between a node and its old right part.

**Built from.** Preorder traversal (layer 3). [label: folklore]

### I-A0220 Convert BST to greater tree

**What it is.** Replace each BST value by the sum of all values not smaller: walk the tree in reverse inorder with a running total.

**Built from.** Inorder traversal (layer 3), BST insert (layer 3). The glue: reverse inorder visits keys from largest down, carrying a running sum. [label: folklore]

### I-A0231 Subtree sums with rerooting

**What it is.** Answer a question for every node as root: solve it once for one root from the leaves up, then move the root across each edge and fix the answer using subtree sizes or sums.

**Built from.** Postorder traversal (layer 3), Preorder traversal (layer 3). The glue: one bottom-up pass collects subtree totals and one top-down pass shifts the root to each child. [label: folklore]

### I-A0236 Tree isomorphism hashing

**What it is.** Decide whether two trees have the same shape by giving every subtree a code built from its children's codes, kept in a hash table.

**Built from.** Postorder traversal (layer 3), Polynomial hashing (layer 1). The glue: hash each subtree from the sorted hashes of its children, working bottom-up. [label: folklore]

### I-A0237 Euler tour flattening

**What it is.** Lay a tree out in one row by the order a DFS enters each node, so every subtree becomes one unbroken stretch of the row.

**Built from.** Preorder traversal (layer 3). [label: folklore]

### I-A0241 AVL rotations

**What it is.** A search tree that keeps itself balanced: every node remembers the height of its subtree, and when the two sides of a node differ by more than one, one or two rotations put it right.

**Built from.** BST insert (layer 3), Maximum depth (layer 3). The glue: track each subtree height and rotate when two siblings differ by more than one.

**How people came to need it.** Georgy Adelson-Velsky and Evgenii Landis described this tree in 1962, the first search tree that stays balanced on its own. [label: documented] [src: Adelson-Velsky and Landis, Doklady Akademii Nauk SSSR, 1962]

### I-A0243 Treap

**What it is.** A binary search tree whose nodes also carry random priorities kept in heap order, so rotations keep it balanced on average.

**Built from.** BST insert (layer 3), Binary heap (layer 3). The glue: keys keep BST order while random priorities keep heap order, restored by rotations.

**How people came to need it.** Raimund Seidel and Cecilia Aragon introduced the treap in 1989 and published the full analysis in 1996. [label: documented] [src: Seidel and Aragon, Algorithmica, 1996]

### I-A0255 Persistent segment tree

**What it is.** A segment tree that keeps every past version: each change copies only the nodes on one path, so a query can ask any version, such as the items among the first r.

**Built from.** Segment tree (layer 3). [label: folklore]

### I-A0900 Cartesian tree

**What it is.** A binary tree made from a row in which every node is larger than everything below it and an in-order visit gives back the row; an ordered stack builds it in one pass.

**Built from.** binary tree (layer 2), Next greater element (layer 3). The glue: each item's parent is the smaller of its nearest larger items on the two sides, which the ordered stack finds in one pass.

**How people came to need it.** Jean Vuillemin named the Cartesian tree in 1980, in a paper about a unifying look at data structures. [label: documented] [src: Vuillemin, Communications of the ACM, 1980]

### I-A0261 DFS recursive

**What it is.** Explore a graph by going as deep as possible along one path before backing up: mark a node, then visit each unmarked neighbour the same way.

**Built from.** recursion (layer 1), adjacency list (layer 3), direct-address table (layer 1). The glue: mark the node, then call the same visit on every neighbour that is not marked yet. [label: folklore]

### I-A0285 Floyd-Warshall

**What it is.** Shortest distances between all pairs of nodes: a table of distances improved once per middle node, n cubed steps.

**Built from.** tabulation (layer 3), graph (layer 2), running best (layer 2). The glue: for each middle node k in turn, improve every pair's distance by going through k.

**How people came to need it.** Robert Floyd printed the three loops as a short algorithm in 1962, building on Stephen Warshall's work on reachability the same year. [label: documented] [src: Floyd, Algorithm 97, Communications of the ACM, 1962]

### I-A0291 Cheapest flights within K stops

**What it is.** The cheapest route with at most k stops: relax all flights for k plus 1 rounds from the previous round's costs only, so no route uses more stops.

**Built from.** Bellman-Ford (layer 3). [label: folklore]

### I-A0324 Prim MST

**What it is.** The cheapest set of edges joining every node, grown from one node: always take the cheapest edge that leaves the tree built so far.

**Built from.** Binary heap (layer 3). The glue: a heap of edges leaving the tree, the cheapest popped first, skipping edges whose far end is already in.

**How people came to need it.** Robert Prim described growing the tree from one node in 1957, while working on telephone networks; Vojtech Jarnik had found it in 1930. [label: documented] [src: Prim, Bell System Technical Journal, 1957]

### I-A0332 Critical and pseudo-critical MST edges

**What it is.** Sort out which spanning tree edges every cheapest tree needs and which some can use, by rebuilding the tree once without each edge and once forced to include it.

**Built from.** Kruskal MST (layer 3). [label: folklore]

### I-A0339 Largest component by common factor

**What it is.** Group numbers that share a prime factor: union each number with its primes in union-find, then report the size of the biggest group.

**Built from.** Union-find with path compression (layer 1), Prime factorization by trial (layer 3). The glue: union each number with its prime factors, then measure the largest set. [label: folklore]

### I-A0965 Water jug problem

**What it is.** Whether two jugs can measure an amount: yes exactly when it is at most their total and a multiple of the gcd of their sizes.

**Built from.** Bezout's identity (layer 3), Euclid's GCD (layer 2). The glue: every amount you can measure is a multiple of the two jugs' gcd, and each such multiple up to their total can be reached. [label: folklore]

### I-A0381 Fibonacci with memo

**What it is.** Compute the Fibonacci numbers by recursion but save each answer, so the work grows in step with n instead of doubling at every step.

**Built from.** Fibonacci numbers (layer 2), memoization (layer 3). The glue: the rule fib(n) = fib(n-1) + fib(n-2), with each answer kept in a box the first time it is found. [label: folklore]

### I-A0388 Jump game II

**What it is.** The fewest jumps to the end: treat each jump as a layer of places, and the next layer ends at the farthest place reachable from the current one.

**Built from.** Jump game greedy (layer 3), step-by-step simulation (layer 2). The glue: count the jumps as layers, each layer reaching as far as the places before it allow. [label: folklore]

### I-A0389 Maximum product subarray

**What it is.** The largest product of a stretch: carry both the largest and the smallest product ending here, because multiplying by a negative swaps them.

**Built from.** Maximum subarray (Kadane) (layer 3), multiply (layer 0). The glue: keep the best and the worst product ending here, since a negative turns the worst into the best. [label: folklore]

### I-A0398 Ugly numbers

**What it is.** List in order the numbers whose only prime factors are 2, 3 and 5: each next one is the smallest of 2, 3 and 5 times an earlier one, with one finger per factor.

**Built from.** tabulation (layer 3), Merge two sorted arrays in place (layer 2), multiply (layer 0). The glue: each row of multiples is built from the table so far, and the three rows are merged with one finger each. [label: folklore]

### I-A0401 0/1 knapsack

**What it is.** Pick items with a weight and a value to fill a capacity for the largest total value: for each item and each capacity, take the better of leaving it or taking it and using the capacity left.

**Built from.** choose or skip (layer 3), tabulation (layer 3). The glue: the capacity joins the item as a second part of the state, so the table has a row of boxes for each item. [label: folklore]

### I-A0501 Stock buy-sell I

**What it is.** One buy then one later sell: keep the lowest price seen so far and, at each day, the best of today's price minus that lowest price.

**Built from.** best earlier partner (layer 3), subtract (layer 0). The glue: each later price is paired with the lowest earlier price, and their difference is the profit. [label: folklore]

### I-A0514 Minimax with memo

**What it is.** Solve a two-player game by trying every move from a position, assuming the opponent also plays best, and saving each position's result so it is worked out once.

**Built from.** memoization (layer 3), running best (layer 2), boolean logic (layer 0). The glue: a position is won when some move leaves the opponent a lost position; each position is solved once and saved. [label: folklore]

### I-A0546 Slope trick

**What it is.** Run a DP whose cost over values is a convex broken line by storing only its bend points in heaps, so each item updates the whole line in about log n steps.

**Built from.** priority queue (layer 1), tabulation (layer 3). The glue: the table over values is a convex broken line, so keep only its bend points in priority queues and shift them as each item arrives. [label: folklore]

### I-A0549 Bitset DP

**What it is.** Store a DP row of yes-or-no answers as bits, so word-wide bit operations update many entries in one step.

**Built from.** bits as flags (layer 1), tabulation (layer 3). The glue: a table row of yes-or-no answers is packed into bits, so one shift or and updates the whole row at once. [label: folklore]

### I-A0553 Meet in the middle

**What it is.** Split a search over n choices into two halves of n over 2, list every result of each half, then join the halves by lookup or sorted search.

**Built from.** Subsets via bitmask (layer 2), hash table (layer 3). The glue: list every result of each half by trying all its subsets, then match each result of one half with the other half by lookup. [label: folklore]

### I-A0554 Matrix exponentiation DP

**What it is.** Speed up a table that steps forward by one fixed linear rule over many steps, by turning the rule into a matrix and raising it to a power.

**Built from.** Matrix exponentiation (layer 3), tabulation (layer 3). The glue: when each table row comes from the row before by the same fixed linear rule, write the rule as a matrix and raise it to the number of steps. [label: folklore]

### I-A0558 DP over sorted order

**What it is.** Dynamic programming whose order comes from sorting: when moves only go from smaller to larger keys, sort by key and fill answers in that order.

**Built from.** sort the row (layer 1), tabulation (layer 3). The glue: sort the states by the key the moves follow, then fill the table in that order so every state's answer uses only earlier ones. [label: folklore]

### I-A0560 Profile DP compression

**What it is.** Fill a narrow grid one column at a time, where the table's state is the whole filling of the last column written as a small number.

**Built from.** Subsets via bitmask (layer 2), tabulation (layer 3), backtracking (layer 2). The glue: list every valid filling of one column (or row) by backtracking and number it as a mask, then a table over (column, filling) adds the counts of the earlier fillings that fit beside it. [label: folklore]

### I-A0994 Viterbi for HMM

**What it is.** The best sequence of hidden states for a run of observations: a table over time and state keeps the best score to each state and where it came from, then traces back.

**Built from.** tabulation (layer 3), graph (layer 2), running best (layer 2). The glue: table over step and node keeping the best score reaching each node, plus which node it came from, then trace back from the best end.

**How people came to need it.** Andrew Viterbi gave the method in 1967 for decoding convolutional codes; it later became the standard way to read hidden Markov models. [label: documented] [src: Viterbi, IEEE Transactions on Information Theory, 1967]

### I-A0818 Counting bits with DP

**What it is.** Count the 1 bits of every number from 0 to n in one pass: each number has the bits of its half plus its own last bit, so each entry reads an earlier one.

**Built from.** tabulation (layer 3), bitwise operations (layer 0). The glue: the count for i is the count for i shifted right by one, plus its last bit, and that smaller number is already in the table. [label: folklore]

### I-A0825 Different ways to add parentheses

**What it is.** List every value an expression can take under all ways of placing brackets: split at each operator, get all values of both sides, and combine them pairwise.

**Built from.** divide and conquer (layer 2), memoization (layer 3). The glue: split the expression at each operator, combine every result of the left part with every result of the right, and memo the results of each piece. [label: folklore]

### I-A0564 Permutations with duplicates

**What it is.** Every distinct ordering of a list that has repeats: backtracking over a sorted list that skips an equal value at the same position.

**Built from.** Permutations (layer 3), sort the row (layer 1). The glue: sort, then at one position skip a value equal to the previous one when that previous one is not in use. [label: folklore]

### I-A0567 Combination sum II

**What it is.** Combination sum where each item is used once and the list has repeats: sort, then skip equal items at the same depth.

**Built from.** Combination sum (layer 3), sort the row (layer 1). The glue: sort the candidates and, at one depth, skip a candidate equal to the one just tried; each candidate is used at most once. [label: folklore]

### I-A0571 Palindrome partitioning

**What it is.** Every way to cut a string into palindromes: backtracking that cuts off a palindrome prefix and repeats on the rest.

**Built from.** backtracking (layer 2), Valid palindrome (layer 3). The glue: at each start try every end whose piece is a palindrome, then continue from the next letter. [label: folklore]

### I-A0575 Kth permutation

**What it is.** Jump straight to the k-th arrangement in dictionary order by reading k in factorial-sized blocks: each block size picks one item and the remainder picks the rest.

**Built from.** Permutations (layer 3), divide with remainder (layer 0), multiply (layer 0). The glue: with n items left there are (n-1)! orders per first choice, so the first item's index is k divided by that, and the remainder repeats on the rest. [label: folklore]

### I-A0968 Eight queens count

**What it is.** Count the ways to place n queens with none attacking another, by the queens backtracking search with a running count in place of a list of boards.

**Built from.** N-Queens (layer 3), accumulator (layer 1). The glue: run the same column and diagonal checks as placing queens, but add one at each full board instead of keeping the board. [label: folklore]

### I-A0606 Task scheduler greedy

**What it is.** The fewest time slots to run tasks when equal tasks must be n slots apart: the most frequent task sets a frame of rounds, and the others fill its gaps.

**Built from.** Frequency counting (layer 3), running best (layer 2), multiply (layer 0). The glue: count each task, then the busiest count less one times n plus one, plus the number of tasks tied for busiest, and never fewer than the number of tasks. [label: folklore]

### I-A0618 Reorganize string greedy

**What it is.** Rearrange letters so no two neighbours match: it works when no letter fills more than half, by laying the commonest on alternate places first.

**Built from.** Frequency counting (layer 3), even or odd (layer 1). The glue: putting the commonest letter on every second place first leaves no two equal neighbours. [label: folklore]

### I-A0641 Two sum with hash map

**What it is.** Find two items adding to a target in one pass: before storing each item, look up whether its partner (target minus item) is already in the hash map.

**Built from.** hash table (layer 3), one pass over the row (layer 2), subtract (layer 0). The glue: one pass asks the map for target minus the item before adding the item itself. [label: folklore]

### I-A0648 First unique character

**What it is.** Find the first item that occurs only once: count every item in one pass, then scan again in order and stop at the first item whose count is one.

**Built from.** Frequency counting (layer 3), scan the row (layer 1), stop early (layer 0). The glue: count everything first, then a second scan in the original order stops at the first count of one. [label: folklore]

### I-A0650 Happy number cycle detection

**What it is.** Decide whether repeatedly summing the squares of a number's digits reaches 1: the values stay small, so the chain either hits 1 or loops, and a fast and a slow walker detect the loop.

**Built from.** digit extraction (layer 1), tortoise and hare (layer 3). The glue: replacing a number by the sum of its digits' squares again and again makes a chain that ends at 1 or loops, and two walkers at different speeds tell which. [label: folklore]

### I-A0651 Insert delete getRandom O(1)

**What it is.** A set that adds, removes and returns a random member each in about one step, by keeping members packed in an array and a table of where each one sits.

**Built from.** hash table (layer 3), swap two boxes (layer 1), index arithmetic (layer 1). The glue: keep items in an array with a table from item to its place; to delete, swap the item with the last one and shrink. [label: folklore]

### I-A0655 Design hash set

**What it is.** A set of keys with no values: a hash table that answers only whether a key is present, adding and removing in about one step.

**Built from.** hash table (layer 3). The glue: a hash table that keeps only the keys. [label: folklore]

### I-A0658 4Sum II

**What it is.** Count ways to pick one value from each of four rows that add to zero: count pair sums of two rows, then match pair sums of the other two.

**Built from.** hash table (layer 3), every pair once (layer 2). The glue: store every sum from the first two rows in a hash map of counts, then look up the opposite of every sum from the other two. [label: folklore]

### I-A0661 Rolling hash (Rabin-Karp)

**What it is.** Keep a number for each window of a text that changes in one step as the window slides, so equal windows can be found by comparing numbers first.

**Built from.** hash function (layer 2), Fixed-size sliding window (layer 3), modular arithmetic (layer 1). The glue: update the window's hash in one step by removing the leaving letter's share and adding the new letter.

**How people came to need it.** Richard Karp and Michael Rabin described matching text by rolling fingerprints in 1987. [label: documented] [src: Karp and Rabin, IBM Journal of Research and Development, 1987]

### I-A0682 KMP

**What it is.** Find a pattern in a text in linear time: a table of each prefix's longest border tells how far the match can fall back after a mismatch.

**Built from.** Naive string match (layer 2), tabulation (layer 3). The glue: first build a table of the longest border (prefix that is also a suffix) of each prefix of the pattern; on a mismatch, fall back to that border instead of restarting, so the text pointer never moves back.

**How people came to need it.** Knuth, Morris and Pratt published the border table and the fall-back walk together in 1977, after finding it separately. [label: documented] [src: Knuth, Morris, Pratt, SIAM Journal on Computing, 1977]

### I-A0683 Z algorithm

**What it is.** For every place in a string, the length of the longest stretch there that matches the string's start, all found in linear time.

**Built from.** Naive string match (layer 2), tabulation (layer 3). The glue: fill a table of the longest match with the text's own start at each place, reusing the rightmost window already matched so comparisons start where that window ends. [label: folklore]

### I-A0701 Reverse words

**What it is.** Put the words of a sentence in reverse order in place: reverse the whole string, then reverse each word on its own.

**Built from.** Reverse in place (layer 3), scan the row (layer 1). The glue: reverse the whole string, then reverse each word back, finding words by scanning for spaces. [label: folklore]

### I-A0704 Anagram check

**What it is.** Two rows hold the same items in some order exactly when every item occurs the same number of times in both.

**Built from.** Frequency counting (layer 3), compare (layer 0). The glue: count each row's items, then compare the two tables box by box. [label: folklore]

### I-A0730 Palindrome pairs

**What it is.** Find pairs of words whose joining reads the same both ways, by splitting each word at every place and looking up the reversed other part.

**Built from.** hash table (layer 3), Valid palindrome (layer 3). The glue: store each word reversed in a table; split each word in two, and when one side is a palindrome look up the reverse of the other side. [label: folklore]

### I-A0735 Prefix and suffix search

**What it is.** Find the latest word with a given beginning and ending: put each word into a trie once per suffix, as suffix, marker, word, and walk suffix, marker, prefix.

**Built from.** Trie insert and search (layer 2), hash table (layer 3). The glue: store, for every word, each suffix joined to the word by a marker in a trie (or each prefix and suffix pair in a hash table), with the largest index. [label: folklore]

### I-A0739 Lexicographic numbers with trie

**What it is.** List 1 to n in dictionary order by a preorder walk of the tree whose children of x are 10x to 10x plus 9.

**Built from.** Preorder traversal (layer 3), multiply (layer 0). The glue: visit the numbers as a tree where each number's children are it times ten plus each digit, in preorder. [label: folklore]

### I-W0026 palindrome from counts

**What it is.** Some ordering of a set of letters reads the same both ways exactly when at most one letter occurs an odd number of times.

**Built from.** Frequency counting (layer 3), even or odd (layer 1). The glue: letters pair off across the middle, so at most one letter may be left without a partner, and it sits in the centre. [label: folklore]

### I-A0751 Modular inverse

**What it is.** The number that undoes multiplication by a modulo m, so division can be done mod m; for a prime m it is a to the power m minus 2.

**Built from.** Modular exponentiation (layer 3), prime number (layer 2). The glue: when the modulus is prime, a to the power (p minus 2) times a leaves 1, so fast powers give the inverse. [label: folklore]

### I-A0761 nCr with Pascal's triangle

**What it is.** Count the ways to choose r of n items with Pascal's triangle: C(n, r) is C(n-1, r-1) plus C(n-1, r).

**Built from.** tabulation (layer 3), add (layer 0). The glue: each entry of the triangle is the sum of the two entries above it. [label: folklore]

### I-A0762 nCr modulo prime with factorials

**What it is.** Count choices modulo a prime fast: n! divided by r! and (n-r)!, with division done by multiplying by inverses from modular powers.

**Built from.** Modular exponentiation (layer 3), multiply (layer 0). The glue: precompute factorials modulo the prime and their inverses by Fermat's power, then C(n, r) is three lookups multiplied. [label: folklore]

### I-A0770 Permutation rank

**What it is.** The position of an arrangement in dictionary order: for each place, add how many arrangements of the remaining letters start with a smaller one.

**Built from.** factorial (layer 2), Frequency counting (layer 3), multiply (layer 0). The glue: at each place count the arrangements of the rest that start with a smaller letter, using factorials divided by repeat counts, and add them up. [label: folklore]

### I-A0774 Stirling numbers of second kind

**What it is.** The number of ways to split n labelled items into k non-empty unlabelled groups, filled in a table where each new item joins an old group or starts a new one.

**Built from.** tabulation (layer 3), multiply (layer 0), add (layer 0). The glue: each new item either joins one of the k groups already there or starts a new group, so the table adds k times one entry to the one beside it. [label: folklore]

### I-A0784 Number theoretic transform

**What it is.** The fast Fourier transform done with whole numbers modulo a prime, so products of polynomials come out exact mod that prime.

**Built from.** Fast Fourier transform (layer 3), Modular exponentiation (layer 3). The glue: the same even and odd splitting as the Fourier transform, using roots of unity modulo a special prime so all arithmetic is exact.

**How people came to need it.** John Pollard showed in 1971 that the fast Fourier transform works over a finite field, so products of whole numbers come out exact. [label: documented] [src: Pollard, Mathematics of Computation, 1971]

### I-A0804 Single number II

**What it is.** Every number appears three times except one: count each bit position over all numbers, and the bits whose counts leave a remainder after dividing by three spell the lone number.

**Built from.** bitwise operations (layer 0), Frequency counting (layer 3). The glue: for each bit position count how many numbers have it; counts that are not a multiple of three come from the single number. [label: folklore]

### I-A0872 Lazy deletion heap

**What it is.** Change or remove items of a priority queue without searching it: record the current value in a table and throw away any top entry that no longer matches.

**Built from.** priority queue (layer 1), hash table (layer 3). The glue: leave stale entries in the queue and skip any whose stored value no longer matches the table when it reaches the top. [label: folklore]

### I-A0884 Fenwick tree prefix sums

**What it is.** A row of boxes that each hold the sum of a power-of-two stretch ending there, so prefix sums and single changes both take about log n steps.

**Built from.** Prefix sum array (layer 3), bitwise operations (layer 0), binary doubling (layer 1). The glue: box i holds the sum of a stretch whose length is the lowest set bit of i, so a prefix sum or an update walks about log n boxes.

**How people came to need it.** Peter Fenwick described the tree in 1994 for counting symbol frequencies in data compression. [label: documented] [src: Fenwick, Software: Practice and Experience, 1994]

### I-A0886 Sparse table RMQ

**What it is.** A table of the minimum (or maximum) of every stretch whose length is a power of two, so any range minimum is read from two overlapping stretches in one step after n log n work.

**Built from.** tabulation (layer 3), binary doubling (layer 1). The glue: table entry for start i and power j is the min of two entries for power j minus 1; a query covers its range with two overlapping power-of-two stretches. [label: folklore]

### I-A0906 Snapshot array versions

**What it is.** An array you can snapshot cheaply: each index stores only its changes with the snapshot id, and a past read finds the last change by binary search.

**Built from.** hash table (layer 3), Lower bound (layer 3). The glue: each index keeps a list of (snapshot id, value) pairs written in order; a read binary searches its list for the last id not after the one asked. [label: folklore]


## The problems

Layer 4 carries 633 problems, more than any layer after layer 2. About a fifth of them are window questions: the longest or shortest stretch that keeps a rule, counted or measured. Another large share are tree questions that a layer-3 walk nearly answers, once it carries a value down or a result up. The rest spread over halving searches on an answer, interval sweeps, stack puzzles, small tables, and lookups that a hash table turns into one pass.

The code for the problems sits in Layer4Problems.java, written by the problems lanes. Each problem names the block it leans on most, so a reader who knows the block can see at once why the solution is short.

## Where it leads

Layer 5 puts these blocks under one another. The growing window becomes the inner step of a binary search on the answer. Breadth-first distances become the edges of a bigger graph. The knapsack row and the bitset row become the states of interval and tree tables. Tries meet the rolling hash, the Fenwick tree meets coordinate compression, and the slope trick meets the heap of bends. Nothing there is new in kind; it is layer 4 stacked two deep.
