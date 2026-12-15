---
stop: vertical-order-traversal
title: Vertical order traversal
class: VerticalOrderTraversal
builds_on: preorder-traversal
ideas: I-A0188
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The printer has a new layout for the photo-tour poster. The gate stands in the middle column at the top; every left trail is drawn one column to the left of the stop it leaves and one row lower, every right trail one column to the right. The caption under the poster lists the stops column by column, from the leftmost to the rightmost, and within a column from top to bottom, left before right where two share a row. The park's tree has 3,000 stops, and the state edition of the poster has 200,000.


## In hand

- **Preorder traversal** (`PreorderTraversal`): walk a tree from the gate down; its depth, and the sizes of its rows found level by level with a row of boxes used as a queue.
- Through it, **same tree** (`SameTree.Node`): a stop with a number and a left and right side.
- Through it, the **direct-address table**: counts kept in numbered boxes, one per possible value.


## First try

Find the leftmost and rightmost columns with one walk. Then for each column, from left to right, walk the whole tree level by level again and take the stops that stand in that column, in the order the walk meets them. The walk meets them top to bottom and left to right, which is what the caption needs.


## The wall

Each column costs a full walk of the tree, and a deep tree spreads wide. The park's tree has 87 columns, so the caption took 264,000 stops looked at for 3,000 stops. The state's tree has 225 columns and took 45,200,000. The work grows with the tree times its width.


## The turn

Walk once, level by level, and write down each stop's column and row as it is met: the gate is column 0, row 0, a left side is one column less and a right side one more, each one row lower. Count how many stops stand in each column, which says where each column's list starts. Then drop the stops into their columns in the order the walk met them, which keeps every column top to bottom and left to right. If stops sharing a row and a column must be listed by number instead, sort only those small runs.


## The tool

```java
import java.util.Arrays;

public class VerticalOrderTraversal {
    public static long steps;                            // stops looked at

    // The photo-tour tree, stop i holding the number i. Trails run on from the stop before; about one stop in eight
    // branches off an earlier stop with a free side.
    public static SameTree.Node tour(int n, long seed) {
        SameTree.Node[] all = new SameTree.Node[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            all[i] = new SameTree.Node(i);
            if (i == 0) continue;
            SameTree.Node at = all[i - 1];
            while ((x >>> 20) % 8 == 0 || (at.left != null && at.right != null)) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                at = all[(int) ((x >>> 33) % i)];
                if (at.left == null || at.right == null) break;
            }
            if (at.left == null) at.left = all[i]; else at.right = all[i];
        }
        return all[0];
    }

    // Level by level from the gate, with each stop's column (the gate's is 0, left one less, right one more) and
    // row. Fills the stops in the order met, and returns how many there are.
    public static int levels(SameTree.Node root, SameTree.Node[] met, int[] col, int[] row) {
        int head = 0, tail = 0;
        if (root != null) { met[tail] = root; col[tail] = 0; row[tail] = 0; tail++; }
        while (head < tail) {
            SameTree.Node s = met[head];
            steps++;
            if (s.left != null) { met[tail] = s.left; col[tail] = col[head] - 1; row[tail] = row[head] + 1; tail++; }
            if (s.right != null) { met[tail] = s.right; col[tail] = col[head] + 1; row[tail] = row[head] + 1; tail++; }
            head++;
        }
        return tail;
    }

    // The first try: find the leftmost and rightmost columns, then walk the whole tree once for every column and
    // take the stops that stand in it, top to bottom and left to right.
    public static int[][] columnsByWalking(SameTree.Node root, int n) {
        SameTree.Node[] met = new SameTree.Node[n];
        int[] col = new int[n], row = new int[n];
        int m = levels(root, met, col, row), lo = 0, hi = 0;
        for (int i = 0; i < m; i++) { lo = Math.min(lo, col[i]); hi = Math.max(hi, col[i]); }
        int[][] out = new int[hi - lo + 1][];
        for (int c = lo; c <= hi; c++) {
            int k = levels(root, met, col, row), have = 0;
            int[] take = new int[k];
            for (int i = 0; i < k; i++) if (col[i] == c) take[have++] = met[i].key;
            out[c - lo] = Arrays.copyOf(take, have);
        }
        return out;
    }

    // The turn: one walk gives every stop its column and row. Count the stops in each column, work out where each
    // column starts, and drop the stops in, in the order the walk met them, which is already top to bottom and left
    // to right. With 'byNumber', stops sharing a row and a column are put in order of their numbers.
    public static int[][] columns(SameTree.Node root, int n, boolean byNumber) {
        SameTree.Node[] met = new SameTree.Node[n];
        int[] col = new int[n], row = new int[n];
        int m = levels(root, met, col, row), lo = 0, hi = 0;
        for (int i = 0; i < m; i++) { lo = Math.min(lo, col[i]); hi = Math.max(hi, col[i]); }
        int[] count = new int[hi - lo + 1];
        for (int i = 0; i < m; i++) count[col[i] - lo]++;
        int[][] out = new int[hi - lo + 1][];
        int[][] rows = new int[hi - lo + 1][];
        for (int c = 0; c <= hi - lo; c++) { out[c] = new int[count[c]]; rows[c] = new int[count[c]]; }
        int[] filled = new int[hi - lo + 1];
        for (int i = 0; i < m; i++) {
            int c = col[i] - lo;
            rows[c][filled[c]] = row[i];
            out[c][filled[c]++] = met[i].key;
        }
        if (byNumber)
            for (int c = 0; c <= hi - lo; c++)
                for (int a = 0, b; a < out[c].length; a = b) {
                    for (b = a; b < out[c].length && rows[c][b] == rows[c][a]; b++) { }
                    Arrays.sort(out[c], a, b);
                }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        SameTree.Node ex = new SameTree.Node(3, new SameTree.Node(9),
            new SameTree.Node(20, new SameTree.Node(15), new SameTree.Node(7)));
        assert Arrays.deepEquals(columns(ex, 5, true), new int[][] {{9}, {3, 15}, {20}, {7}});
        SameTree.Node full = new SameTree.Node(1, new SameTree.Node(2, new SameTree.Node(4), new SameTree.Node(6)),
            new SameTree.Node(3, new SameTree.Node(5), new SameTree.Node(7)));
        assert Arrays.deepEquals(columns(full, 7, true), new int[][] {{4}, {2}, {1, 5, 6}, {3}, {7}});
        assert Arrays.deepEquals(columns(full, 7, false), new int[][] {{4}, {2}, {1, 6, 5}, {3}, {7}});
        assert Arrays.deepEquals(columnsByWalking(full, 7), columns(full, 7, false));
        SameTree.Node park = tour(3_000, 2026L);
        steps = 0; int[][] a = columnsByWalking(park, 3_000); long slow = steps;
        steps = 0; int[][] b = columns(park, 3_000, false); long fast = steps;
        assert Arrays.deepEquals(a, b);
        int widest = 0;
        for (int w : PreorderTraversal.levelSizes(park, 3_000)) widest = Math.max(widest, w);
        assert a.length == 87 && slow == 264_000 && fast == 3_000 && PreorderTraversal.depth(park) == 102 && widest == 83;
        SameTree.Node state = tour(200_000, 2027L);
        steps = 0; int[][] s = columns(state, 200_000, false); long one = steps;
        steps = 0; int[][] w = columnsByWalking(state, 200_000);
        assert s.length == 225 && one == 200_000 && steps == 45_200_000 && Arrays.deepEquals(s, w);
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
| How deep the tree goes | preorder-traversal | `PreorderTraversal.depth` |
| The size of each row | preorder-traversal | `PreorderTraversal.levelSizes` |
| The photo-tour tree | new | `VerticalOrderTraversal.tour` |
| Every stop with its column and row, level by level | new | `VerticalOrderTraversal.levels` |
| One walk per column, for comparison | new | `VerticalOrderTraversal.columnsByWalking` |
| The columns from one walk and a count | new | `VerticalOrderTraversal.columns` |


## What it costs

One walk and one pass of counting: 3,000 stops looked at for the park instead of 264,000, and 200,000 for the state instead of 45,200,000. The memory is a column, a row and a place for every stop, plus one count per column. Sorting stops that share a place costs a little more, but those runs are short.


## Where it came from

Listing a binary tree's nodes by vertical column, with a column number given to each node during a level-order walk, is a common programming exercise; I do not know who first set it. [label: unknown]

Placing items into groups by counting each group's size first, so that every item can be dropped straight into its place, is the idea of counting sort, described by Harold Seward in 1954. [label: documented] [src: H. H. Seward, Information sorting in the application of electronic digital computers to business operations, MIT Digital Computer Laboratory report R-232, 1954]


## Unlocked

- LC 314 Binary Tree Vertical Order Traversal · anchor
- LC 987 Vertical Order Traversal of a Binary Tree · constraint


## The hook

Back at the lost-property tent, the clerk has an idea after the range questions: write on every card the total value of that ticket and of every ticket above it. Then any range total is one card minus another. Working out each card's total from scratch walks most of the book for every card. Can one walk through the book, in the right order, fill in every card?
