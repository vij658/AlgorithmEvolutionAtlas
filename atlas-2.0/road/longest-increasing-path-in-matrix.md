---
stop: longest-increasing-path-in-matrix
title: Longest increasing path in matrix
class: LongestIncreasingPathInMatrix
builds_on: backtracking fibonacci-with-memo
ideas: I-A0437
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The hill behind the fair is mapped as a grid of 1,000 by 1,000 plots, each with its height in metres. It rises gently away from the gate corner, about three metres a plot, with small bumps. For the children's trail the warden wants the longest walk from plot to neighbouring plot, north, south, east or west, that climbs at every step, so that the children are always going up. The rough ground on the far side, with heights all over the place, needs the same answer, and the trail committee also wants to know how many climbing walks there are in all.


## In hand

- **Backtracking** (`Backtracking`): walk on, try each next step, and step back when a walk can go no further.
- **Fibonacci with memo** (`FibonacciWithMemo`): when the same question comes back, read its answer from a box instead of working it out again.
- **Grid of boxes** and **State**, through the stops before: one box per plot, and only where you stand decides what can still happen.


## First try

From every plot, walk to each higher neighbour and on from there, trying every climb, and keep the longest. Because every step climbs, a walk can never come back to a plot it has left, so it needs no marks and no undoing. On a corner of the hill 10 plots by 10 it finds a climb of 19 plots after 705,310 calls.


## The wall

On a gentle slope nearly every step east or south climbs, so the climbs branch at almost every plot and multiply. A corner of 12 by 12 plots took 10,400,430 calls and 14 by 14 took 155,117,294, about fifteen times more for two more rows and columns. On the whole hill, the climbs that go only east and south from the gate corner to the far corner alone number about 10 to the power of 599, a number with 600 digits. Yet the longest climb from a given plot is the same every time a walk passes through it, and the walks pass through each plot many millions of times.


## The turn

The longest climb that starts at a plot depends only on the plot, not on how the walk got there. So give each plot a box and fill it the first time the plot is asked: one more than the best box among its higher neighbours. The worry with boxes on a map is that a box might need itself, as a walk round a loop would; but a climbing walk can never loop, so every box needs only boxes of higher plots, and those are always finished first. The same boxes can also be filled without recursion, from the highest plot down.


## The tool

```java
import java.util.Arrays;

public class LongestIncreasingPathInMatrix {
    public static long work;                            // calls made or plots handled, to count the work
    static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};
    static final int MOD = 1_000_000_007;

    // The hill: it rises 3 metres a plot away from the gate corner, with bumps of up to 2 metres, from a seed.
    public static int[][] hill(int rows, int cols, long seed) {
        int[][] h = new int[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                h[r][c] = 3 * (r + c) + (int) ((seed >>> 16) % 3);
            }
        return h;
    }

    // Any heights from 0 to top - 1, from a seed.
    public static int[][] rough(int rows, int cols, int top, long seed) {
        int[][] h = new int[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                h[r][c] = (int) ((seed >>> 16) % top);
            }
        return h;
    }

    // First try: from a plot, walk to each higher neighbour and on from there, trying every climb.
    // No walk can come back to a plot, because every step climbs, so nothing needs marking.
    public static int climbFrom(int[][] h, int r, int c) {
        work++;
        int best = 1;
        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr >= 0 && nr < h.length && nc >= 0 && nc < h[0].length && h[nr][nc] > h[r][c])
                best = Math.max(best, 1 + climbFrom(h, nr, nc));
        }
        return best;
    }

    public static int byWalking(int[][] h) {
        int best = 0;
        for (int r = 0; r < h.length; r++)
            for (int c = 0; c < h[0].length; c++) best = Math.max(best, climbFrom(h, r, c));
        return best;
    }

    // The turn: the longest climb from a plot never changes, however the walk got there, so write it in the
    // plot's box the first time it is found. Climbing walks never loop, so no box waits on itself.
    public static int climbMemo(int[][] h, int r, int c, int[][] box) {
        work++;
        if (box[r][c] > 0) return box[r][c];
        int best = 1;
        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr >= 0 && nr < h.length && nc >= 0 && nc < h[0].length && h[nr][nc] > h[r][c])
                best = Math.max(best, 1 + climbMemo(h, nr, nc, box));
        }
        return box[r][c] = best;
    }

    public static int longest(int[][] h) {
        int[][] box = new int[h.length][h[0].length];
        int best = 0;
        for (int r = 0; r < h.length; r++)
            for (int c = 0; c < h[0].length; c++) best = Math.max(best, climbMemo(h, r, c, box));
        return best;
    }

    // The same boxes without recursion: fill them from the highest plot down, so every higher neighbour's box is ready.
    public static int byHeightOrder(int[][] h) {
        int rows = h.length, cols = h[0].length;
        long[] key = new long[rows * cols];
        for (int i = 0; i < key.length; i++) key[i] = (long) h[i / cols][i % cols] * rows * cols + i;
        Arrays.sort(key);
        int[] box = new int[rows * cols];
        int best = 0;
        for (int k = key.length - 1; k >= 0; k--) {
            int i = (int) (key[k] % ((long) rows * cols)), r = i / cols, c = i % cols;
            work++;
            box[i] = 1;
            for (int d = 0; d < 4; d++) {
                int nr = r + DR[d], nc = c + DC[d];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && h[nr][nc] > h[r][c]) box[i] = Math.max(box[i], 1 + box[nr * cols + nc]);
            }
            best = Math.max(best, box[i]);
        }
        return best;
    }

    // Longest Increasing Path in a Matrix.
    public static int longestIncreasingPath(int[][] matrix) {
        return longest(matrix);
    }

    // Number of Increasing Paths in a Grid: the climbs that start at a plot are the plot alone plus,
    // for each higher neighbour, every climb that starts there.
    public static int countPaths(int[][] grid) {
        int[][] box = new int[grid.length][grid[0].length];
        long total = 0;
        for (int r = 0; r < grid.length; r++)
            for (int c = 0; c < grid[0].length; c++) total = (total + paths(grid, r, c, box)) % MOD;
        return (int) total;
    }

    static int paths(int[][] g, int r, int c, int[][] box) {
        if (box[r][c] > 0) return box[r][c];
        long ways = 1;
        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr >= 0 && nr < g.length && nc >= 0 && nc < g[0].length && g[nr][nc] > g[r][c]) ways += paths(g, nr, nc, box);
        }
        return box[r][c] = (int) (ways % MOD);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert longestIncreasingPath(new int[][] {{9, 9, 4}, {6, 6, 8}, {2, 1, 1}}) == 4;
        assert longestIncreasingPath(new int[][] {{3, 4, 5}, {3, 2, 6}, {2, 2, 1}}) == 4;
        assert longestIncreasingPath(new int[][] {{1}}) == 1;
        assert countPaths(new int[][] {{1, 1}, {3, 4}}) == 8 && countPaths(new int[][] {{1}, {2}}) == 3;
        for (long seed = 1; seed <= 6; seed++) {
            int[][] g = rough(8, 9, 20, seed), s = hill(6, 6, seed);
            assert byWalking(g) == longest(g) && longest(g) == byHeightOrder(g);
            assert byWalking(s) == longest(s) && longest(s) == 11;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {10, 12, 14}) {
            int[][] h = hill(n, n, 245);
            work = 0; int a = byWalking(h); long w1 = work;
            work = 0; int b = longest(h);
            System.out.println(n + " by " + n + ": " + a + " plots by walking after " + w1 + " calls; boxes " + b + " after " + work + " calls");
        }
        int[][] big = hill(1000, 1000, 2450);
        work = 0; long t0 = System.nanoTime(); int c = longest(big);
        System.out.println("1000 by 1000: " + c + " plots after " + work + " calls, " + (System.nanoTime() - t0) / 1_000_000 + " ms; by height order " + byHeightOrder(big));
        int[][] bumpy = rough(1000, 1000, 1_000_000, 2451);
        System.out.println("rough 1000 by 1000: " + byHeightOrder(bumpy) + "; climbs in all " + countPaths(rough(300, 300, 1_000_000, 2452)) + " for 300 by 300");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The gentle hill from a seed | new | `LongestIncreasingPathInMatrix.hill` |
| Rough ground from a seed | new | `LongestIncreasingPathInMatrix.rough` |
| First try: every climb from a plot | new | `LongestIncreasingPathInMatrix.climbFrom` |
| Every plot as a start | new | `LongestIncreasingPathInMatrix.byWalking` |
| One box per plot, filled when first asked | new | `LongestIncreasingPathInMatrix.climbMemo` |
| The longest climb on the map | new | `LongestIncreasingPathInMatrix.longest` |
| The boxes from the highest plot down | new | `LongestIncreasingPathInMatrix.byHeightOrder` |
| Longest Increasing Path in a Matrix | new | `LongestIncreasingPathInMatrix.longestIncreasingPath` |
| Number of Increasing Paths in a Grid | new | `LongestIncreasingPathInMatrix.countPaths` |


## What it costs

Each plot's box is filled once, looking at four neighbours, so the work is a few steps per plot. The 14 by 14 corner takes 560 calls against 155,117,294. The whole hill of a million plots takes 2,998,000 calls in about 40 milliseconds: the longest climb is 1,999 plots, from the gate corner to the far corner. The rough ground's best climb is only 14 plots. The recursion can go as deep as the longest climb, so on a map with very long climbs the height-order filling is the safer choice.


## Where it came from

The longest rising path in a grid of numbers is a well-known exercise in memoised search from contest practice and interviews, and who first posed it is not clear [label: unknown]. Remembering each cell's answer, which is safe because rising steps cannot loop, is the standard solution with no single author [label: folklore].


## Unlocked

- LC 329 Longest Increasing Path in a Matrix · anchor
- LC 2328 Number of Increasing Paths in a Grid · constraint


## The hook

In the hedge maze the children play cat and mouse: the mouse starts at one bend, the cat at another, they move in turns along the paths, the mouse wins by reaching the hole and the cat by catching it. With 50 bends, who wins if both play perfectly? The flip game's boxes of stop 229 worked because every game ended. A chase can go round the same loop forever. How do you decide a game whose positions can come back?
