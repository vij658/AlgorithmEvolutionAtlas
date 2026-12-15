---
stop: closest-pair-of-points
title: Closest pair of points
class: ClosestPairOfPoints
builds_on: recursion sort-the-row
ideas: I-A0794
borrows:
status: draft
date: 2026-12-15
---

## The scene

The volunteers camp for the summer fair, and the safety officer marks every tent on a map in steps of ten centimetres. The first camp is a long strip beside the river, 50 metres across and 1.6 kilometres long, with 3,000 tents. The officer wants the two tents closest together, because they may be too close for safety. Next comes the main field, 1.6 kilometres square, with 5,000 tents, and the state fair with 100,000 tents on the same field. Measuring every pair of 100,000 tents means about five billion measures.


## In hand

- **Recursion** (`Recursion`): solve a smaller copy of the same problem; `mergeSort` sorts a stretch by halves, `merge` joins two sorted rows, and `compares` counts the comparisons.
- **Sort the row** (`SortTheRow`): `sorted` returns a row in rising order with the library's sort.


## First try

Measure every pair of tents. For the 3,000 tents on the river strip that is 4,498,500 measures, and the closest two are one step apart, squared distance 1. A quicker idea is to sort the tents from west to east and measure each tent only against the next 8 in that row, since tents close together should sit close in the row. On the river strip that gives the right answer after 23,964 measures.


## The wall

Every pair grows with the square of the tents: five billion measures for the state fair. Sorting by east and looking only at row neighbours is fast but not safe. On the narrow strip many tents share almost the same east value while lying far apart to the north, so the true closest pair can be more than 8 places apart in the row. On 100 strips of 2,000 tents it gave the wrong answer 4 times, and no window size is always enough.


## The turn

Split the tents sorted by east into a west half and an east half, and find the closest pair in each half the same way. Let d be the better of the two. A closer pair would have to cross the dividing line, so both tents lie in the strip less than d from the line. Have each half come back sorted by north, merged as in merge sort, and walk the strip in north order: each tent need only be measured against the tents just above it that are less than d further north. Only a handful ever are, because the halves' tents are at least d apart.


## The tool

```java
public class ClosestPairOfPoints {
    public static long measured;                         // distances measured
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // Tents on the field, {east, north} in metres, below the field's width and length (at most 16,384).
    public static int[][] tents(int n, int width, int length, long start) {
        seed = start;
        int[][] t = new int[n][];
        for (int i = 0; i < n; i++) t[i] = new int[] {next(width), next(length)};
        return t;
    }

    // Distance squared, so no square roots are needed to compare.
    public static long gap(int[] a, int[] b) {
        measured++;
        long dx = a[0] - b[0], dy = a[1] - b[1];
        return dx * dx + dy * dy;
    }

    // Measure every pair.
    public static long byAllPairs(int[][] t) {
        long best = Long.MAX_VALUE;
        for (int i = 0; i < t.length; i++)
            for (int j = i + 1; j < t.length; j++) best = Math.min(best, gap(t[i], t[j]));
        return best;
    }

    // Places sorted by east, each east value packed with its place (places below 131,072).
    public static int[] byEast(int[][] t) {
        int[] keys = new int[t.length];
        for (int i = 0; i < t.length; i++) keys[i] = t[i][0] << 17 | i;
        int[] order = SortTheRow.sorted(keys);
        for (int i = 0; i < order.length; i++) order[i] &= (1 << 17) - 1;
        return order;
    }

    // The first try: sort by east and measure each tent only against the next few in that row.
    public static long byNeighboursInRow(int[][] t, int few) {
        int[] order = byEast(t);
        long best = Long.MAX_VALUE;
        for (int i = 0; i < order.length; i++)
            for (int j = i + 1; j <= i + few && j < order.length; j++) best = Math.min(best, gap(t[order[i]], t[order[j]]));
        return best;
    }

    // The turn: split the row sorted by east in halves and solve each half the same way. The closest pair
    // is then inside a half, or crosses the line, and a crossing pair lies in the strip less than the best
    // distance from the line. Each half also comes back sorted by north (merged as in merge sort), so the
    // strip is in north order and each tent is measured only against the few above it that are closer
    // in north than the best so far.
    static long best;

    public static long closest(int[][] t) {
        best = Long.MAX_VALUE;
        int[] order = byEast(t);
        split(t, order, 0, order.length);
        return best;
    }

    // Returns the tents of order[lo..hi) as north-place keys in rising north order.
    static int[] split(int[][] t, int[] order, int lo, int hi) {
        if (hi - lo <= 3) {
            int[] keys = new int[hi - lo];
            for (int i = lo; i < hi; i++) {
                keys[i - lo] = t[order[i]][1] << 17 | order[i];
                for (int j = i + 1; j < hi; j++) best = Math.min(best, gap(t[order[i]], t[order[j]]));
            }
            return Recursion.mergeSort(keys);
        }
        int mid = (lo + hi) >>> 1;
        long line = t[order[mid]][0];
        int[] byNorth = Recursion.merge(split(t, order, lo, mid), split(t, order, mid, hi));
        int[] strip = new int[byNorth.length];
        int s = 0;
        for (int k : byNorth) {
            long dx = t[k & ((1 << 17) - 1)][0] - line;
            if (dx * dx < best) strip[s++] = k & ((1 << 17) - 1);
        }
        for (int i = 0; i < s; i++)
            for (int j = i + 1; j < s; j++) {
                long dy = t[strip[j]][1] - t[strip[i]][1];
                if (dy * dy >= best) break;
                best = Math.min(best, gap(t[strip[i]], t[strip[j]]));
            }
        return byNorth;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert closest(new int[][] {{0, 0}, {10, 10}, {3, 4}, {20, 0}}) == 25;
        assert closest(new int[][] {{5, 5}, {5, 5}, {100, 100}}) == 0;
        assert closest(new int[][] {{0, 0}, {1000, 1}}) == 1000001;
        for (long s = 1; s <= 200; s++) {
            int[][] t = tents(2 + (int) (s % 60), 1 + (int) (s * 37 % 500), 1 + (int) (s * 53 % 700), s);
            assert closest(t) == byAllPairs(t);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] t = tents(3_000, 500, 16_000, 2071);
        measured = 0;
        long all = byAllPairs(t);
        long allMeasured = measured;
        measured = 0;
        long row = byNeighboursInRow(t, 8);
        long rowMeasured = measured;
        measured = 0;
        Recursion.compares = 0;
        long split = closest(t);
        System.out.println("3000 tents: closest squared " + all + " after " + allMeasured + " measures; next 8 in row "
            + row + " (" + rowMeasured + "); halves " + split + " after " + measured + " measures and "
            + Recursion.compares + " merge compares");
        int misses = 0;
        for (long s = 1; s <= 100; s++) {
            int[][] small = tents(2000, 500, 16_000, 3000 + s);
            if (byNeighboursInRow(small, 8) != closest(small)) misses++;
        }
        System.out.println("100 fields of 2000 tents: next 8 in row wrong on " + misses);
        int[][] fair = tents(5_000, 16_000, 16_000, 2072);
        measured = 0;
        long f = closest(fair);
        System.out.println("5000 tents on the open field: closest squared " + f + " after " + measured + " measures");
        int[][] whole = tents(100_000, 16_000, 16_000, 2073);
        measured = 0;
        Recursion.compares = 0;
        long w = closest(whole);
        System.out.println("100000 tents: closest squared " + w + " after " + measured + " measures and "
            + Recursion.compares + " merge compares");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Sort a short stretch by halves | recursion | `Recursion.mergeSort` |
| Join two sorted rows | recursion | `Recursion.merge` |
| Sort a row with the library | sort-the-row | `SortTheRow.sorted` |
| The tents on the map | new | `ClosestPairOfPoints.tents` |
| Distance squared, counted | new | `ClosestPairOfPoints.gap` |
| First try: measure every pair | new | `ClosestPairOfPoints.byAllPairs` |
| Places sorted from west to east | new | `ClosestPairOfPoints.byEast` |
| First try: next few in the row | new | `ClosestPairOfPoints.byNeighboursInRow` |
| Split, solve the halves, check the strip | new | `ClosestPairOfPoints.closest` |


## What it costs

On the river strip the halves found the same squared distance of 1 with 2,953 measures and 30,946 merge comparisons, against 4,498,500 measures for every pair. The 5,000 tents on the main field took 3,885 measures for a squared distance of 10. The 100,000 tents took 96,625 measures and 1,536,428 merge comparisons, and two tents there share the same spot. The work is about n log n: one sort, then merges and a short strip at each level.


## Where it came from

The divide and conquer method for the closest pair of points in the plane was given by Shamos and Hoey, with its n log n bound [label: documented] [src: M. I. Shamos and D. Hoey, Closest-point problems, 16th Annual Symposium on Foundations of Computer Science, 1975].

Returning each half sorted by the second coordinate, so the strip needs no sort of its own, is the usual textbook form [label: folklore].


## Unlocked

- LC 2613 Beautiful Pairs · anchor


## The hook

At the fair the volunteers climb the bell tower, one or two stairs at a time. Each stair has a fee painted on it, paid when you step on it, and you may start on the first or the second stair. The tower has 100,000 stairs. Trying every way up doubles the choices at every stair. Which way up costs least, and how can it be found in one climb?
