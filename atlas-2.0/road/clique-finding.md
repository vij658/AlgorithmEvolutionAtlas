---
stop: clique-finding
title: Clique finding
class: CliqueFinding
builds_on: permutations
ideas: I-A0364
borrows:
status: draft
date: 2026-12-16
---

## The scene

A social club has 400 members, numbered 1 to 400, and its records list 4,000 pairs of members who are friends. For its spring dinner the club wants tables of three where all three people already know each other, so it needs every group of three in which each pair is a pair of friends. The organiser also wants, for each such group, how many friendships lead out of it to the rest of the club, so that the most closed group can be seated first.


## In hand

From stop 79 (permutations) the care to count each choice once: writing a group in one fixed order, smallest number first, so that its other orders are never counted again.


## First try

Go through every group of three members, a, b and c with a less than b less than c, and look up all three pairs in the table of friends. Keep the group when all three pairs are friends.


## The wall

There are 10,586,800 groups of three among 400 members, and the first try looks at every one of them to find 1,335 groups of friends. A club twice the size has about eight times as many groups to look at, though it may have only twice the friendships.


## The turn

A group of three friends is one friendship plus a member who is a friend of both ends. So take each friendship once, with a the smaller number and b the larger, run through a's friends, and for each friend c larger than b look up whether b and c are friends. Every group is found exactly once, from its two smallest members. That makes 84,071 lookups and the same 1,335 groups.


## The tool

```java
public class CliqueFinding {
    public static long work;                             // pairs looked up

    // Members 1 to n; each edge {a, b} is a pair of friends. A table of who is friends with whom.
    public static boolean[][] table(int n, int[][] edges) {
        boolean[][] f = new boolean[n + 1][n + 1];
        for (int[] e : edges) { f[e[0]][e[1]] = true; f[e[1]][e[0]] = true; }
        return f;
    }

    // Each member's friends, as a list of numbers.
    public static int[][] friendLists(int n, int[][] edges) {
        int[] count = new int[n + 1];
        for (int[] e : edges) { count[e[0]]++; count[e[1]]++; }
        int[][] lists = new int[n + 1][];
        for (int v = 1; v <= n; v++) lists[v] = new int[count[v]];
        int[] fill = new int[n + 1];
        for (int[] e : edges) { lists[e[0]][fill[e[0]]++] = e[1]; lists[e[1]][fill[e[1]]++] = e[0]; }
        return lists;
    }

    // The first try: every group of three members, a < b < c, checking all three pairs in the table.
    public static long trianglesByTryingAll(int n, int[][] edges) {
        boolean[][] f = table(n, edges);
        long found = 0;
        for (int a = 1; a <= n; a++)
            for (int b = a + 1; b <= n; b++)
                for (int c = b + 1; c <= n; c++) {
                    work++;
                    if (f[a][b] && f[b][c] && f[a][c]) found++;
                }
        return found;
    }

    // The turn: a group of three is a friendship a-b plus one more member who is a friend of both. So for each
    // friendship, with a < b, run through a's friends c greater than b and look up whether b and c are friends.
    // Each group a < b < c is found once, from its pair a-b.
    public static long triangles(int n, int[][] edges) {
        boolean[][] f = table(n, edges);
        int[][] lists = friendLists(n, edges);
        long found = 0;
        for (int[] e : edges) {
            int a = Math.min(e[0], e[1]), b = Math.max(e[0], e[1]);
            for (int c : lists[a]) {
                work++;
                if (c > b && f[b][c]) found++;
            }
        }
        return found;
    }

    // Minimum Degree of a Connected Trio: over all groups of three friends, the fewest friendships that lead
    // out of the group, or -1 if there is no such group.
    public static int minTrioDegree(int n, int[][] edges) {
        boolean[][] f = table(n, edges);
        int[][] lists = friendLists(n, edges);
        int best = Integer.MAX_VALUE;
        for (int[] e : edges) {
            int a = Math.min(e[0], e[1]), b = Math.max(e[0], e[1]);
            for (int c : lists[a]) {
                work++;
                if (c > b && f[b][c])
                    best = Math.min(best, lists[a].length + lists[b].length + lists[c].length - 6);
            }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1761: the first graph's trio [1, 2, 3] has degree 3; the second's best trios have degree 0.
        assert minTrioDegree(6, new int[][]{{1, 2}, {1, 3}, {3, 2}, {4, 1}, {5, 2}, {3, 6}}) == 3;
        assert minTrioDegree(7, new int[][]{{1, 3}, {4, 1}, {4, 3}, {2, 5}, {5, 6}, {6, 7}, {7, 5}, {2, 6}}) == 0;
        assert minTrioDegree(4, new int[][]{{1, 2}, {2, 3}, {3, 4}}) == -1;
        // A full group of 5 has 10 groups of three.
        int[][] k5 = new int[10][];
        for (int a = 1, i = 0; a <= 5; a++) for (int b = a + 1; b <= 5; b++) k5[i++] = new int[]{a, b};
        assert triangles(5, k5) == 10 && trianglesByTryingAll(5, k5) == 10;
        // The two ways agree on many small graphs.
        long seed = 5;
        for (int t = 0; t < 300; t++) {
            int n = 3 + t % 12;
            int[][] all = new int[n * (n - 1) / 2][];
            int m = 0;
            for (int a = 1; a <= n; a++)
                for (int b = a + 1; b <= n; b++) {
                    seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                    if ((seed >>> 62) < 2) all[m++] = new int[]{b, a};
                }
            int[][] edges = new int[m][];
            for (int i = 0; i < m; i++) edges[i] = all[i];
            assert triangles(n, edges) == trianglesByTryingAll(n, edges);
        }
        // The scene: 400 members and 4,000 friendships.
        int n = 400, m = 0;
        boolean[][] used = new boolean[n + 1][n + 1];
        int[][] edges = new int[4000][];
        seed = 400;
        while (m < 4000) {
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int a = 1 + (int) ((seed >>> 33) % n), b = 1 + (int) ((seed >>> 13) % n);
            if (a == b || used[a][b]) continue;
            used[a][b] = used[b][a] = true;
            edges[m++] = new int[]{a, b};
        }
        work = 0; long slow = trianglesByTryingAll(n, edges); long slowWork = work;
        work = 0; long fast = triangles(n, edges); long fastWork = work;
        assert slow == 1335 && fast == 1335 && slowWork == 10_586_800 && fastWork == 84_071;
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
| The table of friends | new | `CliqueFinding.table` |
| Each member's friends as a list | new | `CliqueFinding.friendLists` |
| First try: every group of three | new | `CliqueFinding.trianglesByTryingAll` |
| From each friendship, the friends of both ends | new | `CliqueFinding.triangles` |
| The trio with the fewest friendships leading out | new | `CliqueFinding.minTrioDegree` |


## What it costs

Each friendship runs through the friend list of one of its ends, so the work is the friendships times the typical number of friends, not the members cubed. The table takes members squared in space.


## Where it came from

Listing triangles by going through each edge and the neighbours of its ends is studied by Chiba and Nishizeki [label: documented] [src: Chiba and Nishizeki, Arboricity and subgraph listing algorithms, SIAM Journal on Computing 14(1), 1985].


## Unlocked

- LC 2077 Paths in Maze That Lead to Same Room · anchor
- LC 1761 Minimum Degree of a Connected Trio in a Graph · constraint


## The hook

A log filter takes patterns in which a dot stands for any one character and a star lets the mark before it repeat any number of times, none included. Each line must match the whole pattern. Trying every way that each star could stretch grows fast on long lines. Can a table over the beginnings of the line and of the pattern settle it?
