---
stop: subtree-sums-with-rerooting
title: Subtree sums with rerooting
class: SubtreeSumsWithRerooting
builds_on: postorder-traversal preorder-traversal
ideas: I-A0231 I-A0232
borrows: Arrays, Set, HashSet
status: draft
date: 2026-12-15
---

## The scene

Next year the lost-property tent becomes a desk at one of the stalls. Its 2,000 stalls are joined by 1,999 footpaths that form a tree: from any stall to any other there is exactly one way to walk. The desk should go at the stall where the total walk is shortest, adding up the paths from every stall to the desk. The regional office wants the same answer for its 200,000 stalls, and its planners ask some cousins of the question too: which way should one-way paths point, and how long does news take to spread from each stall?


## In hand

- **Postorder traversal** (`PostorderTraversal`): handle everything below a node, then the node, so a total grows from the leaves up; `childrenOf` gives each node its children.
- **Preorder traversal** (`PreorderTraversal`): write a node first, then everything below it; `directory` lists the nodes in that order, so every node comes before all the nodes under it.
- Through them, **recursion** (`Recursion`) and the **direct address table** (`DirectAddressTable`).


## First try

Put the desk at each stall in turn and walk the whole tree out from it, step by step, adding up how far each stall is. A walk reaches every stall once, so each candidate costs one pass over the tree. For the fair this finds the best desk at stall 2, where the paths from all stalls add up to 11,983 steps.


## The wall

It is one whole walk per stall: 2,000 stalls took 4,000,000 steps, and the region's 200,000 stalls would take 40,000,000,000. Yet two neighbouring stalls give almost the same answer. Moving the desk one path along changes the distance of every stall by exactly one, closer or further, and the walk recomputes all of it from nothing.


## The turn

Hold the tree up by the gate and make two passes. Going up, from the leaves, each stall counts the stalls below it and adds up their distances to it, so the gate learns its own total. Going down, from the gate, move the desk across each path to a child: the stalls below the child, size of them, all come one step closer, and the other n minus size go one step further. So the child's total is its parent's, minus size, plus n minus size.


## The tool

```java
public class SubtreeSumsWithRerooting {
    public static long steps;                          // stalls or paths looked at, to count the work
    static long seed;

    static int next(int bound) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) (seed % bound);
    }

    // The footpaths: stall i (i > 0) is joined to stall up[i], one of the stalls before it. Stall 0 is the gate.
    public static int[] paths(int n, long s) {
        seed = s;
        int[] up = new int[n];
        up[0] = -1;
        for (int i = 1; i < n; i++) up[i] = next(i);
        return up;
    }

    // From a list of paths, the stall each one hangs from when the tree is held up by stall 0.
    public static int[] hangFromZero(int n, int[][] edges) {
        int[] deg = new int[n];
        for (int[] e : edges) { deg[e[0]]++; deg[e[1]]++; }
        int[][] near = new int[n][];
        for (int i = 0; i < n; i++) near[i] = new int[deg[i]];
        int[] fill = new int[n];
        for (int[] e : edges) { near[e[0]][fill[e[0]]++] = e[1]; near[e[1]][fill[e[1]]++] = e[0]; }
        int[] up = new int[n];
        java.util.Arrays.fill(up, -2);
        up[0] = -1;
        int[] queue = new int[n];
        int filled = 1;
        for (int i = 0; i < filled; i++) {
            for (int k : near[queue[i]]) if (up[k] == -2) { up[k] = queue[i]; queue[filled++] = k; }
        }
        return up;
    }

    // The stalls from the gate down: every stall before all the stalls below it.
    public static int[] fromTheTop(int[] up) {
        int[] order = new int[up.length];
        PreorderTraversal.directory(PostorderTraversal.childrenOf(up), 0, order, new int[1]);
        return order;
    }

    // First try: for each stall in turn, walk the whole tree from it and add up the distances.
    public static long[] distancesByWalking(int[] up) {
        int n = up.length;
        int[][] kids = PostorderTraversal.childrenOf(up);
        long[] total = new long[n];
        int[] queue = new int[n], dist = new int[n];
        boolean[] seen = new boolean[n];
        for (int s = 0; s < n; s++) {
            java.util.Arrays.fill(seen, false);
            queue[0] = s;
            seen[s] = true;
            dist[s] = 0;
            int filled = 1;
            for (int i = 0; i < filled; i++) {
                int v = queue[i];
                steps++;
                total[s] += dist[v];
                if (v != 0 && !seen[up[v]]) { seen[up[v]] = true; dist[up[v]] = dist[v] + 1; queue[filled++] = up[v]; }
                for (int k : kids[v]) if (!seen[k]) { seen[k] = true; dist[k] = dist[v] + 1; queue[filled++] = k; }
            }
        }
        return total;
    }

    // The turn. Up the tree: each stall's count of stalls below it, and the gate's total distance.
    // Down the tree: moving the desk from a stall to its child brings size[child] stalls one step closer
    // and the other n - size[child] one step further away.
    public static long[] distances(int[] up) {
        int n = up.length;
        int[] order = fromTheTop(up);
        long[] size = new long[n], below = new long[n];
        for (int i = n - 1; i >= 0; i--) {
            int v = order[i];
            steps++;
            size[v]++;
            if (v != 0) { size[up[v]] += size[v]; below[up[v]] += below[v] + size[v]; }
        }
        long[] total = new long[n];
        total[0] = below[0];
        for (int i = 1; i < n; i++) {
            int v = order[i];
            steps++;
            total[v] = total[up[v]] - size[v] + (n - size[v]);
        }
        return total;
    }

    // Sum of Distances in Tree.
    public static int[] sumOfDistances(int n, int[][] edges) {
        long[] t = distances(hangFromZero(n, edges));
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = (int) t[i];
        return out;
    }

    // Minimum Edge Reversals So Every Node Is Reachable: count the paths pointing toward the gate,
    // then moving the start across a path changes the count by one, one way or the other.
    public static int[] edgeReversals(int n, int[][] edges) {
        int[] up = hangFromZero(n, edges);
        boolean[] pointsDown = new boolean[n];               // the path from up[v] to v points away from the gate
        for (int[] e : edges) {
            if (up[e[1]] == e[0]) pointsDown[e[1]] = true;
        }
        int[] order = fromTheTop(up);
        int[] ans = new int[n];
        for (int v = 1; v < n; v++) if (!pointsDown[v]) ans[0]++;
        for (int i = 1; i < n; i++) {
            int v = order[i];
            ans[v] = ans[up[v]] + (pointsDown[v] ? 1 : -1);
        }
        return ans;
    }

    // Count Number of Possible Root Nodes: guesses that hold with the gate as root,
    // then each move of the root across a path can only change the two guesses about that path.
    public static int possibleRoots(int[][] edges, int[][] guesses, int k) {
        int n = edges.length + 1;
        int[] up = hangFromZero(n, edges);
        java.util.Set<Long> said = new java.util.HashSet<>();
        for (int[] g : guesses) said.add((long) g[0] * n + g[1]);
        int[] order = fromTheTop(up);
        int[] right = new int[n];
        for (int v = 1; v < n; v++) if (said.contains((long) up[v] * n + v)) right[0]++;
        int count = right[0] >= k ? 1 : 0;
        for (int i = 1; i < n; i++) {
            int v = order[i], p = up[v];
            right[v] = right[p] - (said.contains((long) p * n + v) ? 1 : 0) + (said.contains((long) v * n + p) ? 1 : 0);
            if (right[v] >= k) count++;
        }
        return count;
    }

    // The longest walk from every stall, where stepping onto stall u costs cost[u]:
    // up the tree keep the best two walks downward, then hand each child the best walk that avoids it.
    public static long[] farthestFromEvery(int[] up, long[] cost) {
        int n = up.length;
        int[] order = fromTheTop(up);
        long[] best = new long[n], second = new long[n], fromAbove = new long[n];
        int[] bestChild = new int[n];
        java.util.Arrays.fill(bestChild, -1);
        for (int i = n - 1; i > 0; i--) {
            int v = order[i], p = up[v];
            long walk = cost[v] + best[v];
            if (walk > best[p]) { second[p] = best[p]; best[p] = walk; bestChild[p] = v; }
            else if (walk > second[p]) second[p] = walk;
        }
        long[] far = new long[n];
        far[0] = best[0];
        for (int i = 1; i < n; i++) {
            int v = order[i], p = up[v];
            long aside = Math.max(fromAbove[p], bestChild[p] == v ? second[p] : best[p]);
            fromAbove[v] = cost[p] + aside;
            far[v] = Math.max(best[v], fromAbove[v]);
        }
        return far;
    }

    // Difference Between Maximum and Minimum Price Sum: from each root, the dearest path less the root alone.
    public static long priceDifference(int n, int[][] edges, int[] price) {
        long[] cost = new long[n];
        for (int i = 0; i < n; i++) cost[i] = price[i];
        long best = 0;
        for (long f : farthestFromEvery(hangFromZero(n, edges), cost)) best = Math.max(best, f);
        return best;
    }

    // Time Taken to Mark All Nodes: an odd node takes 1 to be reached, an even node 2.
    public static int[] timeToMark(int[][] edges) {
        int n = edges.length + 1;
        long[] cost = new long[n];
        for (int i = 0; i < n; i++) cost[i] = i % 2 == 1 ? 1 : 2;
        long[] far = farthestFromEvery(hangFromZero(n, edges), cost);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = (int) far[i];
        return out;
    }

    // ---- the checks (not part of the tool)
    static long[] farthestByWalking(int[] up, long[] cost) {
        int n = up.length;
        int[][] kids = PostorderTraversal.childrenOf(up);
        long[] far = new long[n];
        for (int s = 0; s < n; s++) {
            long[] d = new long[n];
            boolean[] seen = new boolean[n];
            int[] queue = new int[n];
            queue[0] = s;
            seen[s] = true;
            int filled = 1;
            for (int i = 0; i < filled; i++) {
                int v = queue[i];
                far[s] = Math.max(far[s], d[v]);
                if (v != 0 && !seen[up[v]]) { seen[up[v]] = true; d[up[v]] = d[v] + cost[up[v]]; queue[filled++] = up[v]; }
                for (int k : kids[v]) if (!seen[k]) { seen[k] = true; d[k] = d[v] + cost[k]; queue[filled++] = k; }
            }
        }
        return far;
    }

    public static void selfCheck() {
        assert java.util.Arrays.equals(sumOfDistances(6, new int[][] {{0, 1}, {0, 2}, {2, 3}, {2, 4}, {2, 5}}),
            new int[] {8, 12, 6, 10, 10, 10});
        assert java.util.Arrays.equals(sumOfDistances(1, new int[0][]), new int[] {0});
        assert java.util.Arrays.equals(edgeReversals(4, new int[][] {{2, 0}, {2, 1}, {1, 3}}), new int[] {1, 1, 0, 2});
        assert java.util.Arrays.equals(edgeReversals(3, new int[][] {{1, 2}, {2, 0}}), new int[] {2, 0, 1});
        assert possibleRoots(new int[][] {{0, 1}, {1, 2}, {1, 3}, {4, 2}}, new int[][] {{1, 3}, {0, 1}, {1, 0}, {2, 4}}, 3) == 3;
        assert possibleRoots(new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 4}}, new int[][] {{1, 0}, {3, 4}, {2, 1}, {3, 2}}, 1) == 5;
        assert priceDifference(6, new int[][] {{0, 1}, {1, 2}, {1, 3}, {3, 4}, {3, 5}}, new int[] {9, 8, 7, 6, 10, 5}) == 24;
        assert priceDifference(3, new int[][] {{0, 1}, {1, 2}}, new int[] {1, 1, 1}) == 2;
        assert java.util.Arrays.equals(timeToMark(new int[][] {{0, 1}, {0, 2}}), new int[] {2, 4, 3});
        assert java.util.Arrays.equals(timeToMark(new int[][] {{0, 1}}), new int[] {1, 2});
        assert java.util.Arrays.equals(timeToMark(new int[][] {{2, 4}, {0, 1}, {2, 3}, {0, 2}}), new int[] {4, 6, 3, 5, 5});
        for (long s = 1; s <= 30; s++) {
            int n = 1 + (int) (s * 7 % 40);
            int[] up = paths(n, s);
            assert java.util.Arrays.equals(distances(up), distancesByWalking(up));
            long[] cost = new long[n];
            for (int i = 0; i < n; i++) cost[i] = 1 + next(9);
            assert java.util.Arrays.equals(farthestFromEvery(up, cost), farthestByWalking(up, cost));
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[] fair = paths(2000, 218);
        steps = 0;
        long[] a = distancesByWalking(fair);
        long walked = steps;
        steps = 0;
        long[] b = distances(fair);
        int desk = 0;
        for (int i = 1; i < b.length; i++) if (b[i] < b[desk]) desk = i;
        System.out.println("2000 stalls: walking from each " + walked + " steps; two passes " + steps
            + " steps; best desk at stall " + desk + ", total walk " + b[desk] + " (agree: " + java.util.Arrays.equals(a, b) + ")");
        int[] region = paths(200_000, 2181);
        steps = 0;
        long t = System.nanoTime();
        long[] c = distances(region);
        desk = 0;
        for (int i = 1; i < c.length; i++) if (c[i] < c[desk]) desk = i;
        System.out.println("200000 stalls: " + steps + " steps, best desk at stall " + desk + ", total walk " + c[desk]
            + ", " + (System.nanoTime() - t) / 1_000_000 + " ms");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Children from the list of parents | postorder-traversal | `PostorderTraversal.childrenOf` |
| The stalls from the gate down | preorder-traversal | `PreorderTraversal.directory` |
| The footpaths | new | `SubtreeSumsWithRerooting.paths` |
| A tree held up by stall 0 | new | `SubtreeSumsWithRerooting.hangFromZero` |
| Every stall before those below it | new | `SubtreeSumsWithRerooting.fromTheTop` |
| First try: walk the tree from every stall | new | `SubtreeSumsWithRerooting.distancesByWalking` |
| Two passes: up for sizes, down to move the desk | new | `SubtreeSumsWithRerooting.distances` |
| Sum of Distances in Tree | new | `SubtreeSumsWithRerooting.sumOfDistances` |
| Minimum Edge Reversals So Every Node Is Reachable | new | `SubtreeSumsWithRerooting.edgeReversals` |
| Count Number of Possible Root Nodes | new | `SubtreeSumsWithRerooting.possibleRoots` |
| The longest walk from every stall | new | `SubtreeSumsWithRerooting.farthestFromEvery` |
| Difference Between Maximum and Minimum Price Sum | new | `SubtreeSumsWithRerooting.priceDifference` |
| Time Taken to Mark All Nodes | new | `SubtreeSumsWithRerooting.timeToMark` |


## What it costs

Two passes, one step per stall each: 3,999 steps for the fair against 4,000,000, with the same 2,000 totals. The 200,000 stalls took 399,999 steps and about 30 milliseconds, and the best desk stood at stall 1 with a total walk of 2,129,224. The same two passes answer the cousins, as long as a move across one path changes the answer in a way the path alone can tell. For the longest walk from each stall, each stall keeps its best two walks downward, so a child can be handed the best one that avoids it.


## Where it came from

The total of all distances between the points of a tree was studied early by the chemist Harry Wiener, who used it for molecules shaped as trees [label: documented] [src: H. Wiener, Structural determination of paraffin boiling points, Journal of the American Chemical Society 69(1), 1947].

Computing a value for every possible root by moving the root across one edge at a time is known among competitive programmers as rerooting, and no first source is recorded [label: folklore].


## Unlocked

- LC 834 Sum of Distances in Tree · anchor
- LC 2538 Difference Between Maximum and Minimum Price Sum · structure
- LC 2581 Count Number of Possible Root Nodes · structure
- LC 3772 Maximum Subgraph Score in a Tree · structure
- LC 3786 Total Sum of Interaction Cost in Tree Groups · structure
- LC 4018 Total Sum of Interaction Cost in Tree Groups II · structure
- LC 2858 Minimum Edge Reversals So Every Node Is Reachable · constraint
- LC 3241 Time Taken to Mark All Nodes · constraint


## The hook

The desk opens, and every lost item gets a ticket number, filed in a search tree so a ticket can be found by going left or right. But the tickets come in counting order, 1, 2, 3 and on, and each new one goes to the right of the last. After a thousand items the tree is a single line a thousand deep, and finding a ticket means walking all of it. Can the tree be kept low while it grows, by turning it as it goes?
