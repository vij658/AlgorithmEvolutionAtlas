---
stop: house-robber-iii
title: House robber III
class: HouseRobberIii
builds_on: fibonacci-with-memo postorder-traversal
ideas: I-A0224 I-A0229
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The fair's stewards form a tree. The head steward is at the top, and every other steward reports to one boss, who is always one of the three stewards who joined just before them, so the lines of command run long. For the closing party the organisers want to thank the stewards with the most years of experience between them. But a thanked steward leaves their post for the evening, and a steward and their own boss cannot both be away. There are 300 stewards this year; the regional fairs together have a million.


## In hand

- **Fibonacci with memo** (`FibonacciWithMemo`): the row of envelopes, where no two neighbours may both be opened, settled by keeping the best answer from each place; `best` gives it.
- **Postorder traversal** (`PostorderTraversal`): handle everything below a node first, then the node itself; `childrenOf` turns a list of bosses into lists of children, `Node` is a node of a binary tree, and `size` counts the nodes.
- Through them, **recursion** (`Recursion`) and the **direct address table** (`DirectAddressTable`).


## First try

Walk down from the head, deciding as you go. For each steward, try leaving them out, and, if their boss was not thanked, also try thanking them; then go on to their children with that choice in hand, and keep the better total. It never breaks the rule and it never misses a set, so on 20 stewards it finds the best thanks, 178 years, in 603 calls.


## The wall

Every steward whose boss stayed at work asks each child twice, once as the child of a thanked boss and once not, and the child does the same below. Down a long line of command the calls double every step or two: 40 stewards took 59,891 calls and 60 stewards took 14,008,153. The same question, the best for this steward's part given what their boss did, is answered again and again.


## The turn

That question has only two versions for each steward: their boss was thanked, or not. So let each steward report up two numbers about their own part of the tree: the best total without thanking themselves, and the best total with. Handle children first, as in postorder. Without me, each child may go either way, so add the larger of the child's two numbers. With me, every child must stay, so add each child's number without itself. The head's larger number is the answer.


## The tool

```java
public class HouseRobberIii {
    public static long calls;                          // stewards or nodes looked at, to count the work
    static long seed;

    static int next(int bound) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) (seed % bound);
    }

    // The stewards: parent[i] is i's boss, one of the three who joined just before (steward 0 is the head),
    // and exp[i] is i's years of experience. The lines of command run long.
    public static int[][] stewards(int n, long s) {
        seed = s;
        int[] parent = new int[n], exp = new int[n];
        parent[0] = -1;
        for (int i = 0; i < n; i++) {
            if (i > 0) parent[i] = i - 1 - next(Math.min(i, 3));
            exp[i] = 1 + next(30);
        }
        return new int[][] {parent, exp};
    }

    // First try: walk down the tree choosing, for each steward, to thank them or not,
    // and never thank a steward whose boss was thanked.
    public static long bestByTrying(int[][] kids, int[] exp, int steward, boolean bossThanked) {
        calls++;
        long skip = 0;
        for (int k : kids[steward]) skip += bestByTrying(kids, exp, k, false);
        if (bossThanked) return skip;
        long take = exp[steward];
        for (int k : kids[steward]) take += bestByTrying(kids, exp, k, true);
        return Math.max(skip, take);
    }

    // The turn: each steward reports two numbers up, its part's best without itself and with itself.
    // Children first, so both numbers are ready when the boss needs them.
    public static long[] bestBoth(int[][] kids, int[] exp, int steward) {
        calls++;
        long without = 0, with = exp[steward];
        for (int k : kids[steward]) {
            long[] b = bestBoth(kids, exp, k);
            without += Math.max(b[0], b[1]);           // a child may be thanked or not
            with += b[0];                              // a thanked boss forbids the child
        }
        return new long[] {without, with};
    }

    public static long best(int[] parent, int[] exp) {
        long[] b = bestBoth(PostorderTraversal.childrenOf(parent), exp, 0);
        return Math.max(b[0], b[1]);
    }

    // The same two numbers without calls stacking up: list the stewards from the head down,
    // then handle the list backwards, so every steward comes after all of its own.
    public static long bestByList(int[] parent, int[] exp) {
        int n = parent.length;
        int[][] kids = PostorderTraversal.childrenOf(parent);
        int[] order = new int[n];
        int filled = 1;
        for (int i = 0; i < filled; i++) for (int k : kids[order[i]]) order[filled++] = k;
        long[] without = new long[n], with = new long[n];
        for (int i = n - 1; i >= 0; i--) {
            int s = order[i];
            calls++;
            with[s] += exp[s];
            if (s == 0) break;
            without[parent[s]] += Math.max(without[s], with[s]);
            with[parent[s]] += without[s];
        }
        return Math.max(without[0], with[0]);
    }

    // A line of stewards, each the boss of the next, is the row of envelopes from before.
    public static int[] line(int n) {
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i - 1;
        return parent;
    }

    // House Robber III: the same two numbers on a binary tree.
    public static int rob(PostorderTraversal.Node root) {
        int[] b = robBoth(root);
        return Math.max(b[0], b[1]);
    }

    static int[] robBoth(PostorderTraversal.Node node) {
        if (node == null) return new int[] {0, 0};
        int[] l = robBoth(node.left), r = robBoth(node.right);
        return new int[] {Math.max(l[0], l[1]) + Math.max(r[0], r[1]), node.value + l[0] + r[0]};
    }

    // Binary Tree Cameras: each node reports one of three states, and the parent decides.
    // 0 = not watched yet, 1 = watched with no camera, 2 = holds a camera.
    public static int cameras(PostorderTraversal.Node root) {
        int[] count = new int[1];
        if (state(root, count) == 0) count[0]++;
        return count[0];
    }

    static int state(PostorderTraversal.Node node, int[] count) {
        if (node == null) return 1;
        int l = state(node.left, count), r = state(node.right, count);
        if (l == 0 || r == 0) { count[0]++; return 2; }
        if (l == 2 || r == 2) return 1;
        return 0;
    }

    // Minimize the Total Price of the Trips: count how often each node is passed,
    // then halve the prices of nodes with no two halved side by side, as with the stewards.
    public static int tripPrice(int n, int[][] edges, int[] price, int[][] trips) {
        int[] parent = new int[n];
        int[][] near = PostorderTraversal.childrenOf(rootedParents(n, edges, parent));
        int[] depth = new int[n];
        int[] order = new int[n];
        int filled = 1;
        for (int i = 0; i < filled; i++) for (int k : near[order[i]]) { depth[k] = depth[order[i]] + 1; order[filled++] = k; }
        long[] used = new long[n];
        for (int[] t : trips) {
            int a = t[0], b = t[1];
            while (a != b) {
                if (depth[a] >= depth[b]) { used[a]++; a = parent[a]; } else { used[b]++; b = parent[b]; }
            }
            used[a]++;
        }
        int[] cost = new int[n];
        for (int i = 0; i < n; i++) cost[i] = (int) (used[i] * price[i]);
        long[] b = tripBoth(near, cost, 0);
        return (int) Math.min(b[0], b[1]);
    }

    static int[] rootedParents(int n, int[][] edges, int[] parent) {
        int[] deg = new int[n];
        for (int[] e : edges) { deg[e[0]]++; deg[e[1]]++; }
        int[][] adj = new int[n][];
        for (int i = 0; i < n; i++) adj[i] = new int[deg[i]];
        int[] fill = new int[n];
        for (int[] e : edges) { adj[e[0]][fill[e[0]]++] = e[1]; adj[e[1]][fill[e[1]]++] = e[0]; }
        java.util.Arrays.fill(parent, -2);
        parent[0] = -1;
        int[] queue = new int[n];
        int filled = 1;
        for (int i = 0; i < filled; i++) {
            for (int k : adj[queue[i]]) if (parent[k] == -2) { parent[k] = queue[i]; queue[filled++] = k; }
        }
        return parent;
    }

    static long[] tripBoth(int[][] kids, int[] cost, int node) {
        long full = cost[node], half = cost[node] / 2;
        for (int k : kids[node]) {
            long[] b = tripBoth(kids, cost, k);
            full += Math.min(b[0], b[1]);
            half += b[0];
        }
        return new long[] {full, half};
    }

    // ---- the checks (not part of the tool)
    static PostorderTraversal.Node tree(Integer[] v) {
        PostorderTraversal.Node[] n = new PostorderTraversal.Node[v.length];
        for (int i = v.length - 1; i >= 0; i--) {
            if (v[i] == null) continue;
            PostorderTraversal.Node l = 2 * i + 1 < v.length ? n[2 * i + 1] : null;
            PostorderTraversal.Node r = 2 * i + 2 < v.length ? n[2 * i + 2] : null;
            n[i] = new PostorderTraversal.Node(v[i], l, r);
        }
        return n[0];
    }

    public static void selfCheck() {
        assert rob(tree(new Integer[] {3, 2, 3, null, 3, null, 1})) == 7;
        assert rob(tree(new Integer[] {3, 4, 5, 1, 3, null, 1})) == 9;
        assert cameras(tree(new Integer[] {0, 0, null, 0, 0})) == 1;
        assert cameras(tree(new Integer[] {0, 0, null, 0, null, null, null, 0, null, null, null, null, null, null, null, null, 0})) >= 1;
        assert cameras(tree(new Integer[] {0})) == 1;
        assert PostorderTraversal.size(tree(new Integer[] {3, 4, 5, 1, 3, null, 1})) == 6;
        assert tripPrice(4, new int[][] {{0, 1}, {1, 2}, {1, 3}}, new int[] {2, 2, 10, 6}, new int[][] {{0, 3}, {2, 1}, {2, 3}}) == 23;
        assert tripPrice(2, new int[][] {{0, 1}}, new int[] {2, 2}, new int[][] {{0, 0}}) == 1;
        for (long s = 1; s <= 30; s++) {
            int n = 1 + (int) (s % 18);
            int[][] st = stewards(n, s);
            int[][] kids = PostorderTraversal.childrenOf(st[0]);
            assert bestByTrying(kids, st[1], 0, false) == best(st[0], st[1]);
            assert bestByList(st[0], st[1]) == best(st[0], st[1]);
            assert best(line(n), st[1]) == FibonacciWithMemo.best(st[1]);
            assert bestByList(line(n), st[1]) == FibonacciWithMemo.best(st[1]);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int n : new int[] {20, 40, 60}) {
            int[][] st = stewards(n, 214);
            int[][] kids = PostorderTraversal.childrenOf(st[0]);
            calls = 0;
            long a = bestByTrying(kids, st[1], 0, false);
            long tried = calls;
            calls = 0;
            long b = best(st[0], st[1]);
            System.out.println(n + " stewards: trying " + a + " after " + tried + " calls; two numbers " + b + " after " + calls);
        }
        int[][] big = stewards(300, 2141);
        calls = 0;
        System.out.println("300 stewards: " + best(big[0], big[1]) + " years after " + calls + " calls");
        calls = 0;
        System.out.println("300 stewards by the list: " + bestByList(big[0], big[1]) + " after " + calls);
        int[][] huge = stewards(1_000_000, 2142);
        calls = 0;
        long t = System.nanoTime();
        long h = bestByList(huge[0], huge[1]);
        System.out.println("1000000 stewards: " + h + " years after " + calls + " calls, "
            + (System.nanoTime() - t) / 1_000_000 + " ms");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The row of envelopes, from before | fibonacci-with-memo | `FibonacciWithMemo.best` |
| Children from the list of bosses | postorder-traversal | `PostorderTraversal.childrenOf` |
| How many nodes | postorder-traversal | `PostorderTraversal.size` |
| The stewards | new | `HouseRobberIii.stewards` |
| First try: decide going down | new | `HouseRobberIii.bestByTrying` |
| Two numbers from each part | new | `HouseRobberIii.bestBoth` |
| The best thanks | new | `HouseRobberIii.best` |
| The same, from a list instead of calls | new | `HouseRobberIii.bestByList` |
| A line of stewards | new | `HouseRobberIii.line` |
| House Robber III | new | `HouseRobberIii.rob` |
| Binary Tree Cameras | new | `HouseRobberIii.cameras` |
| Minimize the Total Price of the Trips | new | `HouseRobberIii.tripPrice` |


## What it costs

Each steward is handled once and adds two numbers to its boss's: 20, 40 and 60 stewards took 20, 40 and 60 calls, against 14,008,153 for trying at 60. The 300 stewards came to 2,784 years in 300 calls. A long line of command means deep calls, so for the million stewards the same work runs from a list: the stewards in order from the head down, handled backwards. That took 1,000,000 steps and under a tenth of a second. A line of stewards is the row of envelopes, and the answers agree.


## Where it came from

Keeping a best value with and without each node, combined from the leaves up, is the textbook way to find the heaviest set of nodes in a tree with no two side by side, which the literature calls a maximum weight independent set [label: documented] [src: J. Kleinberg and E. Tardos, Algorithm Design, Addison-Wesley, 2005, section 10.2].

The three states of the camera problem are a small case of the same habit, and no first source is recorded [label: unknown].


## Unlocked

- LC 337 House Robber III · anchor
- LC 968 Binary Tree Cameras · anchor
- LC 2313 Minimum Flips in Binary Tree to Get Result · structure
- LC 2378 Choose Edges to Maximize Score in a Tree · structure
- LC 3939 Count Non Adjacent Subsets in a Rooted Tree · constraint
- LC 2646 Minimize the Total Price of the Trips · combo
- LC 4112 Maximize Score After Zeroing Subtrees · constraint


## The hook

The party committee has a smaller worry. Whatever the rule, they will thank exactly 10 of the 300 stewards, and they want to know how many different groups of 10 that could be, to explain why a fair draw is hard. Listing the groups, as with the generators, would never finish. Is there a way to count the ways to choose 10 of 300 without listing a single group?
