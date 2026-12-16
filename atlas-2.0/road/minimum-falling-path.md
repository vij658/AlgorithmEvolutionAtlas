---
stop: minimum-falling-path
title: Minimum falling path
class: MinimumFallingPath
builds_on: unique-paths
ideas: I-A0430
borrows:
status: draft
date: 2026-12-16
---

## The scene

A factory plans 400 shifts in a row, and each of its 400 crews has quoted its own price, from 100 to 999, for each shift. One crew works each shift. The union rule says no crew may work two shifts in a row, so the crew on each shift must differ from the crew on the shift before. The planner wants the cheapest rota that covers all 400 shifts, to set against the budget the owners approved for the coming season.


## In hand

From stop 87 (unique paths) a table filled row by row, where each box holds its own cost plus the best of the boxes it can be reached from, and the falling path down a grid where each step goes straight down or one column to the side.


## First try

Fill the table shift by shift. The best total ending with crew c on a shift is its own price plus the cheapest total on the shift before by any other crew, found by reading all the other crews of that shift.


## The wall

Each of the 400 crews on each shift reads the 400 totals of the shift before, so the rota costs 63,840,000 comparisons. The work grows with the cube of the size, though every box only wants one number from the row above it.


## The turn

For crew c, the cheapest other crew on the shift before is simply the cheapest crew of that shift, unless that crew is c itself, and then it is the second cheapest. So each shift keeps just two totals and the crew of the cheaper one, and each box reads those instead of the whole row. The rota takes 160,000 comparisons and gives the same least cost, 40,772.


## The tool

```java
public class MinimumFallingPath {
    public static long work;                             // costs compared, so we can count the work

    // The rota: cost[s][c] is what crew c charges to work shift s.
    public static int[][] rota(int n, long seed) {
        int[][] cost = new int[n][n];
        long x = seed;
        for (int s = 0; s < n; s++)
            for (int c = 0; c < n; c++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                cost[s][c] = 100 + (int) ((x >>> 33) % 900);
            }
        return cost;
    }

    // The old falling path, where each step goes to the same column or a neighbouring one.
    public static int straightOrDiagonal(int[][] g) {
        return UniquePaths.quickestWayDown(g);
    }

    // The first try: the best total ending with crew c on shift s is its own cost plus the cheapest total
    // on the shift before by any other crew, found by reading every other crew of that shift.
    public static int leastByScanning(int[][] cost) {
        int n = cost.length;
        int[] above = cost[0].clone();
        for (int s = 1; s < n; s++) {
            int[] here = new int[n];
            for (int c = 0; c < n; c++) {
                int best = Integer.MAX_VALUE;
                for (int d = 0; d < n; d++) {
                    work++;
                    if (d != c) best = Math.min(best, above[d]);
                }
                here[c] = cost[s][c] + (n == 1 ? 0 : best);
            }
            above = here;
        }
        int least = above[0];
        for (int v : above) least = Math.min(least, v);
        return least;
    }

    // The turn: the cheapest other crew on the shift before is always the cheapest crew of that shift,
    // unless it is crew c itself, and then it is the second cheapest. Keep just those two totals.
    public static int least(int[][] cost) {
        int n = cost.length;
        if (n == 1) return cost[0][0];
        int first = 0, second = 0, firstCrew = -1;       // before shift 0 every total is 0
        for (int s = 0; s < n; s++) {
            int nFirst = Integer.MAX_VALUE, nSecond = Integer.MAX_VALUE, nCrew = -1;
            for (int c = 0; c < n; c++) {
                work++;
                int total = cost[s][c] + (c == firstCrew ? second : first);
                if (total < nFirst) { nSecond = nFirst; nFirst = total; nCrew = c; }
                else if (total < nSecond) nSecond = total;
            }
            first = nFirst; second = nSecond; firstCrew = nCrew;
        }
        return first;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 931: [[2,1,3],[6,5,4],[7,8,9]] gives 13. LC 1289: [[1,2,3],[4,5,6],[7,8,9]] gives 13, [[7]] gives 7.
        assert straightOrDiagonal(new int[][] {{2, 1, 3}, {6, 5, 4}, {7, 8, 9}}) == 13;
        assert least(new int[][] {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}) == 13;
        assert leastByScanning(new int[][] {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}) == 13;
        assert least(new int[][] {{7}}) == 7 && leastByScanning(new int[][] {{7}}) == 7;
        for (long seed = 1; seed <= 30; seed++) {
            int[][] g = rota(2 + (int) (seed % 7), seed);
            assert least(g) == leastByScanning(g);
        }
        int[][] big = rota(400, 2026L);
        work = 0; int slow = leastByScanning(big); long scanned = work;
        work = 0; int fast = least(big); long kept = work;
        assert slow == fast && fast == 40_772 && straightOrDiagonal(big) == 103_348;
        assert scanned == 63_840_000 && kept == 160_000;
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
| The falling path, straight or to the side | unique-paths | `UniquePaths.quickestWayDown` |
| The quoted prices | new | `MinimumFallingPath.rota` |
| The old rule, straight or diagonal | new | `MinimumFallingPath.straightOrDiagonal` |
| First try: read every other crew | new | `MinimumFallingPath.leastByScanning` |
| Keep the two cheapest totals | new | `MinimumFallingPath.least` |


## What it costs

One look at each price, so time in step with the shifts times the crews, and three numbers carried from one shift to the next: the cheapest total, the second cheapest and the crew of the cheapest.


## Where it came from

Keeping the best and second best of the previous row to skip one column is a common dynamic programming trick with no single first source [label: folklore].


## Unlocked

- LC 931 Minimum Falling Path Sum · anchor
- LC 1289 Minimum Falling Path Sum II · constraint


## The hook

A glazier cuts convex panes into triangles, and each corner of a pane has a number stamped on it. Each triangle costs the product of its three corner numbers. For a pane of 18 corners, which way of cutting into triangles costs the least, and can the program handle a pane of 300?
