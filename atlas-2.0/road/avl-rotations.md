---
stop: avl-rotations
title: AVL rotations
class: AvlRotations
builds_on: bst-insert preorder-traversal validate-bst
ideas: I-A0241 I-A0250
borrows: List, ArrayList, TreeSet, Arrays
status: draft
date: 2026-12-15
---

## The scene

The lost-property desk now hands out its tickets in counting order: 1, 2, 3 and on, one per item. Each ticket goes into the search tree from the tent, so a claim can be found by going left or right. But a new ticket is always the largest so far, so it always hangs to the right of the last one. After 5,000 items the tree is a single line 5,000 cards deep. The regional desk issues a million tickets a season, and its clerks also ask which ticket is the 765,432nd and how many tickets are below a given number.


## In hand

- **BST insert** (`BstInsert`): walk down from the top card, left for smaller and right for larger, and hang the new card where the walk falls off; `inorderWithStack` reads the cards in sorted order and `height` measures the tree.
- **Validate BST** (`ValidateBst`): `valid` checks that every card lies inside the range the cards above allow, and `kthSmallest` walks the cards in order to the kth.
- **Preorder traversal** (`PreorderTraversal`): a card first, then everything below it.
- Through them, **recursion** (`Recursion`) and **classic binary search** (`ClassicBinarySearch`).


## First try

Insert each ticket as the tent did. With tickets in counting order every walk goes right to the bottom, so the tree for 5,000 tickets is 5,000 cards tall and took 12,497,500 steps to build. A tidier idea: after each new ticket, read the cards in sorted order and rebuild the tree as low as it can go, middle ticket on top, as binary search would. That keeps the height at 13.


## The wall

Rebuilding reads and remakes every card each time, so the 5,000 tickets took 12,559,309 steps, no better than the line. The low shape was right but it was bought by redoing the whole tree for one new card. A million tickets would take hundreds of billions of steps either way. What is missing is a way to lower one small part of the tree without touching the rest.


## The turn

Turn the tree at one card. If a card's left side is two levels taller than its right, let its left child rise: the old top becomes the child's right child, and the child's old right part moves across to be the old top's left part. Sorted order is unchanged and only three arrows move. Each card keeps its height, and after inserting, the cards on the way back up are checked and turned where the sides differ by two. When the tall side bends the other way, turn the child first to straighten it.


## The tool

```java
public class AvlRotations {
    public static long steps;                          // cards stepped through, rebuilt or turned, to count the work

    // A ticket's card, which also remembers how tall its part of the tree is and how many cards it holds.
    public static class Node {
        public int key, height = 1, size = 1;
        public Node left, right;
        public Node(int key) { this.key = key; }
    }

    static int height(Node n) { return n == null ? 0 : n.height; }
    static int size(Node n) { return n == null ? 0 : n.size; }

    static Node fix(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
        n.size = 1 + size(n.left) + size(n.right);
        return n;
    }

    // Second try: after every new ticket, rebuild the whole tree as low as it can be, from its sorted order.
    public static BstInsert.Node insertAndRebuild(BstInsert.Node root, int key) {
        root = BstInsert.insert(root, key);
        java.util.List<Integer> sorted = BstInsert.inorderWithStack(root);
        steps += sorted.size();
        return lowest(sorted, 0, sorted.size() - 1);
    }

    static BstInsert.Node lowest(java.util.List<Integer> sorted, int lo, int hi) {
        if (lo > hi) return null;
        int mid = (lo + hi) >>> 1;
        BstInsert.Node n = new BstInsert.Node(sorted.get(mid));
        n.left = lowest(sorted, lo, mid - 1);
        n.right = lowest(sorted, mid + 1, hi);
        return n;
    }

    // The turn: a rotation. The left child rises, the old top becomes its right child,
    // and the child's old right part moves across. Sorted order is unchanged; three arrows move.
    public static Node rotateRight(Node top) {
        steps++;
        Node up = top.left;
        top.left = up.right;
        up.right = top;
        fix(top);
        return fix(up);
    }

    public static Node rotateLeft(Node top) {
        steps++;
        Node up = top.right;
        top.right = up.left;
        up.left = top;
        fix(top);
        return fix(up);
    }

    // Insert as in a plain search tree, then on the way back up, turn any card whose two sides differ by two.
    public static Node insert(Node n, int key) {
        if (n == null) return new Node(key);
        steps++;
        if (key < n.key) n.left = insert(n.left, key);
        else if (key > n.key) n.right = insert(n.right, key);
        else return n;
        fix(n);
        int lean = height(n.left) - height(n.right);
        if (lean > 1) {
            if (key > n.left.key) n.left = rotateLeft(n.left);     // the bent case: straighten first
            return rotateRight(n);
        }
        if (lean < -1) {
            if (key < n.right.key) n.right = rotateRight(n.right);
            return rotateLeft(n);
        }
        return n;
    }

    public static int treeHeight(Node n) { return height(n); }

    // With sizes on the cards, the kth smallest ticket is found walking down once.
    public static int kth(Node n, int k) {
        while (n != null) {
            steps++;
            int left = size(n.left);
            if (k <= left) n = n.left;
            else if (k == left + 1) return n.key;
            else { k -= left + 1; n = n.right; }
        }
        return -1;
    }

    // How many tickets are smaller than key: add the left sizes passed on the way down.
    public static int rank(Node n, int key) {
        int smaller = 0;
        while (n != null) {
            steps++;
            if (key <= n.key) n = n.left;
            else { smaller += size(n.left) + 1; n = n.right; }
        }
        return smaller;
    }

    public static void collect(Node n, java.util.List<Integer> out) {
        if (n == null) return;
        collect(n.left, out);
        out.add(n.key);
        collect(n.right, out);
    }

    // The same tree as plain cards, to check it with the search-tree test from before.
    public static BstInsert.Node asPlain(Node n) {
        if (n == null) return null;
        BstInsert.Node p = new BstInsert.Node(n.key);
        p.left = asPlain(n.left);
        p.right = asPlain(n.right);
        return p;
    }

    // The kth smallest distinct value below each asked node of a tree: each node's values are its parts'
    // values together with its own. Pour the smaller tree into the larger, so each value moves few times.
    public static int[] kthDistinctBelow(int[] parent, int[] value, int[][] asks) {
        int n = parent.length;
        int[] count = new int[n];
        for (int i = 1; i < n; i++) count[parent[i]]++;
        int[][] kids = new int[n][];
        for (int i = 0; i < n; i++) kids[i] = new int[count[i]];
        int[] fill = new int[n];
        for (int i = 1; i < n; i++) kids[parent[i]][fill[parent[i]]++] = i;
        int[] order = new int[n];
        int filled = 1;
        for (int i = 0; i < filled; i++) for (int k : kids[order[i]]) order[filled++] = k;
        java.util.List<java.util.List<int[]>> askedAt = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) askedAt.add(new java.util.ArrayList<>());
        for (int q = 0; q < asks.length; q++) askedAt.get(asks[q][0]).add(new int[] {asks[q][1], q});
        Node[] tree = new Node[n];
        int[] answer = new int[asks.length];
        for (int i = n - 1; i >= 0; i--) {
            int v = order[i];
            Node t = insert(null, value[v]);
            for (int k : kids[v]) {
                Node a = t, b = tree[k];
                if (size(a) < size(b)) { Node s = a; a = b; b = s; }
                java.util.List<Integer> small = new java.util.ArrayList<>();
                collect(b, small);
                for (int x : small) a = insert(a, x);
                t = a;
                tree[k] = null;
            }
            tree[v] = t;
            for (int[] q : askedAt.get(v)) answer[q[1]] = q[0] <= size(t) ? kth(t, q[0]) : -1;
        }
        return answer;
    }

    // ---- the checks (not part of the tool)
    static boolean balanced(Node n) {
        if (n == null) return true;
        return Math.abs(height(n.left) - height(n.right)) <= 1 && balanced(n.left) && balanced(n.right)
            && n.height == 1 + Math.max(height(n.left), height(n.right)) && n.size == 1 + size(n.left) + size(n.right);
    }

    public static void selfCheck() {
        Node t = null;
        for (int k = 1; k <= 7; k++) t = insert(t, k);
        assert t.key == 4 && treeHeight(t) == 3;
        assert ValidateBst.valid(asPlain(t));
        long s = 7;
        for (int round = 0; round < 20; round++) {
            Node r = null;
            java.util.TreeSet<Integer> want = new java.util.TreeSet<>();
            int n = 1 + round * 13;
            for (int i = 0; i < n; i++) {
                s = (s * 1103515245L + 12345L) & 0x7fffffffL;
                int k = (int) (s % 200);
                r = insert(r, k);
                want.add(k);
            }
            assert balanced(r) && ValidateBst.valid(asPlain(r));
            java.util.List<Integer> got = new java.util.ArrayList<>();
            collect(r, got);
            assert got.equals(new java.util.ArrayList<>(want));
            int i = 1;
            for (int k : want) {
                assert kth(r, i) == k && rank(r, k) == i - 1;
                assert ValidateBst.kthSmallest(asPlain(r), i, new int[1]) == k;
                i++;
            }
            assert kth(r, want.size() + 1) == -1;
        }
        BstInsert.Node plain = null;
        for (int k = 1; k <= 50; k++) plain = insertAndRebuild(plain, k);
        assert BstInsert.height(plain) == 6;
        int[] parent = {-1, 0, 0, 1, 1, 2};
        int[] value = {5, 3, 5, 1, 3, 9};
        int[] got = kthDistinctBelow(parent, value, new int[][] {{0, 1}, {0, 4}, {0, 5}, {1, 2}, {1, 3}, {2, 2}, {5, 1}});
        assert java.util.Arrays.equals(got, new int[] {1, 9, -1, 3, -1, 9, 9});
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[] counting = new int[5000];
        for (int i = 0; i < counting.length; i++) counting[i] = i + 1;
        BstInsert.steps = 0;
        BstInsert.Node line = BstInsert.treeOf(counting);
        System.out.println("5000 tickets in counting order, plain tree: height " + BstInsert.height(line) + ", "
            + BstInsert.steps + " steps");
        steps = 0;
        BstInsert.steps = 0;
        BstInsert.Node rebuilt = null;
        for (int k : counting) rebuilt = insertAndRebuild(rebuilt, k);
        System.out.println("rebuilt after every ticket: height " + BstInsert.height(rebuilt) + ", "
            + (steps + BstInsert.steps) + " steps");
        steps = 0;
        Node avl = null;
        for (int k : counting) avl = insert(avl, k);
        System.out.println("turned as it grows: height " + treeHeight(avl) + ", " + steps + " steps");
        steps = 0;
        avl = null;
        long t = System.nanoTime();
        for (int k = 1; k <= 1_000_000; k++) avl = insert(avl, k);
        long built = steps;
        System.out.println("1000000 tickets: height " + treeHeight(avl) + ", " + built + " steps, "
            + (System.nanoTime() - t) / 1_000_000 + " ms");
        steps = 0;
        int k = kth(avl, 765_432);
        System.out.println("the 765432nd ticket: " + k + " after " + steps + " steps; tickets below 500000: "
            + rank(avl, 500_000));
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Insert into a plain tree | bst-insert | `BstInsert.insert` |
| A plain tree from tickets | bst-insert | `BstInsert.treeOf` |
| The cards in sorted order | bst-insert | `BstInsert.inorderWithStack` |
| How tall a plain tree is | bst-insert | `BstInsert.height` |
| Is it still a search tree | validate-bst | `ValidateBst.valid` |
| The kth card, walking in order | validate-bst | `ValidateBst.kthSmallest` |
| Second try: rebuild after every ticket | new | `AvlRotations.insertAndRebuild` |
| Turn right at a card | new | `AvlRotations.rotateRight` |
| Turn left at a card | new | `AvlRotations.rotateLeft` |
| Insert and turn on the way back up | new | `AvlRotations.insert` |
| How tall the tree is | new | `AvlRotations.treeHeight` |
| The kth ticket from the sizes | new | `AvlRotations.kth` |
| How many tickets are smaller | new | `AvlRotations.rank` |
| The cards in sorted order | new | `AvlRotations.collect` |
| The same tree as plain cards | new | `AvlRotations.asPlain` |
| The kth distinct value below each node | new | `AvlRotations.kthDistinctBelow` |


## What it costs

An insert walks down once and turns at most twice on the way back, so it takes about log n steps. The 5,000 tickets in counting order took 61,796 steps and the tree stayed 13 tall, the same height as rebuilding. A million tickets took 19,951,405 steps and about 135 milliseconds, and the tree was 20 tall. With each card also counting the cards below it, the 765,432nd ticket was found in 17 steps, where walking in order would pass 765,431 cards. Each card carries two more numbers.


## Where it came from

Georgy Adelson-Velsky and Evgenii Landis published the height-balanced tree and its rotations, which is why it is called the AVL tree [label: documented] [src: G. M. Adelson-Velsky and E. M. Landis, An algorithm for the organization of information, Doklady Akademii Nauk SSSR 146, 1962].

Keeping subtree sizes on the nodes to find the kth item and the rank of an item is set out as the order-statistic tree in the standard textbook [label: documented] [src: T. H. Cormen, C. E. Leiserson, R. L. Rivest and C. Stein, Introduction to Algorithms, MIT Press, chapter on augmenting data structures].


## Unlocked

- LC 3590 Kth Smallest Path XOR Sum · anchor


## The hook

The desk's neighbour is the prize stall, which pays out in tokens worth 2, 3, 6 and 7. A child holding a voucher for exactly 7 wants to see every way to spend it, and the stall keeper wants the list without the same handful written twice in a different order: 2 and 2 and 3 is the same as 3 and 2 and 2. Trying choices one after another has met us before. How should the choices be ordered so each handful appears once?
