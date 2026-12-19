---
stop: maximal-square
title: Maximal square
class: MaximalSquare
builds_on: unique-paths
ideas: I-A0427
borrows:
status: draft
date: 2026-12-15
---

## The scene

The field behind the fair is mapped for next season as a grid of 1,000 by 1,000 plots. Most plots are free; about one in 2,000 holds a tree, a post or a puddle that cannot be moved. The big top needs a square of free plots, and the bigger the square the bigger the tent that can go up. The site manager wants the side of the biggest free square and where it lies, and, for the stall planners, how many free squares of every size the field holds.


## In hand

- **Unique paths** (`UniquePaths`): a grid of boxes, each filled from the box above and the box to the left, so one pass in reading order fills them all.
- **Tabulation** and **the running best**, through the stops before: fill boxes in an order where each needs only boxes already filled, and keep the best seen.


## First try

Stand on every plot as the top-left corner of a square and grow the square one size at a time, looking only at the new row along the bottom and the new column down the right, until a taken plot or the edge of the field stops it. Keep the biggest. On a field of 100 by 100 plots it finds a square of side 78 after 9,448,384 looks.


## The wall

A free field is the worst case for growing, because every corner grows a big square before it stops. A field of 200 by 200 took 43,189,176 looks and 300 by 300 took 115,582,408. The real field of 1,000 by 1,000 has a million corners, and many of them grow squares more than a hundred plots across, each looked at plot by plot: billions of looks, nearly all of them at plots that the corner beside it has just looked at.


## The turn

Turn the square round: instead of the square that starts at a plot, ask for the biggest square that ends at it, with the plot as its bottom-right corner. If the plot is free, that square can only be as big as the squares ending just above it, just to its left and just above-left allow, because those three overlap to cover everything the bigger square needs except the corner itself. So it is one more than the smallest of the three. That is the grid of unique paths again, filled in reading order, except that a box takes the smallest of three neighbours and adds one, where the routes added the two neighbours together.


## The tool

```java
public class MaximalSquare {
    public static long work;                            // plots looked at or boxes filled, to count the work

    // The field: n by n plots, each taken with chance 1 in `oneIn`, from a seed. true means free.
    public static boolean[][] field(int n, int oneIn, long seed) {
        boolean[][] free = new boolean[n][n];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                free[r][c] = seed % oneIn != 0;
            }
        return free;
    }

    // First try: from every plot as the top-left corner, grow the square one size at a time,
    // looking at the new row and the new column, until a taken plot or the edge stops it.
    public static int byGrowing(boolean[][] free) {
        int n = free.length, m = free[0].length, best = 0;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < m; c++) {
                int s = 0;
                grow:
                while (r + s < n && c + s < m) {
                    for (int k = 0; k <= s; k++) {
                        work += 2;
                        if (!free[r + s][c + k] || !free[r + k][c + s]) break grow;
                    }
                    s++;
                }
                best = Math.max(best, s);
            }
        return best;
    }

    // The turn: side[r][c] is the biggest free square whose bottom-right corner is (r, c). It is one more
    // than the smallest of the squares ending just above, just to the left and just above-left.
    public static int[][] sides(boolean[][] free) {
        int n = free.length, m = free[0].length;
        int[][] side = new int[n][m];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < m; c++) {
                work++;
                if (!free[r][c]) continue;
                if (r == 0 || c == 0) side[r][c] = 1;
                else side[r][c] = 1 + Math.min(side[r - 1][c - 1], Math.min(side[r - 1][c], side[r][c - 1]));
            }
        return side;
    }

    // The biggest square: {side, bottom row, right column}.
    public static int[] biggest(boolean[][] free) {
        int[][] side = sides(free);
        int[] best = {0, -1, -1};
        for (int r = 0; r < side.length; r++)
            for (int c = 0; c < side[0].length; c++)
                if (side[r][c] > best[0]) best = new int[] {side[r][c], r, c};
        return best;
    }

    // How many free squares of every size: a box of side s ends exactly s squares at that corner.
    public static long freeSquares(boolean[][] free) {
        long count = 0;
        for (int[] row : sides(free)) for (int s : row) count += s;
        return count;
    }

    // Maximal Square: the area of the biggest square of '1's.
    public static int maximalSquare(char[][] matrix) {
        boolean[][] free = new boolean[matrix.length][matrix[0].length];
        for (int r = 0; r < matrix.length; r++)
            for (int c = 0; c < matrix[0].length; c++) free[r][c] = matrix[r][c] == '1';
        int s = biggest(free)[0];
        return s * s;
    }

    // Count Fertile Pyramids in a Land: the same rule turned to a pyramid. Its apex grows one row down
    // as far as the three cells below allow; read from the top for pyramids and from the bottom for upside-down ones.
    public static int countPyramids(int[][] grid) {
        return pyramids(grid, true) + pyramids(grid, false);
    }

    static int pyramids(int[][] grid, boolean downward) {
        int n = grid.length, m = grid[0].length, count = 0;
        int[][] h = new int[n][m];
        for (int k = n - 1; k >= 0; k--) {
            int r = downward ? k : n - 1 - k, below = downward ? r + 1 : r - 1;
            for (int c = 0; c < m; c++) {
                if (grid[r][c] == 0) continue;
                if (below < 0 || below >= n || c == 0 || c == m - 1) h[r][c] = 1;
                else h[r][c] = 1 + Math.min(h[below][c], Math.min(h[below][c - 1], h[below][c + 1]));
                count += h[r][c] - 1;
            }
        }
        return count;
    }

    // ---- the checks (not part of the tool)
    static long squaresByTrying(boolean[][] free) {
        int n = free.length, m = free[0].length;
        long count = 0;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < m; c++)
                for (int s = 1; r + s <= n && c + s <= m; s++) {
                    boolean ok = true;
                    for (int i = 0; i < s && ok; i++) for (int j = 0; j < s && ok; j++) ok = free[r + i][c + j];
                    if (ok) count++;
                }
        return count;
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {100, 200, 300}) {
            boolean[][] f = field(n, 2000, 240);
            work = 0; int a = byGrowing(f); long w1 = work;
            work = 0; int b = biggest(f)[0];
            System.out.println(n + " by " + n + ": side " + a + " by growing after " + w1 + " looks; table " + b + " after " + work + " boxes");
        }
        boolean[][] big = field(1000, 2000, 2400);
        work = 0; long t0 = System.nanoTime();
        int[] sq = biggest(big);
        System.out.println("1000 by 1000: side " + sq[0] + " ending at row " + sq[1] + ", column " + sq[2] + " after " + work + " boxes, "
                + (System.nanoTime() - t0) / 1_000_000 + " ms; free squares " + freeSquares(big));
        System.out.println("checks pass");
    }

    public static void selfCheck() {
        char[][] m = {"10100".toCharArray(), "10111".toCharArray(), "11111".toCharArray(), "10010".toCharArray()};
        assert maximalSquare(m) == 4;
        assert maximalSquare(new char[][] {"01".toCharArray(), "10".toCharArray()}) == 1 && maximalSquare(new char[][] {"0".toCharArray()}) == 0;
        for (long seed = 1; seed <= 6; seed++) {
            boolean[][] f = field(15, 6, seed);
            assert byGrowing(f) == biggest(f)[0] && freeSquares(f) == squaresByTrying(f);
        }
        assert countPyramids(new int[][] {{0, 1, 1, 0}, {1, 1, 1, 1}}) == 2;
        assert countPyramids(new int[][] {{1, 1, 1}, {1, 1, 1}}) == 2;
        assert countPyramids(new int[][] {{1, 1, 1, 1, 0}, {1, 1, 1, 1, 1}, {1, 1, 1, 1, 1}, {0, 1, 0, 0, 1}}) == 13;
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The field from a seed | new | `MaximalSquare.field` |
| First try: grow from every corner | new | `MaximalSquare.byGrowing` |
| The biggest square ending at each plot | new | `MaximalSquare.sides` |
| The biggest square and where it ends | new | `MaximalSquare.biggest` |
| Free squares of every size | new | `MaximalSquare.freeSquares` |
| Maximal Square | new | `MaximalSquare.maximalSquare` |
| Count Fertile Pyramids in a Land | new | `MaximalSquare.countPyramids` |


## What it costs

One box per plot and one step per box. The field of 1,000 by 1,000 fills its million boxes in about 10 milliseconds: the biggest free square has side 128 and ends at row 176, column 447, counting from 0. The same boxes add up to 37,545,141 free squares of every size, because a box of side s ends exactly s free squares. The 300 by 300 field took 90,000 boxes against 115,582,408 looks by growing. Only the row above is ever read, so two rows of boxes are enough when the squares themselves are not needed.


## Where it came from

The largest square of ones in a grid of zeros and ones is a classic exercise in dynamic programming for teaching and interviews, and who first posed it is not clear [label: unknown]. The rule of one more than the smallest of three neighbours is a standard step with no single author [label: folklore].


## Unlocked

- LC 221 Maximal Square · anchor
- LC 2088 Count Fertile Pyramids in a Land · structure
- LC 4016 Maximum Area of Two Non-Overlapping Square Submatrices · combo


## The hook

Back at the token exchange, the treasurer asks a last question about the season's 365 prices. What if there had been no limit at all on trades: buy and sell as often as you like, though never holding two lots at once? Two trades needed a chain of four running numbers, and ten trades a chain of twenty. Does trading without a limit need a chain of hundreds, or something much simpler?
