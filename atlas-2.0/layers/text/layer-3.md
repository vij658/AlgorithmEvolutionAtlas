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
