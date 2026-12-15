---
stop: offline-connectivity-queries
title: Offline connectivity queries
class: OfflineConnectivityQueries
builds_on: union-find-with-path-compression
ideas: I-A0326 I-A0334
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The regional show has 50,000 stalls joined by 100,000 footpaths, each with a length in metres, up to 1,000. The carts that carry the prizes have small batteries, so a cart may use only paths shorter than some limit L, and every cart has a different battery. The volunteers' office has collected 100,000 questions of the form: can a cart with limit L get from stall a to stall b? Each question has its own a, b and L. The answers are wanted by the morning.


## In hand

- **Union-find with path compression** (`UnionFindWithPathCompression`): `UnionFindWithPathCompression.newParents` gives everyone a circle of one, `UnionFindWithPathCompression.union` joins two circles and says false if they were one already, and `UnionFindWithPathCompression.find` names a circle by its root.
- From the volunteers' circles, the fact that union-find can only join. It has no way to split a circle again.
- Sorting a row of numbers, which Java's own `Arrays.sort` does.


## First try

For one question the answer is easy: start union-find afresh, join every path shorter than L, and ask whether a and b have the same root. Do that for every question. It is correct, and for a handful of questions it is quick. On the show's map, 1,000 questions took 49,193,367 joins and about two and a half seconds, and 492 of them came out yes.


## The wall

Each question joins about half of the 100,000 paths again, because each one starts from nothing. For all 100,000 questions that is about 4,900,000,000 joins, some four minutes, and a show with a million questions would take most of an hour. The obvious repair is to keep one union-find and change it from question to question. But going from a large L to a small one means removing paths, and union-find cannot split a circle.


## The turn

The questions arrived in some order, but nothing says they must be answered in that order. Sort them by L, smallest first, and sort the paths by length. Before each question, join the paths that have just become short enough, and then ask. Going up in L only ever adds paths, which is the one thing union-find does well, so one union-find serves every question and each path is joined once. Write each answer back in the question's own place. When the story runs the other way, with things removed over time, play the time backwards: start from the end and put them back, so once again everything is a join. And a join that says false is worth noticing by itself: that path closed a loop, and the first such path is the one too many.


## The tool

```java
import java.util.Arrays;

public class OfflineConnectivityQueries {
    public static long joins;                           // paths handed to union-find, to count the work
    static long seed;

    static int next(int bound) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) (seed % bound);
    }

    // m footpaths between n stalls: {a, b, length in metres}.
    public static int[][] footpaths(int n, int m, long s) {
        seed = s;
        int[][] e = new int[m][];
        for (int i = 0; i < m; i++) e[i] = new int[] {next(n), next(n), 1 + next(1000)};
        return e;
    }

    // q questions: {a, b, L}: can a cart go from a to b on paths shorter than L?
    public static int[][] questions(int n, int q, long s) {
        seed = s;
        int[][] qs = new int[q][];
        for (int i = 0; i < q; i++) qs[i] = new int[] {next(n), next(n), 1 + next(1000)};
        return qs;
    }

    // First try: for every question, start union-find afresh and join every path shorter than its L.
    public static boolean[] byRejoining(int n, int[][] paths, int[][] qs) {
        boolean[] yes = new boolean[qs.length];
        for (int k = 0; k < qs.length; k++) {
            int[] parent = UnionFindWithPathCompression.newParents(n);
            for (int[] p : paths)
                if (p[2] < qs[k][2]) { UnionFindWithPathCompression.union(parent, p[0], p[1]); joins++; }
            yes[k] = UnionFindWithPathCompression.find(parent, qs[k][0]) == UnionFindWithPathCompression.find(parent, qs[k][1]);
        }
        return yes;
    }

    // Sort the numbers 0..count-1 by key, packing key and number into one long so a plain sort does it.
    static int[] orderBy(int count, int[] key) {
        long[] packed = new long[count];
        for (int i = 0; i < count; i++) packed[i] = ((long) key[i] << 32) | i;
        Arrays.sort(packed);
        int[] order = new int[count];
        for (int i = 0; i < count; i++) order[i] = (int) packed[i];
        return order;
    }

    // The turn: take the questions from the smallest L up, and before each one join the paths
    // that have become short enough. Union-find only ever joins, never splits.
    public static boolean[] offline(int n, int[][] paths, int[][] qs) {
        int[] len = new int[paths.length], lim = new int[qs.length];
        for (int i = 0; i < paths.length; i++) len[i] = paths[i][2];
        for (int i = 0; i < qs.length; i++) lim[i] = qs[i][2];
        int[] byLength = orderBy(paths.length, len), byLimit = orderBy(qs.length, lim);
        int[] parent = UnionFindWithPathCompression.newParents(n);
        boolean[] yes = new boolean[qs.length];
        int p = 0;
        for (int k : byLimit) {
            while (p < paths.length && paths[byLength[p]][2] < qs[k][2]) {
                int[] e = paths[byLength[p++]];
                UnionFindWithPathCompression.union(parent, e[0], e[1]);
                joins++;
            }
            yes[k] = UnionFindWithPathCompression.find(parent, qs[k][0]) == UnionFindWithPathCompression.find(parent, qs[k][1]);
        }
        return yes;
    }

    // Redundant connection: the first path whose two ends were already joined closes a loop.
    public static int[] redundantPath(int n, int[][] links) {
        int[] parent = UnionFindWithPathCompression.newParents(n + 1);
        for (int[] e : links)
            if (!UnionFindWithPathCompression.union(parent, e[0], e[1])) return e;
        return null;
    }

    // Checking Existence of Edge Length Limited Paths.
    public static boolean[] distanceLimitedPathsExist(int n, int[][] edgeList, int[][] queries) {
        return offline(n, edgeList, queries);
    }

    // Last Day Where You Can Still Cross: run the days backwards, so water turns into land
    // and union-find only joins. Two extra boxes stand for the top row and the bottom row.
    public static int latestDayToCross(int row, int col, int[][] cells) {
        int top = row * col, bottom = top + 1;
        int[] parent = UnionFindWithPathCompression.newParents(row * col + 2);
        boolean[] land = new boolean[row * col];
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        for (int d = cells.length - 1; d >= 0; d--) {
            int r = cells[d][0] - 1, c = cells[d][1] - 1, at = r * col + c;
            land[at] = true;
            if (r == 0) UnionFindWithPathCompression.union(parent, at, top);
            if (r == row - 1) UnionFindWithPathCompression.union(parent, at, bottom);
            for (int k = 0; k < 4; k++) {
                int nr = r + dr[k], nc = c + dc[k];
                if (nr >= 0 && nr < row && nc >= 0 && nc < col && land[nr * col + nc])
                    UnionFindWithPathCompression.union(parent, at, nr * col + nc);
            }
            if (UnionFindWithPathCompression.find(parent, top) == UnionFindWithPathCompression.find(parent, bottom)) return d;
        }
        return 0;
    }

    // Maximum Segment Sum After Removals: put the numbers back in reverse order,
    // each root keeping its segment's sum, and the best so far only grows.
    public static long[] maximumSegmentSum(int[] nums, int[] removeQueries) {
        int n = nums.length;
        int[] parent = UnionFindWithPathCompression.newParents(n);
        long[] sum = new long[n];
        boolean[] back = new boolean[n];
        long[] answer = new long[n];
        long best = 0;
        for (int i = n - 1; i >= 0; i--) {
            answer[i] = best;
            int at = removeQueries[i];
            back[at] = true; sum[at] = nums[at];
            for (int nb : new int[] {at - 1, at + 1})
                if (nb >= 0 && nb < n && back[nb]) {
                    int ra = UnionFindWithPathCompression.find(parent, at), rb = UnionFindWithPathCompression.find(parent, nb);
                    UnionFindWithPathCompression.union(parent, at, nb);
                    sum[UnionFindWithPathCompression.find(parent, at)] = sum[ra] + sum[rb];
                }
            best = Math.max(best, sum[UnionFindWithPathCompression.find(parent, at)]);
        }
        return answer;
    }

    // Redundant Connection II: the links have directions, and every node but the root has one parent.
    // If some node has two parents, one of those two links must go; otherwise the loop's last link goes.
    public static int[] findRedundantDirectedConnection(int[][] edges) {
        int n = edges.length;
        int[] up = new int[n + 1];
        int[] first = null, second = null;
        for (int[] e : edges) {
            if (up[e[1]] != 0) { first = new int[] {up[e[1]], e[1]}; second = e; }
            else up[e[1]] = e[0];
        }
        int[] parent = UnionFindWithPathCompression.newParents(n + 1);
        for (int[] e : edges) {
            if (e == second) continue;
            if (!UnionFindWithPathCompression.union(parent, e[0], e[1])) return first == null ? e : first;
        }
        return second;
    }

    // Bricks Falling When Hit: knock out every hit brick first, then put them back in reverse.
    // A brick stays up when it joins the roof's group; each brick put back lifts the roof's group
    // by the bricks it brings with it, and those are the ones that fell when it was hit.
    public static int[] hitBricks(int[][] grid, int[][] hits) {
        int rows = grid.length, cols = grid[0].length, roof = rows * cols;
        int[][] g = new int[rows][];
        for (int r = 0; r < rows; r++) g[r] = grid[r].clone();
        for (int[] h : hits) if (g[h[0]][h[1]] == 1) g[h[0]][h[1]] = 2;
        int[] parent = UnionFindWithPathCompression.newParents(roof + 1);
        int[] size = new int[roof + 1];
        Arrays.fill(size, 1);
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (g[r][c] == 1) joinAround(g, parent, size, r, c);
        int[] fell = new int[hits.length];
        for (int k = hits.length - 1; k >= 0; k--) {
            int r = hits[k][0], c = hits[k][1];
            if (g[r][c] != 2) continue;
            int before = size[UnionFindWithPathCompression.find(parent, roof)];
            g[r][c] = 1;
            joinAround(g, parent, size, r, c);
            int after = size[UnionFindWithPathCompression.find(parent, roof)];
            fell[k] = Math.max(0, after - before - 1);
        }
        return fell;
    }

    static void joinAround(int[][] g, int[] parent, int[] size, int r, int c) {
        int cols = g[0].length, at = r * cols + c, roof = g.length * cols;
        if (r == 0) join(parent, size, at, roof);
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        for (int k = 0; k < 4; k++) {
            int nr = r + dr[k], nc = c + dc[k];
            if (nr >= 0 && nr < g.length && nc >= 0 && nc < cols && g[nr][nc] == 1) join(parent, size, at, nr * cols + nc);
        }
    }

    static void join(int[] parent, int[] size, int a, int b) {
        int ra = UnionFindWithPathCompression.find(parent, a), rb = UnionFindWithPathCompression.find(parent, b);
        if (ra == rb) return;
        UnionFindWithPathCompression.union(parent, a, b);
        size[UnionFindWithPathCompression.find(parent, a)] = size[ra] + size[rb];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert Arrays.equals(distanceLimitedPathsExist(3, new int[][] {{0, 1, 2}, {1, 2, 4}, {2, 0, 8}, {1, 0, 16}}, new int[][] {{0, 1, 2}, {0, 2, 5}}), new boolean[] {false, true});
        assert Arrays.equals(distanceLimitedPathsExist(5, new int[][] {{0, 1, 10}, {1, 2, 5}, {2, 3, 9}, {3, 4, 13}}, new int[][] {{0, 4, 14}, {1, 4, 13}}), new boolean[] {true, false});
        int[][] paths = footpaths(300, 600, 5), qs = questions(300, 200, 6);
        assert Arrays.equals(byRejoining(300, paths, qs), offline(300, paths, qs));
        assert Arrays.equals(redundantPath(3, new int[][] {{1, 2}, {1, 3}, {2, 3}}), new int[] {2, 3});
        assert Arrays.equals(redundantPath(5, new int[][] {{1, 2}, {2, 3}, {3, 4}, {1, 4}, {1, 5}}), new int[] {1, 4});
        assert latestDayToCross(2, 2, new int[][] {{1, 1}, {2, 1}, {1, 2}, {2, 2}}) == 2;
        assert latestDayToCross(2, 2, new int[][] {{1, 1}, {1, 2}, {2, 1}, {2, 2}}) == 1;
        assert latestDayToCross(3, 3, new int[][] {{1, 2}, {2, 1}, {3, 3}, {2, 2}, {1, 1}, {1, 3}, {2, 3}, {3, 2}, {3, 1}}) == 3;
        assert Arrays.equals(maximumSegmentSum(new int[] {1, 2, 5, 6, 1}, new int[] {0, 3, 2, 4, 1}), new long[] {14, 7, 2, 2, 0});
        assert Arrays.equals(maximumSegmentSum(new int[] {3, 2, 11, 1}, new int[] {3, 2, 1, 0}), new long[] {16, 5, 3, 0});
        assert Arrays.equals(findRedundantDirectedConnection(new int[][] {{1, 2}, {1, 3}, {2, 3}}), new int[] {2, 3});
        assert Arrays.equals(findRedundantDirectedConnection(new int[][] {{1, 2}, {2, 3}, {3, 4}, {4, 1}, {1, 5}}), new int[] {4, 1});
        assert Arrays.equals(findRedundantDirectedConnection(new int[][] {{2, 1}, {3, 1}, {4, 2}, {1, 4}}), new int[] {2, 1});
        assert Arrays.equals(hitBricks(new int[][] {{1, 0, 0, 0}, {1, 1, 1, 0}}, new int[][] {{1, 0}}), new int[] {2});
        assert Arrays.equals(hitBricks(new int[][] {{1, 0, 0, 0}, {1, 1, 0, 0}}, new int[][] {{1, 1}, {1, 0}}), new int[] {0, 0});
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 50_000;
        int[][] paths = footpaths(n, 100_000, 226);
        int[][] few = questions(n, 1_000, 227);
        joins = 0; long t0 = System.nanoTime(); boolean[] a = byRejoining(n, paths, few); long j1 = joins, ms1 = (System.nanoTime() - t0) / 1_000_000;
        joins = 0; boolean[] b = offline(n, paths, few);
        int yes = 0; for (boolean x : b) if (x) yes++;
        System.out.println("1,000 questions: rejoining " + j1 + " joins in " + ms1 + " ms; in order " + joins + " joins; same " + Arrays.equals(a, b) + "; yes " + yes);
        int[][] many = questions(n, 100_000, 228);
        joins = 0; t0 = System.nanoTime(); boolean[] c = offline(n, paths, many);
        yes = 0; for (boolean x : c) if (x) yes++;
        System.out.println("100,000 questions in order: " + joins + " joins, " + (System.nanoTime() - t0) / 1_000_000 + " ms; yes " + yes);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Everyone in a circle of one | union-find-with-path-compression | `UnionFindWithPathCompression.newParents` |
| Join two circles, false if already one | union-find-with-path-compression | `UnionFindWithPathCompression.union` |
| The root that names a circle | union-find-with-path-compression | `UnionFindWithPathCompression.find` |
| The footpaths | new | `OfflineConnectivityQueries.footpaths` |
| The questions | new | `OfflineConnectivityQueries.questions` |
| First try: join afresh for every question | new | `OfflineConnectivityQueries.byRejoining` |
| Questions by L, paths by length, one union-find | new | `OfflineConnectivityQueries.offline` |
| The first path that closes a loop | new | `OfflineConnectivityQueries.redundantPath` |
| Checking Existence of Edge Length Limited Paths | new | `OfflineConnectivityQueries.distanceLimitedPathsExist` |
| Last Day Where You Can Still Cross | new | `OfflineConnectivityQueries.latestDayToCross` |
| Maximum Segment Sum After Removals | new | `OfflineConnectivityQueries.maximumSegmentSum` |
| Redundant Connection II | new | `OfflineConnectivityQueries.findRedundantDirectedConnection` |
| Bricks Falling When Hit | new | `OfflineConnectivityQueries.hitBricks` |


## What it costs

Two sorts, then each path joined at most once and two finds per question. On the show's map, the same 1,000 questions took 99,907 joins instead of 49,193,367, with the same answers. All 100,000 questions took the same 99,907 joins and 48 milliseconds, and 51,096 of them came out yes. The room is one union-find, the two sorted orders and the answers. The price is that every question must be known before the first answer is given: the method cannot answer a question that arrives after the others.


## Where it came from

Joining paths in order of length with a structure that only ever joins groups goes back to Joseph Kruskal's method for the shortest network that connects every point [label: documented][src: Kruskal, "On the shortest spanning subtree of a graph and the traveling salesman problem", Proceedings of the American Mathematical Society 7(1), 1956].

Answering a batch of questions in an order of one's own choosing, called offline processing, and running removals backwards so they become joins, are standard tricks of competitive programming with no single author [label: folklore].


## Unlocked

- LC 1697 Checking Existence of Edge Length Limited Paths · anchor
- LC 1970 Last Day Where You Can Still Cross · structure
- LC 2382 Maximum Segment Sum After Removals · structure
- LC 685 Redundant Connection II · constraint
- LC 803 Bricks Falling When Hit · constraint


## The hook

The office's last list of the season is stranger. Each of 20,000 stall-holders has a number on their badge, from 2 to 100,000, and two stall-holders count as one circle when their numbers share a factor bigger than 1. Joining circles is union-find again, but which pairs share a factor? Comparing every pair means 199,990,000 comparisons. Could each badge number be split into the primes it is made of, so that stall-holders meet through their primes instead?
