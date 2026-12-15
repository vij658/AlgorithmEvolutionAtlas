---
stop: dijkstra-with-heap
title: Dijkstra with heap
class: DijkstraWithHeap
builds_on: linked-node binary-heap
ideas: I-A0281
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The county's long-distance trail network starts at the park gate. It has 3,000 stops joined by trails, and the trails do not form a tree: they loop and meet again, so most stops can be reached by many routes. Each trail has a walking time, between 2 and 31 minutes, the same either way. The office wants a map that gives, for every stop, the shortest walking time from the gate. The state is planning the same map for its network of 30,000 stops.


## In hand

- **Linked node** (`LinkedNode`): a graph kept as each node's list of neighbours, built by `joined` from a list of links.
- **Binary heap** (`BinaryHeap`): a row kept as a tree in which every parent is no larger than its children, so the smallest item is always on top; `add` and `takeTop` each cost about log n comparisons.
- The reader has also spread out from a start by levels, one queue, where the first visit to a place is by the fewest steps.


## First try

Spreading by levels counts trails, not minutes: a route of two short trails can beat one long trail, so the first visit is not the quickest. Settle the stops one at a time instead. The gate is settled at 0. Each round, look over every stop for the unsettled one with the smallest time found so far, settle it, and improve its neighbours' times through it. The stop with the smallest time cannot be reached any quicker, because every other route passes through a stop that is already slower.


## The wall

Each round looks over all the stops to choose one, and there is a round for every stop. The county's 3,000 stops took 9,000,000 looks. The state's 30,000 stops took 900,000,000 in a trial run, a hundred times more for ten times the stops. Almost every look is at a stop already settled or still far away.


## The turn

The choosing is the slow part, and choosing the smallest is exactly what a heap is for. Whenever a stop's time improves, put the new time and the stop into a smallest-first heap, packed as one number. Each round, take the top: it is the unsettled stop with the smallest time, unless that stop was settled already through a quicker entry, in which case the old entry is just thrown away. Nothing is ever removed from the middle of the heap; stale entries rise to the top and are skipped.


## The tool

```java
public class DijkstraWithHeap {
    public static long looks;                            // stops looked at while choosing the next to settle

    // The park: n stops joined by trails. Each stop joins one stop a little before it (the trail it continues),
    // and one stop in four also joins another nearby stop, which makes the loops.
    public static int[][] trails(int n, long seed) {
        int[][] links = new int[n - 1 + n / 4][];
        long x = seed;
        int k = 0;
        for (int i = 1; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            links[k++] = new int[] {i, Math.max(0, i - 1 - (int) ((x >>> 33) % 5))};
        }
        while (k < links.length) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int a = (int) ((x >>> 33) % n), b = Math.min(n - 1, a + 2 + (int) ((x >>> 13) % 40));
            links[k++] = new int[] {a, b};
        }
        return links;
    }

    // Walking minutes on the trail between a and b: 2 to 31, the same both ways.
    public static int minutes(int a, int b) {
        long x = (long) Math.min(a, b) * 1_000_003L + Math.max(a, b);
        x = x * 6364136223846793005L + 1442695040888963407L;
        return 2 + (int) ((x >>> 33) % 30);
    }

    public static int[][] costs(int[][] adj) {
        int[][] c = new int[adj.length][];
        for (int v = 0; v < adj.length; v++) {
            c[v] = new int[adj[v].length];
            for (int k = 0; k < adj[v].length; k++) c[v][k] = minutes(v, adj[v][k]);
        }
        return c;
    }

    // The first try: settle stops one at a time, each time looking over every stop for the unsettled one with the
    // smallest time so far, then improving its neighbours through it.
    public static long[] shortestByLooking(int[][] adj, int[][] cost, int from) {
        int n = adj.length;
        long[] dist = new long[n];
        java.util.Arrays.fill(dist, Long.MAX_VALUE);
        boolean[] settled = new boolean[n];
        dist[from] = 0;
        for (int round = 0; round < n; round++) {
            int v = -1;
            for (int u = 0; u < n; u++) { looks++; if (!settled[u] && dist[u] != Long.MAX_VALUE && (v < 0 || dist[u] < dist[v])) v = u; }
            if (v < 0) break;
            settled[v] = true;
            for (int k = 0; k < adj[v].length; k++)
                if (dist[v] + cost[v][k] < dist[adj[v][k]]) dist[adj[v][k]] = dist[v] + cost[v][k];
        }
        return dist;
    }

    // The turn: the same settling, but the candidates wait in a smallest-first heap. Each improvement goes into the
    // heap as one number, time * 2^15 + stop, which fits an int for times under 65,536 minutes and up to 32,768 stops; an old entry for a stop already settled is skipped when it comes out.
    public static long[] shortest(int[][] adj, int[][] cost, int from) {
        int n = adj.length, edges = 0;
        for (int[] a : adj) edges += a.length;
        long[] dist = new long[n];
        java.util.Arrays.fill(dist, Long.MAX_VALUE);
        boolean[] settled = new boolean[n];
        int[] heap = BinaryHeap.newHeap(edges + 1);
        dist[from] = 0;
        BinaryHeap.add(heap, from);
        while (BinaryHeap.size(heap) > 0) {
            int v = BinaryHeap.takeTop(heap) & 32_767;
            if (settled[v]) continue;
            settled[v] = true;
            for (int k = 0; k < adj[v].length; k++) {
                int w = adj[v][k];
                long d = dist[v] + cost[v][k];
                if (d < dist[w]) { dist[w] = d; BinaryHeap.add(heap, (int) (d << 15) + w); }
            }
        }
        return dist;
    }

    // One-way trails with their own times, [from, to, minutes]: the lists of each stop's trails, built by counting.
    public static int[][][] oneWay(int n, int[][] edges) {
        int[] out = new int[n];
        for (int[] e : edges) out[e[0]]++;
        int[][] adj = new int[n][], cost = new int[n][];
        for (int v = 0; v < n; v++) { adj[v] = new int[out[v]]; cost[v] = new int[out[v]]; }
        int[] filled = new int[n];
        for (int[] e : edges) { adj[e[0]][filled[e[0]]] = e[1]; cost[e[0]][filled[e[0]]++] = e[2]; }
        return new int[][][] {adj, cost};
    }

    public static long between(int n, int[][] edges, int from, int to) {
        int[][][] g = oneWay(n, edges);
        long d = shortest(g[0], g[1], from)[to];
        return d == Long.MAX_VALUE ? -1 : d;
    }

    public static long farthest(long[] dist) {
        long far = 0;
        for (long d : dist) if (d != Long.MAX_VALUE) far = Math.max(far, d);
        return far;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] e = {{0, 2, 5}, {0, 1, 2}, {1, 2, 1}, {3, 0, 3}};
        assert between(4, e, 3, 2) == 6 && between(4, e, 0, 3) == -1;
        int[][] e2 = {{0, 2, 5}, {0, 1, 2}, {1, 2, 1}, {3, 0, 3}, {1, 3, 4}};
        assert between(4, e2, 0, 3) == 6;
        int[][] adj = LinkedNode.joined(3_000, trails(3_000, 2026L));
        int[][] cost = costs(adj);
        looks = 0;
        long[] slow = shortestByLooking(adj, cost, 0);
        assert looks == 9_000_000;
        BinaryHeap.steps = 0;
        long[] fast = shortest(adj, cost, 0);
        assert java.util.Arrays.equals(slow, fast) && BinaryHeap.steps == 23_037 && farthest(fast) == 3_797;
        int[][] adj2 = LinkedNode.joined(30_000, trails(30_000, 2027L));
        BinaryHeap.steps = 0;
        assert farthest(shortest(adj2, costs(adj2), 0)) == 37_576 && BinaryHeap.steps == 233_220;
    }

    public static void main(String[] args) {
        int[][] adj = LinkedNode.joined(3_000, trails(3_000, 2026L));
        int[][] cost = costs(adj);
        looks = 0; long[] a = shortestByLooking(adj, cost, 0);
        System.out.println("park, looking over every stop for the nearest: farthest stop " + farthest(a) + " minutes, after " + looks + " looks");
        BinaryHeap.steps = 0; long[] b = shortest(adj, cost, 0);
        System.out.println("park, nearest from a heap: " + farthest(b) + " minutes, after " + BinaryHeap.steps + " heap comparisons");
        int[][] adj2 = LinkedNode.joined(30_000, trails(30_000, 2027L));
        BinaryHeap.steps = 0; long[] c = shortest(adj2, costs(adj2), 0);
        System.out.println("county trail network: farthest stop " + farthest(c) + " minutes, after " + BinaryHeap.steps + " heap comparisons");
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Each stop's list of trails | linked-node | `LinkedNode.joined` |
| A heap with room for every improvement | binary-heap | `BinaryHeap.newHeap` |
| An improved time waiting its turn | binary-heap | `BinaryHeap.add` |
| The nearest waiting stop | binary-heap | `BinaryHeap.takeTop` |
| Whether anything is still waiting | binary-heap | `BinaryHeap.size` |
| The trail network | new | `DijkstraWithHeap.trails` |
| A trail's walking time | new | `DijkstraWithHeap.minutes` |
| The times beside each stop's list | new | `DijkstraWithHeap.costs` |
| Looking over every stop, for comparison | new | `DijkstraWithHeap.shortestByLooking` |
| Settling from the heap | new | `DijkstraWithHeap.shortest` |
| One-way trails with their own times | new | `DijkstraWithHeap.oneWay` |
| The time between two stops, or -1 | new | `DijkstraWithHeap.between` |
| The stop farthest from the gate | new | `DijkstraWithHeap.farthest` |


## What it costs

Every improvement costs one add, and every settled or stale entry one take, each about log of the heap's size. The county map took 23,037 heap comparisons instead of 9,000,000 looks, and the state map 233,220. The heap can hold one entry per trail end. Packing the time and the stop into one int limits this tool to 32,768 stops and times under 65,536 minutes; the state map's farthest stop is 37,576 minutes from the gate.


## Where it came from

Settling nodes in order of distance, always the nearest unsettled one next, was published by Edsger Dijkstra, who chose the closest node by looking over the candidates. [label: documented] [src: E. W. Dijkstra, A note on two problems in connexion with graphs, Numerische Mathematik 1 (1959) 269-271]

Keeping the candidates in a heap, so that sparse graphs are fast, was set out by Donald Johnson. [label: documented] [src: D. B. Johnson, Efficient algorithms for shortest paths in sparse networks, Journal of the ACM 24(1) (1977) 1-13]

Leaving stale entries in the heap and skipping them when they come out, instead of changing an entry's key, is common practice among programmers, without a known first source. [label: folklore]


## Unlocked

- LC 505 The Maze II · structure
- LC 2642 Design Graph With Shortest Path Calculator · anchor
- LC 3650 Minimum Cost Path with Edge Reversals · structure
- LC 2473 Minimum Cost to Buy Apples · structure
- LC 3928 Minimum Cost to Buy Apples II · structure
- LC 4122 Earliest Signal Activation Times · structure
- LC 882 Reachable Nodes In Subdivided Graph · constraint
- LC 1514 Path with Maximum Probability · constraint
- LC 3112 Minimum Time to Visit Disappearing Nodes · constraint
- LC 3604 Minimum Time to Reach Destination in Directed Graph · constraint
- LC 2699 Modify Graph Edge Weights · constraint
- LC 2737 Find the Closest Marked Node · constraint
- LC 1786 Number of Restricted Paths From First to Last Node · combo
- LC 1976 Number of Ways to Arrive at Destination · combo
- LC 2203 Minimum Weighted Subgraph With the Required Paths · combo
- LC 3123 Find Edges in Shortest Paths · combo
- LC 3377 Digit Operations to Make Two Integers Equal · combo
- LC 1810 Minimum Path Cost in a Hidden Grid · combo


## The hook

The guides keep the photo tour's trail tree on the office computer and want to send it to the printer, whose machine takes only a line of text. The tree has to arrive with exactly the same shape: which stop hangs left, which right, and where a side is empty. A plain list of the scores loses the shape. Can the tree be written in preorder with a marker for every missing child, and read back in the same order?
