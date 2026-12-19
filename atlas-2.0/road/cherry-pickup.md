---
stop: cherry-pickup
title: Cherry pickup
class: CherryPickup
builds_on: unique-paths
ideas: I-A0426
borrows:
status: draft
date: 2026-12-16
---

## The scene

An orchard has 70 rows of 70 cherry trees. Only the six middle columns bear fruit, and about half of their trees, each with 1 to 50 cherries; the rest are bare. Two pickers start at the two ends of the first row, one at each corner, and walk down a row at a time, each to the tree below or one of its two neighbours, until both reach the last row. A tree that both pickers stand under is picked only once. The farm wants the most cherries the two can bring in together.


## In hand

From stop 87 (unique paths) a table over a grid where each box is built from the boxes it can be reached from, here the three boxes in the row above, as in the falling path of that stop.


## First try

Plan the left picker's best path alone, row by row, and pick every cherry on it. Then plan the right picker's best path over the trees that are left. Each plan is one quick table over the grid.


## The wall

The two plans bring in 1,887 cherries, but together the pickers can bring in 1,926. The left picker's best path takes cherries the right picker needed more. Trying every pair of paths instead means more than 10 to the power 40 pairs, far too many.


## The turn

Plan both pickers at once, row by row. They always stand in the same row, so a box needs only the two columns: box [c1][c2] holds the most cherries with the pickers in columns c1 and c2 of this row. It comes from the nine pairs of columns in the row above, adds this row's trees, and counts a shared tree once. The orchard takes 3,042,900 steps and finds the 1,926.


## The tool

```java
public class CherryPickup {
    public static long work;                             // boxes filled

    // The best path for one picker from column start in the first row down to the last row, moving to the
    // tree below or one of its two neighbours, as a list of columns, one per row.
    public static int[] bestPathAlone(int[][] g, int start) {
        int rows = g.length, cols = g[0].length;
        long[][] best = new long[rows][cols];
        for (long[] row : best) for (int c = 0; c < cols; c++) row[c] = Long.MIN_VALUE;
        best[0][start] = g[0][start];
        for (int r = 1; r < rows; r++)
            for (int c = 0; c < cols; c++)
                for (int d = -1; d <= 1; d++) {
                    int from = c + d;
                    work++;
                    if (from < 0 || from >= cols || best[r - 1][from] == Long.MIN_VALUE) continue;
                    best[r][c] = Math.max(best[r][c], best[r - 1][from] + g[r][c]);
                }
        int[] path = new int[rows];
        int c = 0;
        for (int k = 1; k < cols; k++) if (best[rows - 1][k] > best[rows - 1][c]) c = k;
        for (int r = rows - 1; r > 0; r--) {
            path[r] = c;
            int back = -1;
            for (int d = -1; d <= 1; d++) {
                int from = c + d;
                if (from >= 0 && from < cols && best[r - 1][from] != Long.MIN_VALUE
                        && best[r - 1][from] + g[r][c] == best[r][c]) { back = from; break; }
            }
            c = back;
        }
        path[0] = c;
        return path;
    }

    // The first try: plan the left picker's best path alone, pick its cherries, then plan the right picker's
    // best path on what is left.
    public static int oneThenOther(int[][] g) {
        int rows = g.length, cols = g[0].length;
        int[][] left = new int[rows][];
        for (int r = 0; r < rows; r++) left[r] = g[r].clone();
        int total = 0;
        int[] a = bestPathAlone(left, 0);
        for (int r = 0; r < rows; r++) { total += left[r][a[r]]; left[r][a[r]] = 0; }
        int[] b = bestPathAlone(left, cols - 1);
        for (int r = 0; r < rows; r++) total += left[r][b[r]];
        return total;
    }

    // The turn: plan both pickers together, row by row. Box [c1][c2] is the most cherries with the pickers in
    // columns c1 and c2 of this row; each comes from the nine pairs of columns in the row above, and a tree
    // both stand under is counted once.
    public static int cherryPickup(int[][] g) {
        int rows = g.length, cols = g[0].length;
        long[][] box = new long[cols][cols];
        for (long[] row : box) for (int c = 0; c < cols; c++) row[c] = -1;
        box[0][cols - 1] = g[0][0] + (cols > 1 ? g[0][cols - 1] : 0);
        for (int r = 1; r < rows; r++) {
            long[][] next = new long[cols][cols];
            for (long[] row : next) for (int c = 0; c < cols; c++) row[c] = -1;
            for (int c1 = 0; c1 < cols; c1++)
                for (int c2 = 0; c2 < cols; c2++) {
                    long here = g[r][c1] + (c1 != c2 ? g[r][c2] : 0);
                    for (int d1 = -1; d1 <= 1; d1++)
                        for (int d2 = -1; d2 <= 1; d2++) {
                            int p1 = c1 + d1, p2 = c2 + d2;
                            work++;
                            if (p1 < 0 || p1 >= cols || p2 < 0 || p2 >= cols || box[p1][p2] < 0) continue;
                            next[c1][c2] = Math.max(next[c1][c2], box[p1][p2] + here);
                        }
                }
            box = next;
        }
        long best = 0;
        for (long[] row : box) for (long v : row) best = Math.max(best, v);
        return (int) best;
    }

    // ---- the checks (not part of the tool)
    static int byTryingAll(int[][] g, int r, int c1, int c2) {
        int cols = g[0].length;
        if (c1 < 0 || c1 >= cols || c2 < 0 || c2 >= cols) return Integer.MIN_VALUE / 2;
        int here = g[r][c1] + (c1 != c2 ? g[r][c2] : 0);
        if (r == g.length - 1) return here;
        int best = Integer.MIN_VALUE / 2;
        for (int d1 = -1; d1 <= 1; d1++)
            for (int d2 = -1; d2 <= 1; d2++) best = Math.max(best, byTryingAll(g, r + 1, c1 + d1, c2 + d2));
        return here + best;
    }

    public static void selfCheck() {
        // LC 1463: 24 and 28.
        int[][] a = {{3, 1, 1}, {2, 5, 1}, {1, 5, 5}, {2, 1, 1}};
        int[][] b = {{1, 0, 0, 0, 0, 0, 1}, {2, 0, 0, 0, 0, 3, 0}, {2, 0, 9, 0, 0, 0, 0}, {0, 3, 0, 5, 4, 0, 0}, {1, 0, 2, 3, 0, 0, 6}};
        assert cherryPickup(a) == 24 && cherryPickup(b) == 28;
        long seed = 21;
        int wrong = 0;
        for (int t = 0; t < 500; t++) {
            int rows = 2 + t % 6, cols = 2 + (t / 6) % 6;
            int[][] g = new int[rows][cols];
            for (int r = 0; r < rows; r++)
                for (int c = 0; c < cols; c++) {
                    seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                    g[r][c] = (int) ((seed >>> 33) % 10);
                }
            int truth = byTryingAll(g, 0, 0, cols - 1);
            assert cherryPickup(g) == truth && oneThenOther(g) <= truth;
            if (oneThenOther(g) < truth) wrong++;
        }
        assert wrong > 0;
        // The scene: 70 rows of 70 trees; only the six middle columns bear, about half their trees.
        int[][] orchard = new int[70][70];
        seed = 1463;
        for (int r = 0; r < 70; r++)
            for (int c = 0; c < 70; c++) {
                seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                int roll = (int) ((seed >>> 33) % 100);
                orchard[r][c] = (c >= 32 && c < 38 && roll < 50) ? roll + 1 : 0;
            }
        work = 0;
        int slow = oneThenOther(orchard);
        long slowWork = work;
        work = 0;
        int fast = cherryPickup(orchard);
        long fastWork = work;
        assert slow == 1887 && fast == 1926 : slow + " " + fast;
        assert slowWork == 28980 && fastWork == 3042900 : slowWork + " " + fastWork;
        // One picker alone, row by row from three boxes above, is the falling path of stop 87 turned round.
        int[][] neg = new int[orchard.length][];
        for (int r = 0; r < orchard.length; r++) {
            neg[r] = new int[70];
            for (int c = 0; c < 70; c++) neg[r][c] = -orchard[r][c];
        }
        int alone = 0;
        int[] path = bestPathAlone(orchard, 35);
        for (int r = 0; r < 70; r++) alone += orchard[r][path[r]];
        assert alone <= -UniquePaths.quickestWayDown(neg);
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
| One picker's best path, row by row from three boxes above | unique-paths | `UniquePaths.quickestWayDown` |
| First try: one picker's best path, then the other's | new | `CherryPickup.oneThenOther` |
| Both pickers together, a box per pair of columns | new | `CherryPickup.cherryPickup` |


## What it costs

For each of the R rows, each of the C times C pairs of columns looks at nine pairs above, so about 9 times R times C times C steps, and two layers of C times C boxes.


## Where it came from

Moving two walkers in step and keeping a table over the pair of positions is a standard grid dynamic programme for two paths that share cells [label: folklore].


## Unlocked

- LC 1463 Cherry Pickup II · anchor


## The hook

A county plans to link its villages with power lines, choosing from a list of possible lines, each with a price. Many different networks reach every village at the same lowest total. Some lines appear in all of them, some in only a few, and some in none. Which line is which?
