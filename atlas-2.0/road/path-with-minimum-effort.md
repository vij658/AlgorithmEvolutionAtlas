---
stop: path-with-minimum-effort
title: Path with minimum effort
class: PathWithMinimumEffort
builds_on: dijkstra-on-grid
ideas: I-A0293
borrows: Arrays, PriorityQueue
status: draft
date: 2026-12-15
---

## The scene

The hikers' club has a height map of the park: 100 by 100 squares, each with its height in metres, rising over a dozen broad hills. A walk goes from the start corner to the far corner, stepping between squares that share a side. The club does not care how long a walk is. It rates a walk by its single steepest step, the largest change in height between two neighbouring squares along the way, because that one step decides who can manage it. The club wants the gentlest walk across, and next season a 400 by 400 map and then the state's 1,000 by 1,000.


## In hand

- **Dijkstra on grid** (`DijkstraOnGrid`): the quickest route over a grid where each step costs the minutes of the square entered, with `onGrid`.
- Through it, **Dijkstra with heap**: settle places in order of cost, smallest first, and each settled cost is final.
- The queue walk from earlier stops, which tells whether one corner can reach another using only allowed steps.


## First try

Use what exists: run Dijkstra on grid with each square's cost its height above the lowest point, so the route keeps to low ground, and read its steepest step. On the 100 by 100 map that route has a step of 34 metres. It is not the gentlest: the cost here is not a sum. So try limits instead. Allow steps of 0 metres and walk the map; if the corner is out of reach, allow 1, then 2, until it is reached.


## The wall

Raising the limit one metre at a time is right, 19 metres on the 100 by 100 map, but it walks the map once per metre. On the 400 by 400 map it took 2,249,788 looks for 22 metres. On the state's map the answer is 104 metres, and raising took 207,093,590 looks, because every one of 105 walks covers more of the map than the one before. Halving the range of limits instead needs only a few walks, but each walk still covers the map: 55,004,296 looks on the state's map.


## The turn

Keep Dijkstra, and change only the rule for a route's cost. A route's cost is its steepest step so far, so one more step gives the larger of that and the new step. Like adding a time, this can never make a route cheaper, and that is all Dijkstra needs: the smallest cost taken from the heap is final. Stop when the far corner comes out. Binary search on the limit, with a reachability walk for each try, is the other way, useful when the check is easy but the cost rule is awkward.


## The tool

```java
public class PathWithMinimumEffort {
    public static long looks;                            // steps between squares looked at
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The hikers' map: heights in metres on a rows x cols grid, a few broad hills plus rough ground.
    public static int[] heights(int rows, int cols, int hills, long start) {
        seed = start;
        int[] h = new int[rows * cols];
        for (int k = 0; k < hills; k++) {
            int hr = next(rows), hc = next(cols), radius = 5 + next(Math.max(rows, cols) / 3 + 1), peak = 3 + next(12);
            for (int r = 0; r < rows; r++)
                for (int c = 0; c < cols; c++) {
                    int d = Math.abs(r - hr) + Math.abs(c - hc);
                    if (d < radius) h[r * cols + c] += peak * (radius - d);
                }
        }
        for (int i = 0; i < h.length; i++) h[i] += next(40);
        return h;
    }

    static int[] near(int v, int rows, int cols) {
        int r = v / cols, c = v % cols;
        return new int[] {r > 0 ? v - cols : -1, r < rows - 1 ? v + cols : -1, c > 0 ? v - 1 : -1, c < cols - 1 ? v + 1 : -1};
    }

    // Can the far corner be reached from the start corner using only steps of at most limit metres?
    public static boolean reachable(int rows, int cols, int[] h, int limit) {
        int n = h.length;
        boolean[] seen = new boolean[n];
        int[] queue = new int[n];
        int back = 0;
        seen[0] = true;
        queue[back++] = 0;
        for (int front = 0; front < back; front++)
            for (int w : near(queue[front], rows, cols)) {
                if (w < 0) continue;
                looks++;
                if (!seen[w] && Math.abs(h[w] - h[queue[front]]) <= limit) { seen[w] = true; queue[back++] = w; }
            }
        return seen[n - 1];
    }

    // The first try: allow 0 metres, then 1, then 2, walking the map each time, until the corner is reached.
    public static int byRaising(int rows, int cols, int[] h) {
        int limit = 0;
        while (!reachable(rows, cols, h, limit)) limit++;
        return limit;
    }

    // Binary search on the limit: a limit that works keeps working when raised, so halve the range each walk.
    public static int byHalving(int rows, int cols, int[] h) {
        int lo = 0, hi = 0;
        for (int i = 1; i < h.length; i++) hi = Math.max(hi, Math.abs(h[i] - h[i - 1]));
        hi = Math.max(hi, 1);
        while (!reachable(rows, cols, h, hi)) hi *= 2;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (reachable(rows, cols, h, mid)) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // The tool: Dijkstra where a route's cost is its steepest step so far. Taking one more step gives
    // the larger of the route's cost and that step, which never makes a route cheaper, so the smallest
    // cost still comes out of the heap final, as with times added up.
    public static int leastEffort(int rows, int cols, int[] h) {
        int n = h.length;
        int[] effort = new int[n];
        java.util.Arrays.fill(effort, Integer.MAX_VALUE);
        boolean[] done = new boolean[n];
        java.util.PriorityQueue<long[]> heap = new java.util.PriorityQueue<>((x, y) -> Long.compare(x[0], y[0]));
        effort[0] = 0;
        heap.add(new long[] {0, 0});
        while (!heap.isEmpty()) {
            long[] top = heap.poll();
            int v = (int) top[1];
            if (done[v]) continue;
            done[v] = true;
            if (v == n - 1) return effort[v];
            for (int w : near(v, rows, cols)) {
                if (w < 0 || done[w]) continue;
                looks++;
                int e = Math.max(effort[v], Math.abs(h[w] - h[v]));
                if (e < effort[w]) { effort[w] = e; heap.add(new long[] {e, w}); }
            }
        }
        return -1;
    }

    // The route that keeps to low ground, for comparison: Dijkstra on grid
    // with each square's cost its height above the lowest point, plus one.
    public static long[] lowRoute(int rows, int cols, int[] h) {
        int low = Integer.MAX_VALUE;
        for (int x : h) low = Math.min(low, x);
        int[] m = new int[h.length];
        for (int i = 0; i < h.length; i++) m[i] = h[i] - low + 1;
        return DijkstraOnGrid.onGrid(rows, cols, m, 0);
    }

    // Walk back along that route from the far corner and report its steepest step.
    public static int steepestOnLowRoute(int rows, int cols, int[] h) {
        long[] d = lowRoute(rows, cols, h);
        int low = Integer.MAX_VALUE;
        for (int x : h) low = Math.min(low, x);
        int v = h.length - 1, worst = 0;
        while (v != 0) {
            for (int w : near(v, rows, cols))
                if (w >= 0 && d[w] + (h[v] - low + 1) == d[v]) { worst = Math.max(worst, Math.abs(h[v] - h[w])); v = w; break; }
        }
        return worst;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] h = {1, 2, 2, 3, 8, 2, 5, 3, 5};            // 3 x 3: best route has steepest step 2
        assert leastEffort(3, 3, h) == 2 && byRaising(3, 3, h) == 2 && byHalving(3, 3, h) == 2;
        assert leastEffort(1, 1, new int[] {7}) == 0;
        int[] big = heights(40, 50, 6, 9);
        int e = leastEffort(40, 50, big);
        assert e == byRaising(40, 50, big) && e == byHalving(40, 50, big);
        assert reachable(40, 50, big, e) && (e == 0 || !reachable(40, 50, big, e - 1));
        assert lowRoute(40, 50, big)[0] == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] sizes = {{100, 100, 12}, {400, 400, 60}};
        for (int[] s : sizes) {
            int[] h = heights(s[0], s[1], s[2], 2052);
            looks = 0;
            int a = byRaising(s[0], s[1], h);
            long la = looks;
            looks = 0;
            int b = byHalving(s[0], s[1], h);
            long lb = looks;
            looks = 0;
            int c = leastEffort(s[0], s[1], h);
            System.out.println(s[0] + " x " + s[1] + ": low-ground route's steepest step " + steepestOnLowRoute(s[0], s[1], h) + " m");
            System.out.println(s[0] + " x " + s[1] + ": steepest step " + a + " m by raising (" + la + " looks), "
                + b + " by halving (" + lb + "), " + c + " by Dijkstra (" + looks + ")");
        }
        int[] h = heights(1000, 1000, 300, 2053);
        looks = 0;
        int c = leastEffort(1000, 1000, h);
        long lc = looks;
        looks = 0;
        int b = byHalving(1000, 1000, h);
        long lb = looks;
        looks = 0;
        int a = byRaising(1000, 1000, h);
        System.out.println("1000 x 1000: steepest step " + c + " m by Dijkstra (" + lc + " looks), " + b + " by halving (" + lb + "), "
            + a + " by raising (" + looks + ")");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Quickest route when costs add up | dijkstra-on-grid | `DijkstraOnGrid.onGrid` |
| The height map | new | `PathWithMinimumEffort.heights` |
| Can the corner be reached with steps up to a limit | new | `PathWithMinimumEffort.reachable` |
| First try: the low-ground route | new | `PathWithMinimumEffort.lowRoute` |
| Its steepest step | new | `PathWithMinimumEffort.steepestOnLowRoute` |
| First try: raise the limit a metre at a time | new | `PathWithMinimumEffort.byRaising` |
| Binary search on the limit | new | `PathWithMinimumEffort.byHalving` |
| Dijkstra with the steepest-step rule | new | `PathWithMinimumEffort.leastEffort` |


## What it costs

One Dijkstra run, each square settled once with a few heap steps: 18,475 looks on the 100 by 100 map, 195,919 on the 400 by 400, and 1,997,002 on the state's million squares, where it stops as soon as the far corner is settled. Binary search costs one full walk per halving, 6,640,598 and 55,004,296 looks, and raising the limit costs one walk per metre of the answer. All three agree: 19, 22 and 104 metres.


## Where it came from

That Dijkstra's method works for any route cost that never falls as a route grows, the largest step included, is part of the general theory of path algebras [label: documented] [src: Bernard Carré, An algebra for network routing problems, IMA Journal of Applied Mathematics, 1971]. The routes that make the largest step as small as possible are also known as minimax or bottleneck paths [label: folklore].


## Unlocked

- LC 1631 Path With Minimum Effort · anchor


## The hook

Outside the park, the city has no map to search: its streets form an endless grid of corners, and a few special shuttle roads jump from one corner to another at a fixed fare. Walking costs one coin per block. The quickest fare from home to the fair may use some shuttles, but nobody can list every corner of an endless grid, let alone link them all. Can Dijkstra work on places that are only made as they are needed?
