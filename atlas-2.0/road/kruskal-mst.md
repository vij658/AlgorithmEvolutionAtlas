---
stop: kruskal-mst
title: Kruskal MST
class: KruskalMst
builds_on: union-find-with-path-compression sort-the-row binary-heap
ideas: I-A0323 I-A0324 I-A0331
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The ticket office is opening branches in 300 towns and wants phone lines so that every branch can reach every other, directly or through other branches. The phone company will lay a line between any two towns, priced by the walk along the streets from one to the other: so far east or west, plus so far north or south. That is 44,850 possible lines. Any set that joins everyone works, and more lines than needed only cost more. The office wants the set with the smallest total price. The state office asks the same for 2,000 towns and almost two million possible lines.


## In hand

- **Union-find with path compression** (`UnionFindWithPathCompression`): `newParents`, `union` and `circles` keep track of which towns are already joined, and `union` says false when two towns are joined already.
- **Sort the row** (`SortTheRow`): `sortedCounting` sorts with a comparator that counts its calls, and `placesByValueDescending` sorts the places of a row by their values, largest first.
- **Binary heap** (`BinaryHeap`): `newHeap`, `add`, `takeTop` and `size` give the smallest item first, counting comparisons in `steps`.


## First try

Start with every line laid, which certainly joins everyone. Then go from the dearest line down. Take each one out, and ask union-find whether the lines still kept join every town; if they do not, put it back. A line survives only if it is the one thing holding two parts together, so what is left joins everyone with no line to spare.


## The wall

Every test rebuilds the circles from all the lines still kept, and there is a test for every line. For 80 towns and 3,160 lines that took 9,816,435 union-find steps. The work grows with the square of the number of lines, and the number of lines grows with the square of the towns: 300 towns would need about two billion steps, and 2,000 towns far too many to wait for.


## The turn

Go the other way. Sort the lines from the cheapest up and start with nothing laid. Take each line in turn and ask union-find one question: are its two towns already joined? If not, lay it and join their circles; if so, skip it, because it would only close a loop. Stop when 299 lines are laid. The cheapest line out of any group of towns is always safe to take, so no choice ever has to be undone. A heap can stand in for the sort and hand out lines only until the network is done.


## The tool

```java
public class KruskalMst {
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // Towns on a map, each {x, y}, with x and y below span.
    public static int[][] towns(int n, int span, long start) {
        seed = start;
        int[][] t = new int[n][];
        for (int i = 0; i < n; i++) t[i] = new int[] {next(span), next(span)};
        return t;
    }

    // Every possible line between two towns, {a, b, price}; the price is the walk along the streets
    // (how far east or west, plus how far north or south).
    public static int[][] lines(int[][] towns) {
        int n = towns.length, k = 0;
        int[][] all = new int[n * (n - 1) / 2][];
        for (int a = 0; a < n; a++)
            for (int b = a + 1; b < n; b++)
                all[k++] = new int[] {a, b, Math.abs(towns[a][0] - towns[b][0]) + Math.abs(towns[a][1] - towns[b][1])};
        return all;
    }

    // Do the kept lines join every town to every other?
    public static boolean allJoined(int n, int[][] lines, boolean[] kept) {
        int[] parent = UnionFindWithPathCompression.newParents(n);
        for (int i = 0; i < lines.length; i++)
            if (kept[i]) UnionFindWithPathCompression.union(parent, lines[i][0], lines[i][1]);
        return UnionFindWithPathCompression.circles(parent) == 1;
    }

    // The first try: start with every line, and from the dearest down take out each line whose loss
    // still leaves every town joined. Each test rebuilds the circles from all the lines still kept.
    public static long byTakingOut(int n, int[][] lines) {
        int[] price = new int[lines.length];
        for (int i = 0; i < lines.length; i++) price[i] = lines[i][2];
        boolean[] kept = new boolean[lines.length];
        java.util.Arrays.fill(kept, true);
        for (int i : SortTheRow.placesByValueDescending(price)) {
            kept[i] = false;
            if (!allJoined(n, lines, kept)) kept[i] = true;
        }
        long total = 0;
        for (int i = 0; i < lines.length; i++) if (kept[i]) total += lines[i][2];
        return total;
    }

    // A line's price and its place packed in one int, so the cheapest sorts first: prices below 1024
    // and up to 2,097,152 lines.
    static int key(int[][] lines, int i) { return (lines[i][2] << 21) | i; }

    // The turn: go from the cheapest line up and keep each one that joins two circles not yet joined.
    public static long cheapestJoining(int n, int[][] lines) {
        int[] keys = new int[lines.length];
        for (int i = 0; i < lines.length; i++) keys[i] = key(lines, i);
        int[] parent = UnionFindWithPathCompression.newParents(n);
        long total = 0;
        int joined = 0;
        for (Integer k : SortTheRow.sortedCounting(keys)) {
            int[] l = lines[k & ((1 << 21) - 1)];
            if (UnionFindWithPathCompression.union(parent, l[0], l[1])) { total += l[2]; if (++joined == n - 1) break; }
        }
        return total;
    }

    // The same walk with the lines in a heap, taken out cheapest first only until every town is joined.
    public static long cheapestByHeap(int n, int[][] lines) {
        int[] h = BinaryHeap.newHeap(lines.length);
        for (int i = 0; i < lines.length; i++) BinaryHeap.add(h, key(lines, i));
        int[] parent = UnionFindWithPathCompression.newParents(n);
        long total = 0;
        int joined = 0;
        while (joined < n - 1 && BinaryHeap.size(h) > 0) {
            int[] l = lines[BinaryHeap.takeTop(h) & ((1 << 21) - 1)];
            if (UnionFindWithPathCompression.union(parent, l[0], l[1])) { total += l[2]; joined++; }
        }
        return total;
    }

    // Join cheapest first only until at most k circles are left; the dearest line kept is the answer
    // (0 when no line is needed).
    public static int dearestLineForGroups(int n, int[][] lines, int k) {
        Integer[] order = new Integer[lines.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        java.util.Arrays.sort(order, (p, q) -> Integer.compare(lines[p][2], lines[q][2]));
        int[] parent = UnionFindWithPathCompression.newParents(n);
        int circles = n, dearest = 0;
        for (int i : order) {
            if (circles <= k) break;
            if (UnionFindWithPathCompression.union(parent, lines[i][0], lines[i][1])) { circles--; dearest = lines[i][2]; }
        }
        return dearest;
    }

    // Min Cost to Connect All Points: points {x, y}, cost of a link is the street walk between them.
    public static long minCostConnectPoints(int[][] points) {
        return cheapestJoining(points.length, lines(points));
    }

    // ---- the checks (not part of the tool)
    static long bestByTryingEverySet(int n, int[][] lines) {
        long best = Long.MAX_VALUE;
        for (int mask = 0; mask < 1 << lines.length; mask++) {
            boolean[] kept = new boolean[lines.length];
            long total = 0;
            for (int i = 0; i < lines.length; i++) if ((mask >> i & 1) == 1) { kept[i] = true; total += lines[i][2]; }
            if (total < best && allJoined(n, lines, kept)) best = total;
        }
        return best;
    }

    public static void selfCheck() {
        assert minCostConnectPoints(new int[][] {{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}}) == 20;
        assert minCostConnectPoints(new int[][] {{3, 12}, {-2, 5}, {-4, 1}}) == 18;
        for (long s = 1; s <= 30; s++) {
            int[][] l = lines(towns(5 + (int) (s % 2), 40, s));
            int n = 5 + (int) (s % 2);
            long want = bestByTryingEverySet(n, l);
            assert cheapestJoining(n, l) == want && cheapestByHeap(n, l) == want && byTakingOut(n, l) == want;
        }
        int[][] two = {{0, 1, 4}, {1, 2, 9}, {2, 3, 1}, {3, 0, 7}};
        assert dearestLineForGroups(4, two, 1) == 7 && dearestLineForGroups(4, two, 2) == 4;
        assert dearestLineForGroups(4, two, 3) == 1 && dearestLineForGroups(4, two, 4) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] few = towns(80, 500, 2031);
        int[][] fewLines = lines(few);
        UnionFindWithPathCompression.steps = 0;
        long slow = byTakingOut(80, fewLines);
        long slowSteps = UnionFindWithPathCompression.steps;
        UnionFindWithPathCompression.steps = 0;
        SortTheRow.compares = 0;
        long fast = cheapestJoining(80, fewLines);
        System.out.println("80 towns, " + fewLines.length + " lines: taking out " + slow + " after " + slowSteps
            + " union-find steps; cheapest first " + fast + " after " + SortTheRow.compares + " compares and "
            + UnionFindWithPathCompression.steps + " union-find steps");
        int[][] many = towns(300, 500, 2032);
        int[][] manyLines = lines(many);
        SortTheRow.compares = 0;
        long a = cheapestJoining(300, manyLines);
        long sortCompares = SortTheRow.compares;
        BinaryHeap.steps = 0;
        long b = cheapestByHeap(300, manyLines);
        System.out.println("300 towns, " + manyLines.length + " lines: cheapest network " + a + " (sorted, "
            + sortCompares + " compares) and " + b + " (heap, " + BinaryHeap.steps + " compares)");
        System.out.println("300 towns in 5 groups: dearest line " + dearestLineForGroups(300, manyLines, 5)
            + "; in 1 group: " + dearestLineForGroups(300, manyLines, 1));
        int[][] state = towns(2000, 500, 2033);
        int[][] stateLines = lines(state);
        SortTheRow.compares = 0;
        UnionFindWithPathCompression.steps = 0;
        long c = cheapestJoining(2000, stateLines);
        System.out.println("2000 towns, " + stateLines.length + " lines: cheapest network " + c + " after "
            + SortTheRow.compares + " compares and " + UnionFindWithPathCompression.steps + " union-find steps");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Fresh circles, one per town | union-find-with-path-compression | `UnionFindWithPathCompression.newParents` |
| Join two circles, or say they are one | union-find-with-path-compression | `UnionFindWithPathCompression.union` |
| Count the circles | union-find-with-path-compression | `UnionFindWithPathCompression.circles` |
| Sort and count the compares | sort-the-row | `SortTheRow.sortedCounting` |
| Places by value, largest first | sort-the-row | `SortTheRow.placesByValueDescending` |
| A heap of lines | binary-heap | `BinaryHeap.newHeap` |
| Put a line in the heap | binary-heap | `BinaryHeap.add` |
| Take the cheapest line out | binary-heap | `BinaryHeap.takeTop` |
| How many lines are left | binary-heap | `BinaryHeap.size` |
| Towns on the map | new | `KruskalMst.towns` |
| Every possible line with its price | new | `KruskalMst.lines` |
| Do the kept lines join everyone | new | `KruskalMst.allJoined` |
| First try: take out the dearest lines | new | `KruskalMst.byTakingOut` |
| Cheapest first, skipping loops | new | `KruskalMst.cheapestJoining` |
| Cheapest first from a heap | new | `KruskalMst.cheapestByHeap` |
| The dearest line for k groups | new | `KruskalMst.dearestLineForGroups` |
| Min Cost to Connect All Points | new | `KruskalMst.minCostConnectPoints` |


## What it costs

For 80 towns both ways found a network costing 3,654, but cheapest first needed 32,740 compares to sort and 953 union-find steps, against 9,816,435 steps for taking lines out. For 300 towns the network costs 7,168: 575,985 compares with the sort, 133,842 with the heap. The 2,000 towns cost 18,185 after 26,675,257 compares and 36,158 union-find steps. The sort is most of the work, about m log m for m lines; union-find adds almost nothing.


## Where it came from

Joseph Kruskal published the method of taking the shortest edge that closes no loop in 1956, in a short note that also gives the version that removes the longest edges that leave the graph connected [label: documented] [src: Joseph Kruskal, On the shortest spanning subtree of a graph and the traveling salesman problem, Proceedings of the American Mathematical Society, 1956].

Otakar Borůvka had already solved the cheapest network problem in 1926 for an electricity grid in Moravia, with a method that joins every group to its cheapest neighbour at once [label: documented] [src: Otakar Borůvka, O jistém problému minimálním, Práce Moravské přírodovědecké společnosti, 1926].

Pairing the method with union-find, so the loop test is nearly free, became the usual way to run it once union-find was known [label: folklore].


## Unlocked

- LC 1584 Min Cost to Connect All Points · anchor
- LC 1135 Connecting Cities With Minimum Cost · anchor
- LC 1168 Optimize Water Distribution in a Village · structure
- LC 3613 Minimize Maximum Component Cost · constraint
- LC 3600 Maximize Spanning Tree Stability with Upgrades · combo


## The hook

With the lines laid, the phone company books its repair crews by the day. The calendar is a sorted list of booked periods that never overlap, and a new job arrives with its own first and last day. It may sit in a gap, touch one booking or swallow several. How does the new job go into the list so it stays sorted and separate, without sorting everything again?
