---
stop: brick-wall-counting
title: Brick wall counting
class: BrickWallCounting
builds_on: prefix-sum-array frequency-counting
ideas: I-A0659
borrows:
status: draft
date: 2026-12-16
---

## The scene

The builder must drill a straight vertical channel down through a garden wall for a new water pipe. The wall is 500 rows of bricks, each row 2,000 units long, with bricks of different widths from 1 to 20 units. Drilling through the mortar joint between two bricks is easy, but drilling through a brick cracks it and it must be replaced. The builder wants the place along the wall that cuts the fewest bricks, before the crew arrives on Monday.


## In hand

From stop 15 (prefix sum array) the running totals of a row, written once and read many times. From stop 25 (frequency counting) the tally of how many times each value appears, one box per value.


## First try

For every place along the wall where the line could go, walk along each row adding brick widths until the running width reaches the place or passes it. Passing it means the line cuts a brick in that row.


## The wall

Each of the 1,999 places walks every row from the left: 95,519,366 bricks read in all. A longer wall means more places and longer rows to walk, so the work grows with the square of the wall's length.


## The turn

The line misses a row's bricks only at that row's joints, and the joints are exactly the row's running widths. So write out each row's running widths once and tally how many rows have a joint at each place. The best place is where the tally is highest, and the line cuts every other row. That reads each brick once: 94,789 joints tallied, and the line cuts 431 bricks.


## The tool

```java
public class BrickWallCounting {
    public static long looks;                            // bricks or edges handled, so we can count the work

    // A wall of rows of bricks, each brick 1 to 20 units wide, every row exactly width units long.
    public static int[][] wall(int rows, int width, long seed) {
        int[][] w = new int[rows][];
        long x = seed;
        for (int r = 0; r < rows; r++) {
            int[] row = new int[width];
            int n = 0, used = 0;
            while (used < width) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                int brick = Math.min(1 + (int) ((x >>> 33) % 20), width - used);
                row[n++] = brick;
                used += brick;
            }
            w[r] = new int[n];
            System.arraycopy(row, 0, w[r], 0, n);
        }
        return w;
    }

    private static int width(int[] row) { int s = 0; for (int b : row) s += b; return s; }

    // The first try: for every place the line could go, walk along each row adding brick widths until the
    // running width reaches the place or passes it. Passing means the line cuts a brick there.
    public static int fewestCutByTrying(int[][] w) {
        int width = width(w[0]), best = w.length;
        for (int place = 1; place < width; place++) {
            int cut = 0;
            for (int[] row : w) {
                int at = 0, i = 0;
                while (at < place) { at += row[i++]; looks++; }
                if (at > place) cut++;
            }
            best = Math.min(best, cut);
        }
        return best;
    }

    // The turn: the line misses a row's bricks exactly at that row's running widths. So write out each row's
    // running widths once, tally how many rows have an edge at each place, and the line goes where the tally
    // is highest; it cuts the other rows.
    public static int fewestCut(int[][] w) {
        int width = width(w[0]), edgesInAll = 0;
        for (int[] row : w) edgesInAll += row.length - 1;
        int[] edges = new int[edgesInAll];
        int k = 0;
        for (int[] row : w) {
            long[] running = PrefixSumArray.prefixes(row);
            for (int i = 1; i < row.length; i++) { edges[k++] = (int) running[i]; looks++; }
        }
        int[] atPlace = FrequencyCounting.tally(edges, 0, width + 1);
        int most = 0;
        for (int c : atPlace) most = Math.max(most, c);
        return w.length - most;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 554: [[1,2,2,1],[3,1,2],[1,3,2],[2,4],[3,1,2],[1,3,1,1]] gives 2; [[1],[1],[1]] gives 3.
        int[][] w = {{1, 2, 2, 1}, {3, 1, 2}, {1, 3, 2}, {2, 4}, {3, 1, 2}, {1, 3, 1, 1}};
        assert fewestCut(w) == 2 && fewestCutByTrying(w) == 2;
        assert fewestCut(new int[][] {{1}, {1}, {1}}) == 3 && fewestCutByTrying(new int[][] {{1}, {1}, {1}}) == 3;
        for (long seed = 1; seed <= 20; seed++) {
            int[][] t = wall(30, 60, seed);
            assert fewestCut(t) == fewestCutByTrying(t);
        }
        int[][] big = wall(500, 2_000, 2026L);
        looks = 0; int slow = fewestCutByTrying(big); long walked = looks;
        looks = 0; int fast = fewestCut(big); long tallied = looks;
        assert slow == fast;
        assert fast == 431 && walked == 95_519_366 && tallied == 94_789;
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
| A row's running widths | prefix-sum-array | `PrefixSumArray.prefixes` |
| Tally the joints at each place | frequency-counting | `FrequencyCounting.tally` |
| The garden wall | new | `BrickWallCounting.wall` |
| First try: every place, every row | new | `BrickWallCounting.fewestCutByTrying` |
| Running widths and a tally | new | `BrickWallCounting.fewestCut` |


## What it costs

One step per brick to write the running widths and tally them, so time in step with the number of bricks, and one box per place along the wall.


## Where it came from

Counting joints at each running width to find the best cut is a known programming exercise with no single first source [label: folklore].


## Unlocked

- LC 554 Brick Wall · anchor


## The hook

Twelve colleagues draw names for a gift exchange, and the draw counts only if nobody draws their own name. The organiser wonders how many good draws there are. Writing out every draw goes past a hundred million even for twelve, and the office party next year will have a million names in the hat. Is there a rule?
