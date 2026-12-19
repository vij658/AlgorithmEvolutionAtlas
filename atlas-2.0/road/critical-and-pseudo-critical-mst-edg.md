---
stop: critical-and-pseudo-critical-mst-edg
title: Critical and pseudo-critical MST edges
class: CriticalAndPseudoCriticalMstEdg
builds_on: kruskal-mst
ideas: I-A0332
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

A county plans to link its 60 villages with power lines. The surveyors list 400 possible lines between pairs of villages, each with a price from 1 to 12, and many prices are the same. Many different networks reach every village at the same lowest total, which is 79. The council wants each line sorted: needed by every cheapest network, usable by some but not all of them, or used by none. A line in the first group is one the county cannot do without.

## In hand

From stop 203 (Kruskal MST) the cheapest network, built by walking the lines from cheapest up and keeping each that joins two groups. From stop 123 (union-find with path compression) the groups themselves.

## First try

Build one cheapest network. Call its 59 lines needed and every other line unused. It is one walk over the lines, it gives a true cheapest network, and every line it keeps does sit in some cheapest network.

## The wall

Of those 59 lines, 11 are not needed at all: another cheapest network does without each of them. And 9 lines the first try calls unused can sit in a cheapest network too. Ties in price let many networks share the lowest total, and one network cannot show them all.

## The turn

Ask two questions of each line by building the network again. Leave the line out: if the total rises, or a village is cut off, every cheapest network needs it. Otherwise put the line in first and build the rest: if the total stays 79, some cheapest network uses it. The county takes 753 builds and finds 48 needed lines, 20 usable ones and 332 unused.

## The tool

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CriticalAndPseudoCriticalMstEdg {
    public static long rebuilds;                         // cheapest networks built

    // The places of the lines, cheapest first; ties keep their order in the list.
    public static int[] cheapestFirst(int[][] lines) {
        Integer[] order = new Integer[lines.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (p, q) -> Integer.compare(lines[p][2], lines[q][2]));
        int[] out = new int[order.length];
        for (int i = 0; i < order.length; i++) out[i] = order[i];
        return out;
    }

    // The cheapest network over n villages, walking the lines in the given order: line force (if not -1) is
    // put in first and line skip (if not -1) is left out. Long.MAX_VALUE when some village is left out.
    public static long cheapest(int n, int[][] lines, int[] order, int skip, int force) {
        rebuilds++;
        int[] parent = UnionFindWithPathCompression.newParents(n);
        long total = 0;
        int joined = 0;
        if (force >= 0) {
            UnionFindWithPathCompression.union(parent, lines[force][0], lines[force][1]);
            total += lines[force][2];
            joined++;
        }
        for (int i : order) {
            if (i == skip || joined == n - 1) continue;
            if (UnionFindWithPathCompression.union(parent, lines[i][0], lines[i][1])) { total += lines[i][2]; joined++; }
        }
        return joined == n - 1 ? total : Long.MAX_VALUE;
    }

    // The first try: build one cheapest network and call its lines needed, every other line unused.
    public static List<List<Integer>> byOneNetwork(int n, int[][] lines) {
        int[] parent = UnionFindWithPathCompression.newParents(n);
        List<Integer> kept = new ArrayList<>(), rest = new ArrayList<>();
        for (int i : cheapestFirst(lines))
            if (UnionFindWithPathCompression.union(parent, lines[i][0], lines[i][1])) kept.add(i);
        kept.sort(null);
        List<List<Integer>> out = new ArrayList<>();
        out.add(kept);
        out.add(rest);
        return out;
    }

    // The turn: a line is needed by every cheapest network when the network without it costs more (or leaves
    // a village out). Otherwise it can be used by some when the network forced to start with it costs the same.
    public static List<List<Integer>> findCriticalAndPseudoCriticalEdges(int n, int[][] lines) {
        int[] order = cheapestFirst(lines);
        long best = cheapest(n, lines, order, -1, -1);
        List<Integer> needed = new ArrayList<>(), some = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            if (cheapest(n, lines, order, i, -1) > best) needed.add(i);
            else if (cheapest(n, lines, order, -1, i) == best) some.add(i);
        }
        List<List<Integer>> out = new ArrayList<>();
        out.add(needed);
        out.add(some);
        return out;
    }

    // ---- the checks (not part of the tool)
    static long seed;

    static int next(int bound) {
        seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // Every network of n - 1 lines that joins every village, the cheapest kept: how many of them use each line.
    static List<List<Integer>> byEveryNetwork(int n, int[][] lines) {
        int m = lines.length;
        long best = Long.MAX_VALUE;
        int[] uses = new int[m];
        int count = 0;
        for (int mask = 0; mask < (1 << m); mask++) {
            if (Integer.bitCount(mask) != n - 1) continue;
            int[] parent = UnionFindWithPathCompression.newParents(n);
            long total = 0;
            boolean tree = true;
            for (int i = 0; i < m; i++)
                if ((mask >> i & 1) == 1) {
                    total += lines[i][2];
                    if (!UnionFindWithPathCompression.union(parent, lines[i][0], lines[i][1])) tree = false;
                }
            if (!tree || total > best) continue;
            if (total < best) { best = total; uses = new int[m]; count = 0; }
            count++;
            for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) uses[i]++;
        }
        List<List<Integer>> out = new ArrayList<>();
        out.add(new ArrayList<>());
        out.add(new ArrayList<>());
        for (int i = 0; i < m; i++) {
            if (uses[i] == count) out.get(0).add(i);
            else if (uses[i] > 0) out.get(1).add(i);
        }
        return out;
    }

    public static void selfCheck() {
        // LC 1489: [[0, 1], [2, 3, 4, 5]] and [[], [0, 1, 2, 3]].
        int[][] a = {{0, 1, 1}, {1, 2, 1}, {2, 3, 2}, {0, 3, 2}, {0, 4, 3}, {3, 4, 3}, {1, 4, 6}};
        int[][] b = {{0, 1, 1}, {1, 2, 1}, {2, 3, 1}, {0, 3, 1}};
        assert findCriticalAndPseudoCriticalEdges(5, a).toString().equals("[[0, 1], [2, 3, 4, 5]]");
        assert findCriticalAndPseudoCriticalEdges(4, b).toString().equals("[[], [0, 1, 2, 3]]");
        seed = 1489;
        int firstTryWrong = 0;
        for (int t = 0; t < 300; t++) {
            int n = 3 + t % 4, m = n - 1 + next(8);
            int[][] lines = new int[m][];
            for (int i = 0; i < m; i++) {
                int x = i < n - 1 ? i + 1 : next(n), y = i < n - 1 ? next(i + 1) : next(n);
                if (x == y) y = (x + 1) % n;
                lines[i] = new int[] {x, y, 1 + next(4)};
            }
            List<List<Integer>> truth = byEveryNetwork(n, lines);
            assert findCriticalAndPseudoCriticalEdges(n, lines).equals(truth);
            if (!byOneNetwork(n, lines).equals(truth)) firstTryWrong++;
        }
        assert firstTryWrong > 0;
        // The scene: 60 villages, 400 possible lines, prices 1 to 12.
        seed = 1489;
        int n = 60;
        int[][] lines = new int[400][];
        for (int i = 0; i < 400; i++) {
            int x = next(n), y = next(n);
            if (x == y) y = (x + 1) % n;
            lines[i] = new int[] {x, y, 1 + next(12)};
        }
        int[] order = cheapestFirst(lines);
        long best = cheapest(n, lines, order, -1, -1);
        assert best < Long.MAX_VALUE && best == KruskalMst.cheapestJoining(n, lines);
        List<List<Integer>> one = byOneNetwork(n, lines);
        rebuilds = 0;
        List<List<Integer>> sorted = findCriticalAndPseudoCriticalEdges(n, lines);
        int wronglyNeeded = 0;
        for (int i : one.get(0)) if (!sorted.get(0).contains(i)) wronglyNeeded++;
        assert best == 79 && sorted.get(0).size() == 48 && sorted.get(1).size() == 20;
        assert one.get(0).size() == 59 && wronglyNeeded == 11 && rebuilds == 753;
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
| Groups of villages joined so far | union-find-with-path-compression | `UnionFindWithPathCompression.union` |
| Lines cheapest first | new | `CriticalAndPseudoCriticalMstEdg.cheapestFirst` |
| Cheapest network, lines from cheapest up | kruskal-mst | `KruskalMst.cheapestJoining` |
| The same build with one line left out or put in first | new | `CriticalAndPseudoCriticalMstEdg.cheapest` |
| First try: one network's lines called needed | new | `CriticalAndPseudoCriticalMstEdg.byOneNetwork` |
| Each line sorted by two rebuilds | new | `CriticalAndPseudoCriticalMstEdg.findCriticalAndPseudoCriticalEdges` |

## What it costs

One sort of the E lines, then up to two builds per line, each walking the E lines with near-constant work per join, so about 2 times E times E steps.

## Where it came from

Testing each edge by rebuilding the minimum spanning tree without it and with it forced in is a standard way to classify edges as critical or pseudo-critical [label: folklore].

## Unlocked

- LC 1489 Find Critical and Pseudo-Critical Edges in Minimum Spanning Tree · anchor

## The hook

A company wants one service centre for its 50 customers, placed where the total straight-line distance to them all is least. No neat formula gives the spot, and the map has endless points to try. Can a guess be walked downhill, step by step, until it barely moves?
