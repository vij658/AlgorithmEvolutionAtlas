---
stop: swim-via-union-find
title: Swim via union-find
class: SwimViaUnionFind
builds_on: union-find-with-path-compression
ideas: I-A0340
borrows: ArrayDeque Arrays
status: draft
date: 2026-12-15
---

## The scene

The term ends with rain. The practice field is a grid of plots, each with its own height, and no two plots the same height; the top-left plot is the lowest. The water rises one centimetre an hour, so after hour t every plot of height t or less is under water. An apprentice in waders can step from a plot to a plot beside it, but only when both are flooded, and wants to cross from the top-left corner to the bottom-right. The groundskeeper keeps a field of 50 by 50 plots and another of 1,000 by 1,000 for the summer camp. For each, what is the first hour at which the crossing can be made? Before that hour the far corner is cut off by dry ground; from it on, a wet path joins the two corners.


## In hand

From stop 123 (union-find with path compression) a parent for every item, find to reach the root of an item's group, and union to join two groups, each nearly free after path compression. A search outwards from one square, as at stop 161, tells whether two plots are joined by flooded ground at one water level.


## First try

Try the hours in turn. At hour t, mark which plots are flooded, search outwards from the top-left plot through flooded neighbours, and see whether the search reaches the bottom-right. The first hour that works is the answer.


## The wall

On 50 by 50 the trying finds hour 1,872 after 5,266,868 looks. On 200 by 200 it finds hour 26,505 after 1,060,387,152 looks, and on 400 by 400 hour 118,720 after 18,996,081,898 looks and about 2.6 seconds, against 36 ms below. Each hour starts the field over: fresh marks for every plot and a new search, though going from one hour to the next floods just one more plot. The work is the hours times the plots, and both grow with the field, so on the camp's field of a million plots it is out of reach.


## The turn

Let the water reach the plots one at a time, lowest first, and keep the flooded plots in groups that touch. When a plot floods, join it with every flooded neighbour by union, as the volunteers' circles were joined at stop 123. Nothing is ever split, because water only rises, so the groups only grow. After each plot, ask find whether the two corners now share a root. The height of the plot that made them meet is the first hour of the crossing. Each plot is flooded once and each pair of neighbours joined once, so the whole rise costs about as much as one search.


## The tool

```java
import java.util.ArrayDeque;
import java.util.Arrays;

public class SwimViaUnionFind {
    public static long looks;                            // plots looked at or joined, to count the work

    // The field: an n by n grid of plot heights, each of 0 .. n*n - 1 once, shuffled from a seed, start lowest.
    public static int[][] field(int n, long seed) {
        int[] h = new int[n * n];
        for (int i = 0; i < h.length; i++) h[i] = i;
        for (int i = h.length - 1; i > 0; i--) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            int j = (int) ((seed >>> 33) % (i + 1)), t = h[i]; h[i] = h[j]; h[j] = t;
        }
        for (int i = 0; i < h.length; i++) if (h[i] == 0) { h[i] = h[0]; h[0] = 0; }   // the start is the lowest plot
        int[][] g = new int[n][n];
        for (int i = 0; i < h.length; i++) g[i / n][i % n] = h[i];
        return g;
    }

    // Whether, with the water at level t, the far corner can be reached by wading through flooded plots.
    public static boolean crossingAt(int[][] g, int t) {
        int n = g.length;
        if (g[0][0] > t) return false;
        boolean[] seen = new boolean[n * n];
        looks += n * n;                                  // a fresh mark for every plot, each try
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        seen[0] = true;
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        while (!queue.isEmpty()) {
            int cell = queue.poll(), r = cell / n, c = cell % n;
            looks++;
            if (cell == n * n - 1) return true;
            for (int d = 0; d < 4; d++) {
                int rr = r + dr[d], cc = c + dc[d];
                if (rr < 0 || rr >= n || cc < 0 || cc >= n || seen[rr * n + cc] || g[rr][cc] > t) continue;
                seen[rr * n + cc] = true;
                queue.add(rr * n + cc);
            }
        }
        return false;
    }

    // First try: try each hour in turn, searching the field again each time.
    public static int hourByTrying(int[][] g) {
        for (int t = 0; ; t++) if (crossingAt(g, t)) return t;
    }

    // The turn: let the water reach the plots one at a time, lowest first. Each plot joins the group of every
    // flooded neighbour; the first plot after which both corners share a group gives the hour.
    public static int hourByJoining(int[][] g) {
        int n = g.length;
        long[] byHeight = new long[n * n];
        for (int i = 0; i < n * n; i++) byHeight[i] = (long) g[i / n][i % n] * (n * n) + i;
        Arrays.sort(byHeight);
        int[] parent = UnionFindWithPathCompression.newParents(n * n);
        boolean[] wet = new boolean[n * n];
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        for (long key : byHeight) {
            int cell = (int) (key % (n * n)), r = cell / n, c = cell % n;
            wet[cell] = true;
            looks++;
            for (int d = 0; d < 4; d++) {
                int rr = r + dr[d], cc = c + dc[d];
                if (rr < 0 || rr >= n || cc < 0 || cc >= n || !wet[rr * n + cc]) continue;
                looks++;
                UnionFindWithPathCompression.union(parent, cell, rr * n + cc);
            }
            if (wet[0] && wet[n * n - 1]
                    && UnionFindWithPathCompression.find(parent, 0) == UnionFindWithPathCompression.find(parent, n * n - 1))
                return g[r][c];
        }
        return -1;
    }

    // Swim in Rising Water.
    public static int swimInWater(int[][] grid) {
        return hourByJoining(grid);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert swimInWater(new int[][] {{0, 2}, {1, 3}}) == 3;
        assert swimInWater(new int[][] {{0, 1, 2, 3, 4}, {24, 23, 22, 21, 5}, {12, 13, 14, 15, 16},
            {11, 17, 18, 19, 20}, {10, 9, 8, 7, 6}}) == 16;
        assert swimInWater(new int[][] {{0}}) == 0;
        for (long seed = 1; seed <= 30; seed++) {
            int[][] g = field(1 + (int) (seed % 9), seed);
            assert hourByTrying(g) == hourByJoining(g);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {50, 100, 200, 400}) {
            int[][] g = field(n, 249);
            looks = 0; long t0 = System.nanoTime(); int a = hourByTrying(g); long ms0 = (System.nanoTime() - t0) / 1_000_000;
            long l0 = looks;
            looks = 0; long t1 = System.nanoTime(); int b = hourByJoining(g); long ms1 = (System.nanoTime() - t1) / 1_000_000;
            System.out.println(n + " by " + n + ": hour " + a + " by trying (" + l0 + " looks, " + ms0 + " ms), " + b + " by joining (" + looks + " looks, " + ms1 + " ms)");
        }
        int[][] big = field(1000, 249);
        looks = 0; long t2 = System.nanoTime(); int c = hourByJoining(big);
        System.out.println("1000 by 1000: hour " + c + " of " + (1000 * 1000 - 1) + " by joining, " + looks + " looks, " + (System.nanoTime() - t2) / 1_000_000 + " ms");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The seeded field of heights | new | `SwimViaUnionFind.field` |
| One search at one water level | new | `SwimViaUnionFind.crossingAt` |
| First try: every hour in turn | new | `SwimViaUnionFind.hourByTrying` |
| A parent for every plot | union-find-with-path-compression | `UnionFindWithPathCompression.newParents` |
| Joining a flooded plot to its flooded neighbours | union-find-with-path-compression | `UnionFindWithPathCompression.union` |
| Whether the two corners share a group | union-find-with-path-compression | `UnionFindWithPathCompression.find` |
| Flooding the plots lowest first | new | `SwimViaUnionFind.hourByJoining` |
| Swim in Rising Water | new | `SwimViaUnionFind.swimInWater` |


## What it costs

Sorting the plots by height takes n squared log n for n by n, and the joins are nearly constant each. The million-plot field crosses at hour 700,423 after 1,680,282 looks in about 217 ms. Searching over the hours by halving would also work, with a log factor of full searches.


## Where it came from

The question of when water first finds a path across a random field is percolation, studied by Broadbent and Hammersley [label: documented] [src: S. R. Broadbent and J. M. Hammersley, Percolation processes, Mathematical Proceedings of the Cambridge Philosophical Society 53(3), 1957]. Adding cells in order of height and joining them with union-find is a standard contest technique [label: folklore].


## Unlocked

- LC 778 Swim in Rising Water · anchor


## The hook

The rain stops and the term ends with a knockout tournament on the dried field. A bracket with no byes needs the number of teams to be 1, 2, 4, 8 or another power of two, and the sign-up sheet has 1,048,576 names one year and 1,000,000 the next. Halving the number until it is odd answers the question, a step for every halving. The computer already holds the number as bits. Is there a test that looks at the bits once, and what else do the bits answer, such as a number's bits read backwards?
