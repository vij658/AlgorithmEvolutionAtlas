---
stop: zigzag-level-order
title: Zigzag level order
class: ZigzagLevelOrder
builds_on: preorder-traversal
ideas: I-A0185
borrows: ArrayList, List, Arrays
status: draft
date: 2026-12-15
---

## The scene

At the prize-giving the announcer wants to call all 300 stewards to the stage in the order they stand on the chart. On the chart each boss has at most two deputies, the left one with the lower badge number, so the chart is a binary tree, the head steward alone on the top row. The announcer walks along each row calling names, and to save walking back, reads the first row left to right, the second right to left, the third left to right again, turning at the end of every row. Next month the same reading is wanted for the regional chart of 1,000,000 stewards.


## In hand

- **Preorder traversal** (`PreorderTraversal`): `PreorderTraversal.depth` gives the number of rows, and `PreorderTraversal.levelSizes` reads a tree one level at a time with a row used as a queue and returns how many cards each level holds.
- **Same tree** (`SameTree`): the node with a key and two children, and `SameTree.treeOf`, which hangs badges where the walk down falls off.
- From the right side view, the habit of taking a whole level out of the queue before starting the next.


## First try

Ask for each row on its own. For row d, walk the chart from the top, going left first, and keep only the stewards found at depth d. For a row read right to left, walk right first instead. Each row comes out in its own order with nothing to fix afterwards. On the chart of 300 stewards, with 16 rows, that is 2,310 visits for 300 names.


## The wall

Every row walks again everything above it. The regional chart of 1,000,000 stewards has 51 rows, and the walks made 24,618,532 visits, nearly 25 for every name. A chain of command where every boss has one deputy is worse: 5,000 stewards make 5,000 rows, and the walks made 12,502,500 visits, half of 5,000 squared. A tempting shortcut is one queue whose deputies go in right first after a left-to-right row. It reads the second row correctly and then the third row comes out scrambled: on a full chart of 15 it gives 10, 14, 2, 6 where the row is 2, 6, 10, 14.


## The turn

Keep the plain level-by-level queue, always left to right, so the tree is walked once and the rows stay correct. Only change where each name is written. A row read right to left is just as long as it is, so before the row starts, its length is known: write its first name into the last place, its second name into the place before, and so on back to the front. Turning round costs nothing; the queue never turns, only the pen. A second way is two piles, one for this row and one for the next: taking from the top of a pile reverses the order things were put on, so the deputies come off the next pile the other way round.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class ZigzagLevelOrder {
    public static long visits;                          // times a steward is looked at, to count the work

    // The stewards' chart: each boss has at most two deputies, hung as in a search tree by badge number.
    public static SameTree.Node stewards(int n, long seed) {
        int[] badge = new int[n];
        for (int i = 0; i < n; i++) badge[i] = i + 1;
        for (int i = n - 1; i > 0; i--) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int j = (int) (seed % (i + 1)), x = badge[i]; badge[i] = badge[j]; badge[j] = x;
        }
        return SameTree.treeOf(badge);
    }

    // A chain of command: every boss has one deputy, so every level holds one steward.
    public static SameTree.Node chain(int n) {
        SameTree.Node top = new SameTree.Node(1), at = top;
        for (int k = 2; k <= n; k++) { at.right = new SameTree.Node(k); at = at.right; }
        return top;
    }

    // First try: one walk from the top for every level, keeping the stewards at that depth,
    // going left first on even levels and right first on odd ones.
    public static int[][] byRewalking(SameTree.Node root) {
        int levels = PreorderTraversal.depth(root);
        int[][] rows = new int[levels][];
        for (int d = 0; d < levels; d++) {
            List<Integer> row = new ArrayList<>();
            collect(root, 0, d, d % 2 == 0, row);
            rows[d] = new int[row.size()];
            for (int i = 0; i < row.size(); i++) rows[d][i] = row.get(i);
        }
        return rows;
    }

    static void collect(SameTree.Node n, int depth, int want, boolean leftFirst, List<Integer> row) {
        if (n == null) return;
        visits++;
        if (depth == want) { row.add(n.key); return; }
        collect(leftFirst ? n.left : n.right, depth + 1, want, leftFirst, row);
        collect(leftFirst ? n.right : n.left, depth + 1, want, leftFirst, row);
    }

    // A tempting shortcut that is wrong: keep one queue, but put the deputies in
    // right first after an even level, as if the queue could turn round by itself.
    public static int[][] bySwappingDeputies(SameTree.Node root, int cards) {
        int[] sizes = PreorderTraversal.levelSizes(root, cards);
        SameTree.Node[] queue = new SameTree.Node[cards];
        int head = 0, tail = 0;
        if (root != null) queue[tail++] = root;
        int[][] rows = new int[sizes.length][];
        for (int k = 0; k < sizes.length; k++) {
            rows[k] = new int[sizes[k]];
            for (int i = 0; i < sizes[k]; i++) {
                SameTree.Node n = queue[head++];
                visits++;
                rows[k][i] = n.key;
                SameTree.Node first = k % 2 == 0 ? n.right : n.left, second = k % 2 == 0 ? n.left : n.right;
                if (first != null) queue[tail++] = first;
                if (second != null) queue[tail++] = second;
            }
        }
        return rows;
    }

    // The turn: one walk level by level with a queue, always left to right,
    // but a right-to-left level is written into its row from the back.
    public static int[][] zigzag(SameTree.Node root, int cards) {
        int[] sizes = PreorderTraversal.levelSizes(root, cards);
        SameTree.Node[] queue = new SameTree.Node[cards];
        int head = 0, tail = 0;
        if (root != null) queue[tail++] = root;
        int[][] rows = new int[sizes.length][];
        for (int k = 0; k < sizes.length; k++) {
            int size = sizes[k];
            rows[k] = new int[size];
            for (int i = 0; i < size; i++) {
                SameTree.Node n = queue[head++];
                visits++;
                rows[k][k % 2 == 0 ? i : size - 1 - i] = n.key;
                if (n.left != null) queue[tail++] = n.left;
                if (n.right != null) queue[tail++] = n.right;
            }
        }
        return rows;
    }

    // The same reading with two piles: take from the top of this level's pile, and put the deputies
    // on the next level's pile in the order that brings them off it the other way round.
    public static int[][] byTwoPiles(SameTree.Node root, int cards) {
        int[] sizes = PreorderTraversal.levelSizes(root, cards);
        SameTree.Node[] now = new SameTree.Node[cards], next = new SameTree.Node[cards];
        int nowTop = 0;
        if (root != null) now[nowTop++] = root;
        int[][] rows = new int[sizes.length][];
        for (int k = 0; k < sizes.length; k++) {
            rows[k] = new int[sizes[k]];
            int nextTop = 0, i = 0;
            while (nowTop > 0) {
                SameTree.Node n = now[--nowTop];
                visits++;
                rows[k][i++] = n.key;
                SameTree.Node first = k % 2 == 0 ? n.left : n.right, second = k % 2 == 0 ? n.right : n.left;
                if (first != null) next[nextTop++] = first;
                if (second != null) next[nextTop++] = second;
            }
            SameTree.Node[] swap = now; now = next; next = swap; nowTop = nextTop;
        }
        return rows;
    }

    // Binary Tree Zigzag Level Order Traversal: the rows as lists.
    public static List<List<Integer>> zigzagLevelOrder(SameTree.Node root) {
        List<List<Integer>> out = new ArrayList<>();
        for (int[] row : zigzag(root, SameTree.size(root))) {
            List<Integer> r = new ArrayList<>();
            for (int v : row) r.add(v);
            out.add(r);
        }
        return out;
    }

    static boolean same(int[][] a, int[][] b) {
        if (a.length != b.length) return false;
        for (int k = 0; k < a.length; k++) if (!java.util.Arrays.equals(a[k], b[k])) return false;
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        SameTree.Node t = new SameTree.Node(3, new SameTree.Node(9), new SameTree.Node(20, new SameTree.Node(15), new SameTree.Node(7)));
        assert zigzagLevelOrder(t).toString().equals("[[3], [20, 9], [15, 7]]");
        assert zigzagLevelOrder(null).isEmpty();
        assert zigzagLevelOrder(new SameTree.Node(1)).toString().equals("[[1]]");
        boolean wrongSomewhere = false;
        for (long seed = 1; seed <= 20; seed++) {
            SameTree.Node r = stewards(40, seed);
            int[][] a = zigzag(r, 40);
            assert same(a, byRewalking(r)) && same(a, byTwoPiles(r, 40));
            if (!same(a, bySwappingDeputies(r, 40))) wrongSomewhere = true;
        }
        assert wrongSomewhere;
        SameTree.Node full = SameTree.treeOf(new int[] {8, 4, 12, 2, 6, 10, 14, 1, 3, 5, 7, 9, 11, 13, 15});
        assert java.util.Arrays.equals(zigzag(full, 15)[2], new int[] {2, 6, 10, 14});
        assert java.util.Arrays.equals(zigzag(full, 15)[3], new int[] {15, 13, 11, 9, 7, 5, 3, 1});
        assert java.util.Arrays.equals(bySwappingDeputies(full, 15)[2], new int[] {10, 14, 2, 6});
    }

    public static void main(String[] args) {
        selfCheck();
        SameTree.Node small = stewards(300, 300);
        visits = 0; int[][] a = byRewalking(small); long v1 = visits;
        visits = 0; int[][] b = zigzag(small, 300);
        System.out.println("300 stewards, " + a.length + " rows: rewalking " + v1 + " visits, one walk " + visits + "; rows 0-2 " + java.util.Arrays.toString(b[0]) + java.util.Arrays.toString(b[1]) + java.util.Arrays.toString(b[2]));
        SameTree.Node line = chain(5000);
        visits = 0; byRewalking(line); v1 = visits;
        visits = 0; zigzag(line, 5000);
        System.out.println("chain of 5,000: rewalking " + v1 + " visits, one walk " + visits);
        SameTree.Node big = stewards(1_000_000, 7);
        visits = 0; int[][] c = byRewalking(big); v1 = visits;
        visits = 0; int[][] d = zigzag(big, 1_000_000); long v2 = visits;
        visits = 0; int[][] e = byTwoPiles(big, 1_000_000);
        System.out.println("1,000,000 stewards, " + d.length + " rows: rewalking " + v1 + ", one walk " + v2 + ", two piles " + visits + ", agree " + (same(c, d) && same(d, e)));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The number of rows in the chart | preorder-traversal | `PreorderTraversal.depth` |
| How many stewards stand in each row | preorder-traversal | `PreorderTraversal.levelSizes` |
| Hang badges into a chart | same-tree | `SameTree.treeOf` |
| Count the stewards in a chart | same-tree | `SameTree.size` |
| The stewards' chart | new | `ZigzagLevelOrder.stewards` |
| A chain of command, one steward a row | new | `ZigzagLevelOrder.chain` |
| First try: walk again from the top for each row | new | `ZigzagLevelOrder.byRewalking` |
| The wrong shortcut: deputies swapped in one queue | new | `ZigzagLevelOrder.bySwappingDeputies` |
| One walk, turned rows written from the back | new | `ZigzagLevelOrder.zigzag` |
| One walk with two piles | new | `ZigzagLevelOrder.byTwoPiles` |
| Binary Tree Zigzag Level Order Traversal | new | `ZigzagLevelOrder.zigzagLevelOrder` |


## What it costs

Each steward is taken out of the queue once: 300 visits for the chart of 300, 5,000 for the chain of command and 1,000,000 for the regional chart, against 24,618,532 by walking again for each row. Knowing each row's length first costs one more pass of the same size, so the whole job is two passes over the chart. The room is one queue as long as the widest row and the rows themselves. The two piles also took 1,000,000 visits and gave the same 51 rows.


## Where it came from

Writing lines alternately left to right and right to left is called boustrophedon, a Greek word for the way an ox turns at the end of each furrow, and it is found in early Greek inscriptions [label: documented][src: Oxford English Dictionary, entry boustrophedon].

Reading a binary tree level by level in that turning order is a common teaching exercise on trees and queues, with no known first author [label: unknown].


## Unlocked

- LC 103 Binary Tree Zigzag Level Order Traversal · anchor
- LC 3902 Zigzag Level Sum of Binary Tree · constraint


## The hook

After the prizes, the volunteers' office goes back to its circles. This time it has 100,000 footpaths, each with a length, and 100,000 questions of the form: can a cart get from stall a to stall b using only paths shorter than L? Every question has its own L, so every question sees a different set of paths. Joining groups with union-find was quick, but it can only ever join, never split. Must the paths be joined again from nothing for every question, or can the questions be taken in another order?
