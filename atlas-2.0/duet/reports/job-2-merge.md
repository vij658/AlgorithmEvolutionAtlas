# Job 2-merge: Settle the parents where pass A and pass B disagree

Run on 2026-12-15 by a Claude Duet task, on branch `duet-job-2-merge`, made from `atlas-2-0` at `106ad0d`.

**Result:** settled +172 ideas (52 with no parents)

## What changed

- What the code did before round 1 (both passes agreed):

```
in both 172; same parents 145 (84%); different 27; only in the first 0; only in the second 0
  I-A0029 Meeting rooms sweep line: first [I-A0027] second [I-A0027 I-A0111]
  I-A0032 Interval list intersection: first [I-A0030] second [I-A0019]
  I-A0036 Skyline sweep line: first [I-A0029 I-A0861] second [I-A0029 I-A0872]
  I-A0038 Prefix XOR queries: first [I-A0021] second [I-A0021 I-A0803]
  I-A0042 Find missing number by index marking: first [] second [I-A0041]
  I-A0046 Reverse in place: first [] second [I-A0001]
  I-A0063 Upper bound: first [I-A0062] second [I-A0061]
  I-A0071 Binary search on answer (capacity): first [I-A0061] second [I-A0062]
  I-A0078 Find K closest elements: first [I-A0062] second [I-A0062 I-A0001]
  I-A0079 Binary search on real numbers: first [I-A0061] second [I-A0071]
  I-A0084 Merge sort: first [] second [I-A0019]
  I-A0086 Quick sort (Hoare): first [I-A0085] second [I-A0085 I-A0001]
  I-A0097 Bitonic sort: first [] second [I-A0084]
  I-A0098 Pancake sort: first [I-A0046] second [I-A0046 I-A0083]
  I-A0110 Merge K sorted arrays: first [I-A0861] second [I-A0019 I-A0861]
  I-A0113 Sort characters by frequency: first [I-A0643] second [I-A0643 I-A0111]
  I-A0116 Relative sort order: first [I-A0111] second [I-A0090]
  I-A0117 Meeting scheduling by sorting: first [] second [I-A0032]
  I-A0120 Minimum swaps to sort: first [] second [I-A0096]
  I-A0122 Reverse list recursively: first [] second [I-A0121]
  I-A0128 Nth node from end: first [] second [I-A0002]
  I-A0131 Sort list with merge sort: first [I-A0084 I-A0127 I-A0129] second [I-A0084 I-A0127]
  I-A0140 Flatten multilevel list: first [] second [I-A0261]
  I-A0167 Jump game VI with deque: first [I-A0387 I-A0012] second [I-A0012]
  I-A0178 Perfect squares BFS: first [I-A0161] second [I-A0277]
  ... and 2 more in data/proposals/needs-disputed.csv
applied 145 agreed idea(s); 27 disputed idea(s) wait for a decision (next skeleton lists them)
```

- Disputed ideas decided: 172 ideas settled in all, 52 of them with no parents

Ideas with no parents (the foundations this job settled):

- I-A0002 Fast and slow pointers
- I-A0019 Merge two sorted arrays in place
- I-A0020 Dutch national flag partition
- I-A0021 Prefix sum array
- I-A0030 Merge intervals
- I-A0039 Running max/min arrays
- I-A0040 Maximum subarray (Kadane)
- I-A0041 Cyclic sort
- I-A0047 Spiral matrix traversal
- I-A0049 Set matrix zeroes
- I-A0050 Diagonal traversal
- I-A0051 Search sorted 2D matrix staircase
- I-A0052 Game of life in place
- I-A0053 Pascal's triangle rows
- I-A0054 Boyer-Moore majority vote
- I-A0057 Fisher-Yates shuffle array
- I-A0060 Rearrange by alternating sign
- I-A0061 Classic binary search
- I-A0081 Bubble sort
- I-A0082 Insertion sort
- I-A0083 Selection sort
- I-A0085 Quick sort (Lomuto)
- I-A0090 Counting sort
- I-A0092 Bucket sort
- I-A0096 Cycle sort
- I-A0111 Sort by custom comparator
- I-A0114 Wiggle sort
- I-A0115 H-index
- I-A0118 Interval scheduling sorted by end
- I-A0121 Reverse list iteratively
- I-A0129 Merge two sorted lists
- I-A0132 Remove duplicates from sorted list
- I-A0133 Delete node given only the node
- I-A0135 Intersection of two lists
- I-A0136 Add two numbers as lists
- I-A0138 Partition list around value
- I-A0139 Copy list with random pointer
- I-A0141 Balanced parentheses
- I-A0142 Min stack
- I-A0144 Evaluate reverse Polish notation
- I-A0148 Simplify path
- I-A0158 Asteroid collision
- I-A0159 Validate stack sequences
- I-A0161 BFS queue template
- I-A0162 Queue using two stacks
- I-A0163 Stack using two queues
- I-A0164 Circular queue
- I-A0169 Hit counter
- I-A0173 Number of recent calls
- I-A0174 Design snake game
- I-A0175 Deque palindrome checker
- I-A0176 Josephus queue simulation

## Checks

- Paths: every changed path is allowed for job 2-merge
- Gate: 1000 ideas, 1914 links, 2 cards (2 stale), 0 error(s)
- Tests: not run here (the fold-in runs them)

## Look at

- [Everything this branch changed](https://github.com/vij658/AlgorithmEvolutionAtlas/compare/atlas-2-0...duet-job-2-merge)
- [data/ideas.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge/atlas-2.0/data/ideas.csv)
- [data/pipeline.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge/atlas-2.0/data/pipeline.csv)
- [data/proposals/needs-disputed.csv](https://github.com/vij658/AlgorithmEvolutionAtlas/blob/duet-job-2-merge/atlas-2.0/data/proposals/needs-disputed.csv)

## Least sure of

| Item | Chosen | Why unsure |
|---|---|---|
| I-A0079 | B: binary search on answer (I-A0071) | real-valued bisection is usually searching an answer over a continuous range; A's plain classic search would also do |
| I-A0116 | B: counting sort | the usual approach counts values then writes them in the given order; a comparator sort (A) works as well |
| I-A0063 | A: lower bound | upper bound is the mirror variant of lower bound; B's classic search is also a fair parent |
| I-A0071 | B: lower bound | searching the answer is finding the first value where a yes/no test turns true, which is lower bound |
| I-A0042 | B: cyclic sort | marking by index uses values as positions like cyclic sort, but the link is loose |
| I-A0032 | B: merge two sorted arrays | the solution walks two sorted lists with two pointers, closer to a merge than to merging intervals |
| I-A0178 | B: shortest path in unweighted graph | fewest steps is the real concept; same choice for I-A0179 and I-A0180 |
| I-A0167 | A: jump game DP plus monotonic deque | the DP recurrence is needed before the deque speed-up makes sense |
| I-A0131 | A: merge sort, middle node, merge two lists | a linked list needs the list merge, so kept A's third parent |
| I-A0097 | B: merge sort | bitonic sort is a sorting network; merge sort is the closest idea in the atlas |

## Cost

not read here: tell Claude the two numbers from Settings > Usage (before and after)

## Next

tell Claude "job 2-merge done". Read the list of foundation ideas in the report. Then run job 3.
