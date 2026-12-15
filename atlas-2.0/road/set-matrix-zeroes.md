---
stop: set-matrix-zeroes
title: Set matrix zeroes
class: SetMatrixZeroes
builds_on: grid-of-boxes direct-address-table carry
ideas: I-A0049
borrows:
status: draft
date: 2026-12-15
---

## The scene

The fair's stall map is a grid of 300 rows and 400 columns, 120,000 stalls, each box holding its stall number. This morning the inspectors walked the grounds and wrote a 0 in the box of every stall that failed: 25 of them. The fair's rule is blunt. A failed stall closes its whole row, because the row shares a gas line, and its whole column, because the column shares a water pipe. Before the gates open, every closed stall must show 0 on the map, so that nobody sends a delivery there. The map is big, the office printer is slow, and there is no room on the desk for a second copy.

## In hand

Grid of boxes gives the map itself: a row of rows, where `g[r][c]` is stall (r, c) in one step. Direct-address table gives a row of boxes numbered by a key, so that a small whole number can be its own address. Carry showed that a single variable kept outside a loop can hold the one fact the next round needs.

## First try

Walk the map row by row. Whenever a box holds 0, close its row and its column on the spot: write 0 along the row and down the column, then carry on walking. It is the obvious thing to do, and it takes one pass.

## The wall

The walk is still going when it starts reading its own work. The 0s it just wrote along a row are found a moment later, and each of them closes a whole column; the 0s written down a column are found when the walk reaches those rows, and each closes a whole row. On this map the first try closes 119,994 of the 120,000 stalls. The real answer is 16,875. The map has lost the difference between a 0 the inspectors wrote and a 0 the walk wrote.

The honest repair is to keep a full copy of the morning's map and look for zeros only in the copy, while closing rows and columns in the original. That gives 16,875, but it needs room for a second 120,000-box map, which is the one thing the desk does not have. It also writes 17,500 zeros, closing the same crossing boxes again and again.

## The turn

Look at what the copy is really used for. The walk never asks the copy what number a stall holds; it only asks, for each row, whether that row held an original 0, and the same for each column. That is 300 yes-or-no facts and 400 more, not 120,000 numbers. A row number is a small whole number from 0 to 299, so, as in Direct-address table, let it be its own address: one row of 300 marks for the rows, one row of 400 marks for the columns.

Two passes, then. The first pass only reads: at every 0, tick the mark for its row and the mark for its column. The second pass only writes: a box becomes 0 if its row or its column is ticked. Reading and writing never meet, so no written 0 can be mistaken for an inspector's 0.

The marks can even live on the map. The top row of the map has one box over every column, and the left column has one box beside every row. So the first pass can write a column's mark as a 0 in the top box of that column, and a row's mark as a 0 in the left box of that row. That box was going to become 0 anyway, since its row or column is closed. Only one thing is lost: whether the top row and the left column held a 0 of their own before any marks went in. Two flags, read before the marking starts, keep those two facts, in the way Carry keeps its one digit outside the loop. The top row and left column are cleared last, after everything else has read their marks.

## The tool

```java
public class SetMatrixZeroes {
    public static long writes;                           // boxes set to 0

    // The stall map: rows x cols stalls, each holding its stall number (from 1), except that the stalls
    // chosen by a fixed scrambling rule failed inspection and hold 0.
    public static int[][] stallMap(int rows, int cols, int failed) {
        int[][] g = new int[rows][cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) g[r][c] = r * cols + c + 1;
        long x = 3;
        for (int k = 0; k < failed; k++) {
            x = (x * 1_103_515_245L + 12_345) % 2_147_483_648L;
            int cell = (int) (x / 64 % (rows * cols));
            g[cell / cols][cell % cols] = 0;
        }
        return g;
    }

    public static int closed(int[][] g) {
        int n = 0;
        for (int[] row : g) for (int v : row) if (v == 0) n++;
        return n;
    }

    // The tempting way, which is wrong: close the row and column as soon as a 0 is found. The zeros
    // it writes are then found too, and close rows and columns of their own.
    public static void closeAsFound(int[][] g) {
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (g[r][c] == 0) {
                    for (int k = 0; k < g[0].length; k++) { g[r][k] = 0; writes++; }
                    for (int k = 0; k < g.length; k++) { g[k][c] = 0; writes++; }
                }
    }

    // The first try that works: look for zeros in a full copy of the map, and close rows and columns
    // in the map itself.
    public static void closeFromCopy(int[][] g) {
        int[][] copy = new int[g.length][];
        for (int r = 0; r < g.length; r++) copy[r] = g[r].clone();
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (copy[r][c] == 0) {
                    for (int k = 0; k < g[0].length; k++) { g[r][k] = 0; writes++; }
                    for (int k = 0; k < g.length; k++) { g[k][c] = 0; writes++; }
                }
    }

    // Only two facts per row and column matter: does it hold an original 0? Keep them in two tables
    // indexed by row number and by column number, as Direct-address table keeps counts by code.
    public static void closeWithMarks(int[][] g) {
        boolean[] rowClosed = new boolean[g.length], colClosed = new boolean[g[0].length];
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (g[r][c] == 0) { rowClosed[r] = true; colClosed[c] = true; }
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if ((rowClosed[r] || colClosed[c]) && g[r][c] != 0) { g[r][c] = 0; writes++; }
    }

    // No tables at all: the first row and the first column become the two tables. Two flags remember
    // whether the first row and first column held a 0 themselves, before they were used for marks.
    public static void closeInPlace(int[][] g) {
        int rows = g.length, cols = g[0].length;
        boolean firstRow = false, firstCol = false;
        for (int c = 0; c < cols; c++) if (g[0][c] == 0) firstRow = true;
        for (int r = 0; r < rows; r++) if (g[r][0] == 0) firstCol = true;
        for (int r = 1; r < rows; r++)
            for (int c = 1; c < cols; c++)
                if (g[r][c] == 0) { g[r][0] = 0; g[0][c] = 0; }
        for (int r = 1; r < rows; r++)
            for (int c = 1; c < cols; c++)
                if ((g[r][0] == 0 || g[0][c] == 0) && g[r][c] != 0) { g[r][c] = 0; writes++; }
        if (firstRow) for (int c = 0; c < cols; c++) if (g[0][c] != 0) { g[0][c] = 0; writes++; }
        if (firstCol) for (int r = 0; r < rows; r++) if (g[r][0] != 0) { g[r][0] = 0; writes++; }
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] a = stallMap(300, 400, 25), b = stallMap(300, 400, 25), c = stallMap(300, 400, 25), d = stallMap(300, 400, 25);
        assert closed(a) == FAILED;
        closeAsFound(a);
        assert closed(a) == 119_994;
        writes = 0;
        closeFromCopy(b);
        assert writes == FAILED * 700L;
        closeWithMarks(c);
        closeInPlace(d);
        assert java.util.Arrays.deepEquals(b, c) && java.util.Arrays.deepEquals(c, d) && closed(d) == CLOSED;
        int[][] small = {{1, 2, 3}, {4, 0, 6}, {7, 8, 9}};
        closeInPlace(small);
        assert java.util.Arrays.deepEquals(small, new int[][]{{1, 0, 3}, {0, 0, 0}, {7, 0, 9}});
        int[][] corner = {{0, 2}, {3, 4}};
        closeInPlace(corner);
        assert java.util.Arrays.deepEquals(corner, new int[][]{{0, 0}, {0, 4}});
    }
    static final int FAILED = 25, CLOSED = 16_875;

    public static void main(String[] args) {
        int[][] a = stallMap(300, 400, 25), b = stallMap(300, 400, 25);
        System.out.println("failed " + closed(a));
        closeAsFound(a);
        System.out.println("as found " + closed(a));
        closeWithMarks(b);
        System.out.println("right " + closed(b));
        int[][] c = stallMap(300, 400, 25); writes = 0; closeInPlace(c); System.out.println("inplace writes " + writes);
        int[][] d = stallMap(300, 400, 25); writes = 0; closeFromCopy(d); System.out.println("copy writes " + writes);
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The morning's stall map | new | `SetMatrixZeroes.stallMap` |
| Count the closed stalls | new | `SetMatrixZeroes.closed` |
| The first try: close on the spot | new | `SetMatrixZeroes.closeAsFound` |
| Look in a full copy, write in the map | new | `SetMatrixZeroes.closeFromCopy` |
| Two rows of marks, then one clearing pass | new | `SetMatrixZeroes.closeWithMarks` |
| The marks kept in the top row and left column, with two flags | new | `SetMatrixZeroes.closeInPlace` |

## What it costs

Every way that works reads each of the m × n boxes a fixed number of times, so time is about m × n: 120,000 boxes here, read twice. The difference is memory. The copy needs m × n more boxes, 120,000. The two rows of marks need m + n, 700. The in-place way needs two flags and nothing else. Writes drop too: the copy writes 17,500 zeros because crossings are closed twice, while the in-place way writes each newly closed stall once, 16,800 of them, plus the marks.

## Where it came from

Recording which rows and columns to clear in two side tables, then clearing in a second pass, is the textbook solution to this exercise, which appears in interview collections such as Cracking the Coding Interview; I am not sure of its first appearance. [label: unknown]

Using the first row and first column of the grid as the marker tables, with flags for their own zeros, is a common programming trick to save memory; I do not know who first wrote it down. [label: folklore]

## Unlocked

- LC 73 Set Matrix Zeroes · anchor

## The hook

The stall map is clean, and the fair now wants to post guards. Eight guards go on an eight-by-eight corner of the grid, and no two may share a row, a column or a diagonal, so that each guard watches ground nobody else watches. Marking rows and columns as taken is easy now. The trouble is that the first guard's place decides where the second can go, and so on, and a bad early choice is only found out at the seventh or eighth guard. The search needs a way to take back a choice and try the next one, without starting over.
