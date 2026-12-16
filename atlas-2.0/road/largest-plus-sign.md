---
stop: largest-plus-sign
title: Largest plus sign
class: LargestPlusSign
builds_on: running-max-min-arrays
ideas: I-A0438
borrows:
status: draft
date: 2026-12-16
---

## The scene

A minefield map is a grid of 500 by 500 cells, each marked safe or not after the survey, with about one cell in 150 unsafe. The engineers want to lay out the largest plus sign of safe cells they can find: a centre cell and four straight arms of equal length, up, down, left and right, every cell of them safe, and none running off the map. The size of that plus decides where the new landing pads can go.


## In hand

From stop 62 (running max and min arrays) the habit of writing a running value into a box at every place, one pass from each end, and the distance from each letter of a row to the nearest copy of a chosen letter, worked out in exactly that way.


## First try

From every safe cell, grow the four arms one cell at a time, reading the four new cells at each step, until an arm meets an unsafe cell or the edge of the map. Keep the largest plus found.


## The wall

On a field this clear the arms grow long before they stop, and every centre measures its own arms again from scratch, though its neighbours just read the same cells. The first try reads 28,266,301 cells to find a plus of order 238.


## The turn

The plus at a cell is limited by the nearest unsafe cell, or the edge, in its row and in its column. Put an unsafe cell beyond each end, and the distance to the nearest one along each row and each column is the two running passes of stop 62. The plus at a cell is the smaller of its two distances. Four passes over the map, 1,004,000 cells read, and the same order of 238: a centre with arms of 237 cells.


## The tool

```java
public class LargestPlusSign {
    public static long work;                             // cells read, so we can count the work

    // The minefield: n rows of n cells, '1' safe and '0' not, about one cell in `every` unsafe.
    public static String[] field(int n, int every, long seed) {
        String[] g = new String[n];
        long x = seed;
        for (int r = 0; r < n; r++) {
            char[] row = new char[n];
            for (int c = 0; c < n; c++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                row[c] = (x >>> 33) % every == 0 ? '0' : '1';
            }
            g[r] = new String(row);
        }
        return g;
    }

    // The first try: from every safe cell, grow the four arms one cell at a time until one of them meets
    // an unsafe cell or the edge. The plus there has the arms reached so far.
    public static int largestByMeasuring(String[] g) {
        int n = g.length, best = 0;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                work++;
                if (g[r].charAt(c) == '0') continue;
                int k = 1;
                while (r - k >= 0 && r + k < n && c - k >= 0 && c + k < n
                        && safe(g, r - k, c) && safe(g, r + k, c) && safe(g, r, c - k) && safe(g, r, c + k)) k++;
                best = Math.max(best, k);
            }
        return best;
    }

    private static boolean safe(String[] g, int r, int c) {
        work++;
        return g[r].charAt(c) == '1';
    }

    // The turn: the plus at a cell is limited by the nearest unsafe cell or edge in its row and in its
    // column. Put an unsafe cell beyond each end, and the distance to the nearest '0' along each row and
    // each column is two running passes from stop 62. The plus is the smaller of the two distances.
    public static int largest(String[] g) {
        int n = g.length;
        int[][] across = new int[n][], down = new int[n][];
        for (int r = 0; r < n; r++) across[r] = RunningMaxMinArrays.distanceTo("0" + g[r] + "0", '0');
        for (int c = 0; c < n; c++) {
            char[] col = new char[n + 2];
            col[0] = '0';
            col[n + 1] = '0';
            for (int r = 0; r < n; r++) col[r + 1] = g[r].charAt(c);
            down[c] = RunningMaxMinArrays.distanceTo(new String(col), '0');
        }
        work += 4L * n * (n + 2);                        // two passes over every row and every column
        int best = 0;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) best = Math.max(best, Math.min(across[r][c + 1], down[c][r + 1]));
        return best;
    }

    // The grid as the puzzle gives it: n by n, all safe except the listed mines.
    public static String[] withMines(int n, int[][] mines) {
        char[][] g = new char[n][n];
        for (char[] row : g) for (int c = 0; c < n; c++) row[c] = '1';
        for (int[] m : mines) g[m[0]][m[1]] = '0';
        String[] out = new String[n];
        for (int r = 0; r < n; r++) out[r] = new String(g[r]);
        return out;
    }

    // Largest 1-Bordered Square: runs of ones ending at each cell, going left and going up, both running
    // values. A square with its corner at (r, c) needs runs that long on all four sides.
    public static int largestBorderedSquare(int[][] grid) {
        int h = grid.length, w = grid[0].length, best = 0;
        int[][] left = new int[h][w], up = new int[h][w];
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++)
                if (grid[r][c] == 1) {
                    left[r][c] = 1 + (c > 0 ? left[r][c - 1] : 0);
                    up[r][c] = 1 + (r > 0 ? up[r - 1][c] : 0);
                }
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++)
                for (int k = Math.min(left[r][c], up[r][c]); k > best; k--)
                    if (up[r][c - k + 1] >= k && left[r - k + 1][c] >= k) { best = k; break; }
        return best * best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // A 5 by 5 field with one mine at row 4, column 2 has a plus of order 2, a centre with arms
        // of one cell; a field that is one mine has none.
        assert largest(withMines(5, new int[][] {{4, 2}})) == 2 && largestByMeasuring(withMines(5, new int[][] {{4, 2}})) == 2;
        assert largest(withMines(1, new int[][] {{0, 0}})) == 0;
        // LC 1139: [[1,1,1],[1,0,1],[1,1,1]] gives 9, [[1,1,0,0]] gives 1.
        assert largestBorderedSquare(new int[][] {{1, 1, 1}, {1, 0, 1}, {1, 1, 1}}) == 9;
        assert largestBorderedSquare(new int[][] {{1, 1, 0, 0}}) == 1;
        for (long seed = 1; seed <= 30; seed++) {
            String[] g = field(1 + (int) (seed % 13), 3 + (int) (seed % 5), seed);
            assert largest(g) == largestByMeasuring(g);
        }
        String[] big = field(500, 150, 2026L);
        work = 0; int slow = largestByMeasuring(big); long measured = work;
        work = 0; int fast = largest(big); long passed = work;
        assert slow == fast && fast == 238 && measured == 28_266_301 && passed == 1_004_000;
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
| Distance to the nearest copy, two running passes | running-max-min-arrays | `RunningMaxMinArrays.distanceTo` |
| The survey map | new | `LargestPlusSign.field` |
| First try: grow the arms from every centre | new | `LargestPlusSign.largestByMeasuring` |
| The smaller of the row and column distances | new | `LargestPlusSign.largest` |
| A grid with listed mines | new | `LargestPlusSign.withMines` |
| Runs left and up for a square's border | new | `LargestPlusSign.largestBorderedSquare` |


## What it costs

Two passes along every row and every column, so time in step with the cells of the map, and two rows of distances for each row and each column kept at once.


## Where it came from

Measuring the run of ones in each of four directions with running passes, then taking the smallest, is a common grid exercise with no single first source [label: folklore].


## Unlocked

- LC 1139 Largest 1-Bordered Square · anchor


## The hook

Two friends play with a row of 26 piles of stones. On each turn a player takes some of the first piles left, at least one and at most twice the largest take so far. Both play their best. How many stones can the first player be sure of?
