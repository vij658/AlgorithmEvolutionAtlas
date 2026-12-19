---
stop: lca-by-binary-lifting
title: LCA by binary lifting
class: LcaByBinaryLifting
builds_on: lca-by-recursion fenwick-tree-prefix-sums
ideas: I-A0222
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The fair's 100,000 volunteers form one tree: the director at the top, and every other volunteer reporting to one supervisor. Many teams are long chains, one volunteer under another, so the tree runs almost 40,000 levels deep. When two volunteers have a dispute, it goes to the nearest supervisor they share, and over the season there are 100,000 disputes. The office also asks who stands a given number of levels above someone, and in the ball game at the closing party, where every score comes after ten billion passes.


## In hand

- **LCA by recursion** (`LcaByRecursion`): `tour` builds the photo tour's tree, and `meet` finds where two stops' routes meet by asking both children of every stop, in postorder.
- **Fenwick tree prefix sums** (`FenwickTreePrefixSums`): boxes that cover stretches as long as a lowest set bit; `lowestBit` gives that bit.
- Through those, the **postorder traversal** (`PostorderTraversal`) with its nodes, and **doubling** (`Doubling`).


## First try

Searching the whole tree for every question, as LCA by recursion does, visits every stop each time. Instead, give each volunteer their supervisor and their depth. To settle a dispute, lift the deeper volunteer one level at a time to the other's depth, then lift both together until they stand on the same supervisor. It agrees with the whole-tree search on all 10,000 questions about the photo tour.


## The wall

On the tour's 2,000 stops, the whole-tree search made 18,959,474 visits for 10,000 questions, and walking up still made 671,302 steps. On the volunteers' tree the walk follows the chains: 1,326,597,525 steps for 100,000 disputes, because two volunteers deep in long chains climb thousands of levels one at a time. The ball game is worse, since ten billion passes cannot be walked one by one for each of 100,000 starting players.


## The turn

Give every volunteer shortcuts: the supervisor 1 level up, 2 levels up, 4, 8, and so on. Each row is built from the row before, because 2^k levels up is 2^(k-1) levels up from 2^(k-1) levels up. To climb k levels, take one jump for each set bit of k. To settle a dispute, lift the deeper volunteer to the other's depth, then try the jumps from largest to smallest, taking each one that keeps the two apart. One level above them is the shared supervisor. The ball game keeps, beside each jump, the sum of the players passed on the way.


## The tool

```java
public class LcaByBinaryLifting {
    public static long steps;                            // steps up the tree
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The volunteers' tree: volunteer 0 is the director, and each later volunteer reports to one of the
    // few volunteers just before, so the chains run long.
    public static int[] hierarchy(int n, long start) {
        seed = start;
        int[] parent = new int[n];
        parent[0] = -1;
        for (int i = 1; i < n; i++) parent[i] = Math.max(0, i - 1 - next(4));
        return parent;
    }

    // The photo tour's tree from LCA by recursion, read into a row of parents.
    public static int[] parentsOf(PostorderTraversal.Node[] all) {
        int[] parent = new int[all.length];
        java.util.Arrays.fill(parent, -1);
        for (PostorderTraversal.Node s : all) {
            if (s.left != null) parent[s.left.value] = s.value;
            if (s.right != null) parent[s.right.value] = s.value;
        }
        return parent;
    }

    // Levels below the top; in both trees a supervisor is numbered before everyone under them.
    public static int[] depths(int[] parent) {
        int[] d = new int[parent.length];
        for (int i = 0; i < parent.length; i++) d[i] = parent[i] < 0 ? 0 : d[parent[i]] + 1;
        return d;
    }

    // The first try: lift the deeper volunteer one level at a time to the other's depth, then lift both
    // together until they stand on the same volunteer.
    public static int meetByWalking(int[] parent, int[] depth, int a, int b) {
        while (depth[a] > depth[b]) { a = parent[a]; steps++; }
        while (depth[b] > depth[a]) { b = parent[b]; steps++; }
        while (a != b) { a = parent[a]; b = parent[b]; steps += 2; }
        return a;
    }

    // The turn: for every volunteer keep the supervisor 1, 2, 4, 8, ... levels up. Each row is two jumps
    // of the row before: the 2^k-th up is the 2^(k-1)-th up of the 2^(k-1)-th up.
    public static int[][] jumps(int[] parent) {
        int n = parent.length, levels = 1;
        while ((1 << levels) < n) levels++;
        int[][] up = new int[levels][n];
        for (int i = 0; i < n; i++) up[0][i] = parent[i] < 0 ? i : parent[i];
        for (int k = 1; k < levels; k++)
            for (int i = 0; i < n; i++) up[k][i] = up[k - 1][up[k - 1][i]];
        return up;
    }

    // The k-th supervisor up (the director stays where the tree ends): one jump for each set bit of k,
    // taken lowest bit first.
    public static int ancestor(int[][] up, int v, int k) {
        while (k > 0) {
            int bit = (int) FenwickTreePrefixSums.lowestBit(k);
            v = up[Integer.numberOfTrailingZeros(bit)][v];
            steps++;
            k -= bit;
        }
        return v;
    }

    // Lift the deeper one to the same depth, then lift both by the largest jumps that keep them apart;
    // one more level up is where they meet.
    public static int meet(int[][] up, int[] depth, int a, int b) {
        if (depth[a] < depth[b]) { int t = a; a = b; b = t; }
        a = ancestor(up, a, depth[a] - depth[b]);
        if (a == b) return a;
        for (int k = up.length - 1; k >= 0; k--) {
            steps++;
            if (up[k][a] != up[k][b]) { a = up[k][a]; b = up[k][b]; }
        }
        return up[0][a];
    }

    // Kth Ancestor of a Tree Node: -1 when the tree ends first.
    public static int kthAncestor(int[][] up, int[] depth, int v, int k) {
        return k > depth[v] ? -1 : ancestor(up, v, k);
    }

    // Ball passing game: player i passes to receiver[i]. Starting at x and passing k times, add x and every
    // player who receives the ball. Keep, for every player, where 2^j passes end and the sum they add.
    public static long bestPassingScore(int[] receiver, long k) {
        int n = receiver.length, levels = 1;
        while ((1L << levels) <= k) levels++;
        int[][] to = new int[levels][n];
        long[][] sum = new long[levels][n];
        for (int i = 0; i < n; i++) { to[0][i] = receiver[i]; sum[0][i] = receiver[i]; }
        for (int j = 1; j < levels; j++)
            for (int i = 0; i < n; i++) {
                to[j][i] = to[j - 1][to[j - 1][i]];
                sum[j][i] = sum[j - 1][i] + sum[j - 1][to[j - 1][i]];
            }
        long best = 0;
        for (int x = 0; x < n; x++) {
            long score = x;
            int at = x;
            for (int j = 0; j < levels; j++) if ((k >> j & 1) == 1) { score += sum[j][at]; at = to[j][at]; }
            best = Math.max(best, score);
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] p = {-1, 0, 0, 1, 1, 2, 2};
        int[] d = depths(p);
        int[][] up = jumps(p);
        assert meet(up, d, 3, 4) == 1 && meet(up, d, 3, 6) == 0 && meet(up, d, 5, 5) == 5 && meet(up, d, 1, 3) == 1;
        assert kthAncestor(up, d, 3, 1) == 1 && kthAncestor(up, d, 5, 2) == 0 && kthAncestor(up, d, 6, 3) == -1;
        assert bestPassingScore(new int[] {2, 0, 1}, 4) == 6 && bestPassingScore(new int[] {1, 1, 1, 2, 3}, 3) == 10;
        for (long s = 1; s <= 20; s++) {
            PostorderTraversal.Node[] all = LcaByRecursion.tour(200, s);
            int[] parent = parentsOf(all);
            int[] depth = depths(parent);
            int[][] lift = jumps(parent);
            seed = s;
            for (int q = 0; q < 200; q++) {
                int a = next(200), b = next(200);
                int want = LcaByRecursion.meet(all[0], a, b).value;
                assert meet(lift, depth, a, b) == want && meetByWalking(parent, depth, a, b) == want;
                int k = next(40), x = a;
                for (int i = 0; i < k && x >= 0; i++) x = parent[x];
                assert kthAncestor(lift, depth, a, k) == x;
            }
            int[] receiver = new int[30];
            for (int i = 0; i < 30; i++) receiver[i] = next(30);
            long k = 1 + next(100), want = 0;
            for (int x = 0; x < 30; x++) {
                long score = x;
                int at = x;
                for (int i = 0; i < k; i++) { at = receiver[at]; score += at; }
                want = Math.max(want, score);
            }
            assert bestPassingScore(receiver, k) == want;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        PostorderTraversal.Node[] all = LcaByRecursion.tour(2000, 2101);
        int[] parent = parentsOf(all), depth = depths(parent);
        int[][] up = jumps(parent);
        seed = 2102;
        long agree = 0;
        LcaByRecursion.visits = 0;
        long walk = 0, lift = 0;
        for (int q = 0; q < 10_000; q++) {
            int a = next(2000), b = next(2000);
            int r = LcaByRecursion.meet(all[0], a, b).value;
            steps = 0; int w = meetByWalking(parent, depth, a, b); walk += steps;
            steps = 0; int l = meet(up, depth, a, b); lift += steps;
            if (r == w && w == l) agree++;
        }
        System.out.println("photo tour, 2000 stops, 10000 questions: whole-tree search " + LcaByRecursion.visits
            + " visits, walking up " + walk + " steps, jumping " + lift + " steps (agree " + agree + ")");
        int n = 100_000;
        int[] boss = hierarchy(n, 2103), level = depths(boss);
        int[][] jump = jumps(boss);
        walk = 0; lift = 0;
        for (int q = 0; q < 100_000; q++) {
            int a = next(n), b = next(n);
            steps = 0; int w = meetByWalking(boss, level, a, b); walk += steps;
            steps = 0; int l = meet(jump, level, a, b); lift += steps;
            if (w != l) throw new AssertionError();
        }
        int deepest = 0;
        for (int x : level) deepest = Math.max(deepest, x);
        System.out.println(n + " volunteers (deepest " + deepest + " levels), 100000 disputes: walking up " + walk
            + " steps, jumping " + lift + " steps, tables of " + jump.length + " rows");
        int[] receiver = new int[100_000];
        for (int i = 0; i < receiver.length; i++) receiver[i] = next(receiver.length);
        System.out.println("100000 players, 10000000000 passes: best score " + bestPassingScore(receiver, 10_000_000_000L));
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The photo tour's tree | lca-by-recursion | `LcaByRecursion.tour` |
| Where two routes meet, by asking both sides | lca-by-recursion | `LcaByRecursion.meet` |
| The lowest set bit | fenwick-tree-prefix-sums | `FenwickTreePrefixSums.lowestBit` |
| The volunteers' tree | new | `LcaByBinaryLifting.hierarchy` |
| The tour as a row of parents | new | `LcaByBinaryLifting.parentsOf` |
| Levels below the top | new | `LcaByBinaryLifting.depths` |
| First try: walk up one level at a time | new | `LcaByBinaryLifting.meetByWalking` |
| Supervisors 1, 2, 4, 8 levels up | new | `LcaByBinaryLifting.jumps` |
| Climb k levels by its bits | new | `LcaByBinaryLifting.ancestor` |
| The shared supervisor, by jumps | new | `LcaByBinaryLifting.meet` |
| Kth Ancestor of a Tree Node | new | `LcaByBinaryLifting.kthAncestor` |
| The ball game after k passes | new | `LcaByBinaryLifting.bestPassingScore` |


## What it costs

On the tour, jumping took 130,318 steps for 10,000 questions, against 671,302 for walking and 18,959,474 visits for the whole-tree search, and all three agreed every time. On the volunteers' tree, 100,000 disputes took 1,733,483 steps by jumping against 1,326,597,525 by walking. The price is the table: 17 rows of 100,000 numbers, built once in n log n steps. The ball game's best score after ten billion passes came from 34 rows of jumps and sums.


## Where it came from

Storing for every node its ancestors at powers of two, the jump-pointer method, is set out by Bender and Farach-Colton as the simple way to climb k levels in log k jumps [label: documented] [src: M. A. Bender and M. Farach-Colton, The level ancestor problem simplified, Theoretical Computer Science 321(1), 2004].

The jump tables, often called binary lifting in contest practice, are widely taught without a single first source [label: folklore].


## Unlocked

- LC 1483 Kth Ancestor of a Tree Node · anchor
- LC 2836 Maximize Value of Function in a Ball Passing Game · structure
- LC 3534 Path Existence Queries in a Graph II · structure
- LC 3973 Distinct Gate Paths to LCA · structure
- LC 2846 Minimum Edge Weight Equilibrium Queries in a Tree · combo
- LC 3559 Number of Ways to Assign Edge Weights II · combo
- LC 3553 Minimum Weighted Subgraph With the Required Paths II · combo
- LC 3585 Find Weighted Median Node in Tree · combo


## The hook

The fair's power cables join the stalls in a web, and the electrician worries about single points of failure. A cable is critical if cutting it leaves some stalls without power, because no other path joins the two sides. Cutting each of 100,000 cables in turn and checking the whole web each time is far too slow. Can one walk through the web find every critical cable?
