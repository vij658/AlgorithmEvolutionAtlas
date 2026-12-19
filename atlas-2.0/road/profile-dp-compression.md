---
stop: profile-dp-compression
title: Profile DP compression
class: ProfileDpCompression
builds_on: subsets-via-bitmask tabulation backtracking
ideas: I-A0560
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The yard's floor is a strip 5 tiles wide and 1,000 tiles long, and the painters have 3 colours. No two tiles that share an edge may have the same colour. The foreman wants the number of possible paintings, kept as a remainder after dividing by 1,000,000,007 because the true number is enormous. Before the yard, the painters tried a short strip of 6 columns by hand and gave up. In the exam hall next door the same shape of question comes up with seats: a narrow row of 8 seats, some broken, where no student may sit beside or diagonally behind another.


## In hand

From stop 67 (backtracking) placing one piece at a time and stepping back at a clash. From stop 212 (subsets via bitmask) a whole set of positions written as one small number. From stop 61 (tabulation) a table filled in order, each box from boxes already filled.


## First try

Paint one tile at a time, going down each column and then on to the next column. At each tile try all three colours, skip a colour that matches the tile above or the tile to the left, and step back when no colour is left.


## The wall

Every painting is reached on its own, so the work can never be less than the number of paintings. For 6 columns that is 6,204,438 paintings after 33,778,578 colours tried. For 1,000 columns the count has hundreds of digits, and trying them one at a time would never end.


## The turn

The next column only cares about the column before it, and a column of 5 tiles has only 3 to the power 5, 243, colourings. Write each column as one number with base 3 digits. Only 48 of those numbers have no two neighbours alike, and for each pair it is easy to check once whether they can stand side by side. Then the table's state is the whole last column: count the paintings that end in each of the 48 columns, and get the next column's counts from the pairs that fit. The 6 column strip takes 11,520 steps and the 1,000 column strip 2,301,696. For the exam hall a row's seating is a bitmask of the 8 seats.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class ProfileDpCompression {
    static final long P = 1_000_000_007L;
    static long steps;

    // First try: paint tile by tile, column after column, and step back at a clash.
    public static long paintingsByTrying(int rows, int cols) {
        steps = 0;
        return paintFrom(0, new int[rows][cols], rows, cols);
    }

    private static long paintFrom(int cell, int[][] g, int rows, int cols) {
        if (cell == rows * cols) return 1;
        int r = cell % rows, c = cell / rows;
        long total = 0;
        for (int colour = 0; colour < 3; colour++) {
            steps++;
            if (r > 0 && g[r - 1][c] == colour) continue;
            if (c > 0 && g[r][c - 1] == colour) continue;
            g[r][c] = colour;
            total += paintFrom(cell + 1, g, rows, cols);
        }
        return total;
    }

    // A column written as one number, its tiles as digits in base 3.
    public static int digit(int code, int row) {
        for (int i = 0; i < row; i++) code /= 3;
        return code % 3;
    }

    // The columns with no two neighbours alike, as numbers below 3 to the power rows.
    public static List<Integer> goodColumns(int rows) {
        int all = 1;
        for (int i = 0; i < rows; i++) all *= 3;
        List<Integer> good = new ArrayList<>();
        for (int code = 0; code < all; code++) {
            boolean ok = true;
            for (int r = 1; r < rows && ok; r++) ok = digit(code, r) != digit(code, r - 1);
            if (ok) good.add(code);
        }
        return good;
    }

    // The turn: the table's state is the whole last column; count paintings ending in each one.
    public static int colorTheGrid(int rows, int cols) {
        List<Integer> good = goodColumns(rows);
        int g = good.size();
        boolean[][] fits = new boolean[g][g];
        for (int a = 0; a < g; a++)
            for (int b = 0; b < g; b++) {
                boolean ok = true;
                for (int r = 0; r < rows && ok; r++) ok = digit(good.get(a), r) != digit(good.get(b), r);
                fits[a][b] = ok;
            }
        long[] ways = new long[g];
        java.util.Arrays.fill(ways, 1);
        for (int c = 1; c < cols; c++) {
            long[] next = new long[g];
            for (int b = 0; b < g; b++)
                for (int a = 0; a < g; a++) {
                    steps++;
                    if (fits[a][b]) next[b] = (next[b] + ways[a]) % P;
                }
            ways = next;
        }
        long total = 0;
        for (long w : ways) total = (total + w) % P;
        return (int) total;
    }

    // Maximum Students Taking Exam: a row's seating is a bitmask; it must use only good seats,
    // leave no two side by side, and see no one diagonally in front in the row before.
    public static int maxStudents(char[][] seats) {
        int m = seats.length, n = seats[0].length, all = 1 << n;
        int[] best = new int[all];
        java.util.Arrays.fill(best, -1);
        best[0] = 0;
        for (int r = 0; r < m; r++) {
            int open = 0;
            for (int c = 0; c < n; c++) if (seats[r][c] == '.') open |= 1 << c;
            int[] next = new int[all];
            java.util.Arrays.fill(next, -1);
            for (int mask = 0; mask < all; mask++) {
                if ((mask & ~open) != 0 || (mask & (mask >> 1)) != 0) continue;
                for (int prev = 0; prev < all; prev++) {
                    if (best[prev] < 0) continue;
                    if ((mask & (prev << 1)) != 0 || (mask & (prev >> 1)) != 0) continue;
                    next[mask] = Math.max(next[mask], best[prev] + Integer.bitCount(mask));
                }
            }
            best = next;
        }
        int ans = 0;
        for (int b : best) ans = Math.max(ans, b);
        return ans;
    }

    // ---- the checks (not part of the tool)
    static int studentsByBrute(char[][] seats) {
        int m = seats.length, n = seats[0].length, best = 0;
        for (long pick = 0; pick < (1L << (m * n)); pick++) {
            boolean ok = true;
            int count = 0;
            for (int i = 0; i < m * n && ok; i++) {
                if ((pick >> i & 1) == 0) continue;
                int r = i / n, c = i % n;
                count++;
                if (seats[r][c] != '.') ok = false;
                for (int[] d : new int[][] {{0, -1}, {0, 1}, {-1, -1}, {-1, 1}}) {
                    int rr = r + d[0], cc = c + d[1];
                    if (rr >= 0 && cc >= 0 && cc < n && (pick >> (rr * n + cc) & 1) == 1) ok = false;
                }
            }
            if (ok) best = Math.max(best, count);
        }
        return best;
    }

    public static void selfCheck() {
        for (int rows = 1; rows <= 4; rows++)
            for (int cols = 1; cols <= 4; cols++)
                assert colorTheGrid(rows, cols) == paintingsByTrying(rows, cols);
        assert colorTheGrid(1, 1) == 3 && colorTheGrid(1, 2) == 6 && colorTheGrid(5, 5) == 580986;
        assert goodColumns(5).size() == 48;
        char[][] a = {"#.##.#".toCharArray(), ".####.".toCharArray(), "#.##.#".toCharArray()};
        assert maxStudents(a) == 4;
        char[][] b = {".#".toCharArray(), "##".toCharArray(), "#.".toCharArray(), "##".toCharArray(), ".#".toCharArray()};
        assert maxStudents(b) == 3;
        long seed = 5;
        for (int t = 0; t < 60; t++) {
            int m = 1 + t % 3, n = 1 + (t / 3) % 4;
            char[][] s = new char[m][n];
            for (int r = 0; r < m; r++)
                for (int c = 0; c < n; c++) {
                    seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                    s[r][c] = (seed >>> 16) % 4 == 0 ? '#' : '.';
                }
            assert maxStudents(s) == studentsByBrute(s);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        long tried = paintingsByTrying(5, 6);
        System.out.printf("5 by 6, tile by tile: %,d paintings, %,d tries%n", tried, steps);
        steps = 0;
        int byColumns = colorTheGrid(5, 6);
        System.out.printf("by whole columns: %,d paintings in %,d steps%n", byColumns, steps);
        steps = 0;
        int strip = colorTheGrid(5, 1000);
        System.out.printf("5 by 1,000: %,d paintings (remainder), %,d steps%n", strip, steps);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: tile by tile with stepping back | new | `ProfileDpCompression.paintingsByTrying` |
| A column read as base 3 digits | new | `ProfileDpCompression.digit` |
| The columns with no two neighbours alike | new | `ProfileDpCompression.goodColumns` |
| Painting a Grid With Three Different Colors: one count per last column | new | `ProfileDpCompression.colorTheGrid` |
| Maximum Students Taking Exam: one best per last row's seating | new | `ProfileDpCompression.maxStudents` |


## What it costs

For a strip w tiles wide and n long, about n times the square of the number of good columns, at most 3 to the power w each, and two rows of counts of room. It pays only while w stays small.


## Where it came from

Dynamic programming over the profile of a broken line, used to count tilings and colourings of narrow grids, is long-standing contest and textbook lore with no single source [label: folklore].


## Unlocked

- LC 1349 Maximum Students Taking Exam · anchor
- LC 1931 Painting a Grid With Three Different Colors · structure


## The hook

The painters now ask about a strip 5 tiles wide and a billion billion tiles long. Each new column is made from the last by the same rule, the same 48 by 48 table of fits, so the counts move by one fixed linear step per column. One step per column would take far too long. Stop 216 raised a number to a huge power by squaring it again and again. Can the step itself be squared?
