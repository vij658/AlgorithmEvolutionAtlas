---
stop: diagonal-traversal
title: Diagonal traversal
class: DiagonalTraversal
builds_on: grid-of-boxes index-arithmetic accumulator
ideas: I-A0050 I-A0047
borrows:
status: draft
date: 2026-12-15
---

## The scene

After the raffle, the fair's tickets are laid out on a long table in a grid, 100 rows of 100, numbered 1 to 10,000 in reading order. The organisers want them collected along the diagonals: start at the top left corner, go down and to the left along one slanting line, then back up along the next, zigzagging across the table, the way a stack of sheets fans out from one corner. Later they want a second collection that goes round the edge of the table and spirals inwards.

## In hand

Grid of boxes: a row of rows, so box (r, c) is found in one look. Index arithmetic: box numbers are numbers, so a box's place can be worked out rather than searched for, and a ring of items laid out twice turns into a plain row. And the running total's Accumulator.isEven, which says whether a number is even.

## First try

For the diagonals, take them one at a time. For each diagonal, look at every ticket on the table and keep the ones that lie on it, in the right direction. It works, but a 100 by 100 table has 199 diagonals, and each one looks at all 10,000 tickets: 1,990,000 looks to collect 10,000 tickets.

For the spiral, send a walker. It walks right until the next box is off the table or already collected, turns right, and carries on. That needs a second table of marks, 10,000 of them, just to know where it has been.

## The wall

Scanning the whole table for each diagonal throws away what the grid of boxes gave us: the address of every box is known, so there is no need to search for it. The trouble is that a diagonal has no row of its own and no column of its own. Nothing in the table tells you which boxes share it, unless the address itself does. The walker has the same trouble the other way round: it remembers where it has been in a second table, because nothing tells it where the edge of the unvisited part is.

## The turn

Look at the addresses along one slanting line: (0, 2), (1, 1), (2, 0). Row plus column is 2 every time. Going down one row and left one column adds one and takes one away, so the sum never changes. The diagonal is named by r + c, from 0 at the top left corner to rows + cols - 2 at the bottom right. Its first box can be worked out: going up, start in the lowest row the diagonal reaches, min(d, rows - 1), with column d minus that; going down, start in the rightmost column it reaches. Then step along it until it leaves the table. Whether d is even or odd decides the direction, so the zigzag is one isEven per diagonal. Every ticket is looked at once: 10,000 looks instead of 1,990,000.

The other diagonals, sloping from top left to bottom right, share r - c instead, and the same arithmetic finds their first box, which is all that sorting each of them needs.

The spiral needs no marks either. The part not yet collected is always a rectangle, so keep its four edges as four numbers: top, bottom, left and right. Walk the top row from left to right, the right column down, the bottom row back, and the left column up. Then move every edge one step in and do it again. Two checks guard a last ring that is a single row or a single column, so it is not walked twice. Writing 1, 2, 3, and so on with the same four edges fills a table in spiral order. And to turn every ring of a table by k places, read each ring into a row, lay it out twice, and copy it back starting k places along.

## The tool

```java
public class DiagonalTraversal {
    public static long looks;                            // boxes looked at

    // The ticket table: rows x cols tickets, numbered in reading order from 1.
    public static int[][] table(int rows, int cols) {
        int[][] g = new int[rows][cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) g[r][c] = r * cols + c + 1;
        return g;
    }

    // The first try: for each diagonal, look at every box on the table and keep the ones on it.
    // Diagonals with an even number go up (row falling), odd ones go down.
    public static int[] diagonalsByScanning(int[][] g) {
        int rows = g.length, cols = g[0].length, n = 0;
        int[] out = new int[rows * cols];
        for (int d = 0; d < rows + cols - 1; d++) {
            if (Accumulator.isEven(d)) {
                for (int r = rows - 1; r >= 0; r--) for (int c = 0; c < cols; c++) { looks++; if (r + c == d) out[n++] = g[r][c]; }
            } else {
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) { looks++; if (r + c == d) out[n++] = g[r][c]; }
            }
        }
        return out;
    }

    // Every box on diagonal d has row + column = d, so the diagonal's first box can be worked out:
    // going up it starts as low as possible, going down as far right as possible. Then step along it.
    public static int[] diagonals(int[][] g) {
        int rows = g.length, cols = g[0].length, n = 0;
        int[] out = new int[rows * cols];
        for (int d = 0; d < rows + cols - 1; d++) {
            if (Accumulator.isEven(d)) {
                int r = Math.min(d, rows - 1), c = d - r;
                while (r >= 0 && c < cols) { looks++; out[n++] = g[r--][c++]; }
            } else {
                int c = Math.min(d, cols - 1), r = d - c;
                while (c >= 0 && r < rows) { looks++; out[n++] = g[r++][c--]; }
            }
        }
        return out;
    }

    // The other diagonals, top left to bottom right, share row - column. Sort each one in place.
    public static void sortEachDiagonal(int[][] g) {
        int rows = g.length, cols = g[0].length;
        for (int k = -(rows - 1); k <= cols - 1; k++) {
            int r0 = Math.max(0, -k), c0 = r0 + k, len = Math.min(rows - r0, cols - c0);
            for (int i = 1; i < len; i++)                // insertion sort along the diagonal
                for (int j = i; j > 0 && g[r0 + j - 1][c0 + j - 1] > g[r0 + j][c0 + j]; j--) {
                    int t = g[r0 + j][c0 + j]; g[r0 + j][c0 + j] = g[r0 + j - 1][c0 + j - 1]; g[r0 + j - 1][c0 + j - 1] = t;
                }
        }
    }

    // The first try at a spiral: a walker that turns right whenever the next box is off the table or
    // already visited, which needs a second table of marks.
    public static int[] spiralByMarking(int[][] g) {
        int rows = g.length, cols = g[0].length;
        boolean[][] seen = new boolean[rows][cols];
        int[] dr = {0, 1, 0, -1}, dc = {1, 0, -1, 0}, out = new int[rows * cols];
        int r = 0, c = 0, dir = 0;
        for (int i = 0; i < rows * cols; i++) {
            out[i] = g[r][c];
            seen[r][c] = true;
            int nr = r + dr[dir], nc = c + dc[dir];
            looks++;
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols || seen[nr][nc]) { dir = (dir + 1) % 4; nr = r + dr[dir]; nc = c + dc[dir]; looks++; }
            r = nr; c = nc;
        }
        return out;
    }

    // Four limits instead of marks: walk the top row, the right column, the bottom row and the left
    // column, then move each limit one step in.
    public static int[] spiral(int[][] g) {
        int top = 0, bottom = g.length - 1, left = 0, right = g[0].length - 1, n = 0;
        int[] out = new int[g.length * g[0].length];
        while (top <= bottom && left <= right) {
            for (int c = left; c <= right; c++) out[n++] = g[top][c];
            for (int r = top + 1; r <= bottom; r++) out[n++] = g[r][right];
            if (top < bottom) for (int c = right - 1; c >= left; c--) out[n++] = g[bottom][c];
            if (left < right) for (int r = bottom - 1; r > top; r--) out[n++] = g[r][left];
            top++; bottom--; left++; right--;
        }
        return out;
    }

    // Fill an n x n table with 1, 2, 3, ... in spiral order: the same four limits, writing instead of reading.
    public static int[][] spiralFill(int n) {
        int[][] g = new int[n][n];
        int top = 0, bottom = n - 1, left = 0, right = n - 1, next = 1;
        while (top <= bottom && left <= right) {
            for (int c = left; c <= right; c++) g[top][c] = next++;
            for (int r = top + 1; r <= bottom; r++) g[r][right] = next++;
            if (top < bottom) for (int c = right - 1; c >= left; c--) g[bottom][c] = next++;
            if (left < right) for (int r = bottom - 1; r > top; r--) g[r][left] = next++;
            top++; bottom--; left++; right--;
        }
        return g;
    }

    // Turn every ring of the table k places against the clock: read the ring into a row, lay that row out
    // twice (Index arithmetic), and write the ring back starting k places along.
    public static int[][] rotateRings(int[][] g, int k) {
        int rows = g.length, cols = g[0].length;
        int[][] out = new int[rows][cols];
        for (int layer = 0; layer < Math.min(rows, cols) / 2; layer++) {
            int top = layer, bottom = rows - 1 - layer, left = layer, right = cols - 1 - layer;
            int len = 2 * (bottom - top + right - left);
            int[] rr = new int[len], cc = new int[len], ring = new int[len];
            int i = 0;
            for (int c = left; c < right; c++) { rr[i] = top; cc[i++] = c; }
            for (int r = top; r < bottom; r++) { rr[i] = r; cc[i++] = right; }
            for (int c = right; c > left; c--) { rr[i] = bottom; cc[i++] = c; }
            for (int r = bottom; r > top; r--) { rr[i] = r; cc[i++] = left; }
            for (int j = 0; j < len; j++) ring[j] = g[rr[j]][cc[j]];
            int[] two = IndexArithmetic.twice(ring);
            int shift = k % len;
            for (int j = 0; j < len; j++) out[rr[j]][cc[j]] = two[j + shift];
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] t = table(100, 100);
        looks = 0;
        int[] slow = diagonalsByScanning(t);
        assert looks == 199L * 10_000;
        looks = 0;
        assert java.util.Arrays.equals(diagonals(t), slow) && looks == 10_000;
        assert java.util.Arrays.equals(diagonals(table(3, 3)), new int[]{1, 2, 4, 7, 5, 3, 6, 8, 9});
        assert java.util.Arrays.equals(diagonals(table(2, 4)), diagonalsByScanning(table(2, 4)));
        int[][] s = {{3, 3, 1, 1}, {2, 2, 1, 2}, {1, 1, 1, 2}};
        sortEachDiagonal(s);
        assert java.util.Arrays.deepEquals(s, new int[][]{{1, 1, 1, 1}, {1, 2, 2, 2}, {1, 2, 3, 3}});
        assert java.util.Arrays.equals(spiral(table(3, 4)), new int[]{1, 2, 3, 4, 8, 12, 11, 10, 9, 5, 6, 7});
        looks = 0;
        assert java.util.Arrays.equals(spiralByMarking(t), spiral(t)) && looks == 10_000 + 199;
        assert java.util.Arrays.equals(spiral(table(1, 3)), new int[]{1, 2, 3}) && java.util.Arrays.equals(spiral(table(3, 1)), new int[]{1, 2, 3});
        assert java.util.Arrays.deepEquals(spiralFill(3), new int[][]{{1, 2, 3}, {8, 9, 4}, {7, 6, 5}});
        assert java.util.Arrays.deepEquals(rotateRings(table(2, 2), 1), new int[][]{{2, 4}, {1, 3}});
        assert java.util.Arrays.deepEquals(rotateRings(table(4, 4), 2), rotateRings(rotateRings(table(4, 4), 1), 1));
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] t = table(100, 100);
        looks = 0;
        diagonalsByScanning(t);
        long slow = looks;
        looks = 0;
        diagonals(t);
        System.out.println("diagonals of a 100 x 100 table: " + slow + " looks scanning, " + looks + " stepping");
        System.out.println("first diagonal reading of a 3 x 3 table: " + java.util.Arrays.toString(diagonals(table(3, 3))));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The table of tickets | new | `DiagonalTraversal.table` |
| The first try: scan the whole table for each diagonal | new | `DiagonalTraversal.diagonalsByScanning` |
| Even diagonals go up, odd ones go down | accumulator | `Accumulator.isEven` |
| Row plus column names the diagonal: start there and step | new | `DiagonalTraversal.diagonals` |
| Row minus column names the other diagonals | new | `DiagonalTraversal.sortEachDiagonal` |
| The first spiral: a walker that turns at marks | new | `DiagonalTraversal.spiralByMarking` |
| Four limits that move in | new | `DiagonalTraversal.spiral` |
| The same limits, writing | new | `DiagonalTraversal.spiralFill` |
| A ring laid out twice to turn it | index-arithmetic | `IndexArithmetic.twice` |
| Turn every ring | new | `DiagonalTraversal.rotateRings` |

## What it costs

Scanning for each diagonal costs (rows + cols - 1) × rows × cols looks: 1,990,000 for the 100 by 100 table. Stepping along each diagonal from its worked-out start costs one look per ticket: 10,000. The marking walker also takes about one step per ticket (10,199, counting its 199 turns) but needs a second table of rows × cols marks; the four edges need four numbers. Turning the rings costs one pass to read each ring and one to write it back, plus a row twice the ring's length.

## Where it came from

The zigzag reading of a square table along its diagonals is written into the JPEG image standard, which orders the 64 coefficients of each 8 by 8 block that way before compressing them. [label: documented] [src: ITU-T Recommendation T.81 (JPEG), 1992]

Counting along the diagonals of a table of pairs is also how pairs of whole numbers are usually listed in arithmetic textbooks; I do not know who drew it first. [label: unknown]

Walking a grid in a spiral with four shrinking edges is a common programming exercise with no known first author. [label: folklore]

## Unlocked

- LC 54 Spiral Matrix · anchor
- LC 498 Diagonal Traverse · anchor
- LC 59 Spiral Matrix II · constraint
- LC 885 Spiral Matrix III · constraint
- LC 1329 Sort the Matrix Diagonally · constraint
- LC 1424 Diagonal Traverse II · constraint
- LC 2326 Spiral Matrix IV · constraint
- LC 3446 Sort Matrix by Diagonals · constraint
- LC 1914 Cyclically Rotating a Grid · combo

## The hook

Collecting the tickets turns up a puzzle. One ticket number was printed on only one ticket, while every other number was printed on exactly two, and the organisers want to know which. A tally, as in First unique character, would find it with a box for every possible number. But the numbers on these tickets run into the billions, and there is a way to find the lonely one keeping just a single number.
