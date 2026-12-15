---
stop: articulation-points
title: Articulation points
class: ArticulationPoints
builds_on: stack
ideas: I-A0336
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The park's radio team keeps 2,000 relay masts joined by 2,599 links into one network, so a ranger anywhere can reach the office. Masts fail in storms. If the wrong mast goes down, the network splits and some rangers lose touch until it is repaired. The team wants a list of every mast whose loss alone would split the network, so those can get spare batteries first. The state's network, with 200,000 masts and 259,999 links, needs the same list before winter.


## In hand

- **Stack** (`StopStack`): a row of boxes used from one end, for the places still to visit or the path being followed.
- Through it, **recursion** as a path kept on a stack, and **lists built by counting**: count each mast's links, work out where each list starts, then fill them in.
- From the course plans and the trail junctions, the habit of marking places during one search and keeping the marks.


## First try

Switch off each mast in turn. With it gone, search the network from any mast with a stack, count how many separate pieces it falls into, and compare with the whole network. If there are more pieces, that mast is on the list.


## The wall

Every mast costs a whole search of the network. The park's 2,000 masts took 10,396,000 link ends looked at to find 435 that matter. The state's 200,000 masts would take about ten thousand times as much, since both the number of searches and the size of each search grow a hundredfold.


## The turn

Search once and number the masts in the order they are reached. For each mast, keep the lowest number its branch of the search can reach by climbing back along a link the search did not use: a link back to a mast already on the path. When a branch finishes, its lowest number is handed to the mast above it. If a branch below some mast cannot climb above that mast, every route from the branch to the rest of the network passes through it, so that mast is on the list. The mast where the search started is on the list only when the search left it in two or more branches.


## The tool

```java
import java.util.Arrays;

public class ArticulationPoints {
    public static long looks;                            // link ends looked at

    // The relay network as lists of neighbours: links run from start[v] to start[v + 1] in 'to'.
    public static int[][] network(int n, int extra, long seed) {
        int[] a = new int[n - 1 + extra], b = new int[n - 1 + extra];
        long x = seed;
        for (int i = 1; i < n; i++) {                    // each new mast links to one of the ten before it
            x = x * 6364136223846793005L + 1442695040888963407L;
            a[i - 1] = i; b[i - 1] = Math.max(0, i - 1 - (int) ((x >>> 33) % 10));
        }
        for (int e = 0; e < extra; e++) {                // extra links between masts close to each other
            x = x * 6364136223846793005L + 1442695040888963407L;
            int u = (int) ((x >>> 33) % n);
            int v = Math.min(n - 1, u + 2 + (int) ((x >>> 20) % 40));
            if (v == u) v = Math.max(0, u - 2);
            a[n - 1 + e] = u; b[n - 1 + e] = v;
        }
        return lists(n, a, b);
    }

    // Lists of neighbours from pairs: count each mast's links, work out where each list starts, and fill them in.
    public static int[][] lists(int n, int[] a, int[] b) {
        int[] start = new int[n + 1];
        for (int e = 0; e < a.length; e++) { start[a[e] + 1]++; start[b[e] + 1]++; }
        for (int v = 0; v < n; v++) start[v + 1] += start[v];
        int[] to = new int[start[n]], fill = new int[n];
        for (int e = 0; e < a.length; e++) {
            to[start[a[e]] + fill[a[e]]++] = b[e];
            to[start[b[e]] + fill[b[e]]++] = a[e];
        }
        return new int[][] {start, to};
    }

    // How many separate pieces the network falls into with mast 'gone' switched off (-1 for none).
    public static int pieces(int[][] g, int gone) {
        int[] start = g[0], to = g[1];
        int n = start.length - 1, count = 0;
        boolean[] seen = new boolean[n];
        int[] s = StopStack.newStack(n);
        for (int v = 0; v < n; v++) {
            if (seen[v] || v == gone) continue;
            count++;
            seen[v] = true;
            StopStack.push(s, v);
            while (!StopStack.isEmpty(s)) {
                int u = StopStack.pop(s);
                for (int i = start[u]; i < start[u + 1]; i++) {
                    looks++;
                    int w = to[i];
                    if (w != gone && !seen[w]) { seen[w] = true; StopStack.push(s, w); }
                }
            }
        }
        return count;
    }

    // The first try: switch off each mast in turn and count the pieces again.
    public static boolean[] cutsBySwitchingOff(int[][] g) {
        int n = g[0].length - 1, whole = pieces(g, -1);
        boolean[] cut = new boolean[n];
        for (int v = 0; v < n; v++) cut[v] = pieces(g, v) > whole;
        return cut;
    }

    // The turn: one search, numbering masts in the order they are reached, and keeping for each mast the lowest
    // number its branch of the search can climb back to by a link that is not on the search's own path. A mast is a
    // cut point when some branch below it cannot climb above it; the first mast of a search is one when it has two
    // or more branches.
    public static boolean[] cuts(int[][] g) {
        int[] start = g[0], to = g[1];
        int n = start.length - 1, time = 0;
        int[] order = new int[n], low = new int[n], parent = new int[n], next = new int[n];
        boolean[] cut = new boolean[n];
        Arrays.fill(order, -1);
        int[] path = StopStack.newStack(n);
        for (int root = 0; root < n; root++) {
            if (order[root] != -1) continue;
            int branches = 0;
            order[root] = low[root] = time++;
            parent[root] = -1;
            next[root] = start[root];
            StopStack.push(path, root);
            while (!StopStack.isEmpty(path)) {
                int v = StopStack.peek(path);
                if (next[v] < start[v + 1]) {
                    int w = to[next[v]++];
                    looks++;
                    if (order[w] == -1) {
                        parent[w] = v; order[w] = low[w] = time++; next[w] = start[w];
                        if (v == root) branches++;
                        StopStack.push(path, w);
                    } else if (w != parent[v]) low[v] = Math.min(low[v], order[w]);
                } else {
                    StopStack.pop(path);
                    int p = parent[v];
                    if (p >= 0) {
                        low[p] = Math.min(low[p], low[v]);
                        if (p != root && low[v] >= order[p]) cut[p] = true;
                    }
                }
            }
            if (branches >= 2) cut[root] = true;
        }
        return cut;
    }

    // Days of flooding to split an island of land squares: 0 if it is not one island, 1 if one square holds it
    // together, otherwise 2, since a corner square can always be cut off by flooding its two neighbours.
    public static int daysToSplit(int[][] land) {
        int h = land.length, w = land[0].length, n = h * w, cells = 0;
        int[] a = new int[2 * n], b = new int[2 * n];
        int m = 0;
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                if (land[r][c] == 0) continue;
                cells++;
                if (c + 1 < w && land[r][c + 1] == 1) { a[m] = r * w + c; b[m++] = r * w + c + 1; }
                if (r + 1 < h && land[r + 1][c] == 1) { a[m] = r * w + c; b[m++] = (r + 1) * w + c; }
            }
        int[][] g = lists(n, Arrays.copyOf(a, m), Arrays.copyOf(b, m));
        int water = n - cells;
        if (cells == 0 || pieces(g, -1) - water != 1) return 0;   // every water square counts as a piece of its own
        if (cells == 1) return 1;
        boolean[] cut = cuts(g);
        for (int v = 0; v < n; v++) if (cut[v]) return 1;
        return 2;
    }

    public static int count(boolean[] b) {
        int c = 0;
        for (boolean x : b) if (x) c++;
        return c;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // A line 0-1-2 with a triangle 2-3-4: masts 1 and 2 are cut points.
        int[][] g = lists(5, new int[] {0, 1, 2, 3, 4}, new int[] {1, 2, 3, 4, 2});
        boolean[] c = cuts(g);
        assert !c[0] && c[1] && c[2] && !c[3] && !c[4] && count(cutsBySwitchingOff(g)) == 2;
        // LC 1568: [[0,1,1,0],[0,1,1,0],[0,0,0,0]] takes 2 days; [[1,1]] takes 2; a plus shape takes 1.
        assert daysToSplit(new int[][] {{0, 1, 1, 0}, {0, 1, 1, 0}, {0, 0, 0, 0}}) == 2;
        assert daysToSplit(new int[][] {{1, 1}}) == 2;
        assert daysToSplit(new int[][] {{0, 1, 0}, {1, 1, 1}, {0, 1, 0}}) == 1;
        assert daysToSplit(new int[][] {{1, 0, 1}}) == 0;
        int[][] park = network(2_000, 600, 2026L);
        looks = 0; boolean[] slow = cutsBySwitchingOff(park); long slowLooks = looks;
        looks = 0; boolean[] fast = cuts(park); long fastLooks = looks;
        for (int v = 0; v < 2_000; v++) assert slow[v] == fast[v];
        assert count(fast) == 435 && slowLooks == 10_396_000 && fastLooks == 5_198 && pieces(park, -1) == 1;
        int[][] state = network(200_000, 60_000, 2027L);
        looks = 0; boolean[] s = cuts(state);
        assert count(s) == 45_336 && looks == 519_998;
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
| A path or a set of masts to visit | stack | `StopStack.newStack` |
| Adding a mast | stack | `StopStack.push` |
| The mast at the end of the path | stack | `StopStack.peek` |
| Taking a mast off | stack | `StopStack.pop` |
| Whether anything is left | stack | `StopStack.isEmpty` |
| The relay network | new | `ArticulationPoints.network` |
| Lists of neighbours from pairs of masts | new | `ArticulationPoints.lists` |
| Pieces with one mast switched off | new | `ArticulationPoints.pieces` |
| Switching off each mast in turn, for comparison | new | `ArticulationPoints.cutsBySwitchingOff` |
| Every cut point in one search | new | `ArticulationPoints.cuts` |
| Days of flooding to split an island | new | `ArticulationPoints.daysToSplit` |
| Masts marked true | new | `ArticulationPoints.count` |


## What it costs

One search looks at each link from both ends once: 5,198 looks for the park instead of 10,396,000, and 519,998 for the state, where 45,336 masts would split the network. The memory is four numbers per mast and one stack. The same search on a grid of land squares says whether flooding one square can split an island.


## Where it came from

Finding all cut vertices in one depth-first search, by comparing each vertex's discovery number with the lowest number its subtree can reach, was published by Hopcroft and Tarjan. [label: documented] [src: J. Hopcroft and R. Tarjan, Algorithm 447: Efficient algorithms for graph manipulation, Communications of the ACM 16(6), 1973]

The exercise of finding the fewest days of flooding that split an island of land cells is a common programming problem; I do not know who first set it. [label: unknown]


## Unlocked

- LC 1568 Minimum Number of Days to Disconnect Island · anchor


## The hook

The radio team ends the day with a word game at the booth. Each player gets a list of words and must find the longest word that can be built one letter at a time, where every step along the way is also a word on the list. Checking every prefix of every word against the whole list is slow. Can the list be kept so that the building is a walk?
