---
stop: greedy-graph-coloring
title: Greedy graph coloring
class: GreedyGraphColoring
builds_on: linked-node direct-address-table one-pass-over-the-row
ideas: I-A0636
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The allotment has 5,000 gardens joined by 7,379 footpaths, and no garden sits on more than three paths. The committee wants each garden planted with one of four kinds of flower, so that no two gardens joined by a path grow the same kind and the bees carry no blight from bed to bed. Planting starts on Saturday, and the committee secretary must hand each gardener a slip with the kind of flower for their own garden before then.


## In hand

From stop 26 (linked node) a graph kept as a row of rows, each garden's list of the gardens joined to it. From stop 13 (direct address table) a small table indexed by the value itself. From stop 10 (one pass over the row) a single walk that settles each item as it is reached.


## First try

Colour the gardens in order. For each garden, read the whole list of footpaths to find which gardens touch it, note their flowers, and give it the smallest kind that none of them has.


## The wall

Each garden reads all 7,379 paths to find its few neighbours: 5,000 times 7,379 is 36,895,000 paths read to plant the allotment. A town with ten times the gardens would read a hundred times as many, though each garden has at most three neighbours.


## The turn

Build each garden's list of neighbours once, from the paths. Then make one pass over the gardens. For each, mark the kinds its neighbours already have in a small table indexed by kind, and take the smallest kind not marked. A garden with three neighbours sees at most three kinds, so one of the first four is always free: four kinds always suffice. The whole allotment takes 14,758 neighbour reads.


## The tool

```java
import java.util.Arrays;

public class GreedyGraphColoring {
    public static long steps;                            // paths or neighbours read, so we can count the work

    // The allotment: n gardens and about 3n/2 paths, each joining two different gardens, no two paths joining
    // the same pair, and no garden on more than three paths.
    public static int[][] paths(int n, long seed) {
        int[][] near = new int[n][3];
        int[] deg = new int[n];
        int[][] out = new int[3 * n / 2][];
        int made = 0;
        long x = seed;
        for (int tries = 0; tries < 20 * n && made < out.length; tries++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int a = (int) ((x >>> 33) % n), b = (int) ((x >>> 13) % n);
            if (a == b || deg[a] == 3 || deg[b] == 3) continue;
            boolean twice = false;
            for (int i = 0; i < deg[a]; i++) twice |= near[a][i] == b;
            if (twice) continue;
            near[a][deg[a]++] = b; near[b][deg[b]++] = a;
            out[made++] = new int[] {a, b};
        }
        int[][] trimmed = new int[made][];
        System.arraycopy(out, 0, trimmed, 0, made);
        return trimmed;
    }

    // The first try: colour the gardens in order; for each one, read the whole list of paths to find which
    // gardens touch it, and give it the smallest colour none of them has.
    public static int[] colourByScanning(int n, int[][] links) {
        int[] colour = new int[n];
        for (int v = 0; v < n; v++) {
            boolean[] taken = new boolean[n + 2];
            for (int[] e : links) {
                steps++;
                int w = e[0] == v ? e[1] : e[1] == v ? e[0] : -1;
                if (w >= 0) taken[colour[w]] = true;
            }
            int c = 1;
            while (taken[c]) c++;
            colour[v] = c;
        }
        return colour;
    }

    // The turn: build each garden's list of neighbours once. Then one pass over the gardens: mark the colours
    // the neighbours already have in a small table indexed by colour, and take the smallest unmarked. A garden
    // with d neighbours sees at most d colours, so one of the first d + 1 is always free.
    public static int[] colour(int n, int[][] links) {
        int[][] adj = LinkedNode.joined(n, links);
        int[] colour = new int[n];
        for (int v = 0; v < n; v++) {
            boolean[] taken = new boolean[adj[v].length + 2];
            for (int w : adj[v]) { steps++; if (colour[w] < taken.length) taken[colour[w]] = true; }
            int c = 1;
            while (taken[c]) c++;
            colour[v] = c;
        }
        return colour;
    }

    public static boolean proper(int[] colour, int[][] links) {
        for (int[] e : links) if (colour[e[0]] == colour[e[1]]) return false;
        return true;
    }

    // Gardens numbered from 1, at most three paths each, four kinds of flower.
    public static int[] gardenNoAdj(int n, int[][] paths) {
        int[][] links = new int[paths.length][];
        for (int i = 0; i < paths.length; i++) links[i] = new int[] {paths[i][0] - 1, paths[i][1] - 1};
        return colour(n, links);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1042.
        int[][] p1 = {{1, 2}, {2, 3}, {3, 1}};
        int[] f1 = gardenNoAdj(3, p1);
        assert f1[0] != f1[1] && f1[1] != f1[2] && f1[2] != f1[0];
        int[] f2 = gardenNoAdj(4, new int[][] {{1, 2}, {3, 4}});
        assert f2[0] != f2[1] && f2[2] != f2[3];
        int[][] p3 = {{1, 2}, {2, 3}, {3, 4}, {4, 1}, {1, 3}, {2, 4}};
        int[] f3 = gardenNoAdj(4, p3);
        for (int[] e : p3) assert f3[e[0] - 1] != f3[e[1] - 1];
        for (int v : f3) assert v >= 1 && v <= 4;
        for (long seed = 1; seed <= 30; seed++) {
            int[][] links = paths(300, seed);
            int[] a = colourByScanning(300, links), b = colour(300, links);
            assert Arrays.equals(a, b) && proper(b, links);
            for (int c : b) assert c >= 1 && c <= 4;
        }
        int[][] links = paths(5_000, 2026L);
        steps = 0; int[] a = colourByScanning(5_000, links); long slow = steps;
        steps = 0; int[] b = colour(5_000, links); long fast = steps;
        int most = 0;
        for (int c : b) most = Math.max(most, c);
        assert links.length == 7_379 && slow == 36_895_000 && fast == 14_758 && most == 4 && Arrays.equals(a, b);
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
| Each garden's list of neighbours | linked-node | `LinkedNode.joined` |
| Build the allotment's paths | new | `GreedyGraphColoring.paths` |
| First try: read every path | new | `GreedyGraphColoring.colourByScanning` |
| Smallest kind the neighbours lack | new | `GreedyGraphColoring.colour` |
| No path joins two of a kind | new | `GreedyGraphColoring.proper` |
| Gardens numbered from 1 | new | `GreedyGraphColoring.gardenNoAdj` |


## What it costs

One read of each neighbour list, so time in step with the gardens plus the paths, and a table no longer than a garden's neighbours plus two.


## Where it came from

Greedy colouring, which never needs more than one colour beyond the largest number of neighbours, is described by Welsh and Powell [label: documented] [src: Welsh and Powell, An upper bound for the chromatic number of a graph, Computer Journal 10(1), 1967].


## Unlocked

- LC 1042 Flower Planting With No Adjacent · anchor


## The hook

The loading dock has three bays and a queue of 120 trucks, each needing from 10 to 59 minutes to unload. Letting trucks in one at a time through a single gate is safe but leaves two bays empty. Letting every driver check for a free bay alone risks two trucks taking the last bay together. How can the dock let three in at once, never four?
