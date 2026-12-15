---
stop: minimum-height-trees
title: Minimum height trees
class: MinimumHeightTrees
builds_on: kahn-s-algorithm
ideas: I-A0313
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The radio team's new backcountry network is a tree: 2,000 masts joined by 1,999 links, with no loops, strung out along the valleys. One mast will be the hub, and every message travels from the hub along links, one relay per link. The team wants the hub that makes the longest chain of relays as short as possible, because every relay adds a delay. Mast 0, at the trailhead, would give a longest chain of 379 relays. The state's plan has 200,000 masts in the same shape.


## In hand

- **Kahn's algorithm** (`KahnSAlgorithm`): count what each item still waits on, put every item with nothing left in a queue, and take items off the front, lowering the counts of the items they unlock; the lists of links built by counting.
- Through it, the **direct-address table** and **index arithmetic**: counts in numbered boxes, and a row of boxes used as a queue.
- From the word ladders, a search level by level that finds the farthest place from a start.


## First try

Try every mast as the hub. From each one, search level by level to the far ends of the network and note the longest chain of relays. Keep the masts with the shortest longest chain.


## The wall

Every mast costs a search of the whole network, so the park's 2,000 masts took 4,000,000 masts taken off a queue to find hub 1,017. The state's 200,000 masts would take about 40,000,000,000. Almost all of that work measures chains from masts nowhere near the middle.


## The turn

Think of it as Kahn's method with links in place of requirements. Count each mast's links; the masts with one link are the leaves, at the far ends. Take all the leaves off at once, and take one link off each of their neighbours. The neighbours now left with one link are the next layer of leaves. Peeling the tree layer by layer from every end at the same speed, the last mast or two left are in the middle of the longest chain, and they are the best hubs. A tree has one or two such middles, never more.


## The tool

```java
import java.util.Arrays;

public class MinimumHeightTrees {
    public static long looks;                            // masts taken off a queue or links followed

    // A tree of n masts: each new mast links to one of the ten masts before it.
    public static int[][] masts(int n, long seed) {
        int[][] pairs = new int[n - 1][];
        long x = seed;
        for (int i = 1; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            pairs[i - 1] = new int[] {i, Math.max(0, i - 1 - (int) ((x >>> 33) % 10))};
        }
        return pairs;
    }

    // Both directions of every link: the lists from Kahn's method, run once each way and joined.
    public static int[][] neighbours(int n, int[][] pairs) {
        int[][] a = KahnSAlgorithm.lists(n, pairs, 0, 1), b = KahnSAlgorithm.lists(n, pairs, 1, 0);
        int[][] out = new int[n][];
        for (int v = 0; v < n; v++) {
            out[v] = new int[a[v].length + b[v].length];
            System.arraycopy(a[v], 0, out[v], 0, a[v].length);
            System.arraycopy(b[v], 0, out[v], a[v].length, b[v].length);
        }
        return out;
    }

    // The longest chain of relays from one hub: a level-by-level search from it.
    public static int height(int[][] adj, int hub) {
        int n = adj.length;
        int[] queue = new int[n], level = new int[n];
        Arrays.fill(level, -1);
        int head = 0, tail = 0, most = 0;
        queue[tail++] = hub;
        level[hub] = 0;
        while (head < tail) {
            int v = queue[head++];
            looks++;
            most = Math.max(most, level[v]);
            for (int w : adj[v]) if (level[w] < 0) { level[w] = level[v] + 1; queue[tail++] = w; }
        }
        return most;
    }

    // The first try: search from every mast and keep those with the smallest height.
    public static int[] hubsBySearching(int[][] adj) {
        int n = adj.length, best = Integer.MAX_VALUE, count = 0;
        int[] h = new int[n];
        for (int v = 0; v < n; v++) { h[v] = height(adj, v); best = Math.min(best, h[v]); }
        for (int v = 0; v < n; v++) if (h[v] == best) count++;
        int[] out = new int[count];
        for (int v = 0, k = 0; v < n; v++) if (h[v] == best) out[k++] = v;
        return out;
    }

    // The turn: Kahn's method on a tree. Count each mast's links; every mast with one link is a leaf. Peel all the
    // leaves at once, take one link off each of their neighbours, and the neighbours left with one link are the next
    // layer. Stop when two masts or fewer are left: they are the middle, and the best hubs.
    public static int[] hubs(int[][] adj) {
        int n = adj.length;
        if (n <= 2) { int[] all = new int[n]; for (int v = 0; v < n; v++) all[v] = v; return all; }
        int[] links = new int[n], queue = new int[n];
        int head = 0, tail = 0, left = n;
        for (int v = 0; v < n; v++) { links[v] = adj[v].length; if (links[v] == 1) queue[tail++] = v; }
        while (left > 2) {
            int end = tail;
            left -= end - head;
            while (head < end) {
                int v = queue[head++];
                looks++;
                for (int w : adj[v]) { looks++; if (--links[w] == 1) queue[tail++] = w; }
            }
        }
        int[] out = new int[tail - head];
        for (int k = 0; head < tail; k++) out[k] = queue[head++];
        Arrays.sort(out);
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 310: n = 4 with links 1-0, 1-2, 1-3 gives [1]; n = 6 with 3-0, 3-1, 3-2, 3-4, 5-4 gives [3, 4].
        int[][] a = neighbours(4, new int[][] {{1, 0}, {1, 2}, {1, 3}});
        int[][] b = neighbours(6, new int[][] {{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}});
        assert Arrays.equals(hubs(a), new int[] {1}) && Arrays.equals(hubs(b), new int[] {3, 4});
        assert Arrays.equals(hubsBySearching(b), new int[] {3, 4});
        int[][] park = neighbours(2_000, masts(2_000, 2026L));
        looks = 0; int[] slow = hubsBySearching(park); long slowLooks = looks;
        looks = 0; int[] fast = hubs(park); long fastLooks = looks;
        assert Arrays.equals(slow, fast);
        assert fast.length == 1 && fast[0] == 1_017 && height(park, 1_017) == 197 && height(park, 0) == 379;
        assert slowLooks == 4_000_000 && fastLooks == 5_995;
        int[][] state = neighbours(200_000, masts(200_000, 2027L));
        looks = 0; int[] s = hubs(state); long sl = looks;
        assert s.length == 1 && s[0] == 100_313 && sl == 599_993 && height(state, 100_313) == 18_152 && height(state, 0) == 36_289;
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
| Lists of links, built by counting | kahn-s-algorithm | `KahnSAlgorithm.lists` |
| The network's links | new | `MinimumHeightTrees.masts` |
| Links in both directions | new | `MinimumHeightTrees.neighbours` |
| The longest chain of relays from one hub | new | `MinimumHeightTrees.height` |
| Searching from every mast, for comparison | new | `MinimumHeightTrees.hubsBySearching` |
| The best hubs, by peeling leaves | new | `MinimumHeightTrees.hubs` |


## What it costs

Each mast is peeled once and each link is followed from both ends once: 5,995 looks for the park instead of 4,000,000, and 599,993 for the state. The park's hub, mast 1,017, gives a longest chain of 197 relays instead of 379; the state's, mast 100,313, gives 18,152 instead of 36,289. The memory is a count and a queue box per mast.


## Where it came from

That the centre of a tree is one vertex or two adjacent vertices, found by repeatedly removing all the leaves, was shown by Camille Jordan in 1869. [label: documented] [src: C. Jordan, Sur les assemblages de lignes, Journal für die reine und angewandte Mathematik 70, 1869]

Running the peeling with a queue of current leaves, as in Kahn's ordering method, is standard programming practice, without a known first source. [label: folklore]


## Unlocked

- LC 310 Minimum Height Trees · anchor
- LC 2603 Collect Coins in a Tree · structure


## The hook

A new puzzle arrives at the rangers' office: a maze of corridors where some doors are locked and the keys lie elsewhere in the maze. The shortest walk to the exit cannot be found from the room alone, because the same room is a different place with a key in hand than without it. Dijkstra's method settled each stop once. What has to count as a stop now?
