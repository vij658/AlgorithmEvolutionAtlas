---
stop: union-by-rank
title: Union by rank
class: UnionByRank
builds_on: union-find-with-path-compression
ideas: I-A0322 I-A0338
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The volunteer office keeps its 100,000 volunteers in circles with union-find, and today 60,000 pairs have already been joined. Before tomorrow, the coordinator wants to try 1,000 plans. Each plan is 50 more pairs of volunteers who might be put together, and for each plan the coordinator asks how many circles there would be. Then the plan is set aside and the next one is tried on top of today's circles, not on top of the last plan. Nothing from a plan may stay behind.


## In hand

- **Union-find with path compression** (`UnionFindWithPathCompression`): `newParents` makes one circle per volunteer, `rootByWalking` walks up to a root without changing anything, `unionByWalking` joins with that walk, `union` and `find` join and shorten the path to the root on every find, and `circles` counts roots.


## First try

Copy today's parents for every plan. Join the plan's 50 pairs in the copy, count the roots, and throw the copy away; today's circles are never touched. The answers are right for all 1,000 plans, and no plan can leak into the next one.


## The wall

Each copy is 100,000 boxes to join 50 pairs: 100,000,000 boxes copied over the 1,000 plans. Taking a plan back instead would need to know every box it changed. With path compression one find can rewrite a whole path of parents, so a join leaves no short record. Without compression the trees can grow tall: joining 20,000 volunteers in a bad order took 199,970,001 steps of walking.


## The turn

Keep the trees short by the join itself, not by finds. Each root carries a rank, a bound on its tree's height. When two circles join, hang the root of lower rank under the other; only when the ranks are equal does the new root's rank go up by one. A tree of rank r holds at least 2 to the power r volunteers, so no path is longer than log2 n, and no find needs to rewrite anything. A join now changes one parent and perhaps one rank: write both on a stack, and take the latest joins back in reverse order.


## The tool

```java
public class UnionByRank {
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The tallest path from any volunteer up to a root.
    public static int height(int[] parent) {
        int tallest = 0;
        for (int i = 0; i < parent.length; i++) {
            int h = 0;
            for (int x = i; parent[x] != x; x = parent[x]) h++;
            tallest = Math.max(tallest, h);
        }
        return tallest;
    }

    // The bad order: each newcomer's circle takes in the big circle, whose root then hangs one level
    // lower. Every join asks for volunteer 0's root, at the bottom of the growing path.
    public static long badOrder(int n, boolean compress) {
        int[] parent = UnionFindWithPathCompression.newParents(n);
        long before = UnionFindWithPathCompression.steps;
        for (int i = 1; i < n; i++) {
            if (compress) UnionFindWithPathCompression.union(parent, i, 0);
            else UnionFindWithPathCompression.unionByWalking(parent, i, 0);
        }
        return UnionFindWithPathCompression.steps - before;
    }

    // The turn: each root keeps a rank, a bound on how tall its tree is. Hang the root of lower rank
    // under the other; only when both ranks are equal does the new root's rank go up by one. A tree of
    // rank r holds at least 2^r volunteers, so no path is longer than log2 n.
    public static int[] newRanks(int n) { return new int[n]; }

    public static boolean union(int[] parent, int[] rank, int a, int b) {
        int ra = UnionFindWithPathCompression.rootByWalking(parent, a);
        int rb = UnionFindWithPathCompression.rootByWalking(parent, b);
        if (ra == rb) return false;
        if (rank[ra] < rank[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        if (rank[ra] == rank[rb]) rank[ra]++;
        return true;
    }

    public static long badOrderByRank(int n, int[] parent, int[] rank) {
        long before = UnionFindWithPathCompression.steps;
        for (int i = 1; i < n; i++) union(parent, rank, i, 0);
        return UnionFindWithPathCompression.steps - before;
    }

    // Union-find with rollback: with no compression, a join changes one parent and perhaps one rank.
    // Write both on a stack, and the latest joins can be taken back in reverse order.
    public static int[] newHistory(int capacity) { return new int[2 * capacity + 1]; }

    public static boolean unionRecorded(int[] parent, int[] rank, int[] history, int a, int b) {
        int ra = UnionFindWithPathCompression.rootByWalking(parent, a);
        int rb = UnionFindWithPathCompression.rootByWalking(parent, b);
        if (ra == rb) return false;
        if (rank[ra] < rank[rb]) { int t = ra; ra = rb; rb = t; }
        boolean raised = rank[ra] == rank[rb];
        parent[rb] = ra;
        if (raised) rank[ra]++;
        int top = ++history[0];
        history[2 * top - 1] = rb;
        history[2 * top] = raised ? ra : -1;
        return true;
    }

    public static void undo(int[] parent, int[] rank, int[] history) {
        int top = history[0]--;
        int child = history[2 * top - 1], raised = history[2 * top];
        parent[child] = child;
        if (raised >= 0) rank[raised]--;
    }

    public static int joinsRecorded(int[] history) { return history[0]; }

    // What-if planning: try each plan's joins on top of today's circles, count the circles, then take the
    // plan back. The first try copies today's parents for every plan instead.
    public static long[] tryPlans(int[] parent, int[] rank, int[][][] plans, boolean byCopying) {
        long[] circles = new long[plans.length];
        int[] history = newHistory(64);
        long copied = 0;
        for (int p = 0; p < plans.length; p++) {
            if (byCopying) {
                int[] copy = parent.clone(), copyRank = rank.clone();
                copied += parent.length;
                for (int[] j : plans[p]) union(copy, copyRank, j[0], j[1]);
                circles[p] = UnionFindWithPathCompression.circles(copy);
            } else {
                long base = UnionFindWithPathCompression.circles(parent);
                int made = 0;
                for (int[] j : plans[p]) if (unionRecorded(parent, rank, history, j[0], j[1])) made++;
                circles[p] = base - made;
                while (joinsRecorded(history) > 0) undo(parent, rank, history);
            }
        }
        lastCopied = copied;
        return circles;
    }

    public static long lastCopied;

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] parent = UnionFindWithPathCompression.newParents(8), rank = newRanks(8);
        assert union(parent, rank, 0, 1) && union(parent, rank, 2, 3) && union(parent, rank, 0, 2);
        assert !union(parent, rank, 1, 3) && height(parent) == 2 && UnionFindWithPathCompression.circles(parent) == 5;
        badOrderByRank(1024, parent = UnionFindWithPathCompression.newParents(1024), rank = newRanks(1024));
        assert height(parent) == 1;
        seed = 5;
        for (int round = 0; round < 20; round++) {
            int n = 50;
            int[] p = UnionFindWithPathCompression.newParents(n), r = newRanks(n);
            int[] plain = UnionFindWithPathCompression.newParents(n);
            int[] history = newHistory(200);
            for (int k = 0; k < 30; k++) { int a = next(n), b = next(n); union(p, r, a, b); UnionFindWithPathCompression.union(plain, a, b); }
            int[] savedP = p.clone(), savedR = r.clone();
            for (int k = 0; k < 25; k++) unionRecorded(p, r, history, next(n), next(n));
            while (joinsRecorded(history) > 0) undo(p, r, history);
            assert java.util.Arrays.equals(p, savedP) && java.util.Arrays.equals(r, savedR);
            for (int a = 0; a < n; a++) for (int b = 0; b < n; b++)
                assert (UnionFindWithPathCompression.rootByWalking(p, a) == UnionFindWithPathCompression.rootByWalking(p, b))
                    == (UnionFindWithPathCompression.find(plain, a) == UnionFindWithPathCompression.find(plain, b));
            for (int i = 0; i < n; i++) assert (1 << r[UnionFindWithPathCompression.rootByWalking(p, i)]) <= n;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int n = 20_000;
        long walking = badOrder(n, false), compressing = badOrder(n, true);
        int[] parent = UnionFindWithPathCompression.newParents(n), rank = newRanks(n);
        long ranked = badOrderByRank(n, parent, rank);
        System.out.println(n + " volunteers in the bad order: " + walking + " steps walking, " + compressing
            + " with path compression, " + ranked + " by rank (tallest path " + height(parent) + ")");
        int big = 1_000_000;
        int[] bp = UnionFindWithPathCompression.newParents(big), br = newRanks(big);
        seed = 2061;
        long before = UnionFindWithPathCompression.steps;
        for (int k = 0; k < 2_000_000; k++) union(bp, br, next(big), next(big));
        System.out.println(big + " volunteers, 2000000 random joins by rank: " + (UnionFindWithPathCompression.steps - before)
            + " steps, tallest path " + height(bp) + ", " + UnionFindWithPathCompression.circles(bp) + " circles");
        int m = 100_000;
        int[] today = UnionFindWithPathCompression.newParents(m), todayRank = newRanks(m);
        for (int k = 0; k < 60_000; k++) union(today, todayRank, next(m), next(m));
        int[][][] plans = new int[1000][50][];
        for (int[][] plan : plans) for (int k = 0; k < 50; k++) plan[k] = new int[] {next(m), next(m)};
        long[] copied = tryPlans(today, todayRank, plans, true);
        long copies = lastCopied;
        before = UnionFindWithPathCompression.steps;
        long[] undone = tryPlans(today, todayRank, plans, false);
        System.out.println("1000 plans of 50 joins on " + m + " volunteers: same circles " + java.util.Arrays.equals(copied, undone)
            + "; copying " + copies + " boxes, taking back " + (UnionFindWithPathCompression.steps - before) + " steps");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| One circle per volunteer | union-find-with-path-compression | `UnionFindWithPathCompression.newParents` |
| Walk up to a root, changing nothing | union-find-with-path-compression | `UnionFindWithPathCompression.rootByWalking` |
| Join with the plain walk | union-find-with-path-compression | `UnionFindWithPathCompression.unionByWalking` |
| Join, shortening paths | union-find-with-path-compression | `UnionFindWithPathCompression.union` |
| Find, shortening paths | union-find-with-path-compression | `UnionFindWithPathCompression.find` |
| Count the circles | union-find-with-path-compression | `UnionFindWithPathCompression.circles` |
| The tallest path to a root | new | `UnionByRank.height` |
| The bad order of joins | new | `UnionByRank.badOrder` |
| Fresh ranks | new | `UnionByRank.newRanks` |
| Join by rank | new | `UnionByRank.union` |
| The bad order, joined by rank | new | `UnionByRank.badOrderByRank` |
| A stack of joins | new | `UnionByRank.newHistory` |
| Join and write it down | new | `UnionByRank.unionRecorded` |
| Take back the latest join | new | `UnionByRank.undo` |
| How many joins are on the stack | new | `UnionByRank.joinsRecorded` |
| Try plans, by copying or by taking back | new | `UnionByRank.tryPlans` |


## What it costs

Taking plans back gave the same circle counts for all 1,000 plans in 134,917 steps up the trees, plus one undo per join made, against 100,000,000 boxes copied. In the bad order, 20,000 volunteers cost 199,970,001 steps by plain walking, 59,992 with path compression and 19,998 by rank. Two million random joins over a million volunteers by rank took 6,030,807 steps, and the tallest path was 8, well under log2 of a million. The price is one more number per volunteer, and a find that costs log n at worst instead of nearly nothing on average.


## Where it came from

Hanging the smaller tree under the larger goes back to the first tree form of union-find [label: documented] [src: B. A. Galler and M. J. Fischer, An improved equivalence algorithm, Communications of the ACM 7(5), 1964]. Union by rank, and its bound together with path compression, were set out by Tarjan and van Leeuwen [label: documented] [src: R. E. Tarjan and J. van Leeuwen, Worst-case analysis of set union algorithms, Journal of the ACM 31(2), 1984].

Union-find without compression that keeps a stack of joins so they can be undone is common in contest practice, for example to answer questions over time offline, with no first author on record [label: folklore].


## Unlocked

- LC 1724 Checking Existence of Edge Length Limited Paths II · anchor


## The hook

The volunteers camp on a field for the summer fair, 100,000 tents, each at a point. The safety officer wants the two tents closest together, because they may be too close. Comparing every pair is about five billion distances. Sorting the tents by their east-west place puts near tents near each other in the row, but not always. Can splitting the field in halves find the closest pair without measuring every pair?
