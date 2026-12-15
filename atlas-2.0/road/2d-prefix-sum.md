---
stop: 2d-prefix-sum
title: 2D prefix sum
class: Stop2dPrefixSum
builds_on: prefix-sum-with-hash-map modular-arithmetic prefix-sum-array grid-of-boxes
ideas: I-A0024 I-A0026
borrows:
status: draft
date: 2026-12-15
---

## The scene

The lorry park behind the gate is a grid of bays, 200 rows by 300 columns, and every bay keeps a tally of the hours it was in use this month. The yard manager plans next month's repairs by blocks: close the bays from row 40 to 90 and column 10 to 150, and how many hours of parking does that cost? Then a different block, then another, until the plan settles. Last month the plan took 5,000 such questions, and each one was asked while someone waited on the phone.

The manager has a second habit. Lorries are charged by the whole day, 24 hours, so along one row of bays she likes to know how many runs of neighbouring bays add up to a whole number of days, with nothing left over.

## In hand

From Prefix sum array you have a row's running totals: `PrefixSumArray.prefixes` gives box i the total of the first i items, and `rangeSum` gives any stretch from two of them. From Prefix sum with hash map you have the trick of counting stretches by remembering how often each running total has appeared, with `PrefixSumWithHashMap.count`. From Modular arithmetic you know that only the remainder matters when you ask about divisibility. From Grid of boxes you have a grid stored as rows of boxes, read by row and column.

## First try

Answer each block by walking it: for each row in the block, for each column in the block, add the bay's tally. The answer is right, and for a small block it is quick. For the runs of whole days, try every start and every end along the row and test whether the total divides by 24.

## The wall

The blocks are big. Over the 5,000 questions, walking them read 6,200,000 bays, about 1,240 bays for each question, while the whole park has only 60,000 bays. Every question reads its block again from nothing, even when it overlaps the last one almost entirely. Running totals per row help a little: one row's piece of a block becomes two reads, but a block of 50 rows still needs 100 reads, 255,000 in all for the 5,000. The runs of whole days along a row of 300 bays mean 45,150 starts and ends to test, row after row. On row 40 alone, 2,217 of those runs come to whole days.

## The turn

Store, at every corner, the total of the rectangle from the top-left of the park down to it. Call that table P, one row and one column bigger than the park, with zeros along the top and the left, the same extra box at the front that made the row's running totals easy.

Filling P takes one pass. The rectangle down to row r and column c is the rectangle above it, plus the row's running total to column c. Or, read the other way: the bay itself, plus the rectangle above, plus the rectangle to the left, minus the overlap, which was counted twice.

Reading a block back is the same picture in reverse. Take the big rectangle down to the block's bottom-right corner. Take away the rectangle above the block and the rectangle to its left. The piece above and to the left was taken away twice, so add it back once. Four looks, whatever the size of the block.

For the whole days, keep remainders instead of totals. Two running totals with the same remainder by 24 bound a run whose total divides by 24, because their difference has remainder zero. So walk the row once, and at each bay add how many earlier running totals had the same remainder. Keep the count in a table from remainder to how often it appeared, with the total of nothing counted once before the row starts. One remainder to watch: a negative total gives a negative remainder in Java, so fold it back into 0 to 23.

## The tool

```java
public class Stop2dPrefixSum {
    public static long rounds;                          // bays or corners read, so we can count the work

    // The first try: walk every bay of the block.
    public static long blockByWalking(int[][] g, int r1, int c1, int r2, int c2) {
        long total = 0;
        for (int r = r1; r <= r2; r++) {
            for (int c = c1; c <= c2; c++) {
                rounds++;
                total += g[r][c];
            }
        }
        return total;
    }

    // A step on the way: each row's running totals, two reads per row of the block.
    public static long[][] rowPrefixes(int[][] g) {
        long[][] rows = new long[g.length][];
        for (int r = 0; r < g.length; r++) rows[r] = PrefixSumArray.prefixes(g[r]);
        return rows;
    }

    public static long blockByRows(long[][] rows, int r1, int c1, int r2, int c2) {
        long total = 0;
        for (int r = r1; r <= r2; r++) {
            rounds += 2;
            total += PrefixSumArray.rangeSum(rows[r], c1, c2);
        }
        return total;
    }

    // The turn: P[r][c] is the total of the rectangle of rows 0..r-1 and columns 0..c-1.
    public static long[][] corners(int[][] g) {
        int h = g.length, w = h == 0 ? 0 : g[0].length;
        long[][] p = new long[h + 1][w + 1];
        for (int r = 0; r < h; r++) {
            long[] row = PrefixSumArray.prefixes(g[r]);
            for (int c = 0; c <= w; c++) p[r + 1][c] = p[r][c] + row[c];
        }
        return p;
    }

    // Any block in four looks: bottom-right, minus above, minus left, plus the piece taken away twice.
    public static long block(long[][] p, int r1, int c1, int r2, int c2) {
        rounds += 4;
        return p[r2 + 1][c2 + 1] - p[r1][c2 + 1] - p[r2 + 1][c1] + p[r1][c1];
    }

    // Subarray Sums Divisible by K: count earlier running totals with the same remainder.
    public static int countDivisible(int[] xs, int k) {
        StopLinkedList.Entry[] seen = StopLinkedList.newTable(2 * k + 1);
        StopLinkedList.put(seen, 0, 1);                 // the total of nothing, remainder 0, seen once
        long total = 0;
        int found = 0;
        for (int x : xs) {
            total += x;
            long rem = ((total % k) + k) % k;           // fold a negative remainder back into 0..k-1
            int before = StopLinkedList.get(seen, rem, 0);
            found += before;
            StopLinkedList.put(seen, rem, before + 1);
        }
        return found;
    }

    // Continuous Subarray Sum: a stretch of two or more whose sum divides by k. Keep the first place of each remainder.
    public static boolean hasDivisibleStretch(int[] xs, int k) {
        StopLinkedList.Entry[] first = StopLinkedList.newTable(2 * xs.length + 1);
        StopLinkedList.put(first, 0, 0);
        long total = 0;
        for (int i = 0; i < xs.length; i++) {
            total += xs[i];
            long rem = total % k;
            int at = StopLinkedList.get(first, rem, -1);
            if (at >= 0 && i + 1 - at >= 2) return true;
            if (at < 0) StopLinkedList.put(first, rem, i + 1);
        }
        return false;
    }

    // Matrix Block Sum: each cell gets the total of the block within k of it, cut at the edges.
    public static int[][] blockSums(int[][] g, int k) {
        long[][] p = corners(g);
        int h = g.length, w = g[0].length;
        int[][] out = new int[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                out[r][c] = (int) block(p, Math.max(0, r - k), Math.max(0, c - k), Math.min(h - 1, r + k), Math.min(w - 1, c + k));
            }
        }
        return out;
    }

    // Count Submatrices with Top-Left Element and Sum Less Than k: the corner totals themselves.
    public static int cornersAtMost(int[][] g, long k) {
        long[][] p = corners(g);
        int found = 0;
        for (int r = 1; r < p.length; r++) {
            for (int c = 1; c < p[0].length; c++) if (p[r][c] <= k) found++;
        }
        return found;
    }

    // Number of Submatrices That Sum to Target: fix the top and bottom rows; the columns become one row of totals.
    public static int submatricesWithSum(int[][] g, int target) {
        long[][] p = corners(g);
        int h = g.length, w = g[0].length, found = 0;
        for (int top = 0; top < h; top++) {
            for (int bottom = top; bottom < h; bottom++) {
                int[] cols = new int[w];
                for (int c = 0; c < w; c++) cols[c] = (int) block(p, top, c, bottom, c);
                found += PrefixSumWithHashMap.count(cols, target);
            }
        }
        return found;
    }

    // Maximum Side Length of a Square with Sum at most a threshold: try each corner and grow while it fits.
    public static int largestSquareAtMost(int[][] g, long threshold) {
        long[][] p = corners(g);
        int h = g.length, w = g[0].length, best = 0;
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                while (r + best < h && c + best < w && block(p, r, c, r + best, c + best) <= threshold) best++;
            }
        }
        return best;
    }

    // The park: 200 rows by 300 bays, hours this month, made up.
    public static int[][] park() {
        int[][] g = new int[200][300];
        for (int r = 0; r < 200; r++) for (int c = 0; c < 300; c++) g[r][c] = (r * 31 + c * 17 + r * c) % 97;
        return g;
    }

    // The 5,000 questions, made up: each a block somewhere in the park.
    public static int[] question(int i) {
        int r1 = (i * 37) % 150, c1 = (i * 53) % 200;
        int r2 = r1 + (i * 11) % 50, c2 = c1 + (i * 13) % 100;
        return new int[]{r1, c1, r2, c2};
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] g = park();
        long[][] p = corners(g);
        long[][] rows = rowPrefixes(g);
        long walked = 0, byRows = 0, byCorners = 0, sum = 0;
        for (int i = 0; i < 5_000; i++) {
            int[] q = question(i);
            rounds = 0;
            long a = blockByWalking(g, q[0], q[1], q[2], q[3]);
            walked += rounds;
            rounds = 0;
            long b = blockByRows(rows, q[0], q[1], q[2], q[3]);
            byRows += rounds;
            rounds = 0;
            long c = block(p, q[0], q[1], q[2], q[3]);
            byCorners += rounds;
            assert a == b && b == c;
            sum += c;
        }
        assert walked == WALKED && byRows == ROWREADS && byCorners == 20_000 && sum == TOTAL;
        assert block(p, 0, 0, 199, 299) == PARK;
        int[][] tiny = {{3, 0, 1, 4, 2}, {5, 6, 3, 2, 1}, {1, 2, 0, 1, 5}, {4, 1, 0, 1, 7}, {1, 0, 3, 0, 5}};
        long[][] tp = corners(tiny);
        assert block(tp, 2, 1, 4, 3) == 8 && block(tp, 1, 1, 2, 2) == 11 && block(tp, 1, 2, 2, 4) == 12;
        assert countDivisible(new int[]{4, 5, 0, -2, -3, 1}, 5) == 7 && countDivisible(new int[]{5}, 9) == 0;
        int[] rowHours = g[40];
        assert countDivisible(rowHours, 24) == DAYRUNS;
        assert hasDivisibleStretch(new int[]{23, 2, 4, 6, 7}, 6) && !hasDivisibleStretch(new int[]{23, 2, 6, 4, 7}, 13);
        assert hasDivisibleStretch(new int[]{5, 0, 0, 0}, 3) && !hasDivisibleStretch(new int[]{0}, 1);
        int[][] bs = blockSums(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}, 1);
        assert bs[0][0] == 12 && bs[0][1] == 21 && bs[1][1] == 45 && bs[2][2] == 28;
        assert cornersAtMost(new int[][]{{7, 6, 3}, {6, 6, 1}}, 18) == 4;
        assert cornersAtMost(new int[][]{{7, 2, 9}, {1, 5, 0}, {2, 6, 6}}, 20) == 6;
        assert submatricesWithSum(new int[][]{{0, 1, 0}, {1, 1, 1}, {0, 1, 0}}, 0) == 4;
        assert submatricesWithSum(new int[][]{{1, -1}, {-1, 1}}, 0) == 5;
        assert largestSquareAtMost(new int[][]{{1, 1, 3, 2, 4, 3, 2}, {1, 1, 3, 2, 4, 3, 2}, {1, 1, 3, 2, 4, 3, 2}}, 4) == 2;
        assert largestSquareAtMost(new int[][]{{2, 2, 2, 2, 2}, {2, 2, 2, 2, 2}, {2, 2, 2, 2, 2}}, 1) == 0;
    }
    static final long WALKED = 6_200_000L, ROWREADS = 255_000L, TOTAL = 297_948_861L, PARK = 2_883_962L, DAYRUNS = 2_217L;

    public static void main(String[] args) {
        int[][] g = park();
        long[][] p = corners(g);
        long walked = 0, byRows = 0, sum = 0;
        long[][] rows = rowPrefixes(g);
        for (int i = 0; i < 5_000; i++) {
            int[] q = question(i);
            rounds = 0; blockByWalking(g, q[0], q[1], q[2], q[3]); walked += rounds;
            rounds = 0; blockByRows(rows, q[0], q[1], q[2], q[3]); byRows += rounds;
            sum += block(p, q[0], q[1], q[2], q[3]);
        }
        System.out.println("walked " + walked + ", by rows " + byRows + ", total " + sum + ", park " + block(p, 0, 0, 199, 299)
            + ", day runs on row 40 " + countDivisible(g[40], 24));
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| A row's running totals | prefix-sum-array | `PrefixSumArray.prefixes` |
| A stretch from two running totals | prefix-sum-array | `PrefixSumArray.rangeSum` |
| A grid read by row and column | grid-of-boxes | — |
| Only the remainder matters | modular-arithmetic | — |
| Count stretches by remembering running totals | prefix-sum-with-hash-map | `PrefixSumWithHashMap.count` |
| The first try: walk the block | new | `Stop2dPrefixSum.blockByWalking` |
| Two reads per row of the block | new | `Stop2dPrefixSum.blockByRows` |
| Corner totals in one pass | new | `Stop2dPrefixSum.corners` |
| Any block in four looks | new | `Stop2dPrefixSum.block` |
| Runs whose total divides by k | new | `Stop2dPrefixSum.countDivisible` |
| A divisible run of two or more | new | `Stop2dPrefixSum.hasDivisibleStretch` |
| Every cell's nearby block | new | `Stop2dPrefixSum.blockSums` |
| Corner totals at most k | new | `Stop2dPrefixSum.cornersAtMost` |
| Blocks with a given total | new | `Stop2dPrefixSum.submatricesWithSum` |
| The largest square that fits | new | `Stop2dPrefixSum.largestSquareAtMost` |

## What it costs

Filling the corner table reads each of the 60,000 bays once and keeps 60,501 numbers. After that, each of the 5,000 questions takes four looks, 20,000 in all, against 6,200,000 bays walked and 255,000 reads by rows. Counting the runs of whole days along a row of n bays is one pass with a table of at most 24 remainders, instead of n(n+1)/2 totals to test.

## Where it came from

Summed-area tables were introduced for texture mapping in computer graphics by Franklin Crow in 1984 [label: documented] [src: F. C. Crow, Summed-area tables for texture mapping, SIGGRAPH 1984].

The same table was reintroduced as the "integral image" for fast face detection by Paul Viola and Michael Jones [label: documented] [src: P. Viola and M. Jones, Rapid object detection using a boosted cascade of simple features, CVPR 2001].

Counting divisible stretches by matching remainders of running totals is a folk exercise of programming contests; who first wrote it down is not recorded [label: folklore].

## Unlocked

- LC 304 Range Sum Query 2D - Immutable · anchor
- LC 974 Subarray Sums Divisible by K · anchor
- LC 1738 Find Kth Largest XOR Coordinate Value · structure
- LC 3212 Count Submatrices With Equal Frequency of X and Y · structure
- LC 523 Continuous Subarray Sum · constraint
- LC 1314 Matrix Block Sum · constraint
- LC 1590 Make Sum Divisible by P · constraint
- LC 2845 Count of Interesting Subarrays · constraint
- LC 3070 Count Submatrices with Top-Left Element and Sum Less Than k · constraint
- LC 3729 Count Distinct Subarrays Divisible by K in Sorted Array · constraint
- LC 4063 Longest Subarray Divisible by K with At Most One Negation I · constraint
- LC 4064 Longest Subarray Divisible by K with At Most One Negation II · constraint
- LC 363 Max Sum of Rectangle No Larger Than K · combo
- LC 1292 Maximum Side Length of a Square with Sum Less than or Equal to Threshold · combo
- LC 2132 Stamping the Grid · combo
- LC 1074 Number of Submatrices That Sum to Target · combo
- LC 1444 Number of Ways of Cutting a Pizza · combo
- LC 2536 Increment Submatrices by One · structure

## The hook

With the repair blocks chosen, the manager marks them closed on the map, and a new worry appears. Lorries can only drive between open bays that touch, and the closed blocks may have cut the park into pieces that no lorry can drive between. How many separate pieces are there now, and which bays belong to each? Totals will not tell her that. She needs a way to start at one open bay, mark everything reachable from it, and count how many fresh starts it takes to mark the whole park.
