---
stop: grid-of-boxes
title: Grid of boxes
class: GridOfBoxes
builds_on:
ideas: I-L0044
borrows:
status: draft
date: 2026-12-15
---

## The scene

A photo app has a "soften" button. Press it and every pixel of the picture becomes the average of itself and the eight pixels around it, so hard edges and speckles melt a little. The picture is a thumbnail, 1,000 pixels wide and 1,000 tall, a million pixels, and each one is a brightness from 0 to 255. Every pixel is named by two numbers, how far down and how far across, and softening one pixel means reading its neighbours: one row up, the same row, one row down, and one column either side.

The person who pressed the button expects the new picture before their thumb leaves the screen.

## In hand

You have the numbered box: a row of boxes, each reached in one step by its number. You used rows of boxes for digits, depots and, in Direct-address table, for counters indexed by the key itself. That chapter ended on a key made of two numbers, a row and a column, which a single row of boxes does not take directly. This chapter calls no code from earlier stops.

## First try

A row of boxes takes one number, so give it entries that carry their own two numbers. Each entry remembers its row, its column and its brightness, and the million entries sit in one long row. To read pixel (7, 12), walk the entries until you meet the one whose row is 7 and whose column is 12. Nothing is lost, every pixel can be found, and for a 3 by 3 picture you would never know there was a problem.

## The wall

Finding a pixel now costs a walk, and the walk gets longer the further down the picture the pixel is. Softening needs about nine reads per pixel. On a small 30 by 30 picture the run below makes 7,744 neighbour reads, and the scanning store spends 3,488,672 steps finding them. On the 1,000 by 1,000 thumbnail it is 8,988,004 reads, and with an average walk of half a million entries each, about four and a half million million steps. The thumb has long left the screen.

## The turn

The two numbers were already telling you where to look; the first try just did not listen. Make a row of 1,000 boxes, one per picture row. In each of those boxes put not a number but a whole row of 1,000 boxes, the pixels of that picture row. Now pixel (7, 12) is two steps: go to box 7 of the outer row, which hands you picture row 7, and go to box 12 of that.

That is a grid of boxes: a row whose boxes each hold a row. What is new is that a box may hold another row, or rather where to find it, so the outer row is a row of references. In Java you write `int[][] img`, and `img[7]` is a whole row while `img[7][12]` is one pixel. Walk down a column by keeping the second number fixed and moving the first. Neighbours are one step away in any direction, as long as you check that you have not stepped off an edge.

With a grid in hand, a lot of everyday things become plain loops: the two diagonals of a square, a board game's rows and columns, the shadows of stacked cubes, a word puzzle read across and down. And the trick from Direct-address table works one level up: when every box wants its row's count and its column's count, keep one counter per row and one per column, and compute each box from two reads.

## The tool

```java
public class GridOfBoxes {
    public static long rounds;                           // boxes read, so we can count the work

    // The first try: one long row of entries, each remembering its own row and column. Finding one means scanning.
    public static int lookupByScanning(int[] rowOf, int[] colOf, int[] value, int r, int c) {
        for (int k = 0; k < value.length; k++) {
            rounds++;
            if (rowOf[k] == r && colOf[k] == c) return value[k];
        }
        throw new IllegalArgumentException("no entry at " + r + ", " + c);
    }

    // Smoothing with the scanning store: every pixel becomes the average of itself and its neighbours.
    public static int[] smoothByScanning(int h, int w, int[] rowOf, int[] colOf, int[] value) {
        int[] out = new int[h * w];
        int k = 0;
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                int sum = 0, count = 0;
                for (int dr = -1; dr <= 1; dr++)
                    for (int dc = -1; dc <= 1; dc++) {
                        int rr = r + dr, cc = c + dc;
                        if (rr < 0 || rr >= h || cc < 0 || cc >= w) continue;
                        sum += lookupByScanning(rowOf, colOf, value, rr, cc);
                        count++;
                    }
                out[k++] = sum / count;
            }
        return out;
    }

    // The turn: a row whose boxes each hold a whole row. grid[r] is row r, grid[r][c] the box in it.
    public static int[][] smooth(int[][] img) {
        int h = img.length, w = img[0].length;
        int[][] out = new int[h][w];
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                int sum = 0, count = 0;
                for (int dr = -1; dr <= 1; dr++)
                    for (int dc = -1; dc <= 1; dc++) {
                        int rr = r + dr, cc = c + dc;
                        if (rr < 0 || rr >= h || cc < 0 || cc >= w) continue;
                        rounds++;
                        sum += img[rr][cc];             // two numbers, two steps, no search
                        count++;
                    }
                out[r][c] = sum / count;
            }
        return out;
    }

    // Both diagonals of a square grid; when the side is odd the middle box sits on both, so count it once.
    public static int diagonalSum(int[][] m) {
        int n = m.length, sum = 0;
        for (int i = 0; i < n; i++) sum += m[i][i] + m[i][n - 1 - i];
        if (n % 2 == 1) sum -= m[n / 2][n / 2];
        return sum;
    }

    // Every box equals the one up and to the left of it.
    public static boolean isToeplitz(int[][] m) {
        for (int r = 1; r < m.length; r++)
            for (int c = 1; c < m[r].length; c++)
                if (m[r][c] != m[r - 1][c - 1]) return false;
        return true;
    }

    // Count each ship once, at its top-left box: an 'X' with no 'X' above it and none to its left.
    public static int countShips(char[][] board) {
        int ships = 0;
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[r].length; c++) {
                if (board[r][c] != 'X') continue;
                if (r > 0 && board[r - 1][c] == 'X') continue;
                if (c > 0 && board[r][c - 1] == 'X') continue;
                ships++;
            }
        return ships;
    }

    // Play the moves onto a 3 by 3 board, then check the three rows, three columns and two diagonals.
    public static String ticTacToe(int[][] moves) {
        char[][] b = new char[3][3];
        for (int i = 0; i < moves.length; i++) b[moves[i][0]][moves[i][1]] = i % 2 == 0 ? 'A' : 'B';
        for (int i = 0; i < 3; i++) {
            if (b[i][0] != 0 && b[i][0] == b[i][1] && b[i][1] == b[i][2]) return "" + b[i][0];
            if (b[0][i] != 0 && b[0][i] == b[1][i] && b[1][i] == b[2][i]) return "" + b[0][i];
        }
        if (b[1][1] != 0 && ((b[0][0] == b[1][1] && b[1][1] == b[2][2]) || (b[0][2] == b[1][1] && b[1][1] == b[2][0])))
            return "" + b[1][1];
        return moves.length == 9 ? "Draw" : "Pending";
    }

    // Stacks of cubes seen from above, the front and the side: count the non-empty boxes, the tallest per row, per column.
    public static int shadowArea(int[][] heights) {
        int n = heights.length, area = 0;
        for (int i = 0; i < n; i++) {
            int rowTop = 0, colTop = 0;
            for (int j = 0; j < n; j++) {
                if (heights[i][j] > 0) area++;
                rowTop = Math.max(rowTop, heights[i][j]);
                colTop = Math.max(colTop, heights[j][i]);   // swap the two numbers to walk down a column
            }
            area += rowTop + colTop;
        }
        return area;
    }

    // Words of equal length stacked as rows; a column must read in order top to bottom, or it goes.
    public static int columnsOutOfOrder(String[] rows) {
        int bad = 0;
        for (int c = 0; c < rows[0].length(); c++)
            for (int r = 1; r < rows.length; r++)
                if (rows[r].charAt(c) < rows[r - 1].charAt(c)) { bad++; break; }
        return bad;
    }

    // For every box: ones in its row plus ones in its column, minus the zeros in both. Count rows and columns once.
    public static int[][] onesMinusZeros(int[][] g) {
        int h = g.length, w = g[0].length;
        int[] rowOnes = new int[h], colOnes = new int[w];
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) { rowOnes[r] += g[r][c]; colOnes[c] += g[r][c]; }
        int[][] out = new int[h][w];
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++)
                out[r][c] = 2 * rowOnes[r] + 2 * colOnes[c] - h - w;
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int h = 30, w = 30;
        int[][] img = new int[h][w];
        int[] rowOf = new int[h * w], colOf = new int[h * w], value = new int[h * w];
        int k = 0;
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                img[r][c] = (r * 7 + c * 13) % 256;
                rowOf[k] = r; colOf[k] = c; value[k] = img[r][c]; k++;
            }
        rounds = 0;
        int[] slow = smoothByScanning(h, w, rowOf, colOf, value);
        long slowRounds = rounds;
        rounds = 0;
        int[][] fast = smooth(img);
        assert rounds == 7_744;                                      // 3 by 3 neighbourhoods, cut at the edges
        assert slowRounds == 3_488_672;
        for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) assert slow[r * w + c] == fast[r][c];
        assert smooth(new int[][]{{100, 200}, {200, 100}})[0][0] == 150;
        assert diagonalSum(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}) == 25;
        assert isToeplitz(new int[][]{{1, 2, 3}, {5, 1, 2}}) && !isToeplitz(new int[][]{{1, 2}, {2, 2}});
        assert countShips(new char[][]{"X..X".toCharArray(), "...X".toCharArray(), "XX.X".toCharArray()}) == 3;
        assert ticTacToe(new int[][]{{0, 0}, {1, 1}, {0, 1}, {2, 2}, {0, 2}}).equals("A");
        assert ticTacToe(new int[][]{{1, 1}, {0, 0}}).equals("Pending");
        assert shadowArea(new int[][]{{1, 2}, {3, 4}}) == 17;
        assert columnsOutOfOrder(new String[]{"cab", "dbc", "efa"}) == 1;
        assert onesMinusZeros(new int[][]{{1, 0}, {1, 1}})[0][1] == 0 && onesMinusZeros(new int[][]{{1, 0}, {1, 1}})[1][0] == 4;
    }

    public static void main(String[] args) {
        selfCheck();
        int h = 30, w = 30;
        int[][] img = new int[h][w];
        int[] rowOf = new int[h * w], colOf = new int[h * w], value = new int[h * w];
        int k = 0;
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                img[r][c] = (r * 7 + c * 13) % 256;
                rowOf[k] = r; colOf[k] = c; value[k] = img[r][c]; k++;
            }
        rounds = 0;
        smoothByScanning(h, w, rowOf, colOf, value);
        long slowRounds = rounds;
        rounds = 0;
        smooth(img);
        System.out.println("30 by 30 picture smoothed: " + rounds + " reads with a grid, " + slowRounds + " by scanning");
        System.out.println("diagonals of 1..9 in a 3 by 3 grid: " + diagonalSum(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}));
        System.out.println("tic-tac-toe: " + ticTacToe(new int[][]{{0, 0}, {1, 1}, {0, 1}, {2, 2}, {0, 2}}) + " wins");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: entries that carry their own row and column, found by scanning | new | `GridOfBoxes.lookupByScanning` |
| Softening with the scanning store | new | `GridOfBoxes.smoothByScanning` |
| A row of rows: each pixel in two steps, edges checked | new | `GridOfBoxes.smooth` |
| Both diagonals, with the middle counted once | new | `GridOfBoxes.diagonalSum` |
| Compare each box with the one up and to the left | new | `GridOfBoxes.isToeplitz` |
| Count each ship at its top-left corner | new | `GridOfBoxes.countShips` |
| Fill a board, then check its lines | new | `GridOfBoxes.ticTacToe` |
| Walk rows and columns by swapping the two numbers | new | `GridOfBoxes.shadowArea` |
| Read a stack of words down its columns | new | `GridOfBoxes.columnsOutOfOrder` |
| One counter per row and per column | new | `GridOfBoxes.onesMinusZeros` |

## What it costs

Reading a box of a grid is two steps whatever the grid's size, so softening costs one read per neighbour: 7,744 reads for the 30 by 30 picture against 3,488,672 steps for the scanning store, and 8,988,004 reads for the 1,000 by 1,000 thumbnail. The memory is one box per pixel, a million for the thumbnail, plus the outer row of 1,000 references and a second grid for the softened picture.

## Where it came from

Arrays with more than one subscript are as old as high-level languages: the first FORTRAN, released by IBM in 1957, already let a programmer write arrays with up to three subscripts, for the matrices of scientific work [label: documented] [src: Wikipedia, Fortran; J. Backus et al., The FORTRAN Automatic Coding System, 1957].

Storing a two-dimensional array as a row of references to rows, as Java does, is a choice among several, and nobody is credited with it [label: unknown].

## Unlocked

- LC 419 Battleships in a Board · anchor
- LC 661 Image Smoother · anchor
- LC 766 Toeplitz Matrix · anchor
- LC 861 Score After Flipping Matrix · anchor
- LC 883 Projection Area of 3D Shapes · anchor
- LC 892 Surface Area of 3D Shapes · anchor
- LC 944 Delete Columns to Make Sorted · anchor
- LC 1222 Queens That Can Attack the King · anchor
- LC 1253 Reconstruct a 2-Row Binary Matrix · anchor
- LC 1275 Find Winner on a Tic Tac Toe Game · anchor
- LC 1476 Subrectangle Queries · anchor
- LC 1572 Matrix Diagonal Sum · anchor
- LC 1605 Find Valid Matrix Given Row and Column Sums · anchor
- LC 1958 Check if Move is Legal · anchor
- LC 2201 Count Artifacts That Can Be Extracted · anchor
- LC 422 Valid Word Square · anchor
- LC 2878 Get the Size of a DataFrame · anchor
- LC 2886 Change Data Type · anchor
- LC 2887 Fill Missing Data · anchor
- LC 2889 Reshape Data: Pivot · structure
- LC 955 Delete Columns to Make Sorted II · constraint
- LC 2482 Difference Between Ones and Zeros in Row and Column · constraint
- LC 2923 Find Champion I · constraint
- LC 3127 Make a Square with the Same Color · constraint
- LC 3142 Check if Grid Satisfies Conditions · constraint

## The hook

You now have rows to keep things in, and that sends you back to the shop's till roll in Range by two prefixes. The roll printed a running total after every receipt, and the owner answered any stretch with one subtraction. Your code never kept those totals: it carried one and threw the rest away, so every new question had to walk the row again. What if you kept the running total at every position, in a row of its own, so that the sum of any stretch is waiting for you?
