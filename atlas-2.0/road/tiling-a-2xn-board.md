---
stop: tiling-a-2xn-board
title: Tiling a 2xn board
class: TilingA2xnBoard
builds_on: fibonacci-with-memo subsets-via-bitmask
ideas: I-A0526 I-A0496 I-A0495
borrows:
status: draft
date: 2026-12-15
---

## The scene

After the show, the groundskeeper lays a new walkway beside the field, two tiles wide and 30 tiles long. The tiles come in two kinds: dominoes, two squares long, which can stand across the walkway or lie flat along it, and L-shaped pieces of three squares that fill three corners of a two by two square. The groundskeeper wants to know how many different walkways there are, to see whether the pattern can change every day for the rest of the century. The art teacher asks a bigger question for the hall floor, eight squares by eight in dominoes. And the housing office has its own grid to fill: flats in a block, where quiet tenants dislike neighbours and lively ones enjoy them.


## In hand

From stop 67 (backtracking) placing pieces one at a time at the first open spot and lifting them on the way back. From stop 76 (Fibonacci with memo) the stairs rule, ways(n) = ways(n - 1) + ways(n - 2), with boxes. From stop 212 (subsets via bitmask) a set of rows written as the bits of one number.


## First try

Lay the walkway by backtracking. Find the first empty square, in the leftmost column that still has room, try each piece that fits there, go on, and lift the piece when the rest has been counted. Each finished walkway counts one.


## The wall

A walkway of 10 tiles has 1,255 layouts after 22,266 pieces tried. At 15 it has 65,501 after 1,162,404, and at 20 it has 3,418,626 after 60,668,460 pieces tried. Every layout is built separately, so the work grows with the count, which nearly doubles with each tile. The 30-tile walkway has more than nine billion layouts, and laying them one at a time is out of reach. Yet most of the laying repeats: two layouts that differ only in the first ten columns go on in exactly the same ways.


## The turn

Ask what a half-laid walkway passes on to the rest. Cut it between two columns: everything to the left is full, and a piece may stick out into the next column by one square. So all that matters is which squares of the next column are already covered, a set of rows written as bits, four sets for two rows. Keep a box for each set counting the ways to reach that cut. To move one column on, fill the column from each set with the pieces that fit, and add its count to the box of the set the pieces stick into. With dominoes alone and two rows this is the stairs rule of stop 76. With more rows it is the broken-profile method: the boundary between done and not done, kept as a mask, is the whole state.


## The tool

```java
public class TilingA2xnBoard {
    public static long calls;                            // pieces tried or boxes filled, to count the work

    // The pieces as cells (row, column) from the first empty cell, where the first empty cell is the one in
    // the leftmost column with room, topmost in that column. Every piece covers that cell.
    public static final int[][][] DOMINOES = {{{0, 0}, {1, 0}}, {{0, 0}, {0, 1}}};
    public static final int[][][] WITH_L = {{{0, 0}, {1, 0}}, {{0, 0}, {0, 1}},
        {{0, 0}, {1, 0}, {0, 1}}, {{0, 0}, {1, 0}, {1, 1}}, {{0, 0}, {0, 1}, {1, 1}}, {{0, 0}, {-1, 1}, {0, 1}}};

    // First try, backtracking as at stop 67: find the first empty cell, try every piece that fits there,
    // go on, and lift the piece when done. Counts every walkway one by one.
    public static long byLaying(int rows, int cols, int[][][] pieces) {
        return lay(new boolean[rows][cols], pieces);
    }

    static long lay(boolean[][] full, int[][][] pieces) {
        int rows = full.length, cols = full[0].length, r0 = -1, c0 = -1;
        for (int c = 0; c < cols && r0 < 0; c++)
            for (int r = 0; r < rows; r++) if (!full[r][c]) { r0 = r; c0 = c; break; }
        if (r0 < 0) return 1;
        long ways = 0;
        for (int[][] piece : pieces) {
            calls++;
            boolean fits = true;
            for (int[] d : piece) {
                int r = r0 + d[0], c = c0 + d[1];
                if (r < 0 || r >= rows || c >= cols || full[r][c]) { fits = false; break; }
            }
            if (!fits) continue;
            for (int[] d : piece) full[r0 + d[0]][c0 + d[1]] = true;
            ways += lay(full, pieces);
            for (int[] d : piece) full[r0 + d[0]][c0 + d[1]] = false;
        }
        return ways;
    }

    // The turn: go column by column. All a half-laid floor passes on is which cells of the next column are
    // already covered, a set of rows written as bits, as at stop 212. Box [mask] counts the ways to reach the
    // column boundary with that mask; filling one column turns each mask into the masks it can hand on.
    public static long byColumns(int rows, int cols, int[][][] pieces) {
        long[] box = new long[1 << rows];
        box[0] = 1;
        for (int c = 0; c < cols; c++) {
            long[] next = new long[1 << rows];
            for (int mask = 0; mask < 1 << rows; mask++)
                if (box[mask] != 0) fillColumn(rows, mask, 0, box[mask], next, pieces, c == cols - 1);
            box = next;
        }
        return box[0];
    }

    // Fill one column whose covered rows are `here`; `ahead` is what the pieces stick into the next column.
    static void fillColumn(int rows, int here, int ahead, long ways, long[] next, int[][][] pieces, boolean last) {
        int r0 = 0;
        while (r0 < rows && (here >> r0 & 1) == 1) r0++;
        if (r0 == rows) { calls++; next[ahead] += ways; return; }
        for (int[][] piece : pieces) {
            int h = here, a = ahead;
            boolean fits = true;
            for (int[] d : piece) {
                int r = r0 + d[0];
                if (r < 0 || r >= rows || (d[1] == 1 && last)) { fits = false; break; }
                if (d[1] == 0) { if ((h >> r & 1) == 1) { fits = false; break; } h |= 1 << r; }
                else { if ((a >> r & 1) == 1) { fits = false; break; } a |= 1 << r; }
            }
            if (fits) fillColumn(rows, h, a, ways, next, pieces, last);
        }
    }

    // Domino and Tromino Tiling, counted modulo 1,000,000,007: four masks of the 2-row column.
    public static int numTilings(int n) {
        final long MOD = 1_000_000_007L;
        long[] box = {1, 0, 0, 0};
        for (int c = 0; c < n; c++) {
            long none = box[0], top = box[1], bottom = box[2], both = box[3];
            long[] next = new long[4];
            next[0] = (none + both) % MOD;                                    // two upright, or a column already full
            next[3] = (none + top + bottom) % MOD;                            // two flat, or an L closing a gap
            next[1] = (bottom + none) % MOD;                                  // flat in the top row, or an L
            next[2] = (top + none) % MOD;
            box = next;
        }
        return (int) box[0];
    }

    // Maximize Grid Happiness: cells in reading order; the state is the last `cols` cells, each empty (0),
    // quiet (1) or lively (2), as a number in base 3, with the people still to place.
    public static int getMaxGridHappiness(int m, int n, int introvertsCount, int extrovertsCount) {
        int pow = 1;
        for (int k = 1; k < n; k++) pow *= 3;
        Integer[][][][] memo = new Integer[m * n + 1][pow * 3][introvertsCount + 1][extrovertsCount + 1];
        return happiness(0, 0, introvertsCount, extrovertsCount, m, n, pow, memo);
    }

    static int happiness(int cell, int prof, int in, int ex, int m, int n, int pow, Integer[][][][] memo) {
        if (cell == m * n || (in == 0 && ex == 0)) return 0;
        if (memo[cell][prof][in][ex] != null) return memo[cell][prof][in][ex];
        calls++;
        int up = prof / pow, left = cell % n > 0 ? prof % 3 : 0;
        int keep = prof % pow * 3;
        int best = happiness(cell + 1, keep, in, ex, m, n, pow, memo);
        int[] base = {0, 120, 40}, gain = {0, -30, 20};
        for (int who = 1; who <= 2; who++) {
            if (who == 1 && in == 0 || who == 2 && ex == 0) continue;
            int score = base[who];
            for (int other : new int[] {up, left})
                if (other != 0) score += gain[who] + gain[other];
            int rest = happiness(cell + 1, keep + who, in - (who == 1 ? 1 : 0), ex - (who == 2 ? 1 : 0), m, n, pow, memo);
            best = Math.max(best, score + rest);
        }
        return memo[cell][prof][in][ex] = best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert numTilings(1) == 1 && numTilings(2) == 2 && numTilings(3) == 5 && numTilings(4) == 11;
        assert getMaxGridHappiness(2, 3, 1, 2) == 240;
        assert getMaxGridHappiness(3, 1, 2, 1) == 260;
        assert getMaxGridHappiness(2, 2, 4, 0) == 240;
        for (int n = 1; n <= 12; n++) {
            assert byLaying(2, n, DOMINOES) == FibonacciWithMemo.ways(n);
            assert byColumns(2, n, DOMINOES) == FibonacciWithMemo.ways(n);
            assert byColumns(2, n, WITH_L) == byLaying(2, n, WITH_L) && byColumns(2, n, WITH_L) == numTilings(n);
        }
        assert byColumns(3, 4, DOMINOES) == byLaying(3, 4, DOMINOES) && byColumns(3, 4, DOMINOES) == 11;
        assert byColumns(8, 8, DOMINOES) == 12_988_816L;
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {10, 15, 20}) {
            calls = 0; long a = byLaying(2, n, WITH_L); long ca = calls;
            calls = 0; long b = byColumns(2, n, WITH_L);
            System.out.println("2 by " + n + ": " + a + " walkways by laying (" + ca + " pieces tried), " + b + " by columns (" + calls + " steps)");
        }
        calls = 0;
        System.out.println("2 by 30: " + byColumns(2, 30, WITH_L) + " walkways after " + calls + " steps; dominoes only " + FibonacciWithMemo.ways(30));
        calls = 0;
        System.out.println("8 by 8 with dominoes: " + byColumns(8, 8, DOMINOES) + " after " + calls + " steps");
        System.out.println("2 by 1000 modulo 1000000007: " + numTilings(1000));
        calls = 0;
        System.out.println("5 by 5 with 6 quiet and 6 lively: happiness " + getMaxGridHappiness(5, 5, 6, 6) + " after " + calls + " boxes");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every walkway laid piece by piece | new | `TilingA2xnBoard.byLaying` |
| The stairs count for dominoes on two rows | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| Column by column with a mask of covered rows | new | `TilingA2xnBoard.byColumns` |
| Domino and Tromino Tiling, four masks | new | `TilingA2xnBoard.numTilings` |
| Maximize Grid Happiness, the last row of cells in base 3 | new | `TilingA2xnBoard.getMaxGridHappiness` |


## What it costs

Column by column, each column turns each mask into the masks it can hand on: the 30-tile walkway, 9,312,342,245 layouts, takes 258 steps, and the 8 by 8 hall floor, 12,988,816 domino tilings, takes 1,877. The cost grows with the columns times the masks, 2 to the power of the rows, so it suits short boards. The housing block of 5 by 5 with 6 quiet and 6 lively tenants scores 1,240 after 102,775 boxes.


## Where it came from

Counting the domino tilings of a board was solved exactly by Kasteleyn and by Temperley and Fisher in 1961, who found the 12,988,816 tilings of the chessboard [label: documented] [src: P. W. Kasteleyn, The statistics of dimers on a lattice, Physica 27(12), 1961]. Sweeping a grid with a mask of the boundary is a standard contest method [label: folklore].


## Unlocked

- LC 790 Domino and Tromino Tiling · anchor
- LC 1659 Maximize Grid Happiness · constraint


## The hook

The tiles arrive from the yard in crates of three identical tiles, each crate stamped with a batch number, and the delivery log lists every tile's number. One tile came alone, without its two twins. The log holds 3,000,001 numbers, and the clerk wants the lone one without sorting the log or keeping a table of counts. A number is 32 bits, and each bit place sees its ones three times over for every crate. What is left in each place after counting the ones and dividing by three?
