---
stop: bipartite-matching-kuhn
title: Bipartite matching (Kuhn)
class: BipartiteMatchingKuhn
builds_on: stack bipartite-check
ideas: I-A0349
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

Monday's shift has 30 drivers and 30 vans, and each driver holds licences for only two of the vans, because the vans differ in size and some carry refrigeration. The manager wants as many vans on the road as possible, each with exactly one licensed driver. The rota is drawn up at six in the morning from a list of who holds which licences, and every van left in the yard is a route that waits a day. Next month the depot doubles in size.


## In hand

From stop 188 (bipartite check) splitting a list of pairs into two teams with no pair inside a team. From stop 41 (stack) and the searches that follow, going deeper from one choice to the next and backing out when stuck.


## First try

Go down the list of drivers and let each take the first free van they hold a licence for. Or, to be sure of the most, try every way of giving each driver one of their vans or none.


## The wall

The first free van puts 25 vans out, but 28 is possible: an early driver takes a van that a later driver needed, and is never asked to move. Trying every way finds the most, but the first 14 drivers alone take 1,929,616 tries.


## The turn

When a new driver finds every licensed van taken, ask the driver of one of those vans whether they could move to another van of theirs, and if that van is taken too, ask its driver the same, and so on. If the chain of moves ends at a free van, everyone shifts along it and one more van goes out. Each van is asked about at most once per new driver, so the search cannot loop. The 30 drivers put 28 vans out in 124 looks.


## The tool

```java
import java.util.Arrays;

public class BipartiteMatchingKuhn {

    // First try: each driver in turn takes the first free van they can drive.
    public static int firstFree(int[][] licences, int vans) {
        boolean[] taken = new boolean[vans];
        int count = 0;
        for (int[] d : licences) {
            for (int v : d) {
                if (!taken[v]) { taken[v] = true; count++; break; }
            }
        }
        return count;
    }

    public static long tries = 0;

    // Exact but slow: every way to give each driver one of their vans, or none.
    public static int mostByTrying(int[][] licences, int vans) {
        tries = 0;
        return tryFrom(licences, 0, new boolean[vans]);
    }

    private static int tryFrom(int[][] lic, int d, boolean[] taken) {
        tries++;
        if (d == lic.length) return 0;
        int best = tryFrom(lic, d + 1, taken);
        for (int v : lic[d]) {
            if (taken[v]) continue;
            taken[v] = true;
            best = Math.max(best, 1 + tryFrom(lic, d + 1, taken));
            taken[v] = false;
        }
        return best;
    }

    public static long looks = 0;

    // The turn: a new driver tries each licensed van; a van already taken is freed if its driver
    // can move to another van, asked the same way. Each van is asked about once per new driver.
    public static int[] pairs(int[][] licences, int vans) {
        int[] driverOf = new int[vans];
        Arrays.fill(driverOf, -1);
        for (int d = 0; d < licences.length; d++) {
            freeUp(licences, d, driverOf, new boolean[vans]);
        }
        return driverOf;
    }

    private static boolean freeUp(int[][] lic, int d, int[] driverOf, boolean[] asked) {
        for (int v : lic[d]) {
            looks++;
            if (asked[v]) continue;
            asked[v] = true;
            if (driverOf[v] == -1 || freeUp(lic, driverOf[v], driverOf, asked)) {
                driverOf[v] = d;
                return true;
            }
        }
        return false;
    }

    public static int most(int[][] licences, int vans) {
        int count = 0;
        for (int d : pairs(licences, vans)) if (d != -1) count++;
        return count;
    }

    // Any graph that splits into two teams: split it first, then pair team 0 with team 1.
    public static int mostPairsInGraph(int[][] adj) {
        int[] side = BipartiteCheck.twoTeams(adj);
        if (side == null) return -1;
        int n = adj.length;
        int[][] lic = new int[n][];
        for (int v = 0; v < n; v++) lic[v] = side[v] == 0 ? adj[v] : new int[0];
        return most(lic, n);
    }

    // ---- the checks (not part of the tool)

    private static long seed = 37;

    private static int roll(int k) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) ((seed >>> 16) % k);
    }

    private static int[][] shift(int drivers, int vans, int each) {
        int[][] lic = new int[drivers][];
        for (int d = 0; d < drivers; d++) {
            boolean[] has = new boolean[vans];
            int k = 0;
            int[] list = new int[each];
            while (k < each) {
                int v = roll(vans);
                if (!has[v]) { has[v] = true; list[k++] = v; }
            }
            lic[d] = list;
        }
        return lic;
    }

    public static void selfCheck() {
        int[][] lic = {{0, 1}, {0}};
        assert firstFree(lic, 2) == 1;
        assert most(lic, 2) == 2;
        int[][] path = {{1}, {0, 2}, {1, 3}, {2}};
        assert mostPairsInGraph(path) == 2;
        int[][] triangle = {{1, 2}, {0, 2}, {0, 1}};
        assert mostPairsInGraph(triangle) == -1;

        for (int round = 0; round < 200; round++) {
            int d = 1 + round % 8, v = 1 + round % 7;
            int[][] l = shift(d, v, 1 + roll(Math.min(v, 3)));
            int fast = most(l, v);
            assert fast == mostByTrying(l, v);
            assert firstFree(l, v) <= fast;
            int[] driverOf = pairs(l, v);
            for (int van = 0; van < v; van++) {
                if (driverOf[van] == -1) continue;
                boolean ok = false;
                for (int x : l[driverOf[van]]) ok |= x == van;
                assert ok;
            }
        }
    }

    public static void main(String[] args) {
        selfCheck();
        seed = 2026;
        int[][] monday = shift(30, 30, 2);
        System.out.println("30 drivers, first free van: " + firstFree(monday, 30) + " vans out");
        looks = 0;
        System.out.println("30 drivers, freeing vans: " + most(monday, 30) + " vans out in " + looks + " looks");
        int[][] first14 = Arrays.copyOf(monday, 14);
        int slow = mostByTrying(first14, 30);
        System.out.println("14 drivers, every way: " + slow + " after " + String.format("%,d", tries) + " tries; freeing: " + most(first14, 30));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Split a graph into two teams | bipartite-check | `BipartiteCheck.twoTeams` |
| First try: the first free van | new | `BipartiteMatchingKuhn.firstFree` |
| Exact but slow: every way | new | `BipartiteMatchingKuhn.mostByTrying` |
| Free a van by moving its driver along | new | `BipartiteMatchingKuhn.pairs` |
| The most vans out | new | `BipartiteMatchingKuhn.most` |
| Pairs in any two team graph | new | `BipartiteMatchingKuhn.mostPairsInGraph` |


## What it costs

Each new driver may ask about every licence once, so about n times m looks for n drivers and m licences in all, and a mark per van for each search.


## Where it came from

Finding a largest matching by augmenting paths goes back to Kőnig and Egerváry, and Kuhn built the Hungarian method on it [label: documented] [src: H. W. Kuhn, The Hungarian method for the assignment problem, Naval Research Logistics Quarterly 2(1-2), 1955, 83-97].


## Unlocked

- LC 1820 Maximum Number of Accepted Invitations · anchor
- LC 2123 Minimum Operations to Remove Adjacent Ones in Matrix · structure


## The hook

The delivery routes branch out from the depot gate like a tree: at each junction a road splits in two, and every road ends at a customer's door. The dispatcher wants the nearest door, counted in junctions, for an urgent parcel. Searching every road to its end finds it, but most roads are long. Could the search stop at the first door it meets?
