---
stop: fenwick-tree-prefix-sums
title: Fenwick tree prefix sums
class: FenwickTreePrefixSums
builds_on: prefix-sum-array doubling tabulation
ideas: I-A0884 I-A0886
borrows:
status: draft
date: 2026-12-15
---

## The scene

The race office's results board shows, for any stretch of the six-hour race, how many runners finished in it, counted by the second: 21,600 seconds and 13,205 finishers. All day, late chip reads arrive and move a runner from one second to another, and between them the commentators keep asking how many came in between two times. The board's little computer has room for one row of numbers, no more. The national results service, which logs a season of over a million seconds, wants the same board and gets 200,000 reads and questions a day.


## In hand

- **Prefix sum array** (`PrefixSumArray`): running totals in one row, so any stretch is one subtraction (`rangeSum`), but one change to an early second changes every total after it.
- **Double and halve** (`Doubling`): write a number as a sum of powers of two and work with those pieces, one per bit.
- **Tabulation** (`Tabulation`): fill a table of answers in an order where each box needs only boxes already filled.
- The segment tree also answered sums with changes, at the price of twice the memory and a tree of nodes.


## First try

Keep the running totals, which answer every question in one subtraction. When a late read moves a runner, build the totals again from the start, so the next answer is right.


## The wall

Every rebuild walks all 21,600 seconds, though the read changed two of them. Two thousand reads and questions cost 13,286,615 steps. For the season log each rebuild walks over a million seconds, and 200,000 reads would need hundreds of billions of steps. The running totals are quick to read and slow to change; keeping each second alone is quick to change and slow to read.


## The turn

Meet in the middle with powers of two. Box i holds the sum of the stretch that ends at second i and is as long as i's lowest set bit: box 12, which is 1100 in binary, holds seconds 9 to 12; box 8 holds seconds 1 to 8; box 7 holds second 7 alone. To total seconds 1 to i, add box i, take i's lowest bit away, add that box, and stop at 0: one box per set bit. A late read at second i changes box i, then the box got by adding i's lowest bit, and so on up: again about one box per bit. The row is no longer than the seconds. For the busiest second in a stretch, which never changes once the day is over, a table of the best of every power-of-two stretch answers with two overlapping lookups.


## The tool

```java
public class FenwickTreePrefixSums {
    public static long steps;                            // boxes read or written

    // The results board: finishers for each second of a six-hour race, numbered from second 1. Few early, a crowd
    // in the middle hours, a tail at the end.
    public static int[] finishersPerSecond(int seconds, long seed) {
        int[] f = new int[seconds + 1];
        long x = seed;
        for (int s = 1; s <= seconds; s++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int middle = Math.abs(s - seconds / 2);
            int chance = Math.max(0, 60 - middle * 60 / (seconds / 2));
            f[s] = (int) ((x >>> 33) % 100) < chance ? 1 + (int) ((x >>> 13) % 3) : 0;
        }
        return f;
    }

    // The first try: keep the running totals from the prefix sum stop, and after each late chip read build them again.
    public static long[] rebuild(int[] f) {
        PrefixSumArray.rounds = 0;
        long[] p = PrefixSumArray.prefixes(f);
        steps += PrefixSumArray.rounds;
        return p;
    }

    // The turn. Box i holds the sum of the stretch that ends at i and is as long as i's lowest set bit: box 12
    // (1100 in binary) holds seconds 9 to 12, box 8 holds 1 to 8, box 7 holds second 7 alone.
    public static long lowestBit(int i) { return i & -i; }

    public static long[] build(int[] f) {
        long[] tree = new long[f.length];
        for (int i = 1; i < f.length; i++) {
            tree[i] += f[i];
            int up = i + (int) lowestBit(i);              // the next box whose stretch covers box i's
            if (up < f.length) tree[up] += tree[i];
            steps++;
        }
        return tree;
    }

    // Finishers in seconds 1..i: add box i, drop i's lowest bit, add that box, and so on down to 0.
    public static long upTo(long[] tree, int i) {
        long sum = 0;
        for (; i > 0; i -= (int) lowestBit(i)) { sum += tree[i]; steps++; }
        return sum;
    }

    // A late read changes second i by delta: every box whose stretch holds i changes, found by adding the lowest bit.
    public static void add(long[] tree, int i, long delta) {
        for (; i < tree.length; i += (int) lowestBit(i)) { tree[i] += delta; steps++; }
    }

    public static long between(long[] tree, int from, int to) { return upTo(tree, to) - upTo(tree, from - 1); }

    // Sparse table for the busiest second: row j holds, for each start, the most finishers in the 2^j seconds from
    // that start, made from two entries of row j - 1. Any stretch is covered by two overlapping power-of-two stretches.
    public static int[][] sparse(int[] f) {
        int n = f.length, levels = 1;
        while ((1 << levels) <= n) levels++;
        int[][] t = new int[levels][];
        t[0] = f.clone();
        for (int j = 1; j < levels; j++) {
            t[j] = new int[n - (1 << j) + 1];
            for (int i = 0; i < t[j].length; i++) { t[j][i] = Math.max(t[j - 1][i], t[j - 1][i + (1 << (j - 1))]); steps++; }
        }
        return t;
    }

    public static int busiest(int[][] t, int from, int to) {
        int j = 31 - Integer.numberOfLeadingZeros(to - from + 1);
        steps++;
        return Math.max(t[j][from], t[j][to - (1 << j) + 1]);
    }

    // A day of corrections and questions: `events` times, a chip read moves one finisher between two seconds, then
    // the board asks how many finished in a stretch. Done both ways; returns the last answer.
    public static long day(int[] f, int events, boolean rebuildEachTime, long seed) {
        int[] g = f.clone();
        long[] p = rebuildEachTime ? rebuild(g) : build(g);
        long x = seed, answer = 0;
        int n = g.length - 1;
        for (int e = 0; e < events; e++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int a = 1 + (int) ((x >>> 33) % n), b = 1 + (int) ((x >>> 13) % n);
            if (g[a] > 0) {
                g[a]--; g[b]++;
                if (rebuildEachTime) p = rebuild(g); else { add(p, a, -1); add(p, b, 1); }
            }
            int lo = Math.min(a, b), hi = Math.max(a, b);
            answer = rebuildEachTime ? PrefixSumArray.rangeSum(p, lo, hi) : between(p, lo, hi);
            steps++;
        }
        return answer;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        long[] t = build(new int[] {0, 1, 3, 5});        // LC 307 example, nums = [1, 3, 5], shifted to start at 1
        assert between(t, 1, 3) == 9;
        add(t, 2, 2 - 3);
        assert between(t, 1, 3) == 8;
        int[] f = finishersPerSecond(21_600, 2026L);
        long[] tree = build(f), p = PrefixSumArray.prefixes(f);
        for (int i = 0; i < f.length; i += 997) assert upTo(tree, i) == p[i + 1];
        assert p[21_601] == 13_205;
        steps = 0;
        assert day(f, 2_000, true, 5L) == 11_763 && steps == 13_286_615;
        steps = 0;
        assert day(f, 2_000, false, 5L) == 11_763 && steps == 60_926;
        int[][] sp = sparse(f);
        int naive = 0;
        for (int s = 3_600; s <= 7_200; s++) naive = Math.max(naive, f[s]);
        assert busiest(sp, 3_600, 7_200) == naive && busiest(sp, 1, 21_600) == 3;
        int[] season = finishersPerSecond(1 << 20, 2027L);
        steps = 0;
        assert day(season, 200_000, false, 6L) == 61_986 && steps == 6_630_427;
    }

    public static void main(String[] args) {
        int[] f = finishersPerSecond(21_600, 2026L);
        steps = 0; long a = day(f, 2_000, true, 5L);
        System.out.println("race day, totals rebuilt after each late read: last answer " + a + " after " + steps + " steps");
        steps = 0; long b = day(f, 2_000, false, 5L);
        System.out.println("race day, power-of-two stretches: last answer " + b + " after " + steps + " steps");
        int[] season = finishersPerSecond(1 << 20, 2027L);
        steps = 0; long c = day(season, 200_000, false, 6L);
        System.out.println("season log, 200,000 reads and questions: " + steps + " steps");
        System.out.println("most finishers in one second of the second hour: " + busiest(sparse(f), 3_600, 7_200));
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Running totals, rebuilt for comparison | prefix-sum-array | `PrefixSumArray.prefixes` |
| A stretch from two running totals | prefix-sum-array | `PrefixSumArray.rangeSum` |
| The finishers by second | new | `FenwickTreePrefixSums.finishersPerSecond` |
| Rebuilding after each read | new | `FenwickTreePrefixSums.rebuild` |
| A number's lowest set bit | new | `FenwickTreePrefixSums.lowestBit` |
| Filling the row of stretches | new | `FenwickTreePrefixSums.build` |
| Finishers up to a second | new | `FenwickTreePrefixSums.upTo` |
| A late read at one second | new | `FenwickTreePrefixSums.add` |
| Finishers between two seconds | new | `FenwickTreePrefixSums.between` |
| The table of power-of-two best seconds | new | `FenwickTreePrefixSums.sparse` |
| The busiest second in a stretch | new | `FenwickTreePrefixSums.busiest` |
| A day of reads and questions | new | `FenwickTreePrefixSums.day` |


## What it costs

A question or a change walks one box per bit of the second's number, about log n boxes: 60,926 steps for race day instead of 13,286,615, and 6,630,427 for the season's 200,000 reads and questions. The row is as long as the seconds, half the segment tree's memory. The busiest-second table costs n log n boxes to fill and then answers in one step, but it cannot take changes.


## Where it came from

The row of power-of-two stretches was published by Peter Fenwick for keeping cumulative frequency tables in data compression, and it is often named after him. [label: documented] [src: P. M. Fenwick, A new data structure for cumulative frequency tables, Software: Practice and Experience 24(3) (1994) 327-336]

The table of minimums over every power-of-two stretch, answering a range with two overlapping lookups, is set out as the sparse table by Bender and Farach-Colton. [label: documented] [src: M. A. Bender, M. Farach-Colton, The LCA problem revisited, LATIN 2000, LNCS 1776, 88-94]


## Unlocked

- LC 307 Range Sum Query - Mutable · anchor
- LC 2426 Number of Pairs Satisfying Inequality · structure
- LC 2926 Maximum Balanced Subsequence Sum · structure
- LC 3187 Peaks in Array · structure
- LC 1409 Queries on a Permutation With Key · structure
- LC 3777 Minimum Deletions to Make Alternating Substring · structure
- LC 4017 Peaks in Array II · structure
- LC 4128 Weighted Range Sum Queries · structure
- LC 1649 Create Sorted Array through Instructions · constraint
- LC 3933 Largest Local Values in a Matrix II · constraint
- LC 4099 Minimum Operations to Sort With Locked Indices · constraint
- LC 2179 Count Good Triplets in an Array · combo
- LC 2659 Make Array Empty · combo
- LC 3382 Maximum Area Rectangle With Point Constraints II · combo
- LC 3515 Shortest Path in a Weighted Tree · combo
- LC 1505 Minimum Possible Integer After at Most K Adjacent Swaps On Digits · combo
- LC 2941 Maximum GCD-Sum of a Subarray · combo
- LC 3109 Find the Index of Permutation · combo
- LC 3245 Alternating Groups III · combo
- LC 3501 Maximize Active Section with Trade II · combo
- LC 3624 Number of Integers With Popcount-Depth Equal to K II · combo
- LC 3671 Sum of Beautiful Subsequences · combo
- LC 3768 Minimum Inversion Count in Subarrays of Fixed Length · combo
- LC 3907 Count Smaller Elements With Opposite Parity · combo
- LC 2907 Maximum Profitable Triplets With Increasing Prices I · combo


## The hook

The park's trails branch out from the gate like a family tree, each junction leading to at most two more. The guides give each trail stop a score, the views minus the climb, and some scores are negative. The office wants the best walk for its photo tour: any path along the trails, going up and coming down through one junction. Every pair of stops is too many. Can each junction report its best way down to the one above?
