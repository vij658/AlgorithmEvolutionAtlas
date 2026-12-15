---
stop: dijkstra-on-grid
title: Dijkstra on grid
class: DijkstraOnGrid
builds_on: dijkstra-with-heap linked-node running-best tabulation
ideas: I-A0292 I-A0283 I-A0291 I-A0282 I-A0285 I-A0300
borrows: ArrayList, Arrays
status: draft
date: 2026-12-15
---

## The scene

The rangers' map of the park is a grid of 150 by 200 squares, each marked with the minutes it takes to cross: 1 on a trail, up to 9 in thick scrub, and a few rocks nobody can enter. A ranger at the gate in one corner wants the quickest way to the far corner, and the radio room wants to know how long news takes to spread from the gate to every square. The state's map is 1,000 by 1,000 squares. The same office also plans supply flights between 200 huts, keeps a wall chart of times between every pair of 150 huts, and asks which huts can pass a message to which along one-way radio relays.

## In hand

- **Dijkstra with heap** (`DijkstraWithHeap`): settle stops in order of time with a smallest-first heap; `oneWay` builds one-way links with costs, `shortest` runs the search, `farthest` reads the largest time reached.
- **Linked node** (`LinkedNode`), **running best** (`RunningBest`) and **tabulation** (`Tabulation`): lists of links, keeping the best seen so far, and filling a table of answers in an order where each box needs only boxes already filled.
- Through those, the **binary heap** (`BinaryHeap`), which counts its comparisons.

## First try

Turn the map into the graph Dijkstra with heap expects. For every square, write a one-way link to each of its four neighbours that is not rock, with the cost of the square being entered, then hand the links to `oneWay` and `shortest`. The answer is right: 691 minutes to the far corner, after 417,152 heap comparisons.

## The wall

The copy is a second map: four links per square, each with its cost, all written out before the search takes its first step, and the search could have read every one of them from the grid itself. Worse, Dijkstra with heap packs a time and a stop into one number with room for only 32,768 stops and times below 65,536. The 150 by 200 map just fits. The state's map of a million squares, with times near 5,000 minutes, does not fit at all.

## The turn

Run Dijkstra on the map itself. A square is a number from its row and column, its neighbours are the squares one row or one column away, and the cost of a step is read from the square entered. Rocks are skipped where they stand. Keep the heap as a row of longs, the time in the top half and the square in the bottom half, so the smallest time still comes out first and any map and any time fit. The work is the same as before, without the copy and without the limit.

## The tool

```java
public class DijkstraOnGrid {
    public static long steps;                            // heap comparisons, or distances tried
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The park map: rows x cols squares, each the minutes it takes to cross it, 1 to 9, with straight
    // trails of 1-minute squares and a few rocks (0) that cannot be entered.
    public static int[] park(int rows, int cols, long start) {
        seed = start;
        int[] m = new int[rows * cols];
        for (int i = 0; i < m.length; i++) m[i] = next(12) == 0 ? 0 : 1 + next(9);
        for (int t = 0; t < (rows + cols) / 6; t++) {
            int r = next(rows), c = next(cols), len = 10 + next(40), down = next(2);
            for (int k = 0; k < len && r < rows && c < cols; k++) { m[r * cols + c] = 1; if (down == 1) r++; else c++; }
        }
        m[0] = 1;
        m[m.length - 1] = 1;
        return m;
    }

    // The first try: copy the map into one-way links, entering a square costing its minutes, and use Dijkstra with heap.
    public static long[] byCopying(int rows, int cols, int[] m) {
        java.util.ArrayList<int[]> edges = new java.util.ArrayList<>();
        for (int v = 0; v < m.length; v++) {
            if (m[v] == 0) continue;
            int r = v / cols, c = v % cols;
            int[] near = {r > 0 ? v - cols : -1, r < rows - 1 ? v + cols : -1, c > 0 ? v - 1 : -1, c < cols - 1 ? v + 1 : -1};
            for (int w : near) if (w >= 0 && m[w] > 0) edges.add(new int[] {v, w, m[w]});
        }
        int[][][] g = DijkstraWithHeap.oneWay(m.length, edges.toArray(new int[0][]));
        long before = BinaryHeap.steps;
        long[] dist = DijkstraWithHeap.shortest(g[0], g[1], 0);
        steps += BinaryHeap.steps - before;
        return dist;
    }

    // The tool: Dijkstra on the map itself. A square's neighbours come from its row and column, the cost of a
    // step is read from the square entered, and the heap holds time and square packed in one long, so any
    // map size and any time fit.
    public static long[] onGrid(int rows, int cols, int[] m, int from) {
        int n = m.length;
        long[] dist = new long[n];
        java.util.Arrays.fill(dist, Long.MAX_VALUE);
        long[] heap = new long[4 * n + 1];
        int size = 0;
        dist[from] = 0;
        heap[size++] = from;
        while (size > 0) {
            long top = heap[0];
            heap[0] = heap[--size];
            size = down(heap, size);
            int v = (int) (top & 0xFFFFFFFFL);
            long d = top >>> 32;
            if (d > dist[v]) continue;
            int r = v / cols, c = v % cols;
            int[] near = {r > 0 ? v - cols : -1, r < rows - 1 ? v + cols : -1, c > 0 ? v - 1 : -1, c < cols - 1 ? v + 1 : -1};
            for (int w : near) {
                if (w < 0 || m[w] == 0 || d + m[w] >= dist[w]) continue;
                dist[w] = d + m[w];
                heap[size++] = (dist[w] << 32) | w;
                up(heap, size - 1);
            }
        }
        return dist;
    }

    static void up(long[] h, int i) {
        while (i > 0) {
            steps++;
            int p = (i - 1) / 2;
            if (h[p] <= h[i]) return;
            long t = h[p]; h[p] = h[i]; h[i] = t;
            i = p;
        }
    }

    static int down(long[] h, int size) {
        int i = 0;
        while (true) {
            int l = 2 * i + 1, s = i;
            if (l < size) { steps++; if (h[l] < h[s]) s = l; }
            if (l + 1 < size) { steps++; if (h[l + 1] < h[s]) s = l + 1; }
            if (s == i) return size;
            long t = h[s]; h[s] = h[i]; h[i] = t;
            i = s;
        }
    }

    // Network delay: how long until news from one square reaches every square that can be entered, or -1 if some never hear it.
    public static long delayToAll(int[] m, long[] dist) {
        for (int v = 0; v < m.length; v++) if (m[v] > 0 && dist[v] == Long.MAX_VALUE) return -1;
        return DijkstraWithHeap.farthest(dist);
    }

    // Bellman-Ford with a limit: the cheapest way from one hut to another with at most k stops between.
    // Each round lowers prices using only the previous round's prices, so round i allows i flights.
    public static long cheapestWithin(int n, int[][] flights, int from, int to, int k) {
        long[] price = new long[n];
        java.util.Arrays.fill(price, Long.MAX_VALUE);
        price[from] = 0;
        for (int round = 0; round <= k; round++) {
            long[] was = price.clone();
            for (int[] f : flights) {
                steps++;
                if (was[f[0]] != Long.MAX_VALUE && was[f[0]] + f[2] < price[f[1]]) price[f[1]] = was[f[0]] + f[2];
            }
        }
        return price[to] == Long.MAX_VALUE ? -1 : price[to];
    }

    // Plain Bellman-Ford, where a price may be negative: n - 1 rounds settle every price,
    // and a price that still drops in one more round shows a loop that pays to go round.
    public static boolean hasPayingLoop(int n, int[][] flights, int from) {
        long[] price = new long[n];
        java.util.Arrays.fill(price, Long.MAX_VALUE);
        price[from] = 0;
        for (int round = 0; round < n; round++) {
            boolean dropped = false;
            for (int[] f : flights) {
                steps++;
                if (price[f[0]] != Long.MAX_VALUE && price[f[0]] + f[2] < price[f[1]]) { price[f[1]] = price[f[0]] + f[2]; dropped = true; }
            }
            if (!dropped) return false;
        }
        return true;
    }

    // Floyd-Warshall: a table of the best time between every pair of huts, improved once for each hut used as a middle stop.
    public static long[][] allPairs(int n, int[][] links) {
        long inf = Long.MAX_VALUE / 4;
        long[][] d = new long[n][n];
        for (long[] row : d) java.util.Arrays.fill(row, inf);
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] e : links) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++) { steps++; if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j]; }
        return d;
    }

    // The same loop with yes or no: which hut can pass a message on to which, through any chain of one-way relays.
    public static boolean[][] canReach(int n, int[][] relays) {
        boolean[][] r = new boolean[n][n];
        for (int i = 0; i < n; i++) r[i][i] = true;
        for (int[] e : relays) r[e[0]][e[1]] = true;
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                if (r[i][k]) for (int j = 0; j < n; j++) { steps++; if (r[k][j]) r[i][j] = true; }
        return r;
    }

    public static int[][] flights(int huts, int count, int minPrice, long start) {
        seed = start;
        int[][] f = new int[count][];
        for (int i = 0; i < count; i++) {
            int a = next(huts), b = next(huts);
            if (a == b) b = (b + 1) % huts;
            f[i] = new int[] {a, b, minPrice + next(100)};
        }
        return f;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] m = {1, 9, 1, 1, 1, 1, 9, 0, 1};             // 3 x 3: the cheap way goes round the 9s
        long[] d = onGrid(3, 3, m, 0);
        assert d[8] == 4 && d[7] == Long.MAX_VALUE && delayToAll(m, d) == 10;
        int[] p = park(60, 80, 6);
        long[] a = byCopying(60, 80, p), b = onGrid(60, 80, p, 0);
        assert java.util.Arrays.equals(a, b);
        int[][] fl = {{0, 1, 100}, {1, 2, 100}, {2, 3, 100}, {0, 2, 500}, {1, 3, 600}};
        assert cheapestWithin(4, fl, 0, 3, 1) == 600 && cheapestWithin(4, fl, 0, 3, 2) == 300 && cheapestWithin(4, fl, 0, 3, 0) == -1;
        assert !hasPayingLoop(4, fl, 0) && hasPayingLoop(3, new int[][] {{0, 1, 5}, {1, 2, -3}, {2, 1, 1}}, 0);
        int[][] hops = flights(30, 200, 1, 7);
        long[][] all = allPairs(30, hops);
        for (int s = 0; s < 30; s++) {
            long[] one = DijkstraWithHeap.shortest(DijkstraWithHeap.oneWay(30, hops)[0], DijkstraWithHeap.oneWay(30, hops)[1], s);
            for (int t = 0; t < 30; t++) assert all[s][t] == (one[t] == Long.MAX_VALUE ? Long.MAX_VALUE / 4 : one[t]);
        }
        boolean[][] r = canReach(4, new int[][] {{0, 1}, {1, 2}});
        assert r[0][2] && !r[2][0] && !r[0][3];
    }

    static String walledIn(int[] m, long[] d) {
        int shut = 0;
        for (int v = 0; v < m.length; v++) if (m[v] > 0 && d[v] == Long.MAX_VALUE) shut++;
        return shut + " squares walled in by rocks, the rest hear it within " + DijkstraWithHeap.farthest(d) + " minutes";
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int rows = 150, cols = 200;
        int[] m = park(rows, cols, 2047);
        steps = 0;
        long[] a = byCopying(rows, cols, m);
        long copySteps = steps;
        steps = 0;
        long[] b = onGrid(rows, cols, m, 0);
        System.out.println(rows + " x " + cols + " park: copying " + copySteps + " comparisons, on the map " + steps + ", corner in "
            + b[m.length - 1] + " minutes (same " + java.util.Arrays.equals(a, b) + "), news to all " + delayToAll(m, b) + ", " + walledIn(m, b));
        int[] state = park(1000, 1000, 2048);
        steps = 0;
        long[] s = onGrid(1000, 1000, state, 0);
        System.out.println("1000 x 1000 park: corner in " + s[state.length - 1] + " minutes, " + steps + " comparisons, " + walledIn(state, s));
        int[][] fl = flights(200, 2000, 20, 2049);
        steps = 0;
        System.out.print("200 huts, 2000 flights: cheapest hut 0 to 199" + " with at most 0, 1, 2, 3 stops:");
        for (int k = 0; k <= 3; k++) System.out.print(" " + cheapestWithin(200, fl, 0, 199, k));
        System.out.println(" (" + steps + " flights tried)");
        int[][] hops = flights(150, 1500, 1, 2050);
        steps = 0;
        long[][] all = allPairs(150, hops);
        long worst = 0;
        for (long[] row : all) for (long x : row) if (x < Long.MAX_VALUE / 4) worst = Math.max(worst, x);
        System.out.println("150 huts, 1500 links: all pairs in " + steps + " steps, longest best time " + worst);
        int[][] relays = flights(150, 160, 1, 2051);
        steps = 0;
        boolean[][] r = canReach(150, relays);
        int pairs = 0;
        for (boolean[] row : r) for (boolean x : row) if (x) pairs++;
        System.out.println("150 huts, 160 one-way relays: " + pairs + " of 22500 pairs can pass a message (" + steps + " steps)");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| One-way links with costs | dijkstra-with-heap | `DijkstraWithHeap.oneWay` |
| Dijkstra over the copied links | dijkstra-with-heap | `DijkstraWithHeap.shortest` |
| The largest time reached | dijkstra-with-heap | `DijkstraWithHeap.farthest` |
| The park map | new | `DijkstraOnGrid.park` |
| First try: copy the map into links | new | `DijkstraOnGrid.byCopying` |
| Dijkstra on the grid itself | new | `DijkstraOnGrid.onGrid` |
| News to every square, or never | new | `DijkstraOnGrid.delayToAll` |
| Cheapest with at most k stops | new | `DijkstraOnGrid.cheapestWithin` |
| A loop that pays to go round | new | `DijkstraOnGrid.hasPayingLoop` |
| Best times between every pair | new | `DijkstraOnGrid.allPairs` |
| Who can reach whom | new | `DijkstraOnGrid.canReach` |
| Supply flights and relays | new | `DijkstraOnGrid.flights` |

## What it costs

On the map itself the search made 417,152 comparisons, the same as with the copy, and found the corner in 691 minutes. The state's million squares took 17,798,780 comparisons for 4,939 minutes. News from the gate reaches every square that can hear it within 693 minutes, but 4 squares are walled in by rocks, so the true answer is never. For flights, Bellman-Ford rounds cost one look per flight per round: with at most 3 stops, 20,000 looks, and the cheapest fare from hut 0 to hut 199 drops from none to 178 at 2 stops and 168 at 3. Prices that can be negative need n rounds, and a price still falling then shows a loop that pays. The wall chart for 150 huts takes 150 cubed, 3,375,000 steps, and the relay table, 86,850.

## Where it came from

Dijkstra's method dates from 1959 [label: documented] [src: Edsger Dijkstra, A note on two problems in connexion with graphs, Numerische Mathematik, 1959]. Repeating every edge in rounds is due to Richard Bellman, who published it in 1958, and Lester Ford [label: documented] [src: Richard Bellman, On a routing problem, Quarterly of Applied Mathematics, 1958]. The all-pairs table with one middle stop at a time was published by Robert Floyd in 1962 [label: documented] [src: Robert Floyd, Algorithm 97: Shortest path, Communications of the ACM, 1962], and the yes-or-no version by Stephen Warshall the same year [label: documented] [src: Stephen Warshall, A theorem on Boolean matrices, Journal of the ACM, 1962]. Running Dijkstra on a grid straight from the cells is common practice with no first author [label: folklore].

## Unlocked

- LC 743 Network Delay Time · anchor
- LC 787 Cheapest Flights Within K Stops · anchor
- LC 1462 Course Schedule IV · anchor
- LC 2976 Minimum Cost to Convert String I · structure
- LC 499 The Maze III · constraint
- LC 1334 Find the City With the Smallest Number of Neighbors at a Threshold Distance · constraint
- LC 2577 Minimum Time to Visit a Cell In a Grid · constraint
- LC 3341 Find Minimum Time to Reach Last Room I · constraint
- LC 1102 Path With Maximum Minimum Value · constraint
- LC 2977 Minimum Cost to Convert String II · combo
- LC 2812 Find the Safest Path in a Grid · combo
- LC 3342 Find Minimum Time to Reach Last Room II · combo

## The hook

The hikers' club looks at the same park differently. Its map gives each square a height, and a walk's hardness is not the total of anything: it is the single steepest step between neighbouring squares anywhere along the way. The club wants the gentlest walk from corner to corner. Does Dijkstra still work when a route's cost is its worst step instead of its sum?
