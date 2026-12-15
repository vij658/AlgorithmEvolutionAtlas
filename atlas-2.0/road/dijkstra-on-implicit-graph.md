---
stop: dijkstra-on-implicit-graph
title: Dijkstra on implicit graph
class: DijkstraOnImplicitGraph
builds_on: dijkstra-with-heap
ideas: I-A0380
borrows: ArrayList, HashMap, HashSet, PriorityQueue
status: draft
date: 2026-12-15
---

## The scene

The fair has moved into town for the winter. Walking costs one coin per block on the town's grid of streets, 120 by 150 corners, and 30 shuttle roads jump from one corner to another for a fixed fare, often far below the walk. A family at the corner 3 blocks east and 5 north wants the cheapest way to the fair at corner 117, 140. Next year the fair goes to the city, whose grid runs 100,000 corners each way, with 200 shuttle roads.


## In hand

- **Dijkstra with heap** (`DijkstraWithHeap`): the cheapest cost from one stop to every other over links with costs; `between` builds the one-way links and runs the search for one pair of stops.
- Through it, the **binary heap** that keeps the cheapest open stop on top.
- From the park maps, the habit of reading a place's neighbours from where it stands instead of from a list.


## First try

Make every corner of the town a stop. Each block becomes two one-way links costing one coin, each shuttle a one-way link with its fare, and Dijkstra with heap runs from the family's corner. The answer is 111 coins, against 249 for walking alone.


## The wall

To get there, 71,490 links were written out before the search took a step, almost all of them plain blocks that no cheap route needs to look at one by one. The city has ten thousand million corners, far more than any list of links can hold, and Dijkstra with heap's packed numbers stop at 32,768 stops anyway. The town's answer used only a handful of corners: home, the fair and the ends of a few shuttles.


## The turn

Between two corners, walking always costs the blocks between them, so the corners in between never need to be stops. Keep as stops only home, the fair and the far end of each shuttle, and do not build any links in advance. When a stop comes off the heap, make its links then: walk straight to the fair, or walk to any shuttle's start and ride it to its end. Each new place gets its cheapest cost so far in a table keyed by its position. The graph is made as the search reaches it, and stops the moment the fair comes off the heap.


## The tool

```java
public class DijkstraOnImplicitGraph {
    public static long steps;                            // places made, or links written
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // Shuttle roads inside a box of width x height corners: {x1, y1, x2, y2, fare}, the fare well under the walk.
    public static int[][] shuttles(int width, int height, int count, long start) {
        seed = start;
        int[][] s = new int[count][];
        for (int i = 0; i < count; i++) {
            int x1 = next(width), y1 = next(height), x2 = next(width), y2 = next(height);
            int walk = Math.abs(x1 - x2) + Math.abs(y1 - y2);
            s[i] = new int[] {x1, y1, x2, y2, 1 + walk / (3 + next(8))};
        }
        return s;
    }

    // The first try: build every corner of the box as a stop, each block a link costing one coin both ways,
    // each shuttle a one-way link, and run Dijkstra with heap from home.
    public static long byBuildingAll(int width, int height, int[][] sh, int hx, int hy, int fx, int fy) {
        java.util.ArrayList<int[]> edges = new java.util.ArrayList<>();
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++) {
                int v = x * height + y;
                if (x + 1 < width) { edges.add(new int[] {v, v + height, 1}); edges.add(new int[] {v + height, v, 1}); }
                if (y + 1 < height) { edges.add(new int[] {v, v + 1, 1}); edges.add(new int[] {v + 1, v, 1}); }
            }
        for (int[] s : sh) edges.add(new int[] {s[0] * height + s[1], s[2] * height + s[3], s[4]});
        steps += edges.size();
        return DijkstraWithHeap.between(width * height, edges.toArray(new int[0][]), hx * height + hy, fx * height + fy);
    }

    // The tool: only the places that matter are stops: home, the fair, and the far end of each shuttle.
    // A stop's links are made when it comes off the heap: walk straight to the fair, or walk to a shuttle's
    // start and ride it. Corners in between are never made, since walking between two corners always
    // costs the blocks between them.
    public static long fewestCoins(int[][] sh, int hx, int hy, int fx, int fy) {
        java.util.HashMap<Long, Long> best = new java.util.HashMap<>();
        java.util.HashSet<Long> done = new java.util.HashSet<>();
        java.util.PriorityQueue<long[]> heap = new java.util.PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        long fair = key(fx, fy);
        best.put(key(hx, hy), 0L);
        heap.add(new long[] {0, hx, hy});
        while (!heap.isEmpty()) {
            long[] top = heap.poll();
            long d = top[0];
            int x = (int) top[1], y = (int) top[2];
            if (!done.add(key(x, y))) continue;
            steps++;
            if (key(x, y) == fair) return d;
            offer(best, heap, d + Math.abs(x - fx) + Math.abs(y - fy), fx, fy);
            for (int[] s : sh) offer(best, heap, d + Math.abs(x - s[0]) + Math.abs(y - s[1]) + s[4], s[2], s[3]);
        }
        return -1;
    }

    static long key(int x, int y) { return (long) x << 32 | (y & 0xFFFFFFFFL); }

    static void offer(java.util.HashMap<Long, Long> best, java.util.PriorityQueue<long[]> heap, long d, int x, int y) {
        Long old = best.get(key(x, y));
        if (old != null && old <= d) return;
        best.put(key(x, y), d);
        heap.add(new long[] {d, x, y});
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] one = {{1, 0, 9, 0, 2}};                   // home (0,0), fair (10,0): walk 1, ride 2, walk 1
        assert fewestCoins(one, 0, 0, 10, 0) == 4;
        assert fewestCoins(new int[][] {{1, 0, 9, 0, 20}}, 0, 0, 10, 0) == 10;
        assert fewestCoins(new int[0][], 3, 4, 3, 4) == 0;
        int[][] sh = shuttles(40, 50, 15, 12);
        for (int t = 0; t < 5; t++) assert byBuildingAll(40, 50, sh, t, 2 * t, 39 - t, 49 - t) == fewestCoins(sh, t, 2 * t, 39 - t, 49 - t);
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] town = shuttles(120, 150, 30, 2054);
        steps = 0;
        long a = byBuildingAll(120, 150, town, 3, 5, 117, 140);
        long built = steps;
        steps = 0;
        long b = fewestCoins(town, 3, 5, 117, 140);
        System.out.println("town of 120 x 150 corners, 30 shuttles: " + a + " coins by building all (" + built + " links written), "
            + b + " made as needed (" + steps + " stops taken, walking alone " + (114 + 135) + ")");
        int[][] city = shuttles(100_000, 100_000, 200, 2055);
        steps = 0;
        long c = fewestCoins(city, 17, 23, 99_950, 99_900);
        System.out.println("city of 100000 x 100000 corners, 200 shuttles: " + c + " coins (" + steps + " stops taken, walking alone "
            + (99_950 - 17 + 99_900 - 23) + ")");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Build the links and search one pair of stops | dijkstra-with-heap | `DijkstraWithHeap.between` |
| The town's shuttle roads | new | `DijkstraOnImplicitGraph.shuttles` |
| First try: every corner a stop | new | `DijkstraOnImplicitGraph.byBuildingAll` |
| Stops made when they come off the heap | new | `DijkstraOnImplicitGraph.fewestCoins` |


## What it costs

Each stop taken makes one link to the fair and one per shuttle, so the work is the stops taken times the shuttles, with a heap step for each link made. The town took 28 stops for the same 111 coins, against 71,490 links written. The city took 170 stops to find 67,475 coins, against 199,810 for walking, on a grid nobody could have written down. With very many shuttles the per-stop work grows, but it never depends on the size of the grid.


## Where it came from

Searching a graph that is never stored, by making each state's neighbours only when the state is reached, is how planning and game search have worked since the A* search of Peter Hart, Nils Nilsson and Bertram Raphael [label: documented] [src: Peter Hart, Nils Nilsson and Bertram Raphael, A formal basis for the heuristic determination of minimum cost paths, IEEE Transactions on Systems Science and Cybernetics, 1968]. Keeping only the important points of an open plane as stops is a common contest trick [label: folklore].


## Unlocked

- LC 2662 Minimum Cost of a Path With Special Roads · anchor


## The hook

Back at the office, the fair's accountant is checking the ticket sales for a sign of trouble: days whose sales were more than twice those of some later day, each such pair a drop worth asking about. The sales sheet has 50,000 days. Counting every pair of days is far too slow, and merge sort already counts pairs out of order while it sorts. Can it count this lopsided kind of pair too?
