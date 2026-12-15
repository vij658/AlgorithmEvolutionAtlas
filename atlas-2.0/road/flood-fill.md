---
stop: flood-fill
title: Flood fill
class: FloodFill
builds_on: backtracking
ideas: I-A0266
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The poster for next year's fun run is a grid of coloured squares. Its border design is a winding path of colour 1: rings inside rings, each joined to the next by one gap, alternately at the top and the bottom, so the path snakes from the outside edge to the middle. The designer clicks the corner square with the paint bucket and wants the whole joined path to turn colour 3, stopping at every square of another colour. The draft is 200 squares a side; the print file is 2,000 squares a side, with over two million squares in the path.


## In hand

From Backtracking: try a choice, go as far as it leads, and when nothing more can be tried from here, back out to the last place with a choice left. From Stack: a pile where the last thing put on is the first taken off, which is exactly the record of where to back out to, kept without one call per step.


## First try

Mark the clicked square. Then sweep the whole poster from top to bottom, marking every square of the old colour that touches a marked square, and sweep again, and again, until a sweep marks nothing new. Every square of the path is reached in the end.


## The wall

A sweep runs top to bottom and left to right, so the marking spreads quickly down and to the right but only one square per sweep up or to the left. The path doubles back on itself at every ring. On the 200-square draft it takes 4,828 sweeps, 193,120,000 square looks, to fill 20,250 squares. On the 2,000-square print file the sweeps would number in the hundreds of thousands, each over four million squares.


## The turn

Spread from the clicked square instead of sweeping. Recolour a square the moment it is reached, so the new colour is its own mark and nothing is reached twice. Then try its four neighbours: each one of the old colour is recoloured and put on a stack to have its own neighbours tried. When the stack is empty, every square joined to the first has been reached, however the path winds. This is Backtracking with nothing to undo; the stack holds the squares still to explore, so even a path of two million squares needs no deep chain of calls. If the new colour is the old colour, there is nothing to do, and stopping at once avoids spreading for ever. The same spreading finds a patch's border, the squares next to the poster's edge or to another colour, and adds up every island of positive numbers in a grid.


## The tool

```java
public class FloodFill {
    public static long steps;                            // cells looked at

    // The poster: rings of colour 1 on a background of colour 0, each ring joined to the next by one gap,
    // so the colour-1 patch winds from the outside in. A few colour-2 dots are scattered over the background.
    public static int[][] poster(int n) {
        int[][] g = new int[n][n];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                int layer = Math.min(Math.min(r, c), Math.min(n - 1 - r, n - 1 - c));
                if (layer % 2 == 0) g[r][c] = 1;
                else if ((r * 31 + c * 17) % 97 == 0) g[r][c] = 2;
            }
        for (int layer = 1; layer < n / 2; layer += 2)  // the gap in each wall, at the middle column, top and bottom in turn
            g[layer % 4 == 1 ? layer : n - 1 - layer][n / 2] = 1;
        return g;
    }

    // The first try: mark the clicked cell, then sweep the whole poster again and again, marking every cell of
    // the old colour that touches a marked cell, until a sweep marks nothing new.
    public static int fillBySweeping(int[][] g, int r0, int c0, int colour) {
        int old = g[r0][c0];
        if (old == colour) return 0;
        int n = g.length, m = g[0].length, sweeps = 0;
        boolean[][] marked = new boolean[n][m];
        marked[r0][c0] = true;
        boolean changed = true;
        while (changed) {
            changed = false;
            sweeps++;
            for (int r = 0; r < n; r++)
                for (int c = 0; c < m; c++) {
                    steps++;
                    if (marked[r][c] || g[r][c] != old) continue;
                    if ((r > 0 && marked[r - 1][c]) || (r + 1 < n && marked[r + 1][c]) || (c > 0 && marked[r][c - 1]) || (c + 1 < m && marked[r][c + 1])) {
                        marked[r][c] = true;
                        changed = true;
                    }
                }
        }
        for (int r = 0; r < n; r++) for (int c = 0; c < m; c++) if (marked[r][c]) g[r][c] = colour;
        return sweeps;
    }

    // The turn: spread from the clicked cell. Recolour a cell the moment it is reached, so the new colour is
    // its own mark; then try each of its four neighbours, and when a cell has no neighbour left to try, back
    // out to the one it was reached from. A stack keeps the cells still to try, instead of one call per cell.
    public static int fill(int[][] g, int r0, int c0, int colour) {
        int old = g[r0][c0];
        if (old == colour) return 0;
        int n = g.length, m = g[0].length, filled = 0;
        int[] stack = StopStack.newStack(n * m);
        g[r0][c0] = colour;
        StopStack.push(stack, r0 * m + c0);
        while (!StopStack.isEmpty(stack)) {
            int cell = StopStack.pop(stack), r = cell / m, c = cell % m;
            filled++;
            int[][] around = {{r - 1, c}, {r + 1, c}, {r, c - 1}, {r, c + 1}};
            for (int[] p : around) {
                steps++;
                if (p[0] < 0 || p[0] >= n || p[1] < 0 || p[1] >= m || g[p[0]][p[1]] != old) continue;
                g[p[0]][p[1]] = colour;
                StopStack.push(stack, p[0] * m + p[1]);
            }
        }
        return filled;
    }

    // LC 1034: recolour only the patch's border: its cells on the poster's edge or next to a cell outside the patch.
    public static void colourBorder(int[][] g, int r0, int c0, int colour) {
        int n = g.length, m = g[0].length, old = g[r0][c0];
        boolean[][] in = new boolean[n][m];
        int[] stack = StopStack.newStack(n * m);
        in[r0][c0] = true;
        StopStack.push(stack, r0 * m + c0);
        int[] border = StopStack.newStack(n * m);
        while (!StopStack.isEmpty(stack)) {
            int cell = StopStack.pop(stack), r = cell / m, c = cell % m;
            boolean edge = false;
            int[][] around = {{r - 1, c}, {r + 1, c}, {r, c - 1}, {r, c + 1}};
            for (int[] p : around) {
                if (p[0] < 0 || p[0] >= n || p[1] < 0 || p[1] >= m || g[p[0]][p[1]] != old) { edge = true; continue; }
                if (!in[p[0]][p[1]]) { in[p[0]][p[1]] = true; StopStack.push(stack, p[0] * m + p[1]); }
            }
            if (edge) StopStack.push(border, cell);
        }
        while (!StopStack.isEmpty(border)) { int cell = StopStack.pop(border); g[cell / m][cell % m] = colour; }
    }

    // LC 3619: islands of positive cells; count those whose total is divisible by k.
    public static int islandsDivisible(int[][] g, int k) {
        int n = g.length, m = g[0].length, count = 0;
        boolean[][] seen = new boolean[n][m];
        int[] stack = StopStack.newStack(n * m);
        for (int r0 = 0; r0 < n; r0++)
            for (int c0 = 0; c0 < m; c0++) {
                if (g[r0][c0] <= 0 || seen[r0][c0]) continue;
                long total = 0;
                seen[r0][c0] = true;
                StopStack.push(stack, r0 * m + c0);
                while (!StopStack.isEmpty(stack)) {
                    int cell = StopStack.pop(stack), r = cell / m, c = cell % m;
                    total += g[r][c];
                    int[][] around = {{r - 1, c}, {r + 1, c}, {r, c - 1}, {r, c + 1}};
                    for (int[] p : around)
                        if (p[0] >= 0 && p[0] < n && p[1] >= 0 && p[1] < m && g[p[0]][p[1]] > 0 && !seen[p[0]][p[1]]) {
                            seen[p[0]][p[1]] = true;
                            StopStack.push(stack, p[0] * m + p[1]);
                        }
                }
                if (total % k == 0) count++;
            }
        return count;
    }

    public static int countColour(int[][] g, int colour) {
        int k = 0;
        for (int[] row : g) for (int v : row) if (v == colour) k++;
        return k;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] small = poster(200), small2 = poster(200);
        int ones = countColour(small, 1);
        steps = 0; int sweeps = fillBySweeping(small, 0, 0, 3); long sweepSteps = steps;
        steps = 0; int filled = fill(small2, 0, 0, 3); long fillSteps = steps;
        boolean same = java.util.Arrays.deepEquals(small, small2);

        int[][] big = poster(2_000);
        int bigOnes = countColour(big, 1);
        steps = 0; int bigFilled = fill(big, 0, 0, 3); long bigSteps = steps;
        int leftOver = countColour(big, 1);

        assert ones == 20_250 && sweeps == 4_828 && filled == 20_250 && same && sweepSteps == 193_120_000 && fillSteps == 81_000;
        assert bigOnes == 2_002_500 && bigFilled == 2_002_500 && bigSteps == 8_010_000 && leftOver == 0;
        int[][] a = {{1, 1, 1}, {1, 1, 0}, {1, 0, 1}}; fill(a, 1, 1, 2);
        int[][] b = {{0, 0, 0}, {0, 0, 0}}; fill(b, 0, 0, 0);
        int[][] c = {{1, 1}, {1, 2}}; colourBorder(c, 0, 0, 3);
        int[][] d = {{1, 2, 2}, {2, 3, 2}}; colourBorder(d, 0, 1, 3);
        int[][] e = {{1, 1, 1}, {1, 1, 1}, {1, 1, 1}}; colourBorder(e, 1, 1, 2);
        assert java.util.Arrays.deepEquals(a, new int[][] {{2, 2, 2}, {2, 2, 0}, {2, 0, 1}});
        assert java.util.Arrays.deepEquals(b, new int[][] {{0, 0, 0}, {0, 0, 0}});
        assert java.util.Arrays.deepEquals(c, new int[][] {{3, 3}, {3, 2}});
        assert java.util.Arrays.deepEquals(d, new int[][] {{1, 3, 3}, {2, 3, 3}});
        assert java.util.Arrays.deepEquals(e, new int[][] {{2, 2, 2}, {2, 1, 2}, {2, 2, 2}});
        assert islandsDivisible(new int[][] {{0, 2, 1, 0, 0}, {0, 5, 0, 0, 5}, {0, 0, 1, 0, 0}, {0, 1, 4, 7, 0}, {0, 2, 0, 0, 8}}, 5) == 2;
        assert islandsDivisible(new int[][] {{3, 0, 3, 0}, {0, 3, 0, 3}, {3, 0, 3, 0}}, 3) == 6;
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
| The poster with its winding path | new | `FloodFill.poster` |
| The first try: sweep until nothing changes | new | `FloodFill.fillBySweeping` |
| A stack of squares still to try | stack | `StopStack.newStack`, `StopStack.push`, `StopStack.pop`, `StopStack.isEmpty` |
| Spread from the clicked square | new | `FloodFill.fill` |
| Recolour only the patch's border | new | `FloodFill.colourBorder` |
| Islands of positive numbers and their totals | new | `FloodFill.islandsDivisible` |
| Count a colour's squares | new | `FloodFill.countColour` |


## What it costs

Spreading looks at each filled square's four neighbours once: 81,000 looks for the draft's 20,250 squares, against 193,120,000 by sweeping, with the same result. The print file's 2,002,500 path squares take 8,010,000 looks, and none is left behind. The stack can hold as many squares as the patch, and the recolouring is the only mark needed.


## Where it came from

Filling a joined region of a picture from a seed point was built into early paint programs; Alvy Ray Smith described the method he used for filling regions of one colour with another. [label: documented] [src: A. R. Smith, "Tint fill", Proceedings of SIGGRAPH 1979, Computer Graphics 13(2), 1979]

Spreading from a starting cell to every reachable neighbour is the same search used for mazes, and in this form it is standard in textbooks and interview collections. [label: folklore]


## Unlocked

- LC 733 Flood Fill · anchor
- LC 1034 Coloring A Border · constraint
- LC 3619 Count Islands With Total Value Divisible by K · combo


## The hook

The poster's sponsor wants the largest possible rectangle of plain background for their logo, made only of blank squares. Every rectangle on a large grid is far too many to try. But each row of the grid, with the blank squares stacked above it, looks like a bar chart. Can the largest rectangle under a bar chart, found with the next smaller bar, be found row by row?
