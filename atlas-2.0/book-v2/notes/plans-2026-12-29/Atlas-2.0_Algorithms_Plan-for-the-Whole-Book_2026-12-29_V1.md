<!-- V1 · 2026-12-29 13:28 CST -->

# Algorithms: the plan for the whole book

One answer first, then the whole picture: what we started with, what is written, what is left, and the order of everything that is left. Every number comes from a program that reads the registry and the book, so it can be run again at any time and nobody has to count by hand. A problem is **open** when every concept it stands on has a card in the book.

## 1. The answer

> **Have we covered all the concepts of the problems we started with? No.** The map is complete. The book has 9% of the concept cards.

- **The map is complete.** All 3,735 algorithm problems of the LeetCode list are placed on ideas in the registry (4,677 placements). None is left unplaced.
- **The book is not.** Those problems stand on **395 concepts**. The book has a card for **36** of them (9%). The other **359** have none yet.
- **What the 36 cards open today:** 103 of 3,656 problems (3%) have every concept they need written. A further 79 problems cannot be measured yet because 40 ideas they need have no place in the graph (section 6).
- **The Blind 75** stand on 119 concepts: 27 are written and 92 are not. One of the 75 is open today (Reverse Bits). Two cannot be measured yet (Meeting Rooms II and Find Median from Data Stream).
- **What is left is a finite list: 359 cards.** In the order below, 92 cards make every measurable Blind 75 problem solvable from the book (1,804 problems open, 49%), 180 cards open 90% of all problems, and 359 open every one.

## 2. Where we stand

| Part of the whole book | Status | What it holds |
|---|---|---|
| Layer 0: the axioms | **Written** | 24 of 24 concepts. The book adds three axioms of its own (zero, base two, gates). |
| Layer 1: the building blocks | **Partly written** | 12 of 48 concepts have a card (11 cards). 36 are only listed in a table. |
| The maths shelf, M1 to M16 | **Written** | Sixteen maths cards the later cards lean on. |
| Problems 1 to 14 | **Written** | They stand on the axioms alone. |
| Problems 15 to 20 | Planned, paused | Bits and number problems. They come back with Volume 2 (section 9). |
| Layers 2 to 9 | **Planned, nothing written** | 323 concepts. |

The written part is Volume 1, "The Axioms and Layer 1": 495 pages in the latest edition. The table at the end of Layer 1 lists 37 blocks. 36 are concepts that still need a card. The 37th, Reverse bits, is a named problem, not a concept.

| Layer | Concepts the problems stand on | Written | Left |
|---|--:|--:|--:|
| 0 | 24 | 24 | 0 |
| 1 | 48 | 12 | 36 |
| 2 | 68 | 0 | 68 |
| 3 | 80 | 0 | 80 |
| 4 | 87 | 0 | 87 |
| 5 | 54 | 0 | 54 |
| 6 | 19 | 0 | 19 |
| 7 | 6 | 0 | 6 |
| 8 | 6 | 0 | 6 |
| 9 | 3 | 0 | 3 |
| **All** | **395** | **36** | **359** |

A layer is how many steps an idea sits above the axioms. The registry calls it a level.

### The numbers, once

Every number in this file is one of these, and each means only one thing.

| Number | What it counts |
|--:|---|
| 4,129 | problems on the LeetCode list |
| 3,735 | of them are algorithm problems. The other 394 are SQL, JavaScript and shell. |
| 1,103 | ideas in the registry |
| 700 | ideas that algorithm problems stand on, directly or through their parents |
| 396 | of those are concepts. These get cards. |
| 304 | of those are named problems or variants. They are worked examples, not cards. |
| 395 | concepts the 3,656 measurable problems stand on. The 396th waits for the 79 problems that cannot be measured yet. |
| 36 | concepts with a card today |
| 359 | concepts still to get a card |

## 3. What we started with

| Starting set | Problems | Concepts it stands on | Written | Left | Open today |
|---|--:|--:|--:|--:|--:|
| The Blind 75 | 75 | 119 | 27 | 92 | 1 |
| The original Atlas book's contents list (554 problem lines; 321 different LeetCode problems among them) | 321 | 227 | 34 | 193 | 5 |
| Every algorithm problem of the LeetCode list | 3,735 | 395 | 36 | 359 | 103 |

Not counted: 323 SQL, 67 JavaScript and 4 shell problems of the same list. They are not algorithms. The Algorithms 1000 list is covered in section 8.

## 4. The order of everything that is left

Two rules fix the order. **Parents first:** a card never comes before a concept it stands on. **Then the card that opens the most problems:** each step picks the card whose arrival opens the most problems per missing card. One exception, on purpose: the first volume goes to the Blind 75, because they are the problems you started with.

*The chart for this section is in the PDF. The table below gives the same numbers. In the recommended order the Blind 75 come first; in the plain coverage-first order the most problems per card come first. The two meet at about 180 cards.*

| Volume | What it is | New cards | Running total of new cards | Problems open after |
|---|---|--:|--:|--:|
| 1 | **Written.** Axioms, maths shelf, Problems 1 to 14, 12 Layer 1 concepts. | 36 written | 0 | 103 (3%) |
| 2 | The Blind 75 volume. Every concept the Blind 75 stand on, then the 75 problems as short pages. | 92 | 92 | 1,804 (49%) |
| 3 | The next toolkit: prefix sums, custom sorting, binary search on the answer, shortest paths, range trees, knapsack, primes, string matching. | 88 | 180 | 3,292 (90%) |
| 4 | The harder classics: spanning trees, all-pairs paths, meet in the middle, matrix powers, palindromes in linear time. | 52 | 232 | 3,476 (95%) |
| 5 | The long tail: transforms, strongly connected parts, treaps, skip lists, game theory, regex matching. | 127 | 359 | 3,656 (100%) |

Volume 2 has 92 cards because the Blind 75 reach up to Layer 7. The 75 problems themselves are not cards: each is a short page that says what it stands on and what its one new step is.

**Why not the plain coverage-first order?** It opens 50% of the problems after 49 cards, but it leaves a Blind 75 problem (Word Search II) until card 353. **Why not layer by layer?** It is the slowest: 184 cards open 2,292 problems (63%), where the recommended order opens 3,292 problems with 180.

| Finish the layer | Cards so far | Problems open | Recommended order, same number of cards |
|---|--:|--:|--:|
| 1 | 36 | 382 (10%) | 938 (26%) |
| 2 | 104 | 1,207 (33%) | 2,388 (65%) |
| 3 | 184 | 2,292 (63%) | 3,312 (91%) |
| 4 | 271 | 3,163 (87%) | 3,555 (97%) |
| 5 | 325 | 3,481 (95%) | 3,622 (99%) |
| 6 | 344 | 3,582 (98%) | 3,641 (100%) |
| 7 | 350 | 3,619 (99%) | 3,647 (100%) |
| 8 | 356 | 3,653 (100%) | 3,653 (100%) |
| 9 | 359 | 3,656 (100%) | 3,656 (100%) |

## 5. Volume 2, card by card

The 92 cards of Volume 2 in the order they should be written. The number in brackets is the layer. All 359 cards of Volumes 2 to 5 are in the file `Atlas-2.0_Algorithms_Card-Order_*.csv` that comes with this one.

1. scan the row (L1)
2. linked node (L1)
3. recursion (L1)
4. direct-address table (L1)
5. index arithmetic (L1)
6. binary tree (L2)
7. running best (L2)
8. one pass over the row (L2)
9. linked list (L2)
10. grid of boxes (L1)
11. Opposite-end two pointers (L2)
12. state (L2)
13. Fibonacci numbers (L2)
14. memoization (L3)
15. Fibonacci with memo (L4)
16. tabulation (L3)
17. Trie insert and search (L2)
18. graph (L2)
19. adjacency list (L3)
20. DFS recursive (L4)
21. Grid DFS with visited set (L5)
22. choose or skip (L3)
23. Maximum subarray (Kadane) (L3)
24. Coin change (min coins) (L6)
25. Classic binary search (L2)
26. monotone predicate (L1)
27. Lower bound (L3)
28. Frequency counting (L3)
29. swap two boxes (L1)
30. BST insert (L3)
31. backtracking (L2)
32. Longest palindrome by expansion (L2)
33. Connected components (L5)
34. Union-find with path compression (L1)
35. modular arithmetic (L1)
36. hash function (L2)
37. hash table (L3)
38. Anagram check (L4)
39. amortized cost (L1)
40. Fixed-size sliding window (L3)
41. Variable-size sliding window (L4)
42. Design hash set (L4)
43. Fast and slow pointers (L2)
44. Reverse list iteratively (L3)
45. Maximum depth (L3)
46. Inorder traversal (L3)
47. sort the row (L1)
48. intervals overlap (L1)
49. xor cancels itself (L1)
50. current run (L2)
51. Add without plus (L2)
52. Count set bits (Kernighan) (L2)
53. best earlier partner (L3)
54. tortoise and hare (L3)
55. Jump game greedy (L3)
56. Preorder traversal (L3)
57. Nth node from end (L3)
58. Middle node slow-fast (L3)
59. Prefix product excluding self (L3)
60. Counting bits with DP (L4)
61. Two sum with hash map (L4)
62. Serialize and deserialize tree (L4)
63. Build from preorder and inorder (L4)
64. Kth smallest in BST (L4)
65. Validate BST (L4)
66. Longest palindromic substring DP (L5)
67. Cycle detection (undirected) (L5)
68. LIS with binary search (L6)
69. Word search II with trie (L7)
70. queue (L2)
71. Level order traversal (L3)
72. tree numbered level by level (L2)
73. Binary heap (L3)
74. Kth largest via heap (L4)
75. Merge two sorted arrays in place (L2)
76. stack (L2)
77. Balanced parentheses (L3)
78. step-by-step simulation (L2)
79. Spiral matrix traversal (L3)
80. Postorder traversal (L3)
81. Diameter of tree (L4)
82. Interval scheduling sorted by end (L3)
83. Non-overlapping intervals removal (L4)
84. Reverse in place (L3)
85. Rotate image in place (L4)
86. Interval list intersection (L3)
87. Meeting scheduling by sorting (L4)
88. BFS queue template (L4)
89. Kahn's algorithm (L5)
90. divide and conquer (L2)
91. Merge sort (L3)
92. Three-sum sorted scan (L4)

## 6. Three small jobs before Volume 2

1. **Give 40 ideas a place in the graph.** They have no parents yet, and they hold back 79 problems from the count, two of them Blind 75 problems. The biggest is "Monotone stack greedy", which alone holds back 20. This is registry work with the existing tools and it is quick. It may add a few cards to the 359.
2. **Fix 8 ideas that sit on Layer 0 without being axioms.** Their parents were never set, so they look shallower than they are. They make 11 problems look easier than they are, so the true "open today" number can only be a little lower.
3. **Decide, card by card, which cards are only named uses of a bigger idea.** The count of 359 is the registry's own. Some are a specific use of a general card, for example "Fibonacci with memo" under "memoization". Each of those can become a worked example inside its parent's card instead of a card of its own. This can only make the count smaller.

## 7. How big the whole book is

The 11 Layer 1 cards fill 81 pages of the latest edition: about 7 pages a card, with programs in two languages, a picture and a worked example. A compact card is assumed to take 3. These are projections from that average, not measurements.

| Volume | Cards | Pages at full depth | Pages if compact |
|---|--:|--:|--:|
| 2 | 92 | 644 | 276 |
| 3 | 88 | 616 | 264 |
| 4 | 52 | 364 | 156 |
| 5 | 127 | 889 | 381 |
| All four | 359 | 2,513 | 1,077 |

**Default mix:** Volumes 2 and 3 at full depth, Volumes 4 and 5 compact, plus about 150 pages for the 75 Blind problems. That is about 1,947 new pages on top of Volume 1's 495, so about 2,442 pages in five volumes.

## 8. What is left out on purpose

- **323 SQL, 67 JavaScript and 4 shell problems.** Not algorithms. No cards.
- **395 names of the Algorithms 1000 list that no LeetCode problem stands on.** 136 already have a place in the graph and 259 do not. Of the list's 992 names that became ideas, 597 are stood on by some problem. The 395 stay on the shelf: one line each on the map, no card, until the five volumes are done.

## 9. Decisions for you, each with the default I will follow

1. **Order.** Default: the Blind 75 first, then the most problems per card. The alternatives are coverage-first (faster in total, but the Blind 75 would not be finished until card 353) and layer by layer (slowest).
2. **Depth.** Default: Volumes 2 and 3 at full depth, Volumes 4 and 5 compact. Volumes 4 and 5 together open only 10% of the problems.
3. **Problems.** Default: they come back with Volume 2 as the Blind 75 pages, and Problems 15 to 20 open that part (two of the six, Sum of Two Integers and Number of 1 Bits, are Blind 75 problems). Problems stay paused until then.
4. **Beyond LeetCode.** Default: the 395 names stay on the shelf and get no cards.

## 10. What these numbers do not say

- **Open does not mean easy.** A problem is open when its concepts are written. It may still need an insight that no card names.
- **The counts are only as good as the placements.** Of the 4,677 placements, 2,962 are marked high confidence, 1,330 medium and 385 low. A fresh check of the low ones could move a few problems.
- **The page counts are projections** from the Layer 1 cards, as section 7 says.

## 11. Run it again

`python3 -I atlas-2.0/book-v2/tools/plan_coverage.py` run from the top of the repository prints every number above. It reads the registry and the book and changes nothing. With `--csv FILE` it writes the card order.

