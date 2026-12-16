---
stop: all-paths-source-to-target
title: All paths source to target
class: AllPathsSourceToTarget
builds_on: stack
ideas: I-A0272
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

A hiking map shows 26 junctions joined by one-way trails, and every trail climbs to a higher-numbered junction, so no walk can ever loop back. Junction 0 is the trailhead and junction 25 is the summit. Some junctions are dead ends with no trail out. The guide wants a printed list of every route from the trailhead to the summit, junction by junction, so that each group of hikers that comes back next season can pick a route they have not walked before.

## In hand

From stop 41 (stack) a row used as a stack, where the newest item sits on top and comes off first, with push, pop and size, and the habit of undoing the last step by popping it.

## First try

Every trail climbs, so a route is the trailhead, some junctions in between in rising order, then the summit. Try every choice of in-between junctions and keep the choices where each junction has a trail to the next.

## The wall

There are 24 junctions in between, so there are 16,777,216 choices to try, and only 27 of them are routes. Each extra junction on the map doubles the choices, while most of them fail at the very first missing trail.

## The turn

Walk the map instead, keeping the route so far on a stack. From a junction, push each trail's end in turn, walk on from there, and pop it to come back and try the next trail. A dead end simply pops. Only when the top of the stack is the summit is the stack copied out as a route. The whole walk takes 1,167 steps, counting each push and each stop copied out, and lists the same 27 routes.

## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class AllPathsSourceToTarget {
    public static long work;                             // stops copied or pushed, so we can count the work

    // The trail map: n junctions, each trail leading only to higher-numbered junctions. Most junctions
    // have two or three trails out, but every fifth one is a dead end with none.
    public static int[][] trails(int n, long seed) {
        int[][] g = new int[n][];
        long x = seed;
        for (int v = 0; v < n; v++) {
            int want = v == n - 1 || v % 5 == 4 ? 0 : 2 + (v % 2);
            int[] to = new int[want];
            int outs = 0, next = v;
            for (int k = 0; k < want; k++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                next += 1 + (int) ((x >>> 33) % 2);       // each trail lands a step or two past the last
                if (next <= n - 1) to[outs++] = next;
            }
            g[v] = new int[outs];
            for (int k = 0; k < outs; k++) g[v][k] = to[k];
        }
        return g;
    }

    // The first try: every trail climbs to a higher number, so every route is the first junction, some
    // junctions in between in increasing order, and the last. Try every choice of in-between junctions and
    // keep the choices where each junction has a trail to the next.
    public static List<List<Integer>> pathsBySubsets(int[][] g) {
        int n = g.length;
        boolean[][] trail = new boolean[n][n];
        for (int v = 0; v < n; v++) for (int w : g[v]) trail[v][w] = true;
        List<List<Integer>> out = new ArrayList<>();
        for (long chosen = 0; chosen < (1L << (n - 2)); chosen++) {
            work++;
            List<Integer> route = new ArrayList<>();
            route.add(0);
            boolean ok = true;
            for (int v = 1; v <= n - 2 && ok; v++)
                if ((chosen >> (v - 1) & 1) == 1) { ok = trail[route.get(route.size() - 1)][v]; route.add(v); }
            if (ok && trail[route.get(route.size() - 1)][n - 1]) { route.add(n - 1); out.add(route); }
        }
        return out;
    }

    // The turn: keep one path on a stack. Step forward by pushing the junction, step back by popping it, and
    // copy the stack out only when it reaches the last junction.
    public static List<List<Integer>> paths(int[][] g) {
        List<List<Integer>> out = new ArrayList<>();
        int[] path = StopStack.newStack(g.length);
        StopStack.push(path, 0);
        walk(g, 0, path, out);
        return out;
    }

    private static void walk(int[][] g, int v, int[] path, List<List<Integer>> out) {
        if (v == g.length - 1) {
            List<Integer> copy = new ArrayList<>();
            for (int i = 1; i <= StopStack.size(path); i++) copy.add(path[i]);
            work += copy.size();
            out.add(copy);
            return;
        }
        for (int w : g[v]) {
            work++;
            StopStack.push(path, w);
            walk(g, w, path, out);
            StopStack.pop(path);
        }
    }

    // ---- the checks (not part of the tool)
    private static boolean sameRoutes(List<List<Integer>> a, List<List<Integer>> b) {
        if (a.size() != b.size()) return false;
        for (List<Integer> r : a) if (!b.contains(r)) return false;
        return true;
    }

    public static void selfCheck() {
        // LC 797: [[1,2],[3],[3],[]] gives [[0,1,3],[0,2,3]].
        assert paths(new int[][] {{1, 2}, {3}, {3}, {}}).toString().equals("[[0, 1, 3], [0, 2, 3]]");
        int[][] e = {{4, 3, 1}, {3, 2, 4}, {3}, {4}, {}};
        List<List<Integer>> r = paths(e);
        assert r.size() == 5 && r.get(0).toString().equals("[0, 4]") && r.get(3).toString().equals("[0, 1, 2, 3, 4]");
        assert sameRoutes(pathsBySubsets(e), paths(e));
        for (long seed = 1; seed <= 20; seed++) {
            int[][] g = trails(14, seed);
            assert sameRoutes(paths(g), pathsBySubsets(g));
        }
        int[][] map = trails(26, 2026L);
        work = 0; List<List<Integer>> slow = pathsBySubsets(map); long copied = work;
        work = 0; List<List<Integer>> fast = paths(map); long pushed = work;
        assert sameRoutes(slow, fast);
        assert fast.size() == 27 && copied == 16_777_216 && pushed == 1_167;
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
| A stack: push, pop and size | stack | `StopStack.push` |
| Take the last step back | stack | `StopStack.pop` |
| The hiking map | new | `AllPathsSourceToTarget.trails` |
| First try: every choice of junctions in between | new | `AllPathsSourceToTarget.pathsBySubsets` |
| Walk with one stack, copy at the summit | new | `AllPathsSourceToTarget.paths` |

## What it costs

The walk pushes once for each trail on each route prefix and copies each finished route once, so the work grows with the routes listed and their lengths. A map with many routes can still have very many of them to print.

## Where it came from

Listing every path in a graph without cycles by depth-first search with one shared path that grows and shrinks is standard backtracking [label: folklore].

## Unlocked

- LC 797 All Paths From Source to Target · anchor
- LC 1059 All Paths from Source Lead to Destination · constraint

## The hook

A word puzzle book prints 2,000 letter patterns, such as abb, and for each one the number of words in a list of 5,000 that fit it. A word fits if its letters can be renamed one for one to spell the pattern, so mee fits abb but ccc does not. Can the counts come without holding every pattern against every word?
