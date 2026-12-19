---
stop: mo-s-algorithm
title: Mo's algorithm
class: MoSAlgorithm
builds_on: sqrt-decomposition sort-the-row
ideas: I-A0888
borrows: Arrays HashSet Map TreeMap
status: draft
date: 2026-12-16
---

## The scene

The dispatcher's office keeps one long list of the year's deliveries, 100,000 of them, each naming the customer it went to. The sales team has sent 100,000 questions about that list, each of the form: between delivery l and delivery r, how many different customers were served? They want all the answers by morning, in any order, since the questions arrive as a batch and nobody is waiting on a single one. A tally of customers answers any one question in a single pass over its stretch. The office computer is fast, but not that fast.


## In hand

From stop 111 (sqrt decomposition) cutting a row into blocks about the square root of its length long, so that work splits into a few whole blocks and two short ends. From stop 38 (sort the row) sorting with a rule of our own. And the tally from frequency counting, with a running count of how many boxes are above zero.


## First try

Answer each question with a fresh pass: clear the tally, walk from delivery l to delivery r adding one to each customer's box, and count the boxes that became nonzero along the way.


## The wall

The stretches average a third of the list, so the fresh passes would read 3,322,364,383 boxes. Keeping one stretch and its tally and nudging its two ends to the next question is better in spirit, since the tally can take a delivery in or out in one step. But in the order the questions were asked, the ends swing across the list each time, and the nudging would cost 5,349,108,635 moves, even more than the fresh passes.


## The turn

Choose the order. Cut the list into blocks of about n over the square root of q deliveries, 316 here, and sort the questions by the block of their left end, and within a block by their right end, rising in one block and falling in the next. Within a block the right end sweeps the list once, and the left end only wanders inside its block, at most 316 steps per question. So the right end costs about n per block and the left end about the block length per question, and the whole batch costs 26,425,805 moves, two hundred times less. The answers are put back in the order asked. When a value cannot be taken out of the tally cheaply, like the most frequent customer, the same order works with only additions: grow the right end through the block, add the left part for each question, read the answer, and take the left part back out.


## The tool

```java
import java.util.Arrays;

public class MoSAlgorithm {
    public static long moves;                            // boxes added to or taken from the tally
    static final long MUL = 0x5851F42D4C957F2DL;

    // The delivery list: customer numbers, a few big customers far more often than the rest.
    public static int[] deliveries(int n, int customers, long seed) {
        int[] a = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * MUL + 1442695040888963407L;
            int r = (int) ((x >>> 33) % 4);
            x = x * MUL + 1442695040888963407L;
            a[i] = r == 0 ? (int) ((x >>> 33) % 20) : (int) ((x >>> 33) % customers);
        }
        return a;
    }

    // The questions: stretches l to r, both ends inside the list.
    public static int[][] questions(int q, int n, long seed) {
        int[][] s = new int[q][];
        long x = seed;
        for (int i = 0; i < q; i++) {
            x = x * MUL + 1442695040888963407L;
            int l = (int) ((x >>> 33) % n);
            x = x * MUL + 1442695040888963407L;
            int r = (int) ((x >>> 33) % n);
            s[i] = new int[] {Math.min(l, r), Math.max(l, r)};
        }
        return s;
    }

    // First try: one fresh pass with a tally for every question. Returns the boxes it would read.
    public static long passesCost(int[][] qs) {
        long total = 0;
        for (int[] q : qs) total += q[1] - q[0] + 1;
        return total;
    }

    public static int distinctByPass(int[] a, int l, int r) {
        java.util.HashSet<Integer> seen = new java.util.HashSet<>();
        for (int i = l; i <= r; i++) seen.add(a[i]);
        return seen.size();
    }

    // The moves that nudging both ends would cost, question after question in the order asked.
    public static long nudgeCost(int[][] qs) {
        long total = 0;
        int lo = 0, hi = -1;
        for (int[] q : qs) { total += Math.abs(q[1] - hi) + Math.abs(q[0] - lo); lo = q[0]; hi = q[1]; }
        return total;
    }

    static int[] tally;
    static int distinct;

    static void add(int v) { moves++; if (tally[v]++ == 0) distinct++; }
    static void remove(int v) { moves++; if (--tally[v] == 0) distinct--; }

    // Keep one stretch and its tally, and nudge both ends to the next question, in the order given.
    // With sorted true, the questions are first put in Mo's order: by the block of their left end, a block
    // being about n over the square root of q long, and within a block by their right end.
    public static int[] distinctCounts(int[] a, int[][] qs, int customers, boolean sorted) {
        Integer[] order = new Integer[qs.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        int block = Math.max(1, (int) (a.length / Math.max(1, Math.sqrt(qs.length))));
        if (sorted)
            Arrays.sort(order, (p, q) -> {
                int bp = qs[p][0] / block, bq = qs[q][0] / block;
                if (bp != bq) return Integer.compare(bp, bq);
                return (bp & 1) == 0 ? Integer.compare(qs[p][1], qs[q][1]) : Integer.compare(qs[q][1], qs[p][1]);
            });
        tally = new int[customers];
        distinct = 0;
        int lo = 0, hi = -1;
        int[] ans = new int[qs.length];
        for (int k : order) {
            int l = qs[k][0], r = qs[k][1];
            while (hi < r) add(a[++hi]);
            while (lo > l) add(a[--lo]);
            while (hi > r) remove(a[hi--]);
            while (lo < l) remove(a[lo++]);
            ans[k] = distinct;
        }
        return ans;
    }

    // Threshold Majority Queries: the most frequent value of a stretch, the smallest on ties, if it reaches the
    // threshold. A removal cannot tell the new most frequent value, so only add: Mo's order with rollback.
    // Stretches inside one block are counted directly; others grow the right end through the block's tail,
    // then add the left part, read the answer, and take the left part back out.
    public static int[] subarrayMajority(int[] nums, int[][] queries) {
        int n = nums.length;
        int[] sortedVals = nums.clone();
        Arrays.sort(sortedVals);
        int[] c = new int[n];
        for (int i = 0; i < n; i++) c[i] = Arrays.binarySearch(sortedVals, nums[i]);
        int block = Math.max(1, (int) Math.sqrt(n));
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (p, q) -> queries[p][0] / block != queries[q][0] / block
            ? Integer.compare(queries[p][0] / block, queries[q][0] / block) : Integer.compare(queries[p][1], queries[q][1]));
        int[] cnt = new int[n], small = new int[n], ans = new int[queries.length];
        int curBlock = -1, curEnd = 0, hi = -1, bestF = 0, bestV = Integer.MAX_VALUE;
        for (int k : order) {
            int l = queries[k][0], r = queries[k][1], t = queries[k][2], b = l / block, end = Math.min(n, (b + 1) * block);
            int f, v;
            if (r < end) {
                f = 0; v = Integer.MAX_VALUE;
                for (int i = l; i <= r; i++) { int w = c[i]; small[w]++; if (small[w] > f || (small[w] == f && w < v)) { f = small[w]; v = w; } }
                for (int i = l; i <= r; i++) small[c[i]]--;
            } else {
                if (b != curBlock) {
                    for (int i = curEnd; i <= hi; i++) cnt[c[i]]--;
                    curBlock = b; curEnd = end; hi = end - 1; bestF = 0; bestV = Integer.MAX_VALUE;
                }
                while (hi < r) { int w = c[++hi]; cnt[w]++; if (cnt[w] > bestF || (cnt[w] == bestF && w < bestV)) { bestF = cnt[w]; bestV = w; } }
                f = bestF; v = bestV;
                for (int i = end - 1; i >= l; i--) { int w = c[i]; cnt[w]++; if (cnt[w] > f || (cnt[w] == f && w < v)) { f = cnt[w]; v = w; } }
                for (int i = end - 1; i >= l; i--) cnt[c[i]]--;
            }
            ans[k] = f >= t ? sortedVals[v] : -1;
        }
        return ans;
    }

    // ---- the checks (not part of the tool)
    static int majorityByPass(int[] a, int l, int r, int t) {
        java.util.TreeMap<Integer, Integer> m = new java.util.TreeMap<>();
        for (int i = l; i <= r; i++) m.merge(a[i], 1, Integer::sum);
        int f = 0, v = -1;
        for (java.util.Map.Entry<Integer, Integer> e : m.entrySet()) if (e.getValue() > f) { f = e.getValue(); v = e.getKey(); }
        return f >= t ? v : -1;
    }

    public static void selfCheck() {
        assert Arrays.equals(subarrayMajority(new int[] {1, 1, 2, 2, 1, 1}, new int[][] {{0, 5, 4}, {0, 3, 3}, {2, 3, 2}}), new int[] {1, -1, 2});
        assert Arrays.equals(subarrayMajority(new int[] {3, 2, 3, 2, 3, 2, 3}, new int[][] {{0, 6, 4}, {1, 5, 2}, {2, 4, 1}, {3, 3, 1}}), new int[] {3, 2, 3, 2});
        for (long seed = 1; seed <= 30; seed++) {
            int n = 1 + (int) (seed * 7 % 120), cust = 1 + (int) (seed % 30);
            int[] a = deliveries(n, cust, seed);
            int[][] qs = questions(1 + (int) (seed * 3 % 80), n, seed + 5);
            int[] d1 = distinctCounts(a, qs, Math.max(cust, 20), true), d2 = distinctCounts(a, qs, Math.max(cust, 20), false);
            int[][] tq = new int[qs.length][];
            for (int i = 0; i < qs.length; i++) {
                assert d1[i] == distinctByPass(a, qs[i][0], qs[i][1]) && d2[i] == d1[i];
                tq[i] = new int[] {qs[i][0], qs[i][1], 1 + (int) ((seed + i) % 6)};
            }
            int[] m = subarrayMajority(a, tq);
            for (int i = 0; i < tq.length; i++) assert m[i] == majorityByPass(a, tq[i][0], tq[i][1], tq[i][2]);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 100_000, q = 100_000, cust = 30_000;
        int[] a = deliveries(n, cust, 274);
        int[][] qs = questions(q, n, 275);
        System.out.println("a fresh pass per question would read " + passesCost(qs) + " boxes");
        System.out.println("nudging the ends in the order asked would cost " + nudgeCost(qs) + " moves");
        moves = 0; int[] y = distinctCounts(a, qs, cust, true);
        int[][] few = Arrays.copyOf(qs, 200);
        boolean same = true;
        for (int i = 0; i < few.length; i++) same &= y[i] == distinctByPass(a, qs[i][0], qs[i][1]);
        System.out.println("in Mo's order: " + moves + " moves; first 200 answers match a fresh pass " + same);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded delivery list | new | `MoSAlgorithm.deliveries` |
| Seeded questions | new | `MoSAlgorithm.questions` |
| First try: the boxes a fresh pass per question reads | new | `MoSAlgorithm.passesCost` |
| One question by a fresh pass | new | `MoSAlgorithm.distinctByPass` |
| Nudging the ends in the order asked | new | `MoSAlgorithm.nudgeCost` |
| One stretch and its tally, in the order asked or in Mo's order | new | `MoSAlgorithm.distinctCounts` |
| Threshold Majority Queries, additions only and roll back | new | `MoSAlgorithm.subarrayMajority` |


## What it costs

Sorting the q questions, then about n times the square root of q moves for the ends together, each move a step of the tally. The tally keeps one box per customer.


## Where it came from

The method is named after Mo Tao, who spread it among Chinese contest programmers, and it is rarely written up formally [label: folklore].


## Unlocked

- LC 3636 Threshold Majority Queries · anchor


## The hook

The deliveries are sorted by customer, and the dispatcher wants one more figure: the largest gap between two consecutive delivery times of the year, once the times are put in order. There are a million times, given in no order. Sorting them first is n log n, and stop 13 gave every value its own box, but the times run over thirty million seconds. If the times are dropped into a million buckets of equal width, could the largest gap ever fall inside one bucket?
