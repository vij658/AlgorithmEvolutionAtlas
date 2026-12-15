---
stop: n-queens
title: N-Queens
class: NQueens
builds_on: backtracking direct-address-table
ideas: I-A0582 I-A0581
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The halftime show has two puzzles on the big screen. The chess club wants every way to stand queens on its board so that no two share a row, a column or a diagonal, written out board by board for the crowd to check: all 92 for the 8 by 8 board, and the 14,200 for a 12 by 12 board in the programme. The newspaper's puzzle page wants its Sudoku filled. The grid has nine rows, nine columns and nine boxes of three by three, and each must end up holding the digits 1 to 9 once each, around the digits already printed. Three Sudokus are on the page: the weekday one, a hard one, and one built on purpose to defeat any solver that fills the cells in reading order.


## In hand

From stop 67 (backtracking) the guards: one guard a row, a table of taken columns and two of taken diagonals, so whether a square is safe is three lookups, and a placement undone on the way back. From stop 13 (direct-address table) a row of boxes indexed by the value itself, here by the digit, so asking whether a digit is used is a single look.


## First try

Treat a Sudoku the way the guards were first placed. Go through the empty cells in reading order. In each, try the digits 1 to 9; a digit fits if it is not already in the cell's row, column or box, which is checked by looking along all three. Go on to the next empty cell, and take the digit back when the cells after it cannot be filled.


## The wall

The weekday Sudoku takes 4,208 digits placed and 413,253 squares looked at. The hard one takes 49,558 placed. The one built against reading order takes 69,175,316 digits placed, 6,311,566,164 looks and almost 8 seconds. Every fit costs 27 looks, and the order of the cells is fixed by the page, not by the puzzle: a cell near the end with only one possible digit is reached only after millions of guesses in cells that had many.


## The turn

Do for the digits what the guards did for the columns. Keep a table per row, per column and per box with a box for each digit, marked when the digit is used there, so a digit fits when three marks are clear. Then stop following the page. Before each choice, count the digits still free in every empty cell and fill the cell with the fewest, so a forced digit is placed at once and a cell with none left shows the dead end straight away. Each placement marks three tables and each undo clears them, exactly as the queens' columns and diagonals were marked and cleared. The queens' boards are the guards with every finished board written out instead of counted.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class NQueens {
    public static long looks;                            // squares looked at to see whether a digit fits
    public static long placed;                           // digits written into a cell

    static int[][] grid(String[] rows) {
        int[][] g = new int[9][9];
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) g[r][c] = rows[r].charAt(c) == '.' ? 0 : rows[r].charAt(c) - '0';
        return g;
    }

    // Whether digit d may go at (r, c): look along the row, down the column and round the box.
    public static boolean fitsByLooking(int[][] g, int r, int c, int d) {
        for (int k = 0; k < 9; k++) {
            looks += 3;
            if (g[r][k] == d || g[k][c] == d || g[r / 3 * 3 + k / 3][c / 3 * 3 + k % 3] == d) return false;
        }
        return true;
    }

    // First try, the guards of stop 67 carried over: fill the empty cells in reading order, try each digit
    // that fits by looking, go on, and take it back when the cells after it cannot be filled.
    public static boolean solveByLooking(int[][] g, int from) {
        int cell = from;
        while (cell < 81 && g[cell / 9][cell % 9] != 0) cell++;
        if (cell == 81) return true;
        int r = cell / 9, c = cell % 9;
        for (int d = 1; d <= 9; d++) {
            if (!fitsByLooking(g, r, c, d)) continue;
            g[r][c] = d;
            placed++;
            if (solveByLooking(g, cell + 1)) return true;
            g[r][c] = 0;
        }
        return false;
    }

    // The turn: a table per row, per column and per box of the digits already used there, as the guards kept
    // their taken columns and diagonals. A digit fits when three boxes of the tables say it is free. And fill
    // next the empty cell with the fewest digits left, so dead ends show up early.
    public static boolean solve(int[][] g) {
        boolean[][] row = new boolean[9][10], col = new boolean[9][10], box = new boolean[9][10];
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (g[r][c] != 0) {
                    int d = g[r][c];
                    if (row[r][d] || col[c][d] || box[r / 3 * 3 + c / 3][d]) return false;
                    row[r][d] = col[c][d] = box[r / 3 * 3 + c / 3][d] = true;
                }
        return fill(g, row, col, box);
    }

    static boolean fill(int[][] g, boolean[][] row, boolean[][] col, boolean[][] box) {
        int bestR = -1, bestC = -1, fewest = 10;
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                if (g[r][c] != 0) continue;
                int free = 0;
                for (int d = 1; d <= 9; d++) { looks++; if (!row[r][d] && !col[c][d] && !box[r / 3 * 3 + c / 3][d]) free++; }
                if (free < fewest) { fewest = free; bestR = r; bestC = c; }
            }
        if (bestR < 0) return true;
        int r = bestR, c = bestC, b = r / 3 * 3 + c / 3;
        for (int d = 1; d <= 9; d++) {
            if (row[r][d] || col[c][d] || box[b][d]) continue;
            g[r][c] = d;
            placed++;
            row[r][d] = col[c][d] = box[b][d] = true;
            if (fill(g, row, col, box)) return true;
            row[r][d] = col[c][d] = box[b][d] = false;
            g[r][c] = 0;
        }
        return false;
    }

    // Sudoku Solver: fill the board in place.
    public static void solveSudoku(char[][] board) {
        int[][] g = new int[9][9];
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) g[r][c] = board[r][c] == '.' ? 0 : board[r][c] - '0';
        solve(g);
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) board[r][c] = (char) ('0' + g[r][c]);
    }

    // Whether a full grid keeps every rule and every given digit.
    public static boolean valid(int[][] g, int[][] given) {
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                int d = g[r][c];
                if (d < 1 || d > 9 || (given[r][c] != 0 && given[r][c] != d)) return false;
                g[r][c] = 0;
                looks = 0;
                boolean ok = fitsByLooking(g, r, c, d);
                g[r][c] = d;
                if (!ok) return false;
            }
        return true;
    }

    // N-Queens: every board, one queen a row, with the taken columns and both diagonals in tables.
    public static List<List<String>> solveNQueens(int n) {
        List<List<String>> boards = new ArrayList<>();
        place(0, n, new int[n], new boolean[n], new boolean[2 * n], new boolean[2 * n], boards);
        return boards;
    }

    static void place(int r, int n, int[] col, boolean[] ct, boolean[] dt, boolean[] ut, List<List<String>> boards) {
        if (r == n) {
            List<String> board = new ArrayList<>();
            for (int q : col) {
                char[] line = new char[n];
                for (int k = 0; k < n; k++) line[k] = k == q ? 'Q' : '.';
                board.add(new String(line));
            }
            boards.add(board);
            return;
        }
        for (int c = 0; c < n; c++) {
            if (ct[c] || dt[r + c] || ut[r - c + n]) continue;
            ct[c] = dt[r + c] = ut[r - c + n] = true;
            col[r] = c;
            place(r + 1, n, col, ct, dt, ut, boards);
            ct[c] = dt[r + c] = ut[r - c + n] = false;
        }
    }

    static final String[] PAPER = {"53..7....", "6..195...", ".98....6.", "8...6...3", "4..8.3..1",
        "7...2...6", ".6....28.", "...419..5", "....8..79"};
    static final String[] HARD = {"8........", "..36.....", ".7..9.2..", ".5...7...", "....457..",
        "...1...3.", "..1....68", "..85...1.", ".9....4.."};
    static final String[] AGAINST = {".........", ".....3.85", "..1.2....", "...5.7...", "..4...1..",
        ".9.......", "5......73", "..2.1....", "....4...9"};

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        char[][] board = new char[9][];
        for (int r = 0; r < 9; r++) board[r] = PAPER[r].toCharArray();
        solveSudoku(board);
        String[] answer = {"534678912", "672195348", "198342567", "859761423", "426853791",
            "713924856", "961537284", "287419635", "345286179"};
        for (int r = 0; r < 9; r++) assert new String(board[r]).equals(answer[r]);
        List<List<String>> four = solveNQueens(4);
        assert four.size() == 2 && four.get(0).get(0).equals(".Q..") && four.get(1).get(0).equals("..Q.");
        assert solveNQueens(1).size() == 1 && solveNQueens(3).isEmpty();
        for (int n = 1; n <= 8; n++) assert solveNQueens(n).size() == Backtracking.guards(n);
        int[] first = Backtracking.firstLayout(8);
        assert solveNQueens(8).get(0).get(0).indexOf('Q') == first[0];
        int[][] bad = grid(PAPER);
        bad[0][2] = 5;                                   // a second 5 in the top row
        assert !solve(bad);
    }

    public static void main(String[] args) {
        selfCheck();
        for (String[] puzzle : new String[][] {PAPER, HARD, AGAINST}) {
            int[][] a = grid(puzzle), b = grid(puzzle);
            looks = 0; placed = 0; long t0 = System.nanoTime(); boolean sa = solveByLooking(a, 0);
            long la = looks, pa = placed, ma = (System.nanoTime() - t0) / 1_000_000;
            looks = 0; placed = 0; long t1 = System.nanoTime(); boolean sb = solve(b);
            long lb = looks, pb = placed, mb = (System.nanoTime() - t1) / 1_000_000;
            String which = puzzle == PAPER ? "newspaper" : puzzle == HARD ? "hard" : "against reading order";
            System.out.println(which + ": by looking " + pa + " digits placed, " + la + " looks, " + ma + " ms; by tables " + pb + " placed, " + lb + " looks, " + mb + " ms; solved " + (sa && sb && valid(b, grid(puzzle))));
        }
        System.out.println("queens: 8 by 8 has " + solveNQueens(8).size() + " boards, 12 by 12 has " + solveNQueens(12).size());
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Whether a digit fits, by looking along row, column and box | new | `NQueens.fitsByLooking` |
| First try: cells in reading order | new | `NQueens.solveByLooking` |
| Used-digit tables, fewest-choices cell first | new | `NQueens.solve` |
| Sudoku Solver | new | `NQueens.solveSudoku` |
| Whether a full grid keeps every rule | new | `NQueens.valid` |
| N-Queens, every board written out | new | `NQueens.solveNQueens` |
| The count of guard layouts, to check against | backtracking | `Backtracking.guards` |
| The first guard layout, to check against | backtracking | `Backtracking.firstLayout` |


## What it costs

With the tables and the fewest-choices cell, the weekday puzzle takes 51 digits placed, the hard one 10,101 and the one against reading order 45,267 placed and 14,264,046 looks, about 77 ms. The cost of a search is the size of the tree it walks, so it has no neat formula; choosing well prunes the tree.


## Where it came from

Placing eight queens was posed by Max Bezzel in 1848 and is the classic first example of backtracking in Dijkstra's notes on structured programming [label: documented] [src: E. W. Dijkstra, Notes on structured programming, in Structured Programming, Academic Press, 1972]. Filling the most constrained cell first is a folklore rule of search [label: folklore].


## Unlocked

- LC 37 Sudoku Solver · anchor
- LC 51 N-Queens · anchor


## The hook

After the show, the groundskeeper lays a new walkway two tiles wide and 30 tiles long. The tiles come as dominoes, two squares long, which lie flat or stand across, and as L-shaped pieces of three squares. How many different walkways are there? Backtracking would lay every walkway one tile at a time, and there are more than nine billion. But a half-laid walkway leaves only a few shapes of ragged edge. Can the count go column by column, with a box for each shape of edge?
