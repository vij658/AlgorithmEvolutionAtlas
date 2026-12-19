---
stop: search-sorted-2d-matrix-staircase
title: Search sorted 2D matrix staircase
class: SearchSorted2dMatrixStaircase
builds_on: grid-of-boxes
ideas: I-A0051
borrows: ArrayList List IntBinaryOperator
status: draft
date: 2026-12-16
---

## The scene

The freight rate card is a grid of 2,000 rows by 2,000 columns, four million prices. Prices rise from left to right along every row, for longer distances, and from top to bottom down every column, for heavier loads. A clerk is asked whether the exact price of 5,414 appears anywhere on the card, because a customer was quoted that figure and the clerk wants to find which load and distance it came from. The customer is waiting on the phone line.


## In hand

From stop 14 (grid of boxes) a grid kept as rows of boxes, read by row and column. From the binary search stops, the habit of ruling out a whole part of a sorted row with one look.


## First try

Read the card box by box, row after row from the top-left corner, comparing each price with 5,414, until the price turns up or the last box of the last row has been read.


## The wall

That reads 853,987 prices before 5,414 turns up, and a price not on the card means reading all four million. Halving one row at a time helps a little, but it still has to try each of the 2,000 rows, because the price could be in any of them.


## The turn

Start at the top-right corner. Everything below it in its column is larger, and everything to its left in its row is smaller. If the price there is too large, the whole column is too large, so step left. If it is too small, the whole row is too small, so step down. Each look rules out a row or a column, and the walk goes down a staircase from the corner. It finds 5,414 after 440 looks, and never takes more than 4,000.


## The tool

```java
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntBinaryOperator;

public class SearchSorted2dMatrixStaircase {
    public static long looks;                            // boxes looked at, so we can count the work

    // The rate card: every row rises to the right and every column rises downward. Each box is the larger of the
    // box above and the box to its left, plus 0 to 3.
    public static int[][] rateCard(int rows, int cols, long seed) {
        int[][] g = new int[rows][cols];
        long x = seed;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                int up = r > 0 ? g[r - 1][c] : 0, left = c > 0 ? g[r][c - 1] : 0;
                g[r][c] = Math.max(up, left) + (int) ((x >>> 33) % 4);
            }
        return g;
    }

    // The first try: look at every box.
    public static boolean containsByScanning(int[][] g, int target) {
        for (int[] row : g)
            for (int v : row) { looks++; if (v == target) return true; }
        return false;
    }

    // The turn: start at the top-right corner. Everything below it in its column is larger and everything to
    // its left in its row is smaller. Too large: the whole column is too large, step left. Too small: the whole
    // row is too small, step down. Each look rules out a row or a column.
    public static boolean contains(int[][] g, int target) {
        int r = 0, c = g.length == 0 ? -1 : g[0].length - 1;
        while (r < g.length && c >= 0) {
            looks++;
            if (g[r][c] == target) return true;
            if (g[r][c] > target) c--; else r++;
        }
        return false;
    }

    // Rows and columns that fall instead of rise: walk the staircase between the negatives and the rest,
    // from the bottom-left corner, adding a whole row's negatives at each step up.
    public static int countNegatives(int[][] g) {
        int r = g.length - 1, c = 0, count = 0;
        while (r >= 0 && c < g[0].length) {
            if (g[r][c] < 0) { count += g[0].length - c; r--; } else c++;
        }
        return count;
    }

    // Pairs x, y from 1 to 1,000 with f(x, y) = z, for an f that rises in both: the same staircase, x up from 1
    // and y down from 1,000.
    public static List<int[]> pairsWithValue(IntBinaryOperator f, int z) {
        List<int[]> out = new ArrayList<>();
        int x = 1, y = 1_000;
        while (x <= 1_000 && y >= 1) {
            int v = f.applyAsInt(x, y);
            if (v == z) out.add(new int[] {x++, y--});
            else if (v > z) y--; else x++;
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 240.
        int[][] m = {{1, 4, 7, 11, 15}, {2, 5, 8, 12, 19}, {3, 6, 9, 16, 22}, {10, 13, 14, 17, 24}, {18, 21, 23, 26, 30}};
        assert contains(m, 5) && !contains(m, 20) && containsByScanning(m, 5) && !containsByScanning(m, 20);
        // LC 1351.
        assert countNegatives(new int[][] {{4, 3, 2, -1}, {3, 2, 1, -1}, {1, 1, -1, -2}, {-1, -1, -2, -3}}) == 8;
        assert countNegatives(new int[][] {{3, 2}, {1, 0}}) == 0;
        // LC 1237: x + y = 5 gives four pairs; x * y = 5 gives two.
        assert pairsWithValue((a, b) -> a + b, 5).size() == 4 && pairsWithValue((a, b) -> a * b, 5).size() == 2;
        int[][] card = rateCard(2_000, 2_000, 2026L);
        for (int t = 0; t < 400; t += 7) assert contains(card, t) == containsByScanning(card, t);
        int target = card[1_234][987] + 1;
        looks = 0; boolean slow = containsByScanning(card, target); long sl = looks;
        looks = 0; boolean fast = contains(card, target); long fl = looks;
        assert target == 5_414 && slow && fast && sl == 853_987 && fl == 440;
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
| Build the rate card | new | `SearchSorted2dMatrixStaircase.rateCard` |
| First try: read every box | new | `SearchSorted2dMatrixStaircase.containsByScanning` |
| The staircase from the top-right corner | new | `SearchSorted2dMatrixStaircase.contains` |
| Count the negatives below the staircase | new | `SearchSorted2dMatrixStaircase.countNegatives` |
| Pairs giving a value, by the same staircase | new | `SearchSorted2dMatrixStaircase.pairsWithValue` |


## What it costs

At most one look per row plus one per column, so time in step with the rows plus the columns, and nothing to keep but the two positions.


## Where it came from

The staircase search of a matrix sorted by rows and columns is a classic interview exercise, discussed by Bird among others [label: documented] [src: Bird, Improving saddleback search, Mathematics of Program Construction, 2006].


## Unlocked

- LC 240 Search a 2D Matrix II · anchor
- LC 1237 Find Positive Integer Solution for a Given Equation · structure
- LC 1428 Leftmost Column with at Least a One · structure
- LC 1351 Count Negative Numbers in a Sorted Matrix · constraint


## The hook

The year's delivery log holds a million records sorted by day, with thousands on the busy days of December. The auditor wants the first and the last record of day 350, to print that stretch of the log. Finding one record of the day is quick. Walking out from it to both ends of the day is not. Can the ends be found directly?
