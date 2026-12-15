---
layer: 3
title: Machines with moving parts
---

## Model card

- Picture: a kitchen during dinner service. The knives and pans from the drawer are still there, but now there are stations: a rail of tickets waiting in order, a pass where plates queue, a board of what is left in the walk-in. Each station is two or three tools set up to hold something while the work moves past it.
- Rule: a block on this layer calls at least one layer-2 block, and nothing above layer 2 except earlier blocks of this layer, always by name.
- Cost: one pass with a structure riding along. A window, a monotonic stack, a running table or a heap is updated at each step, so most blocks cost about n or n log n. Backtracking blocks are the honest exception: they cost what the search space costs, and they say so.
- Breaks when: the answer for a big input is built from the answers for many smaller overlapping inputs in more than one dimension, or when a graph has to be searched with weights and priorities at the same time. Those need whole tables and whole searches as single parts, which is layer 4.
- Unlocks: one thousand one hundred and forty-nine problems, the largest floor of the building, and the classic interview set: sliding windows, prefix sums, monotonic stacks, tree traversals, backtracking, greedy choices with a heap, and the first dynamic programming tables.

## In hand

Everything from [layer 0](#layer-0) and [layer 1](#layer-1): arithmetic, bits, the variable and the numbered box, scanning, sorting as a black box, the direct-address table, the heap and the ordered map, the plain linked node, simple union-find.

Everything from [layer 2](#layer-2): one pass over the row, running best, prefix sums by two prefixes, opposite-end and fast-and-slow pointers, binary search on a test that flips once, the stack and the queue, the binary tree and the graph, the trie, recursion, divide and conquer, state, backtracking, merging two sorted rows and union-find by rank.

Layer 2 could remember one value across a walk, or keep a ready-made structure such as a stack. What it could not do was let the structure move with the walk and answer a question at every step.

## The new move

The new move is to put a layer-2 structure inside a layer-2 walk, so that the structure changes shape as the walk goes and answers a question at every place.

The running total of layer 2 becomes a whole row of running totals, and any stretch costs one subtraction. A stack that keeps only the items still waiting for something bigger answers "what is the next larger value" for every item in one pass. A queue that drops old items from the front counts the hits of the last five minutes. Recursion over a tree, done in three different orders, gives three different answers from one shape. Backtracking with a table of used marks lists every permutation without building one twice.

The wall layer 2 hit was repetition across positions. To know the sum of every window, or the next larger value for every item, layer 2 had to start again at each place. Here the structure carries what the last place learned to the next one, and that is the whole saving.

A second wall falls too: choice. Layer 2 could make one greedy pick. Layer 3 can try a pick, go deeper, and take it back (backtracking), or remember the best answer for each state so it is never worked out twice (memoization and tabulation). Those are the first steps of dynamic programming, and the layers above lean on them hard.

## The blocks

Each block says what it is, what it is built from and the glue that holds the parts together, and, where a history is known, how people came to need it. The code sits in Layer3.java in the order you meet the blocks here.

### I-A0003 Remove duplicates from sorted array

**What it is.** Keep one copy of each value in a sorted row without a second row. Because equal values sit together, a value is new exactly when it differs from the last one kept.

**Built from.** I-A0002 Fast and slow pointers. The fast finger reads every item; the slow finger writes only when the read value differs from the last one written. The kept part grows at the front of the same row.

### I-A0004 Move zeroes to end

**What it is.** Slide every non-zero to the front in its old order and let the zeros collect at the end, in one pass and in place.

**Built from.** I-A0002 Fast and slow pointers. The slow finger marks where the next non-zero goes; the fast finger finds it. When the pass ends, every box past the slow finger is filled with zero.

### I-A0005 Container with most water

**What it is.** Two walls hold as much water as the shorter one allows times the distance between them. Find the best pair without trying every pair.

**Built from.** I-A0001 Opposite-end two pointers. Start with the widest pair. The shorter wall already caps every pair it could still be part of at a narrower width, so it can be dropped: move it inward and keep the running best.

### I-A0008 Fixed-size sliding window

**What it is.** The total of every stretch of exactly k items, each found from the one before in one step.

**Built from.** I-L0025 accumulator, I-L0045 index arithmetic, I-L0033 one pass over the row, I-L0002 subtract. One running total. Each step adds the item that enters and subtracts the item k places back, found by index arithmetic.

**How people came to need it.** Moving averages over a fixed number of days were in use for prices and weather records long before computers; the one-in, one-out update is the same bookkeeping. [label: folklore]

### I-A0021 Prefix sum array

**What it is.** A row of running totals, one per place. The sum of any stretch is then one subtraction instead of a walk.

**Built from.** I-L0033 one pass over the row, I-L0029 range by two prefixes. One pass writes the accumulator into a box at every step. Layer 2's range-by-two-prefixes rule turns two of those boxes into a stretch. The same idea in two directions gives the 2-D table of rectangle sums.

**How people came to need it.** Tables of cumulative sums are as old as account books, and summed-area tables for images were described for computer graphics in 1984. [label: documented] [src: Franklin Crow, Summed-area tables for texture mapping, SIGGRAPH 1984]

### I-A0030 Merge intervals

**What it is.** Join every set of overlapping intervals into one interval.

**Built from.** I-W0036 sort the row, I-W0018 intervals overlap, I-L0033 one pass over the row. Sort by start. Then one pass keeps the last joined interval and stretches its end while the next start falls inside it (touching counts as overlap here).

### I-A0032 Interval list intersection

**What it is.** The overlaps of two sorted lists of separate intervals.

**Built from.** I-A0019 Merge two sorted arrays in place. A finger in each list, moving like a merge. Record the overlap of the two current intervals when there is one, then advance whichever ends first, since it cannot overlap anything later.

### I-A0037 Prefix product excluding self

**What it is.** For every place, the product of all the other items, without dividing.

**Built from.** I-L0033 one pass over the row, I-L0003 multiply, I-L0015 numbered box. Two passes, one from each end. Each box first receives the running product of everything before it (or after it), and only then is its own item multiplied in.

### I-A0039 Running max/min arrays

**What it is.** A row where each box holds the largest (or smallest) item at or before it, and a second row for at or after it.

**Built from.** I-L0042 running best, I-L0015 numbered box, I-L0032 scan the row. The running best of layer 2, but written into a numbered box at every step instead of kept as one value. Many questions of the form "is anything to my left bigger" become one lookup.

### I-A0040 Maximum subarray (Kadane)

**What it is.** The largest sum of any stretch of a row, in one pass.

**Built from.** I-L0042 running best, I-L0025 accumulator. The best sum ending at this place is either this item alone or this item added to the best sum ending just before. An accumulator holds that sum and a running best keeps the largest it has reached.

**How people came to need it.** Jon Bentley tells how Jay Kadane found the one-pass answer within minutes of hearing the problem at a seminar. [label: documented] [src: Jon Bentley, Programming Pearls column, Communications of the ACM, 1984]

### I-A0042 Find missing number by index marking

**What it is.** The numbers from 1 to n that are missing from a row of length n (and, read the other way, the repeated ones).

**Built from.** I-A0041 Cyclic sort. Cyclic sort moves each value into the box of its own number. Afterwards any box that holds the wrong value names a missing number, and the value it holds is a repeat.

### I-A0046 Reverse in place

**What it is.** Reverse a row, or a part of it, in place. Rotating a row by k is three reversals.

**Built from.** I-A0001 Opposite-end two pointers, I-L0046 swap two boxes. Two fingers start at the ends; swap the items under them and move both inward until they meet.

### I-A0047 Spiral matrix traversal

**What it is.** Read a grid ring by ring from the outside in: top row, right column, bottom row, left column, then the next ring.

**Built from.** I-L0044 grid of boxes, I-L0045 index arithmetic, I-L0028 step-by-step simulation. Four limits, top, bottom, left and right. Each walk along one border uses index arithmetic, and after it that border's limit moves one step in. The simulation stops when the limits cross.

### I-A0052 Game of life in place

**What it is.** Advance a grid of live and dead cells by one generation where every cell's next state depends on its eight neighbours, without a second grid.

**Built from.** I-L0044 grid of boxes, I-L0028 step-by-step simulation, I-L0008 bitwise operations. The old state lives in bit 0 of each cell. Counting neighbours reads only bit 0; the next state is written into bit 1. A last pass shifts every cell down one bit.

**How people came to need it.** John Conway's Game of Life reached a wide audience through Martin Gardner's column. [label: documented] [src: Martin Gardner, Mathematical Games, Scientific American, October 1970]

### I-A0054 Boyer-Moore majority vote

**What it is.** Find the value that fills more than half of a row, in one pass with two variables.

**Built from.** I-L0033 one pass over the row, I-L0005 compare. Keep a candidate and a vote count. An equal item adds a vote, a different item cancels one, and at zero votes the next item becomes the candidate. A true majority outlasts every cancellation.

**How people came to need it.** Robert Boyer and J Strother Moore wrote it up as MJRTY in 1981; the paper appeared in print ten years later. [label: documented] [src: Boyer and Moore, MJRTY: A Fast Majority Vote Algorithm, 1991]

### I-A0059 First missing positive

**What it is.** The smallest positive whole number that is not in a row.

**Built from.** I-A0041 Cyclic sort. Cyclic sort puts each value v from 1 to n into box v. The first box that does not hold its own number is the answer; if all do, the answer is n + 1.

### I-A0060 Rearrange by alternating sign

**What it is.** Lay positives and negatives out alternately, keeping each group's order.

**Built from.** I-L0033 one pass over the row, I-L0045 index arithmetic. Two write fingers: one steps through the even places for positives, one through the odd places for negatives. One pass over the row decides where each item goes.

### I-A0062 Lower bound

**What it is.** The first place in a sorted row whose value is at least a target; upper bound is the first place strictly above it.

**Built from.** I-A0061 Classic binary search, I-L0057 monotone predicate. Binary search on the yes-or-no question "is this value at least the target", which flips from no to yes exactly once along a sorted row. The same loop works on any test that flips once.

### I-A0067 Find peak element

**What it is.** Any place whose value is bigger than both neighbours, in about log n looks.

**Built from.** I-A0061 Classic binary search, I-L0022 induction. Compare the middle with its right neighbour. If the right is bigger, the values keep rising there and a peak must lie to the right; otherwise one lies at or left of the middle. An induction on the shrinking range guarantees it.

### I-A0074 Median of two sorted arrays

**What it is.** The median of two sorted rows without merging them.

**Built from.** I-A0061 Classic binary search. Binary search where to cut the shorter row. The cut in the longer row then follows from wanting half of all items on the left. The cut is right when both left parts are no bigger than both right parts.

### I-A0080 Exponential search

**What it is.** Search a sorted row whose length is unknown or huge.

**Built from.** I-A0061 Classic binary search, I-L0038 binary doubling. Double the reach (1, 2, 4, 8 ...) until it passes the target, then run the ordinary halving inside the last doubling. The cost is about twice the log of where the target is, not of the whole row.

**How people came to need it.** Jon Bentley and Andrew Yao studied this unbounded search and its near-optimal variants. [label: documented] [src: Bentley and Yao, An almost optimal algorithm for unbounded searching, Information Processing Letters, 1976]

### I-A0083 Selection sort

**What it is.** Sort by repeatedly taking the smallest item left and swapping it to the front of the unsorted part.

**Built from.** I-L0042 running best, I-L0046 swap two boxes. A running best finds the smallest of the rest; one swap places it. About n squared over two comparisons but at most n swaps, which mattered when writes were costly.

### I-A0084 Merge sort

**What it is.** Sort by cutting the row in half, sorting each half the same way, and merging the halves.

**Built from.** I-A0019 Merge two sorted arrays in place, I-L0055 divide and conquer. Divide and conquer gives the halves; merging two sorted rows from layer 2 joins them. Counting how often the merge takes from the right half first counts inversions for free.

**How people came to need it.** Knuth records that John von Neumann wrote a merge sort program for the EDVAC in 1945. [label: documented] [src: Donald Knuth, The Art of Computer Programming, Vol. 3, section 5.2.4]

### I-A0112 Largest number by concatenation

**What it is.** Join a list of numbers into the largest possible number.

**Built from.** I-A0111 Sort by custom comparator. A custom comparator: a goes before b when a written before b gives a bigger result than b before a. That rule is consistent, so an ordinary sort by it works.

### I-A0118 Interval scheduling sorted by end

**What it is.** Choose the most intervals that do not overlap.

**Built from.** I-W0036 sort the row, I-W0018 intervals overlap, I-L0033 one pass over the row. Sort by end. Walk once, keeping each interval that starts after the last kept end. Keeping the earliest-ending choice never blocks a better one, because it leaves the most room for the rest.

### I-A0120 Minimum swaps to sort

**What it is.** The fewest swaps that sort a row of distinct items.

**Built from.** I-A0096 Cycle sort. Follow where each item must go: the moves form cycles, as in cycle sort. A cycle of c items needs c minus 1 swaps, and no fewer.

### I-A0121 Reverse list iteratively

**What it is.** Turn a linked list around so it runs the other way, in one walk.

**Built from.** I-L0049 linked list, I-L0014 variable. A variable holds the node before. At each node, save the next one, aim this node back at the one before, and step forward.

### I-A0125 Detect cycle (Floyd)

**What it is.** Decide whether a linked list loops, and find the node where the loop begins.

**Built from.** I-A0002 Fast and slow pointers. Fast and slow pointers meet inside the loop. Then one walker from the head and one from the meeting point, both moving one step at a time, meet exactly at the loop's entry, because the distances from each to the entry differ by whole laps.

**How people came to need it.** Knuth attributes the two-speed loop test to Robert Floyd. [label: documented] [src: Donald Knuth, The Art of Computer Programming, Vol. 2, section 3.1, exercise 6]

### I-A0127 Middle node slow-fast

**What it is.** The middle node of a linked list in one pass.

**Built from.** I-A0002 Fast and slow pointers, I-L0049 linked list. The fast walker takes two links for every one the slow walker takes; when the fast one runs out, the slow one stands at the middle (the second middle when the length is even).

### I-A0128 Nth node from end

**What it is.** The node n places from the end of a list, in one pass, and removing it.

**Built from.** I-A0002 Fast and slow pointers, I-L0049 linked list. Send a front finger n nodes ahead, then move both together. When the front runs off the end, the back finger is n from the end.

### I-A0129 Merge two sorted lists

**What it is.** Join two sorted chains into one sorted chain, reusing their nodes.

**Built from.** I-L0049 linked list, I-L0005 compare, I-L0023 order is transitive. Compare the two fronts, hook the smaller onto the result and repeat. Because order is transitive, the joined chain stays sorted. Merge sort on a list is this plus finding the middle.

### I-A0132 Remove duplicates from sorted list

**What it is.** Leave one copy of each value in a sorted linked list.

**Built from.** I-L0049 linked list, I-L0005 compare. Walk the list and unlink every next node equal to the current one; move on only when the next value differs.

### I-A0133 Delete node given only the node

**What it is.** Delete a node from a list when you are handed only that node.

**Built from.** I-L0049 linked list. The node before cannot be reached, so copy the next node's value into this one and unlink the next node instead.

### I-A0136 Add two numbers as lists

**What it is.** Add two numbers stored as linked lists of digits, lowest digit first.

**Built from.** I-L0037 column addition, I-L0049 linked list. Walk both lists at once and run layer 2's column addition: add the column, keep the carry, write the digit into a new node. A carry left at the end makes one more node.

### I-A0138 Partition list around value

**What it is.** Reorder a list so the nodes that pass a test come first, keeping order inside each group.

**Built from.** I-L0049 linked list, I-L0009 branch. Each node branches into one of two chains; at the end the first chain's tail is hooked to the second's head.

### I-A0141 Balanced parentheses

**What it is.** Check that every closing bracket matches the newest unclosed opening bracket of its kind.

**Built from.** I-L0047 stack, I-L0005 compare. Push each opener. A closer is compared with the top of the stack and must cancel it. The text is valid when nothing mismatches and the stack ends empty.

### I-A0142 Min stack

**What it is.** A stack that also reports its smallest item in one step.

**Built from.** I-L0047 stack, I-L0042 running best. Each box remembers, beside its value, the running best from the bottom up to itself. Popping takes that memory away with the box, so the minimum is always correct.

### I-A0144 Evaluate reverse Polish notation

**What it is.** Work out an expression where every operator comes after its two operands, like 3 4 + 2 *.

**Built from.** I-L0047 stack, I-L0032 scan the row. Numbers wait on a stack. An operator pops the two newest, applies itself with the older one first, and pushes the result back.

**How people came to need it.** Charles Hamblin proposed the reversed form of Lukasiewicz's operator-first notation as a way for machines to evaluate expressions with a stack. [label: documented] [src: Charles Hamblin, Translation to and from Polish notation, Computer Journal, 1962]

### I-A0149 Next greater element

**What it is.** For every item, the first later item that beats it (bigger, smaller, or any test), and the same looking backwards.

**Built from.** I-L0047 stack, I-L0059 amortized cost, I-L0032 scan the row, I-L0005 compare. A stack holds the places still waiting for an answer. Because a waiting item is popped the moment something beats it, the stack stays in order. Each place is pushed once and popped once, so the whole pass is linear by the amortized-cost argument of layer 2.

### I-A0162 Queue using two stacks

**What it is.** A first-in, first-out queue built from two last-in, first-out stacks.

**Built from.** I-L0047 stack, I-W0006 queue, I-L0059 amortized cost. New items go on the in-stack. The out-stack is refilled, by pouring the whole in-stack across, only when it runs empty. Each item crosses once, so a take costs a constant on average even though one take may move everything.

### I-A0163 Stack using two queues

**What it is.** A stack built from one queue.

**Built from.** I-W0006 queue, I-L0047 stack. After adding an item, move every older item from the front to the back. The newest now stands at the front and leaves first. Each push costs the queue's length; that is the price of the trick.

### I-A0164 Circular queue

**What it is.** A queue in a fixed row whose ends wrap around, so boxes freed at the front are reused at the back.

**Built from.** I-W0006 queue, I-L0030 modular arithmetic. The front position and the size are kept; the back is the front plus the size, taken modulo the row's length.

**How people came to need it.** Ring buffers sat between fast and slow devices in early operating systems and still do in every keyboard driver and network card. [label: folklore]

### I-A0169 Hit counter

**What it is.** Count the hits of the last few minutes as time moves on.

**Built from.** I-W0006 queue, I-L0005 compare. Times arrive in order, so every hit too old for the window sits at the front of a queue. Drop them there, then the queue's length is the answer.

### I-A0181 Inorder traversal

**What it is.** Visit a binary tree's left part, then the node, then the right part.

**Built from.** I-W0017 recursion, I-L0050 binary tree. Recursion on the tree in that order. In a search tree, smaller keys are on the left, so this order lists the keys sorted, which many checks and conversions lean on.

### I-A0182 Preorder traversal

**What it is.** Visit the node first, then its left part, then its right part.

**Built from.** I-W0017 recursion, I-L0050 binary tree. Recursion with the visit before the calls. The order a tree is written down in this way, with empty marks, is enough to rebuild it, which is why it serves for copying and saving trees.

### I-A0183 Postorder traversal

**What it is.** Visit both children before the node, so each node can combine answers that its children have already worked out.

**Built from.** I-W0017 recursion, I-L0050 binary tree. Recursion with the visit after both calls, returning a value. Height, size, sums, balance checks and the best path through a node are all one postorder with a different combine.

### I-A0184 Level order traversal

**What it is.** Visit a tree level by level from the top.

**Built from.** I-W0006 queue, I-L0050 binary tree. A queue holds one level. Take that level's nodes off together, and put their children on for the next. Grouping by level answers questions about rows of the tree: averages, right side views, zigzags.

### I-A0191 Maximum depth

**What it is.** The number of nodes on the longest path from the root down to a leaf.

**Built from.** I-W0017 recursion, I-L0050 binary tree, I-L0042 running best. A postorder: one more than the deeper child, with a running best choosing the deeper. The shallowest leaf needs a little care, since a node with one child is not a leaf.

### I-A0196 Same tree

**What it is.** Whether two trees have the same shape and the same values.

**Built from.** I-W0017 recursion, I-L0050 binary tree, I-L0005 compare. Recursion on both trees at once. Two empty trees match; otherwise the roots must compare equal and both pairs of children must match. Swapping left and right in one of the calls checks for a mirror.

### I-A0201 BST insert

**What it is.** Find or add a key in a binary search tree.

**Built from.** I-A0061 Classic binary search, I-L0050 binary tree. The tree keeps smaller keys on the left and larger on the right, so each step down is a binary search step that throws away one side.

### I-A0249 Skip list

**What it is.** A sorted linked list with express lanes stacked on top, so a search takes about log n steps on average.

**Built from.** I-A0061 Classic binary search. Each node gets a random height. A search runs along the top lane and drops down a lane whenever the next step would pass the key, the way binary search halves a range.

**How people came to need it.** William Pugh introduced skip lists as a simpler, randomized stand-in for balanced trees. [label: documented] [src: William Pugh, Skip lists: a probabilistic alternative to balanced trees, Communications of the ACM, 1990]

### I-A0252 Segment tree

**What it is.** A tree over a row where each node keeps a summary (a sum, a minimum, a maximum) of its stretch, so a range query or a point change costs about log n.

**Built from.** I-L0055 divide and conquer, I-W0004 tree numbered level by level. Divide and conquer cuts the row in halves; the tree numbered level by level stores node k's halves at 2k and 2k + 1. A range is covered by about two nodes per level.

**How people came to need it.** Trees over intervals were developed in computational geometry in the late 1970s; the array form used in contests is folklore. [label: folklore]

### I-A0260 Quadtree

**What it is.** A tree that stores a square grid by splitting it into quarters until each piece is all one value.

**Built from.** I-L0055 divide and conquer, I-L0044 grid of boxes, I-L0048 linked node. Divide and conquer on a grid of boxes. A square whose cells agree becomes one leaf; otherwise it is a node with four linked children.

**How people came to need it.** Raphael Finkel and Jon Bentley described quad trees for searching points by two keys. [label: documented] [src: Finkel and Bentley, Quad trees: a data structure for retrieval on composite keys, Acta Informatica, 1974]

### I-A0283 Bellman-Ford

**What it is.** Shortest distances from one start when some edges may be negative, and a check for a negative loop.

**Built from.** I-L0052 graph, I-L0042 running best, I-L0011 repeat. Repeat n minus 1 rounds: every edge may lower the distance of its end through its start, and a running best keeps the lower. If one more round still lowers something, a negative cycle is reachable. Limiting the rounds limits how many edges a path may use.

**How people came to need it.** Richard Bellman published the method for routing, and Lester Ford described the same relaxation for network flows. [label: documented] [src: Richard Bellman, On a routing problem, Quarterly of Applied Mathematics, 1958]

### I-A0323 Kruskal MST

**What it is.** The cheapest set of edges that joins every node of a weighted graph.

**Built from.** I-A0321 Union-find with path compression, I-A0111 Sort by custom comparator. Sort the edges by weight with a custom comparator and take them from the cheapest up. Union-find with path compression says whether an edge's ends are already joined; if not, keep the edge.

**How people came to need it.** Joseph Kruskal published it as a short note on the shortest spanning subtree and the travelling salesman problem. [label: documented] [src: Joseph Kruskal, Proceedings of the American Mathematical Society, 1956]

### I-A0338 Union-find with rollback

**What it is.** Union-find that can undo its most recent unions.

**Built from.** I-A0322 Union by rank. Union by rank without path compression keeps every change small and local. Each union is recorded on a stack, so popping the stack reverses it exactly. Offline problems that add and remove edges use it.

### I-A0364 Clique finding

**What it is.** Find small groups of nodes where every pair is joined, triangles above all.

**Built from.** I-A0561 Subsets. For triangles, each edge checks whether its two ends share a neighbour. For a given set of nodes, every pair is checked, as in the subsets block.

### I-A0482 Subset enumeration 3^n

**What it is.** Visit every submask of a mask, and over all masks of n bits, every (mask, submask) pair in about 3 to the n steps.

**Built from.** I-A0809 Subsets via bitmask. Built on subsets by bitmask. Step sub to (sub minus 1) AND mask: subtracting one clears the lowest set bit and sets the ones below it, and the AND keeps only bits the mask allows.

### I-A0562 Subsets with duplicates

**What it is.** Every distinct subset of a list that holds repeats.

**Built from.** I-A0561 Subsets, I-W0036 sort the row. Sort the list first, so equal items sit together. Then, at one depth of the subsets recursion, skip an item equal to the one just tried there.

### I-A0563 Permutations

**What it is.** Every ordering of a list of items.

**Built from.** I-W0027 backtracking, I-L0043 direct-address table. Backtracking fills one place at a time. A table of used marks says which items are still free; an item is marked before going deeper and cleared on return. Sorting and skipping equal free items gives the distinct orderings.

### I-A0565 Combinations

**What it is.** Every way to choose k of n items, each set listed once.

**Built from.** I-W0027 backtracking, I-L0005 compare. Backtracking that chooses items in increasing order: after choosing an item, the next comes only from those after it. Compare decides the order, so the same set is never built twice.

### I-A0566 Combination sum

**What it is.** Every way to reach a target sum from a list of candidates, with or without reuse.

**Built from.** I-W0027 backtracking, I-L0025 accumulator. Backtracking where an accumulator holds what is left of the target. Each step chooses a candidate at or after the last one used and subtracts it; a remainder below zero sends the search back.

### I-A0569 Letter combinations of phone number

**What it is.** Every word that a string of phone digits can spell.

**Built from.** I-W0027 backtracking, I-L0043 direct-address table. A direct-address table from digit to letters gives the choices at each depth; backtracking adds one letter per digit and removes it on the way back.

### I-A0570 Generate parentheses

**What it is.** Every well-formed string of n pairs of brackets.

**Built from.** I-W0027 backtracking, I-W0022 bracket depth counter. Backtracking with the bracket depth counter from layer 2: an opener may be added while fewer than n are used, a closer while the depth is above zero. No invalid string is ever started.

### I-A0578 Additive number

**What it is.** Whether a digit string splits into numbers where each is the sum of the two before it.

**Built from.** I-W0027 backtracking, I-L0037 column addition. Backtracking over the first two numbers' lengths; after that the rest is forced. Each next part must equal the column sum of the two before, so long numbers are compared as text.

### I-A0579 Splitting a string into values

**What it is.** Split a digit string into numbers that follow a rule from one to the next, such as falling by one.

**Built from.** I-W0027 backtracking, I-L0018 positional notation. Backtracking over the length of the next number. Positional notation reads its value; the search goes on only when the rule holds with the number before.

### I-A0581 N-Queens

**What it is.** Place n queens on an n by n board so that none attacks another.

**Built from.** I-W0027 backtracking, I-L0043 direct-address table. Backtracking with one queen per row. Three direct-address tables, for columns and the two diagonals (row plus column, row minus column), say at once whether a square is safe.

**How people came to need it.** The eight-queens puzzle was posed by the chess composer Max Bezzel and soon studied by Gauss and others. [label: documented] [src: Max Bezzel, Berliner Schachzeitung, 1848]

### I-A0582 Sudoku solver

**What it is.** Fill a Sudoku grid.

**Built from.** I-W0027 backtracking, I-L0043 direct-address table. Backtracking over the empty cells. Tables of used digits per row, column and box say which digits fit; a dead end undoes the last choice.

**How people came to need it.** Number-placement puzzles of this kind spread through puzzle magazines in the late twentieth century; backtracking is how most programs solve them. [label: folklore]

### I-A0585 Knight's tour

**What it is.** Move a knight so that it visits every square of a board once.

**Built from.** I-W0027 backtracking, I-L0045 index arithmetic. Backtracking over the eight knight moves, found by index arithmetic. Trying first the square with the fewest onward moves almost never needs to back up.

**How people came to need it.** H. C. von Warnsdorf gave the fewest-onward-moves rule for the knight's tour. [label: documented] [src: H. C. von Warnsdorf, Des Rosselsprunges einfachste und allgemeinste Losung, 1823]

### I-A0587 Hamiltonian path backtracking

**What it is.** A path that visits every node of a graph exactly once, if there is one.

**Built from.** I-W0027 backtracking, I-L0052 graph. Backtracking on the graph: extend the path to an unused neighbour, mark it, and back up when stuck. It is exponential, and nothing much faster is known in general.

**How people came to need it.** William Rowan Hamilton sold a puzzle, the Icosian game, that asks for such a round trip on the corners of a dodecahedron. [label: documented] [src: W. R. Hamilton, the Icosian game, 1857]

### I-A0594 Android unlock patterns

**What it is.** Count the unlock patterns of a given length range on a 3 by 3 keypad.

**Built from.** I-W0027 backtracking, I-L0043 direct-address table. Backtracking over keys with a direct-address table of the key that lies between two others. A move may jump over a key only when that middle key is already used. Symmetry lets one corner and one edge stand for four each.

### I-A0608 Jump game greedy

**What it is.** Whether the end of a row can be reached when each place says how far you may jump, and the fewest jumps.

**Built from.** I-L0042 running best, I-L0033 one pass over the row. One pass with a running best of the farthest reachable place. A place beyond it can never be stood on. For the fewest jumps, count a jump each time the walk passes the end of the current reach.

### I-A0609 Candy distribution

**What it is.** Give each child at least one candy and more than any neighbour with a lower rating, with the fewest candies.

**Built from.** I-L0033 one pass over the row, I-L0005 compare, I-L0001 add. Two passes. Left to right, a child rated above the left neighbour gets one more than that neighbour; right to left, the same against the right neighbour. Each child keeps the larger of the two counts and the total adds them.

### I-A0610 Assign cookies

**What it is.** Satisfy as many children as possible, each needing a cookie of at least some size.

**Built from.** I-W0036 sort the row, I-A0001 Opposite-end two pointers. Sort both rows, then walk them with a finger in each: give the smallest cookie that is big enough to the least greedy child still waiting.

### I-A0617 Fractional knapsack

**What it is.** Fill a bag of limited weight with the most value when items may be cut.

**Built from.** I-A0111 Sort by custom comparator, I-L0007 floating-point number. A custom comparator orders items by value per unit of weight. Take whole items from the best down while they fit, then a fraction of the next one, in floating point.

**How people came to need it.** George Dantzig studied the knapsack problem and noted that ordering by value per unit gives the best answer when items can be split. [label: documented] [src: George Dantzig, Discrete-variable extremum problems, Operations Research, 1957]

### I-A0627 Greedy coin change

**What it is.** Pay an amount with the fewest coins by always taking the largest coin that fits.

**Built from.** I-W0036 sort the row, I-L0004 divide with remainder, I-L0042 running best. Sort the coins, then divide with remainder at each one. It is right for coin systems like 1, 5, 10 and 25, and wrong for some others (1, 3 and 4 make 6 with three coins greedily, two by hand), which is why dynamic programming exists.

### I-A0636 Greedy graph coloring

**What it is.** Colour a graph's nodes so that joined nodes differ, quickly if not with the fewest colours.

**Built from.** I-L0052 graph, I-L0043 direct-address table, I-L0033 one pass over the row. Visit the nodes in turn; a direct-address table marks the colours of already-coloured neighbours, and the node takes the smallest free one. It never needs more than the largest degree plus one.

### I-A0637 Minimum refueling stops

**What it is.** The fewest stops to refuel on the way to a target.

**Built from.** I-W0037 priority queue, I-L0033 one pass over the row. Drive past stations, putting each one's fuel into a priority queue. Only when the tank cannot reach the next point, take the largest fuel passed so far and count a stop. Deciding late, with all choices in hand, is what makes the greedy safe.

### I-A0639 Patching array

**What it is.** The fewest numbers to add to a sorted row so that every total from 1 to n can be made.

**Built from.** I-W0036 sort the row, I-L0042 running best, I-L0001 add. Keep the smallest total that cannot yet be made. A next value no larger than it extends the reach by its own size; otherwise add that missing total itself, which doubles the reach.

### I-A0643 Frequency counting

**What it is.** How often each item occurs.

**Built from.** I-L0043 direct-address table, I-L0033 one pass over the row. One pass adds one to the box keyed by the item: a direct-address table for small keys such as letters, a map for anything else. Most counting questions start here.

### I-A0646 Isomorphic strings

**What it is.** Whether two texts follow the same pattern, letter for letter.

**Built from.** I-L0043 direct-address table, I-L0033 one pass over the row. One pass with a map in each direction. A letter that would need a second partner, either way, breaks the pattern.

### I-A0654 hash table

**What it is.** Store key-value pairs so a lookup takes about one step on average.

**Built from.** I-L0043 direct-address table, I-L0054 hash function, I-L0049 linked list, I-L0021 pigeonhole. A hash function turns a key into a box number in a direct-address table. Two keys must sometimes share a box (the pigeonhole principle), so each box keeps a short linked chain. When the chains grow long, the table doubles and every key is placed again.

**How people came to need it.** Knuth credits Hans Peter Luhn at IBM with the idea of hashing with chained buckets in an internal memo of 1953. [label: documented] [src: Donald Knuth, The Art of Computer Programming, Vol. 3, section 6.4]

### I-A0692 Manacher's algorithm

**What it is.** The longest palindrome in a text, around every centre, in linear time.

**Built from.** I-A0716 Longest palindrome by expansion, I-L0042 running best, I-L0045 index arithmetic. On the text with a gap mark between letters, expansion finds each centre's radius. Inside the rightmost palindrome found so far, a centre starts from its mirror's radius, so no letter is compared twice; index arithmetic gives the mirror.

**How people came to need it.** Glenn Manacher published a linear-time method for palindromes at the start of a text, and it was soon adapted to all centres. [label: documented] [src: Glenn Manacher, A new linear-time on-line algorithm for finding the smallest initial palindrome of a string, Journal of the ACM, 1975]

### I-A0702 Valid palindrome

**What it is.** Whether a text reads the same both ways, counting only letters and digits and ignoring case.

**Built from.** I-A0001 Opposite-end two pointers, I-L0017 character code, I-L0005 compare. Opposite-end fingers move inward, skipping characters whose code is not a letter or digit, and compare lowercased codes.

### I-A0706 String compression

**What it is.** Shorten a text by writing each run of one letter as the letter and its count.

**Built from.** I-W0015 current run, I-L0032 scan the row. Scan run by run with the current-run counter; a run longer than one adds its length after the letter.

**How people came to need it.** Run-length encoding was used for fax and early image formats, where long runs of white were common. [label: folklore]

### I-A0709 Roman to integer

**What it is.** Read a Roman numeral, and write one.

**Built from.** I-L0033 one pass over the row, I-L0043 direct-address table, I-L0005 compare. A direct-address table gives each symbol's value. One pass adds each value, but subtracts it when a larger symbol follows. Writing goes the other way, taking the largest value that fits from a table that includes the subtractive pairs.

### I-A0711 Add binary strings

**What it is.** Add two numbers written as strings of 0 and 1.

**Built from.** I-L0037 column addition. Layer 2's column addition with base two: each column sum is 0 to 3 and the carry is 0 or 1.

### I-A0712 Multiply strings

**What it is.** Multiply two long numbers given as digit strings.

**Built from.** I-L0037 column addition, I-L0003 multiply, I-L0019 distributive law, I-L0018 positional notation. Each pair of digits makes one partial product, placed by its position (the distributive law). The partials are added into a row of columns, then one carry pass turns the columns into digits.

### I-A0718 Rotate string check

**What it is.** Whether one text is a rotation of another of the same length.

**Built from.** I-A0681 Naive string match, I-L0045 index arithmetic. Every rotation of s sits inside s written twice in a row, so the check is a naive string match in the doubled text, with index arithmetic for the wrap.

### I-A0722 Trie with counts

**What it is.** A trie that also counts how many words pass through each node and how many end there.

**Built from.** I-A0721 Trie insert and search, I-L0025 accumulator. The trie of layer 2 with two accumulators per node, raised on insert and lowered on erase. Counting words with a prefix is then one walk.

### I-A0723 Word dictionary with wildcard

**What it is.** A word store whose search pattern may hold a dot that matches any letter.

**Built from.** I-A0721 Trie insert and search, I-W0017 recursion. Walk the trie; a letter follows one edge, and a dot tries every child by recursion.

### I-A0724 Autocomplete system

**What it is.** Suggest the best few words that start with what has been typed.

**Built from.** I-A0721 Trie insert and search, I-W0036 sort the row. Walk the trie along the typed prefix, gather the words below that node, sort them by the ranking rule and keep the first few.

### I-A0725 Maximum XOR with trie

**What it is.** The largest XOR of two numbers from a list.

**Built from.** I-A0721 Trie insert and search, I-L0008 bitwise operations, I-L0042 running best. Each number goes into a trie as a path of 31 bits, highest first. For each number, walk down taking the opposite bit whenever that child exists, and keep a running best.

### I-A0743 LCM

**What it is.** The smallest number that both a and b divide.

**Built from.** I-A0741 Euclid's GCD, I-L0003 multiply, I-L0004 divide with remainder. a times b counts their shared factors twice, so divide once by the gcd from Euclid. Dividing before multiplying keeps the numbers small.

### I-A0744 Sieve of Eratosthenes

**What it is.** Every prime up to n.

**Built from.** I-L0041 prime number, I-L0015 numbered box, I-L0011 repeat. A numbered box per number. For each prime, cross out its multiples from its square up; what is never crossed out is prime. The repeat stops at the square root of n.

**How people came to need it.** The method is credited to Eratosthenes and described in an ancient arithmetic handbook. [label: documented] [src: Nicomachus of Gerasa, Introduction to Arithmetic, Book I]

### I-A0747 Prime factorization by trial

**What it is.** Split a number into its prime factors.

**Built from.** I-L0041 prime number, I-L0004 divide with remainder, I-L0011 repeat. Try divisors from 2 up to the square root, dividing each out while it still divides; whatever is left above one is a last prime.

### I-A0754 Modular exponentiation

**What it is.** Raise a number to a large power modulo m in about log of the power steps.

**Built from.** I-A0753 Fast exponentiation, I-L0004 divide with remainder. Fast exponentiation from layer 2: square and multiply by the binary digits of the power, taking the remainder after every product so nothing overflows.

**How people came to need it.** Knuth traces the square-and-multiply idea back to an Indian text on prosody from before 200 BC. [label: documented] [src: Donald Knuth, The Art of Computer Programming, Vol. 2, section 4.6.3]

### I-A0783 Fast Fourier transform

**What it is.** Multiply two polynomials of length n in about n log n steps.

**Built from.** I-L0055 divide and conquer, I-L0007 floating-point number, I-L0019 distributive law. Divide and conquer on even and odd coefficients evaluates a polynomial at the complex roots of unity in floating point. Multiply the values point by point, then run the same transform backwards. The distributive law is why values multiply where coefficients convolve.

**How people came to need it.** James Cooley and John Tukey published the fast transform; Gauss had used the same splitting in unpublished work on orbits. [label: documented] [src: Cooley and Tukey, An algorithm for the machine calculation of complex Fourier series, Mathematics of Computation, 1965]

### I-A0787 Matrix exponentiation

**What it is.** The n-th term of a linear recurrence, such as Fibonacci, in about log n work.

**Built from.** I-A0753 Fast exponentiation, I-L0003 multiply, I-L0001 add. Write one step of the rule as a square table: multiplying two tables (sums of products) chains two steps. Fast exponentiation raises the table to the power needed and applies it to the starting values.

### I-A0791 Andrew monotone chain

**What it is.** The smallest fence around a set of points.

**Built from.** I-W0036 sort the row, I-L0047 stack, I-L0003 multiply, I-L0002 subtract. Sort the points, then build the lower and the upper edge with a stack. A cross product (a multiply and a subtract) tells the turn of the last two points and the new one; pop while it turns the wrong way.

**How people came to need it.** A. M. Andrew published this two-chain version of the Graham scan. [label: documented] [src: A. M. Andrew, Another efficient algorithm for convex hulls in two dimensions, Information Processing Letters, 1979]

### I-A0794 Closest pair of points

**What it is.** The two closest points in the plane, in n log n.

**Built from.** I-L0055 divide and conquer, I-W0036 sort the row. Sort by x and split in halves (divide and conquer). After solving both halves, only points in a narrow middle strip can do better, and sorted by y each needs comparing with a few neighbours only.

**How people came to need it.** Michael Shamos and Dan Hoey gave the divide-and-conquer method among their closest-point problems. [label: documented] [src: Shamos and Hoey, Closest-point problems, Symposium on Foundations of Computer Science, 1975]

### I-A0803 Single number via XOR

**What it is.** The one value without a partner in a row where every other value appears twice.

**Built from.** I-L0058 xor cancels itself, I-L0033 one pass over the row. One pass XORs every item together; equal pairs cancel to zero and the single one is left.

### I-A0806 Missing number via XOR

**What it is.** The one number missing from 0 to n.

**Built from.** I-L0058 xor cancels itself, I-L0033 one pass over the row. One pass XORs every index and every value together. Each present number cancels with its own index, and the missing one is what remains.

### I-A0817 Parity of number

**What it is.** Whether a number has an odd count of 1 bits.

**Built from.** I-A0801 Count set bits (Kernighan), I-L0026 even or odd. Count the set bits with Kernighan's trick and ask whether the count is odd. The parity of an XOR is the sum of the two parities, which makes it a cheap error check.

### I-A0858 Smallest range from K lists

**What it is.** The narrowest range that holds at least one number from each of several sorted lists.

**Built from.** I-W0037 priority queue, I-L0042 running best. Keep one number from each list in a smallest-first priority queue, and the largest of them in a running best. The range runs from the queue's top to that largest; then step the top's list forward and repeat until a list runs out.

### I-A0859 Furthest building reachable

**What it is.** How far you can climb a row of buildings with some bricks and some ladders.

**Built from.** I-W0037 priority queue, I-L0033 one pass over the row. Walk the climbs in order, putting each into a priority queue of the climbs that ladders cover. When there are more than ladders, the smallest of them is paid for with bricks instead. When bricks run out, stop.

### I-A0861 Binary heap

**What it is.** A complete binary tree kept in a row, where every parent is no larger than its children, so the smallest is always at the top.

**Built from.** I-W0004 tree numbered level by level, I-L0005 compare, I-L0046 swap two boxes. The tree numbered level by level puts node k's children at 2k and 2k + 1. After an add at the bottom or a remove at the top, swap along one path, comparing with the parent or the smaller child, until order holds.

**How people came to need it.** J. W. J. Williams introduced the heap as part of heapsort. [label: documented] [src: J. W. J. Williams, Algorithm 232: Heapsort, Communications of the ACM, 1964]

### I-A0888 Mo's algorithm

**What it is.** Answer many range questions offline, such as how many distinct values lie in each range, by choosing a good order.

**Built from.** I-A0887 Sqrt decomposition, I-A0111 Sort by custom comparator. Square-root decomposition cuts the row into blocks. A custom comparator sorts the queries by the block of their left end, then by right end. Moving the two ends one step at a time with add and remove updates then costs about n times the square root of n in total.

**How people came to need it.** The ordering trick is widely taught in competitive programming under the name Mo's algorithm. [label: folklore]

### I-A0912 Gap buffer editor

**What it is.** An editor's text, so that typing, deleting and moving the cursor are each one step.

**Built from.** I-L0047 stack. Text left of the cursor on one stack, text right of it on another. Moving the cursor pops from one and pushes on the other.

**How people came to need it.** Text editors such as Emacs keep their buffers this way, with a gap at the cursor. [label: folklore]

### I-A0923 Dining philosophers

**What it is.** Let philosophers around a table share forks without everyone getting stuck.

**Built from.** I-A0926 Semaphore rate control, I-L0045 index arithmetic. Each fork is a one-slot lock (a semaphore). If all reach for the left fork first, they can wait in a circle forever; the last philosopher reaches for the forks in the other order (index arithmetic says which), so no circle can form.

**How people came to need it.** Edsger Dijkstra set the problem as an exercise in his notes on sequential processes. [label: documented] [src: Edsger Dijkstra, Hierarchical ordering of sequential processes, EWD 310, 1971]

### I-A0924 Bounded blocking queue

**What it is.** A queue of fixed size shared by threads that put and take.

**Built from.** I-W0006 queue, I-A0926 Semaphore rate control. A queue guarded by two slot counts: free places for putters, filled places for takers. A putter waits for a free place and leaves a filled one; a taker does the opposite.

### I-A0978 Collatz sequence

**What it is.** Halve an even number, or triple an odd one and add one, and count the steps until reaching one.

**Built from.** I-L0026 even or odd, I-L0028 step-by-step simulation. A step-by-step simulation whose step is chosen by even or odd. Nobody has proved that every start reaches one.

**How people came to need it.** The question is usually credited to Lothar Collatz in the 1930s and is still open. [label: folklore]

### I-L0051 tortoise and hare

**What it is.** Decide whether a walk that applies the same step again and again falls into a loop.

**Built from.** I-L0049 linked list, I-L0021 pigeonhole. One walker steps once, the other twice. On a linked list or on any step function, the gap grows by one each round, so on a loop the faster walker must land on the slower one, by the pigeonhole principle.

**How people came to need it.** Knuth attributes the two-speed method to Robert Floyd. [label: documented] [src: Donald Knuth, The Art of Computer Programming, Vol. 2, section 3.1, exercise 6]

### I-L0053 memoization

**What it is.** Save each answer under its inputs, so a question asked twice is read from a box instead of solved twice.

**Built from.** I-W0017 recursion, I-L0061 state, I-L0043 direct-address table. Recursion on a state, plus a table keyed by that state: a direct-address table for small states, a map otherwise. A second visit reads the saved answer.

**How people came to need it.** Donald Michie coined the word memo function for a function that remembers its results. [label: documented] [src: Donald Michie, Memo functions and machine learning, Nature, 1968]

### I-L0056 tabulation

**What it is.** Solve a problem by filling a table of answers to its smaller versions, in an order where each box's inputs are already filled.

**Built from.** I-L0015 numbered box, I-L0023 order is transitive, I-L0011 repeat, I-L0061 state. A numbered box per state, filled by a repeat in an order that respects which states depend on which (order is transitive). It is memoization turned inside out, without recursion.

**How people came to need it.** Richard Bellman named and developed dynamic programming for multistage decisions. [label: documented] [src: Richard Bellman, Dynamic Programming, Princeton University Press, 1957]

### I-L0060 deque

**What it is.** A row that can be added to and taken from at both ends.

**Built from.** I-W0006 queue, I-L0047 stack. A ring with a front and a size: it works as a queue and a stack at once. Sliding-window maximums keep a deque in which items leave the front when they expire and the back when they stop mattering.

### I-L0062 choose or skip

**What it is.** Decide the items one at a time, taking this one or skipping it; the best from here is the better of the two smaller states that follow.

**Built from.** I-L0061 state, I-L0009 branch, I-L0042 running best. A state (which item, how much room), a branch between the two choices, and a running best between their answers. Here it is the 0/1 knapsack on small room.

### I-W0007 adjacency list

**What it is.** A graph kept as a row of rows: box v holds the nodes joined to v, with weights when the edges have them.

**Built from.** I-L0052 graph, I-L0044 grid of boxes. The graph of layer 2 stored in a grid of boxes whose rows have different lengths. A node's neighbours are one lookup, and the whole graph takes space for its nodes plus its edges.

### I-W0020 Bezout's identity

**What it is.** Whole numbers x and y with a times x plus b times y equal to the gcd of a and b; from them, the inverse of a modulo m.

**Built from.** I-A0741 Euclid's GCD, I-L0003 multiply, I-L0001 add. Run Euclid's steps backwards. Each remainder, and finally the gcd, is written as a sum of multiples of a and b, using only multiply and add.

**How people came to need it.** Bachet de Meziriac gave the method for whole numbers; Etienne Bezout later proved the version for polynomials that carries his name. [label: documented] [src: Claude-Gaspard Bachet de Meziriac, Problemes plaisans et delectables, 1624]

### I-W0023 cancel neighbours on a stack

**What it is.** Remove neighbouring pairs that cancel, again and again, in one scan.

**Built from.** I-L0047 stack, I-L0032 scan the row, I-L0005 compare. Each new item meets the top of a stack. If the two cancel, pop, which brings the earlier neighbour back to the top to meet the next item. Otherwise push.

### I-W0028 doubly linked list

**What it is.** A linked list whose nodes point both forward and back.

**Built from.** I-L0049 linked list, I-L0016 reference. Each node keeps a second reference, to the node before it. A node can then unlink itself in one step, and sentinel nodes at both ends remove every special case. An LRU cache is this list plus a map.

### I-W0029 best earlier partner

**What it is.** The best pair score in one pass, when the score splits into a part from the earlier item and a part from the later one.

**Built from.** I-L0042 running best, I-L0020 regroup and reorder. Regroup the score into an earlier part plus a later part. Each later item meets the running best of the earlier part seen so far, so no pair needs to be tried.

### I-W0033 subsequence check

**What it is.** Whether a short text appears inside a long one in order, with gaps allowed.

**Built from.** I-A0002 Fast and slow pointers, I-L0005 compare. Fast and slow fingers: the fast one walks the long text, and the slow one on the short text moves only when the letters compare equal.

### I-W0041 Smallest enclosing circle

**What it is.** The smallest circle that covers a set of points.

**Built from.** I-L0028 step-by-step simulation, I-L0005 compare, I-L0003 multiply. Add the points one at a time in random order. A point outside the current circle must lie on the new circle, so the circle is rebuilt through it and the points before, comparing distances with a multiply. The expected work is linear.

**How people came to need it.** Emo Welzl gave the randomized incremental method for smallest enclosing disks. [label: documented] [src: Emo Welzl, Smallest enclosing disks (balls and ellipsoids), 1991]

## The problems

One thousand one hundred and forty-nine problems stand on this layer: 839 with code, and 310 kept as number and title. Those are premium problems, or recent ones that this book cannot recall reliably enough to state; the recent ones are listed in layers/title-only.csv.

The anchors show each block alone. Remove Duplicates from Sorted Array is the slow finger that writes only new values. Maximum Subarray is Kadane's choice. Valid Parentheses is the stack of openers. Binary Tree Inorder Traversal is its block with a list attached.

The constraint problems add one rule. The window keeps a count of what is inside it and must never hold a repeat. The monotonic stack must also count how far each item reaches. The tabulation fills a box per state but some states are forbidden.

The structure and combo problems are where this layer becomes a real toolkit. A great many of them read the same way: sort, then walk once with a window or a heap; or build prefix sums, then search them with lower bound; or fill a table whose boxes are themselves answers from a smaller table. The code for each problem calls its blocks by name, so a reader can follow a solution back down to the axioms.

Some placements did not fit the code, and the code says so with a doubt line instead of a forced call. They gather around a few patterns. A block's single-purpose helper (kruskal returns only a total, xorRank only a rank) is too narrow for the problem, which then rebuilds the same idea inline. Tabulation is placed where the table has two or three columns of state, not one. Frequency counting is placed where the counts grow one item at a time and are never recounted. The report for each session lists every one of them for the lead.

## Where it leads

Layer 3 can carry a structure along a walk: a window, a stack, a queue, a heap, a table of answers keyed by one number. What it cannot do is treat a whole search or a whole table as one part of something bigger.

Ask for the shortest route through a road map where every road has a length. A queue walk finds the fewest roads; a heap walk that always grows the nearest unfinished town finds the shortest length. That is Dijkstra's algorithm, a graph search with a priority queue inside it, and it lives on layer 4.

Ask for the longest common subsequence of two texts, or the cheapest way to cut a rod, and the table needs two indexes and an order of filling that respects both. Ask for every word from a dictionary on a letter board, and backtracking runs inside a trie. Each of those puts a layer-3 machine inside another, and that is the next floor.
