---
stop: segment-tree
title: Segment tree
class: SegmentTree
builds_on: recursion tree-numbered-level-by-level
ideas: I-A0252 I-A0255
borrows:
status: draft
date: 2026-12-15
---

## The scene

The charity shop's till has 100,000 sales for the year, each between 50p and £50. Through the day the manager sends 20,000 requests, half of them asking for the total of all sales between two sale numbers, and half correcting one sale after a refund or a mistyped price. The auditor has a different question: how many of the first r sales were £5 or less, for any r she names, as the year looked at that point. And the stock room has its own puzzle: crates of fruit, each to be put in the leftmost basket on the shelf big enough to hold it.


## In hand

From Recursion: answer a question about a stretch by answering it for the two halves and joining the answers. From Tree numbered level by level: the bracket numbered from 1 at the top, where match k is fed by matches 2k and 2k + 1 and feeds match k / 2, so a whole tree lives in one row with no references at all.


## First try

There are two obvious ways. Add up the range every time it is asked for, which makes a correction free. Or keep running totals from the start of the year, so that any range is one subtraction, and rebuild the totals from the changed sale onward after a correction.


## The wall

Each way is cheap for one kind of request and ruinous for the other. Adding up the ranges costs 329,969,447 additions over the day, because an average range covers a third of the year. Running totals answer every question in one step but rebuild about half the year after each correction: 504,412,395 steps. With questions and corrections mixed, neither way can win.


## The turn

Keep sums for stretches of every size at once. Number a tree level by level, as in the bracket: the leaves are the sales, and every node above holds the sum of the sales under it, made from its two feeders. A correction changes one leaf and the sums on its path to the top, about 17 nodes for 100,000 sales. A question walks down from the top: a node wholly inside the range gives its sum at once, a node wholly outside gives nothing, and only nodes cut by an end of the range look at their feeders, so at most about four nodes per level are touched. Keeping the largest instead of the sum finds the leftmost basket big enough for a crate by walking down: go left whenever the left half holds a big enough basket. And copying only the nodes on a changed path, instead of overwriting them, keeps every past version of the tree alive for the auditor.


## The tool

```java
public class SegmentTree {
    public static long steps;                            // numbers added or nodes touched

    // The year's sales, in pence: most small, some large.
    public static int[] sales(int n, long seed) {
        int[] s = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            s[i] = 50 + (int) ((x >>> 33) % 4_951);
        }
        return s;
    }

    // The manager's questions and corrections: kind 0 asks the total of sales lo..hi, kind 1 sets sale lo to hi.
    public static int[][] requests(int n, int count, long seed) {
        int[][] r = new int[count][];
        long x = seed;
        for (int i = 0; i < count; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int kind = (int) ((x >>> 33) % 2);
            x = x * 6364136223846793005L + 1442695040888963407L;
            int a = (int) ((x >>> 33) % n);
            x = x * 6364136223846793005L + 1442695040888963407L;
            int b = (int) ((x >>> 33) % n);
            r[i] = kind == 0 ? new int[] {0, Math.min(a, b), Math.max(a, b)} : new int[] {1, a, 50 + b % 4_951};
        }
        return r;
    }

    // First try A: add up the range every time it is asked for.
    public static long answerByAdding(int[] row, int[][] req) {
        int[] s = row.clone();
        long check = 0;
        for (int[] q : req) {
            if (q[0] == 1) { s[q[1]] = q[2]; steps++; continue; }
            long total = 0;
            for (int i = q[1]; i <= q[2]; i++) { total += s[i]; steps++; }
            check += total;
        }
        return check;
    }

    // First try B: running totals from the start, rebuilt from the changed sale onward after every correction.
    public static long answerByRunningTotals(int[] row, int[][] req) {
        int[] s = row.clone();
        long[] run = new long[s.length + 1];
        for (int i = 0; i < s.length; i++) run[i + 1] = run[i] + s[i];
        long check = 0;
        for (int[] q : req) {
            if (q[0] == 0) { check += run[q[2] + 1] - run[q[1]]; steps++; continue; }
            s[q[1]] = q[2];
            for (int i = q[1]; i < s.length; i++) { run[i + 1] = run[i] + s[i]; steps++; }
        }
        return check;
    }

    // The turn: a tree numbered level by level, as in the bracket. Node k's feeders are 2k and 2k + 1, and the
    // leaves, one per sale, start at node size. Every node keeps the sum of the sales under it.
    public static long[] build(int[] row) {
        int size = 1;
        while (size < row.length) size *= 2;
        long[] t = new long[2 * size];
        for (int i = 0; i < row.length; i++) t[size + i] = row[i];
        for (int k = size - 1; k >= 1; k--) t[k] = t[TreeNumberedLevelByLevel.leftFeeder(k)] + t[TreeNumberedLevelByLevel.rightFeeder(k)];
        return t;
    }

    // A correction: set the leaf, then walk up to the final, fixing each sum on the way.
    public static void set(long[] t, int i, long value) {
        int k = t.length / 2 + i;
        t[k] = value;
        steps++;
        for (k = TreeNumberedLevelByLevel.parent(k); k >= 1; k = TreeNumberedLevelByLevel.parent(k)) {
            t[k] = t[2 * k] + t[2 * k + 1];
            steps++;
        }
    }

    // The total of sales lo..hi: a node wholly inside the range gives its sum at once, a node wholly outside
    // gives nothing, and only nodes cut by an end of the range look at their two feeders.
    public static long sum(long[] t, int k, int from, int to, int lo, int hi) {
        steps++;
        if (hi < from || to < lo) return 0;
        if (lo <= from && to <= hi) return t[k];
        int mid = (from + to) / 2;
        return sum(t, TreeNumberedLevelByLevel.leftFeeder(k), from, mid, lo, hi) + sum(t, TreeNumberedLevelByLevel.rightFeeder(k), mid + 1, to, lo, hi);
    }

    public static long sum(long[] t, int lo, int hi) { return sum(t, 1, 0, t.length / 2 - 1, lo, hi); }

    public static long answer(int[] row, int[][] req) {
        long[] t = build(row);
        long check = 0;
        for (int[] q : req) {
            if (q[0] == 1) set(t, q[1], q[2]);
            else check += sum(t, q[1], q[2]);
        }
        return check;
    }

    // The same tree keeping the largest instead of the sum, as in LC 3479: each fruit goes in the leftmost basket
    // big enough for it. Walk down from the top, going left whenever the left half has a big enough basket.
    public static int unplaced(int[] fruits, int[] baskets) {
        int size = 1;
        while (size < baskets.length) size *= 2;
        long[] t = new long[2 * size];
        for (int i = 0; i < baskets.length; i++) t[size + i] = baskets[i];
        for (int k = size - 1; k >= 1; k--) t[k] = Math.max(t[2 * k], t[2 * k + 1]);
        int left = 0;
        for (int f : fruits) {
            if (t[1] < f) { left++; continue; }
            int k = 1;
            while (k < size) { k = t[2 * k] >= f ? 2 * k : 2 * k + 1; steps++; }
            t[k] = 0;                                    // the basket is used
            for (k = TreeNumberedLevelByLevel.parent(k); k >= 1; k = TreeNumberedLevelByLevel.parent(k)) t[k] = Math.max(t[2 * k], t[2 * k + 1]);
        }
        return left;
    }

    // A persistent tree: after each sale a new version, copying only the nodes on one path. Version r counts,
    // for every amount, the sales among the first r; any version can still be asked.
    public static int[] leftOf, rightOf, count;
    public static int made;

    public static int add(int node, int from, int to, int amount) {
        int copy = ++made;
        leftOf[copy] = leftOf[node]; rightOf[copy] = rightOf[node]; count[copy] = count[node] + 1;
        steps++;
        if (from < to) {
            int mid = (from + to) / 2;
            if (amount <= mid) leftOf[copy] = add(leftOf[node], from, mid, amount);
            else rightOf[copy] = add(rightOf[node], mid + 1, to, amount);
        }
        return copy;
    }

    public static int countAtMost(int node, int from, int to, int amount) {
        if (node == 0 || from > amount) return 0;
        if (to <= amount) return count[node];
        int mid = (from + to) / 2;
        return countAtMost(leftOf[node], from, mid, amount) + countAtMost(rightOf[node], mid + 1, to, amount);
    }

    public static int[] versions(int[] row, int largest) {
        int depth = 1; while ((1 << depth) <= largest) depth++;
        leftOf = new int[row.length * (depth + 2) + 1]; rightOf = new int[leftOf.length]; count = new int[leftOf.length];
        made = 0;
        int[] root = new int[row.length + 1];
        for (int i = 0; i < row.length; i++) root[i + 1] = add(root[i], 0, largest, row[i]);
        return root;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int n = 100_000;
        int[] s = sales(n, 2213_2026L);
        int[][] req = requests(n, 20_000, 3479_2026L);
        steps = 0; long a = answerByAdding(s, req); long addSteps = steps;
        steps = 0; long b = answerByRunningTotals(s, req); long runSteps = steps;
        steps = 0; long c = answer(s, req); long treeSteps = steps;
        long[] t = build(s);
        long year = sum(t, 0, n - 1);

        int[] root = versions(s, 5_000);
        int small1000 = countAtMost(root[1_000], 0, 5_000, 500), smallAll = countAtMost(root[n], 0, 5_000, 500);
        int byCounting = 0; for (int i = 0; i < 1_000; i++) if (s[i] <= 500) byCounting++;

        assert a == 833_827_467_171L && b == a && c == a;
        assert addSteps == 329_969_447 && runSteps == 504_412_395 && treeSteps == 786_800 && year == 252_616_756;
        assert small1000 == 87 && byCounting == 87 && smallAll == 9_094 && made == 1_336_172;
        assert unplaced(new int[] {4, 2, 5}, new int[] {3, 5, 4}) == 1 && unplaced(new int[] {3, 6, 1}, new int[] {6, 4, 7}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The year's sales and the day's requests | new | `SegmentTree.sales`, `SegmentTree.requests` |
| First try A: add up every range | new | `SegmentTree.answerByAdding` |
| First try B: running totals, rebuilt after a correction | new | `SegmentTree.answerByRunningTotals` |
| A node's feeders and the node it feeds | tree-numbered-level-by-level | `TreeNumberedLevelByLevel.leftFeeder`, `TreeNumberedLevelByLevel.rightFeeder`, `TreeNumberedLevelByLevel.parent` |
| Fill every node with the sum of its feeders | new | `SegmentTree.build` |
| A correction: the leaf and its path up | new | `SegmentTree.set` |
| A range total from the top down | new | `SegmentTree.sum` |
| The day's requests with the tree | new | `SegmentTree.answer` |
| The largest instead of the sum: the leftmost big enough basket | new | `SegmentTree.unplaced` |
| Every past version: copy one path per sale | new | `SegmentTree.add`, `SegmentTree.versions`, `SegmentTree.countAtMost` |


## What it costs

The tree answers the day's 20,000 requests in 786,800 steps, against 329,969,447 by adding and 504,412,395 with running totals, with the same answers; the year's sales come to £2,526,167.56. It needs two numbers of space per sale. The versions for the auditor take 1,336,172 nodes, about 13 per sale: 87 of the first 1,000 sales were £5 or less, and 9,094 of the year's.


## Where it came from

Jon Bentley introduced the segment tree in 1977 while working on Klee's problem of measuring the area covered by a set of rectangles. [label: documented] [src: J. L. Bentley, "Solutions to Klee's rectangle problems", unpublished manuscript, Carnegie Mellon University, 1977]

Keeping every version of a linked structure by copying only the nodes a change touches was set out in general by Driscoll, Sarnak, Sleator and Tarjan. [label: documented] [src: J. R. Driscoll, N. Sarnak, D. D. Sleator and R. E. Tarjan, "Making data structures persistent", Journal of Computer and System Sciences 38(1), 1989]

The compact array form, with node k fed by 2k and 2k + 1 and sums or minimums for range questions, is the form passed around in programming contests. [label: folklore]


## Unlocked

- LC 2213 Longest Substring of One Repeating Character · structure
- LC 3165 Maximum Sum of Subsequence With Non-adjacent Elements · structure
- LC 3479 Fruits Into Baskets III · anchor
- LC 3525 Find X Value of Array II · structure
- LC 850 Rectangle Area II · combo
- LC 2286 Booking Concert Tickets in Groups · combo
- LC 2407 Longest Increasing Subsequence II · combo
- LC 3161 Block Placement Queries · combo
- LC 3410 Maximize Subarray Sum After Removing All Occurrences of One Element · combo
- LC 3454 Separate Squares II · combo
- LC 3569 Maximize Count of Distinct Primes After Split · combo
- LC 3762 Minimum Operations to Equalize Subarrays · combo
- LC 1157 Online Majority Element In Subarray · combo


## The hook

The poster for next year's fun run is drawn on a grid of coloured squares, and the designer wants the paint-bucket tool: click a square, and the whole joined patch of that colour changes to a new one, stopping at every edge of a different colour. Nobody knows in advance how the patch winds. Can a search that tries each neighbour and backs out of dead ends find the whole patch, and only it?
