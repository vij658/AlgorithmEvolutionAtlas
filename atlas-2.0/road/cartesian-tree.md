---
stop: cartesian-tree
title: Cartesian tree
class: CartesianTree
builds_on: state next-greater-element
ideas: I-A0900
borrows:
status: draft
date: 2026-12-15
---

## The scene

The producer has the takings for every minute of telethon week, 10,080 minutes from Monday midnight to Sunday night, in pence, and no two minutes took exactly the same. For the highlights reel she wants a family tree of them. The busiest minute of the week goes at the top. The busiest minute before it becomes its left child and the busiest after it its right child, and each of those is split the same way, until every minute has a place. Reading the tree left to right should give the week back in order.


## In hand

From Next greater element we have `NextGreaterElement.nextTaller`, which walks a row once with a stack and finds, for every item, the next item further along that beats it. From State we have the habit of asking what little we must keep to carry on. And from earlier trees we know a node with a left part and a right part, and that a walk of left part, node, right part reads a tree in order.


## First try

Do exactly what the producer said. Look through the whole week for the busiest minute and make it the top. Then look through the minutes before it for their busiest, and the minutes after it, and keep going on every stretch.


## The wall

On the real week that takes 147,644 comparisons, because the busiest minute tends to land somewhere in the middle. But a week whose takings rise steadily, every minute beating the one before, puts the busiest minute at the very end each time: 3,000 such minutes need 4,498,500 comparisons, and the tree is one long chain.


## The turn

Build the tree as the minutes arrive, keeping only its right-hand edge on a stack, busiest at the bottom: a new minute can only ever join that edge. When a minute arrives, pop every quieter minute off the top. The last one popped, with everything hanging from it, becomes the new minute's left part, because those minutes came before it and are all quieter. The new minute then becomes the right child of whatever busier minute is left on top, and goes on the stack itself. Each minute is pushed once and popped at most once: 30,223 steps for the week, and 5,999 for the rising 3,000 minutes.

Next greater element explains why it works. Each minute's parent is one of the two nearest busier minutes, the one before and the one after it, and always the quieter of the two. Building every parent that way, with `NextGreaterElement.nextTaller` run forwards and on the week turned round, gives exactly the same tree. Its top is Friday at 5:12 PM, £9,999.73, it is 28 levels deep, and reading it left part, node, right part gives back all 10,080 minutes in order. A minute added at the end of the week walks down the right-hand edge past the busier minutes and takes the rest of that edge as its left part.


## The tool

```java
public class CartesianTree {
    public static long steps;                            // totals compared, pushes and pops

    // A minute of the night as a node: which minute it is, and the busiest minutes before and after it below it.
    public static class Node {
        public int at;
        public Node left, right;
        public Node(int at) { this.at = at; }
    }

    // Minute totals in pence, every one different, from a fixed rule.
    public static int[] minutes(int n, long seed) {
        int[] h = new int[n];
        boolean[] used = new boolean[1_000_000];
        long x = seed;
        for (int i = 0; i < n; i++) {
            int v;
            do {
                x = x * 6364136223846793005L + 1442695040888963407L;
                v = 100 + (int) ((x >>> 33) % 999_900);
            } while (used[v]);
            used[v] = true;
            h[i] = v;
        }
        return h;
    }

    // The first try: find the busiest minute of the stretch, make it the top, and do the same for each side.
    public static Node buildBySearching(int[] h, int lo, int hi) {
        if (lo >= hi) return null;
        int best = lo;
        for (int i = lo + 1; i < hi; i++) { steps++; if (h[i] > h[best]) best = i; }
        Node top = new Node(best);
        top.left = buildBySearching(h, lo, best);
        top.right = buildBySearching(h, best + 1, hi);
        return top;
    }

    // The turn: one pass with a stack holding the right-hand edge of the tree so far, busiest at the bottom.
    // A new minute pops every quieter minute off the top; the last one popped becomes its left child,
    // and it becomes the right child of whatever is left on top.
    public static Node build(int[] h) {
        Node[] edge = new Node[h.length];
        int size = 0;
        for (int j = 0; j < h.length; j++) {
            Node node = new Node(j), last = null;
            while (size > 0) {
                steps++;
                if (h[edge[size - 1].at] > h[j]) break;
                last = edge[--size];
            }
            node.left = last;
            if (size > 0) edge[size - 1].right = node;
            edge[size++] = node;
            steps++;
        }
        return size == 0 ? null : edge[0];
    }

    // Each minute's parent read off the tree: -1 for the top.
    public static int[] parents(Node root, int n) {
        int[] p = new int[n];
        p[root.at] = -1;
        fill(root, p);
        return p;
    }

    public static void fill(Node node, int[] p) {
        if (node.left != null) { p[node.left.at] = node.at; fill(node.left, p); }
        if (node.right != null) { p[node.right.at] = node.at; fill(node.right, p); }
    }

    // The same parents from Next greater element: the nearest busier minute on each side; the parent is the quieter of the two.
    public static int[] parentsFromNearestBusier(int[] h) {
        int n = h.length;
        int[] after = NextGreaterElement.nextTaller(h);
        int[] flipped = new int[n];
        for (int i = 0; i < n; i++) flipped[i] = h[n - 1 - i];
        int[] beforeFlipped = NextGreaterElement.nextTaller(flipped);
        int[] p = new int[n];
        for (int i = 0; i < n; i++) {
            int before = beforeFlipped[n - 1 - i] < 0 ? -1 : n - 1 - beforeFlipped[n - 1 - i];
            if (before < 0) p[i] = after[i];
            else if (after[i] < 0) p[i] = before;
            else p[i] = h[before] < h[after[i]] ? before : after[i];
        }
        return p;
    }

    // Left part, the node, right part: the minutes come back in order.
    public static int inOrder(Node node, int[] out, int k) {
        if (node == null) return k;
        k = inOrder(node.left, out, k);
        out[k++] = node.at;
        return inOrder(node.right, out, k);
    }

    public static int height(Node node) {
        if (node == null) return 0;
        return 1 + Math.max(height(node.left), height(node.right));
    }

    // One more minute at the end of the night: walk down the right-hand edge past every busier minute;
    // the new minute takes the rest of that edge as its left part.
    public static Node append(Node root, int[] h, int at) {
        Node node = new Node(at);
        if (root == null || h[root.at] < h[at]) { node.left = root; return node; }
        Node edge = root;
        while (edge.right != null && h[edge.right.at] > h[at]) edge = edge.right;
        node.left = edge.right;
        edge.right = node;
        return root;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] week = minutes(10_080, 654_2026L);
        steps = 0; Node slow = buildBySearching(week, 0, week.length); long searching = steps;
        steps = 0; Node fast = build(week); long stacking = steps;
        int[] p1 = parents(slow, week.length), p2 = parents(fast, week.length), p3 = parentsFromNearestBusier(week);
        boolean same = true;
        for (int i = 0; i < week.length; i++) same &= p1[i] == p2[i] && p2[i] == p3[i];
        int[] order = new int[week.length];
        inOrder(fast, order, 0);
        boolean inOrderBack = true;
        for (int i = 0; i < week.length; i++) inOrderBack &= order[i] == i;

        int[] rising = new int[3_000];
        for (int i = 0; i < rising.length; i++) rising[i] = 1_000 + 7 * i;
        steps = 0; buildBySearching(rising, 0, rising.length); long risingSearch = steps;
        steps = 0; Node r = build(rising); long risingStack = steps;

        int[] small = {3, 2, 1, 6, 0, 5};
        Node t = build(small);
        int[] tiny = {4, 1, 3, 2, 5};                      // the tree of 4, 1, 3, 2, with 5 added at the end
        Node grown = null;
        for (int i = 0; i < tiny.length; i++) grown = append(grown, tiny, i);

        assert fast.at == 6_792 && week[fast.at] == 999_973 && height(fast) == 28;   // Friday 5:12 PM, £9,999.73
        assert searching == 147_644 && stacking == 30_223 && same && inOrderBack;
        assert r.at == 2_999 && height(r) == 3_000 && risingSearch == 4_498_500 && risingStack == 5_999;
        assert small[t.at] == 6 && small[t.left.at] == 3 && small[t.right.at] == 5;
        assert small[t.left.right.at] == 2 && small[t.right.left.at] == 0;
        assert tiny[grown.at] == 5 && tiny[grown.left.at] == 4 && tiny[grown.left.right.at] == 3;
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
| The week's minute totals | new | `CartesianTree.minutes` |
| The first try: the busiest of every stretch | new | `CartesianTree.buildBySearching` |
| One pass, keeping the right-hand edge | new | `CartesianTree.build` |
| Each minute's parent read off the tree | new | `CartesianTree.parents`, `CartesianTree.fill` |
| The nearest busier minute after each one | next-greater-element | `NextGreaterElement.nextTaller` |
| The parent as the quieter of the two nearest busier minutes | new | `CartesianTree.parentsFromNearestBusier` |
| Left part, node, right part | new | `CartesianTree.inOrder` |
| How deep the tree goes | new | `CartesianTree.height` |
| One more minute at the end | new | `CartesianTree.append` |


## What it costs

Each minute is pushed once and popped at most once, so building the tree costs about twice the number of minutes, however the takings rise and fall. The stack holds at most the whole right-hand edge. Searching stretch by stretch costs the number of minutes times the tree's depth, which is the number of minutes squared when the takings only rise.


## Where it came from

Vuillemin introduced the Cartesian tree as a way of looking at a sequence for searching problems. [label: documented] [src: J. Vuillemin, A unifying look at data structures, Communications of the ACM 23(4), 1980, pages 229 to 236]

Building it in one pass with a stack holding the right-hand edge comes from Gabow, Bentley and Tarjan, who used it for range minimum questions. [label: documented] [src: H. N. Gabow, J. L. Bentley and R. E. Tarjan, Scaling and related techniques for geometry problems, 16th Annual ACM Symposium on Theory of Computing, 1984, pages 135 to 143]


## Unlocked

- LC 654 Maximum Binary Tree · anchor
- LC 998 Maximum Binary Tree II · constraint


## The hook

The tree hides a better question. Every stretch of the week, any run of minutes, has a quietest minute, and the finance team wants the sum of those quietest takings over every possible stretch, all 50 million of them. Which stretches have a given minute as their quietest? The nearest quieter minutes on each side fence them in.
