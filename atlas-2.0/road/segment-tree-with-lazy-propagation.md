---
stop: segment-tree-with-lazy-propagation
title: Segment tree with lazy propagation
class: SegmentTreeWithLazyPropagation
builds_on: segment-tree difference-array-range-update
ideas: I-A0253
borrows: ArrayList
status: draft
date: 2026-12-15
---

## The scene

The ticket office keeps one number per day: tickets sold, for 20,000 days of records. The manager sends a stream of 4,000 requests, and they come in two kinds. Some ask a total, the tickets sold from one day to another. The others change a whole run of days at once: a price rise over a season loses up to 20 tickets on every day in it, a promotion gains up to 20. The runs are long, often thousands of days, and a total may cover days that an earlier change touched. The state office has a million days and 200,000 requests.


## In hand

- **Segment tree** (`SegmentTree`): `build` keeps a total for every run of days that halves down to single days, `set` changes one day and fixes the totals above it, `sum` answers a total from the few runs that cover it, and `sales` makes the rows of days.
- **Difference array range update** (`DifferenceArrayRangeUpdate`): `apply` takes changes to whole runs in two steps each and rebuilds the row with one running total.
- Through those, the **prefix sum array** (`PrefixSumArray`) and the **tree numbered level by level** (`TreeNumberedLevelByLevel`).


## First try

Use the segment tree as it is. A total is a `sum`, as fast as ever. A change to a run becomes one `set` per day in the run, each walking up to the top to fix the totals. All 4,000 requests come out right, and the sums agree with a plain row checked day by day.


## The wall

A change to a run of 10,000 days is 10,000 calls to `set`, each climbing 16 levels. Over 4,000 requests that came to 213,140,178 nodes. The difference array does the opposite: a change costs two steps, but it keeps no totals, so every question has to rebuild the whole row from all the changes so far, 43,848,366 steps here. One tool is quick to ask and slow to change, the other quick to change and slow to ask.


## The turn

A change to a run does not have to reach the days yet. Walk down the tree as `sum` does and stop at the nodes whose run lies wholly inside the change. Add the change times the node's length to its total, and leave a pending note on the node saying that every day under it moved by that much. The children are left alone. When a later request has to go below that node, pass the note down first: each child adds it to its total and its own note, and the parent's note is cleared. A change and a total each visit only the nodes along two edges of the run.


## The tool

```java
public class SegmentTreeWithLazyPropagation {
    public static long touched;                          // nodes visited, or days changed
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The manager's requests: {0, from, to} asks the total sold over days from..to, {1, from, to, change}
    // moves every day in from..to by change tickets (a price rise loses some, a promotion gains some).
    public static int[][] requests(int days, int count, long start) {
        seed = start;
        int[][] r = new int[count][];
        for (int i = 0; i < count; i++) {
            int a = next(days), b = next(days);
            r[i] = next(2) == 0 ? new int[] {0, Math.min(a, b), Math.max(a, b)}
                                : new int[] {1, Math.min(a, b), Math.max(a, b), next(41) - 20};
        }
        return r;
    }

    // The first try: the plain segment tree, changing a run day by day with set.
    public static long bySetting(int[] row, int[][] req) {
        long[] t = SegmentTree.build(row);
        int size = t.length / 2;
        long check = 0, before = SegmentTree.steps;
        for (int[] q : req) {
            if (q[0] == 0) check += SegmentTree.sum(t, q[1], q[2]);
            else for (int d = q[1]; d <= q[2]; d++) SegmentTree.set(t, d, t[size + d] + q[3]);
        }
        touched += SegmentTree.steps - before;
        return check;
    }

    // The other first try: a difference array takes each change in two steps, but every total
    // has to rebuild the days from all the changes so far.
    public static long byDifferences(int[] row, int[][] req) {
        java.util.ArrayList<int[]> changes = new java.util.ArrayList<>();
        long check = 0;
        for (int[] q : req) {
            if (q[0] == 1) { changes.add(new int[] {q[1], q[2], q[3]}); continue; }
            int[] moved = DifferenceArrayRangeUpdate.apply(row.length, changes.toArray(new int[0][]));
            touched += row.length + 2L * changes.size();
            for (int d = q[1]; d <= q[2]; d++) check += row[d] + moved[d];
        }
        return check;
    }

    // The tool: each node keeps the total of its run of days and a pending change that applies to every
    // day under it but has not been passed to its children yet. A change to a run stops at the nodes that
    // cover the run exactly, adding to their total and their note. A node's note goes down to its
    // children only when a later request needs to go below it.
    public static long[] total, pending;
    public static int days;

    public static void build(int[] row) {
        days = row.length;
        total = new long[4 * days];
        pending = new long[4 * days];
        build(1, 0, days - 1, row);
    }

    static void build(int k, int lo, int hi, int[] row) {
        if (lo == hi) { total[k] = row[lo]; return; }
        int mid = (lo + hi) >>> 1;
        build(2 * k, lo, mid, row);
        build(2 * k + 1, mid + 1, hi, row);
        total[k] = total[2 * k] + total[2 * k + 1];
    }

    static void passDown(int k, int lo, int hi) {
        if (pending[k] == 0) return;
        int mid = (lo + hi) >>> 1;
        for (int c = 2 * k; c <= 2 * k + 1; c++) {
            int clo = c == 2 * k ? lo : mid + 1, chi = c == 2 * k ? mid : hi;
            total[c] += pending[k] * (chi - clo + 1);
            pending[c] += pending[k];
        }
        pending[k] = 0;
    }

    public static void add(int from, int to, long change) { add(1, 0, days - 1, from, to, change); }

    static void add(int k, int lo, int hi, int from, int to, long change) {
        touched++;
        if (to < lo || hi < from) return;
        if (from <= lo && hi <= to) { total[k] += change * (hi - lo + 1); pending[k] += change; return; }
        passDown(k, lo, hi);
        int mid = (lo + hi) >>> 1;
        add(2 * k, lo, mid, from, to, change);
        add(2 * k + 1, mid + 1, hi, from, to, change);
        total[k] = total[2 * k] + total[2 * k + 1];
    }

    public static long sum(int from, int to) { return sum(1, 0, days - 1, from, to); }

    static long sum(int k, int lo, int hi, int from, int to) {
        touched++;
        if (to < lo || hi < from) return 0;
        if (from <= lo && hi <= to) return total[k];
        passDown(k, lo, hi);
        int mid = (lo + hi) >>> 1;
        return sum(2 * k, lo, mid, from, to) + sum(2 * k + 1, mid + 1, hi, from, to);
    }

    public static long answer(int[] row, int[][] req) {
        build(row);
        long check = 0;
        for (int[] q : req) {
            if (q[0] == 0) check += sum(q[1], q[2]);
            else add(q[1], q[2], q[3]);
        }
        return check;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        build(new int[] {1, 2, 3, 4, 5});
        add(1, 3, 10);
        assert sum(0, 4) == 45 && sum(2, 2) == 13 && sum(3, 4) == 19;
        add(0, 1, -1);
        assert sum(0, 1) == 11 && sum(0, 4) == 43;
        int[] row = SegmentTree.sales(700, 21);
        int[][] req = requests(700, 400, 21);
        long a = answer(row, req);
        long s1 = bySetting(row, req), s2 = byDifferences(row, req);
        assert a == s1 && a == s2;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int n = 20_000;
        int[] row = SegmentTree.sales(n, 2058);
        int[][] req = requests(n, 4_000, 2059);
        touched = 0;
        long a = bySetting(row, req);
        long ta = touched;
        touched = 0;
        long b = byDifferences(row, req);
        long tb = touched;
        touched = 0;
        long c = answer(row, req);
        System.out.println(n + " days, 4000 requests: totals add up to " + c + "; setting day by day " + ta
            + " nodes, difference array " + tb + " steps, pending notes " + touched + " nodes (agree " + (a == c && b == c) + ")");
        int big = 1_000_000;
        int[] all = SegmentTree.sales(big, 2060);
        int[][] many = requests(big, 200_000, 2061);
        touched = 0;
        long d = answer(all, many);
        System.out.println(big + " days, 200000 requests: pending notes " + touched + " nodes, check " + d);
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The rows of days | segment-tree | `SegmentTree.sales` |
| Totals for every halving run | segment-tree | `SegmentTree.build` |
| Change one day and fix the totals above | segment-tree | `SegmentTree.set` |
| A total from the covering runs | segment-tree | `SegmentTree.sum` |
| Changes to runs in two steps each | difference-array-range-update | `DifferenceArrayRangeUpdate.apply` |
| The manager's requests | new | `SegmentTreeWithLazyPropagation.requests` |
| First try: set each day of a run | new | `SegmentTreeWithLazyPropagation.bySetting` |
| First try: rebuild the row for every total | new | `SegmentTreeWithLazyPropagation.byDifferences` |
| Build the tree with pending notes | new | `SegmentTreeWithLazyPropagation.build` |
| Change a run, leaving notes | new | `SegmentTreeWithLazyPropagation.add` |
| A total, passing notes down on the way | new | `SegmentTreeWithLazyPropagation.sum` |
| Answer the stream | new | `SegmentTreeWithLazyPropagation.answer` |


## What it costs

With pending notes, the 4,000 requests over 20,000 days visited 201,216 nodes, against 213,140,178 for setting day by day and 43,848,366 steps for the difference array, with all three giving the same totals. Each request visits about four nodes per level, so a change and a total both cost a number of steps that grows with the logarithm of the days. The state's million days and 200,000 requests took 14,566,356 nodes. The notes cost one more long per node.


## Where it came from

The segment tree comes from Jon Bentley's work on Klee's problem of the area covered by rectangles, where each node kept a count for the whole interval it covers [label: documented] [src: Jon Bentley, Solutions to Klee's rectangle problems, unpublished notes, Carnegie Mellon University, 1977].

Leaving a pending change on a node and pushing it to the children only when they are visited is standard in programming contests and textbooks of contest practice, under the name lazy propagation, with no first author on record [label: folklore].


## Unlocked

- LC 2569 Handling Sum Queries After Update · anchor
- LC 699 Falling Squares · constraint
- LC 2916 Subarrays Distinct Element Sum of Squares II · combo
- LC 3721 Longest Balanced Subarray II · combo


## The hook

The ticket office now opens branches in 300 towns and has to lay phone lines so every branch can reach every other, directly or through others. The phone company quotes a price for each possible line between two towns. Which lines give every branch a way through to every other for the least money, and how can that be found without trying every set of lines?
