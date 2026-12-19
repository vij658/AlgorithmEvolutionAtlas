---
stop: treap
title: Treap
class: Treap
builds_on: bst-insert binary-heap
ideas: I-A0243
borrows:
status: draft
date: 2026-12-16
---

## The scene

A ticket office records 200,000 booking numbers as they come in. Each number is ten past the last one plus up to 39 more, so they mostly rise but now and then come slightly out of order. After every booking, a clerk asks how many bookings so far have a number below some value, and the office must answer at once. That makes 200,000 bookings and 200,000 questions, and the answers add up to 9,990,055,913.


## In hand

From stop 72 (BST insert) a search tree: smaller numbers down the left, larger down the right, and a new card hung where the walk falls off. From stop 77 (binary heap) an item that rises past its parent while it beats it.


## First try

Keep the bookings in a plain search tree, with a count on each card of the cards below it. A question walks down from the top, adding up the counts on the left whenever the walk turns right.


## The wall

Rising numbers keep hanging new cards on the right, so the tree becomes a long line. After only 20,000 bookings it is 12,110 cards deep, and those bookings and questions take 181,005,665 steps. The steps grow with the square of the bookings, so all 200,000 would need about 18 billion.


## The turn

Give each card a random priority when it arrives, and keep the priorities in heap order: no card above one with a higher priority. Hang the new card where the search tree says, then turn it up past its parent while its priority wins, as an item rises in a heap. The search order never changes, and the random priorities keep the tree bushy whatever order the numbers come in: all 200,000 bookings leave it 44 cards deep and take 6,736,188 steps.


## The tool

```java
public class Treap {
    public static long steps;                            // cards stepped through

    // A booking on a card: its number, a random priority, how many cards hang below it counting itself.
    public static class Node {
        public int key, size = 1;
        public long priority;
        public Node left, right;
        public Node(int key, long priority) { this.key = key; this.priority = priority; }
    }

    static int size(Node n) { return n == null ? 0 : n.size; }

    static void fix(Node n) { n.size = 1 + size(n.left) + size(n.right); }

    // The first try: the plain search tree of stop 72, with a count of cards below each card kept up on the
    // way down. The tree's shape is whatever the arrival order makes it.
    public static Node insertPlain(Node root, int key) {
        Node made = new Node(key, 0);
        if (root == null) return made;
        Node at = root;
        while (true) {
            steps++;
            at.size++;
            if (key < at.key) { if (at.left == null) { at.left = made; return root; } at = at.left; }
            else { if (at.right == null) { at.right = made; return root; } at = at.right; }
        }
    }

    static Node turnRight(Node n) { Node l = n.left; n.left = l.right; l.right = n; fix(n); fix(l); return l; }

    static Node turnLeft(Node n) { Node r = n.right; n.right = r.left; r.left = n; fix(n); fix(r); return r; }

    // The turn: hang the card where the search tree says, then turn it upwards while its priority beats its
    // parent's, as an item rises in stop 77's heap. Search order stays; the random priorities keep it bushy.
    public static Node insert(Node root, int key, long priority) {
        if (root == null) return new Node(key, priority);
        steps++;
        if (key < root.key) {
            root.left = insert(root.left, key, priority);
            if (root.left.priority > root.priority) root = turnRight(root);
        } else {
            root.right = insert(root.right, key, priority);
            if (root.right.priority > root.priority) root = turnLeft(root);
        }
        fix(root);
        return root;
    }

    // How many bookings are below x: walk down, adding the left side and the card each time the walk goes right.
    public static int countBelow(Node root, int x) {
        int count = 0;
        for (Node at = root; at != null; ) {
            steps++;
            if (at.key < x) { count += size(at.left) + 1; at = at.right; }
            else at = at.left;
        }
        return count;
    }

    // The deepest card, walked without recursion so a long line of cards is fine.
    public static int depth(Node root) {
        if (root == null) return 0;
        Node[] row = {root};
        int levels = 0;
        while (row.length > 0) {
            levels++;
            int next = 0;
            for (Node n : row) next += (n.left != null ? 1 : 0) + (n.right != null ? 1 : 0);
            Node[] below = new Node[next];
            int k = 0;
            for (Node n : row) { if (n.left != null) below[k++] = n.left; if (n.right != null) below[k++] = n.right; }
            row = below;
        }
        return levels;
    }

    // ---- the checks (not part of the tool)
    static long seed;

    static long next() {
        seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
        return seed >>> 1;
    }

    static boolean heapOrdered(Node n) {
        if (n == null) return true;
        if (n.left != null && n.left.priority > n.priority) return false;
        if (n.right != null && n.right.priority > n.priority) return false;
        return heapOrdered(n.left) && heapOrdered(n.right);
    }

    public static void selfCheck() {
        seed = 3526;
        Node t = null, p = null;
        int[] keys = new int[2000];
        for (int i = 0; i < 2000; i++) {
            keys[i] = (int) (next() % 5000);
            t = insert(t, keys[i], next());
            p = insertPlain(p, keys[i]);
        }
        assert heapOrdered(t) && size(t) == 2000;
        for (int x = -1; x <= 5001; x += 7) {
            int truth = 0;
            for (int k : keys) if (k < x) truth++;
            assert countBelow(t, x) == truth && countBelow(p, x) == truth;
        }
        // The plain tree grows to the same depth as stop 72's tree from the same distinct numbers.
        int[] few = {5, 3, 8, 1, 4, 9, 2, 7, 6};
        Node q = null;
        for (int k : few) q = insertPlain(q, k);
        int plainDepth = depth(q), stop72Depth = BstInsert.height(BstInsert.treeOf(few));
        assert plainDepth == stop72Depth && plainDepth == 4;
        // The scene: 200,000 bookings, each number ten past the last plus up to 39, asked after each booking.
        int n = 200_000;
        int[] book = new int[n], ask = new int[n];
        seed = 3526;
        for (int i = 0; i < n; i++) { book[i] = 10 * i + (int) (next() % 40); ask[i] = (int) (next() % (10L * (i + 1))); }
        int m = 20_000;
        steps = 0;
        p = null;
        long plainAnswers = 0;
        for (int i = 0; i < m; i++) { p = insertPlain(p, book[i]); plainAnswers += countBelow(p, ask[i]); }
        long plainSteps = steps;
        steps = 0;
        t = null;
        long treapAnswers = 0, treapSmall = 0, treapSmallSteps = 0;
        seed = 1;
        for (int i = 0; i < n; i++) {
            t = insert(t, book[i], next());
            treapAnswers += countBelow(t, ask[i]);
            if (i == m - 1) { treapSmall = treapAnswers; treapSmallSteps = steps; }
        }
        assert plainSteps == 181005665 && depth(p) == 12110 && plainAnswers == treapSmall;
        assert treapSmallSteps == 561068 && steps == 6736188 && depth(t) == 44 && treapAnswers == 9990055913L;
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
| Plain search tree, a new card hung where the walk falls off | bst-insert | `BstInsert.treeOf` |
| First try: plain tree with counts on the cards | new | `Treap.insertPlain` |
| Card hung, then turned up while its priority wins | new | `Treap.insert` |
| Bookings below a value, counted on the way down | new | `Treap.countBelow` |


## What it costs

With random priorities the average card sits about 2 times the natural log of n deep, so each booking or question takes about log n steps on average, and the tree keeps one card per booking.


## Where it came from

Raimund Seidel and Cecilia Aragon named the treap, a search tree kept in heap order by random priorities [label: documented] [src: R. Seidel and C. R. Aragon, Randomized search trees, Algorithmica 16, 1996].


## Unlocked

- LC 3526 Range XOR Queries with Subarray Reversals · anchor


## The hook

Two shops each sell 100,000 kinds of item, with prices in whole cents up to 100,000. For every possible total, how many ways can one item from each shop add up to it? Pairing every item with every other is 10 billion pairs. Is there a shortcut through the totals themselves?
