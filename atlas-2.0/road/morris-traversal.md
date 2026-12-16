---
stop: morris-traversal
title: Morris traversal
class: MorrisTraversal
builds_on: bst-insert validate-bst
ideas: I-A0186 I-A0212
borrows:
status: draft
date: 2026-12-16
---

## The scene

A weather sensor on a hilltop keeps its last 100,000 readings in a sorted tree, each reading a node with a left and a right link, and once an hour it must send them in order down a thin radio line. The chip has room for the tree and a few spare numbers, but not much more. Most hours the readings arrive in a jumble and the tree is bushy, but on a calm day they can arrive already in falling order, and then the tree is one long chain.


## In hand

From stop 72 (binary search tree insert) the sorted tree built by walking each new key down to an empty link. From stop 152 (validate binary search tree) the walk in order that reports the keys smallest first.


## First try

Walk in order with a stack: go left as far as possible, pushing each node passed, then pop one, report it, and go to its right side. The stack holds the nodes still waiting to be reported.


## The wall

On a bushy day the stack never holds more than 10 nodes. On the calm day the tree is a chain of 100,000 nodes leaning left, and the stack must hold all 100,000 at once before the first reading goes out, far more than the chip can spare.


## The turn

Every rightmost node of a left part has an empty right link. Before going down into a left part, find its rightmost node and point that link back to the current node. The walk later reaches that node and follows the borrowed link home; finding the link already set, it knows the left part is done, reports the node, removes the link and goes right. Two pointers, no stack: 199,999 steps on the chain.


## The tool

```java
public class MorrisTraversal {
    public static long work;                             // links followed
    public static int deepest;                           // most nodes held on the stack at once

    // The first try: walk in order with a stack of the nodes still waiting to be reported, one for each
    // level of the path down from the root. The stack has room for every node, in case the tree is a chain.
    public static int[] inorderWithStack(BstInsert.Node root, int n) {
        int[] out = new int[n];
        BstInsert.Node[] stack = new BstInsert.Node[n];
        int top = 0, k = 0;
        BstInsert.Node at = root;
        deepest = 0;
        while (at != null || top > 0) {
            while (at != null) { work++; stack[top++] = at; deepest = Math.max(deepest, top); at = at.left; }
            at = stack[--top];
            out[k++] = at.key;
            at = at.right;
        }
        return out;
    }

    // The turn: before going down into a left part, find its rightmost node, whose right link is empty, and
    // point that link back to the current node. The walk later arrives there and follows the borrowed link
    // home; seeing the link already set, it knows the left part is done, reports the node, removes the link
    // and goes right. Two pointers and no stack.
    public static int[] morrisInorder(BstInsert.Node root, int n) {
        int[] out = new int[n];
        int k = 0;
        BstInsert.Node at = root;
        while (at != null) {
            if (at.left == null) { out[k++] = at.key; work++; at = at.right; continue; }
            BstInsert.Node pre = at.left;
            work++;
            while (pre.right != null && pre.right != at) { work++; pre = pre.right; }
            if (pre.right == null) { pre.right = at; at = at.left; }        // borrow the link, go down
            else { pre.right = null; out[k++] = at.key; at = at.right; }    // back home: give it back
        }
        return out;
    }

    // Recover Binary Search Tree: two keys were swapped by mistake; walk in order the Morris way, note the
    // first and second places where a key is smaller than the one before, and swap those two keys back.
    public static void recoverTree(BstInsert.Node root) {
        BstInsert.Node first = null, second = null, prev = null, at = root;
        while (at != null) {
            BstInsert.Node visit = null;
            if (at.left == null) { visit = at; }
            else {
                BstInsert.Node pre = at.left;
                while (pre.right != null && pre.right != at) pre = pre.right;
                if (pre.right == null) { pre.right = at; at = at.left; continue; }
                pre.right = null; visit = at;
            }
            if (prev != null && visit.key < prev.key) { if (first == null) first = prev; second = visit; }
            prev = visit;
            at = at.right;
        }
        int t = first.key; first.key = second.key; second.key = t;
    }

    // Binary Tree Postorder Traversal without a stack: under a stand-in root, each time a borrowed link is met
    // on the way home, report the right edge of the left part from the bottom up, by turning that edge round,
    // reading it and turning it back.
    public static int[] morrisPostorder(BstInsert.Node root, int n) {
        int[] out = new int[n];
        int[] k = new int[1];
        BstInsert.Node stand = new BstInsert.Node(0);
        stand.left = root;
        BstInsert.Node at = stand;
        while (at != null) {
            if (at.left == null) { at = at.right; continue; }
            BstInsert.Node pre = at.left;
            while (pre.right != null && pre.right != at) pre = pre.right;
            if (pre.right == null) { pre.right = at; at = at.left; }
            else { pre.right = null; reportEdge(at.left, pre, out, k); at = at.right; }
        }
        return out;
    }

    static BstInsert.Node turn(BstInsert.Node from, BstInsert.Node to) {
        BstInsert.Node prev = null, at = from;
        while (true) {
            BstInsert.Node next = at.right;
            at.right = prev;
            if (at == to) return at;
            prev = at; at = next;
        }
    }

    static void reportEdge(BstInsert.Node from, BstInsert.Node to, int[] out, int[] k) {
        BstInsert.Node end = turn(from, to);
        for (BstInsert.Node at = end; ; at = at.right) { out[k[0]++] = at.key; if (at == from) break; }
        turn(end, from);
    }

    // ---- the checks (not part of the tool)
    static BstInsert.Node node(int key, BstInsert.Node l, BstInsert.Node r) {
        BstInsert.Node x = new BstInsert.Node(key); x.left = l; x.right = r; return x;
    }

    static void post(BstInsert.Node t, int[] out, int[] k) {
        if (t == null) return;
        post(t.left, out, k); post(t.right, out, k); out[k[0]++] = t.key;
    }

    public static void selfCheck() {
        // LC 145: 1 with right child 2 whose left child is 3 gives 3, 2, 1.
        BstInsert.Node a = node(1, null, node(2, node(3, null, null), null));
        assert java.util.Arrays.equals(morrisPostorder(a, 3), new int[]{3, 2, 1});
        assert a.right.left.key == 3 && a.left == null;
        // LC 99: [1, 3, null, null, 2] becomes [3, 1, null, null, 2]; [3, 1, 4, null, null, 2] fixes 2 and 3.
        BstInsert.Node b = node(1, node(3, null, node(2, null, null)), null);
        recoverTree(b);
        assert b.key == 3 && b.left.key == 1 && b.left.right.key == 2;
        BstInsert.Node c = node(3, node(1, null, null), node(4, node(2, null, null), null));
        recoverTree(c);
        assert c.key == 2 && c.left.key == 1 && c.right.key == 4 && c.right.left.key == 3;
        // The sensor's tree: 100,000 readings in their arrival order.
        int n = 100_000;
        BstInsert.Node t = BstInsert.treeOf(BstInsert.arrivals(n));
        work = 0; int[] s = inorderWithStack(t, n); long stackWork = work; int stackDeep = deepest;
        work = 0; int[] m = morrisInorder(t, n); long morrisWork = work;
        assert java.util.Arrays.equals(s, m) && s[0] == 1 && s[n - 1] == n;
        assert java.util.Arrays.equals(morrisInorder(t, n), m);             // the tree is left as it was
        int[] p1 = new int[n], p2 = morrisPostorder(t, n);
        post(t, p1, new int[1]);
        assert java.util.Arrays.equals(p1, p2);
        // Readings that arrive already sorted make a chain as deep as it is long.
        BstInsert.Node chain = new BstInsert.Node(1), end = chain;
        for (int i = 2; i <= n; i++) { end.right = new BstInsert.Node(i); end = end.right; }
        BstInsert.Node lchain = new BstInsert.Node(n);
        end = lchain;
        for (int i = n - 1; i >= 1; i--) { end.left = new BstInsert.Node(i); end = end.left; }
        work = 0; int[] cs = inorderWithStack(lchain, n); long chainWork = work; int chainDeep = deepest;
        work = 0; int[] cm = morrisInorder(lchain, n); long chainMorris = work;
        assert java.util.Arrays.equals(cs, cm) && java.util.Arrays.equals(morrisInorder(chain, n), cs);
        assert stackWork == 100_000 && stackDeep == 10 && morrisWork == 282_260;
        assert chainWork == 100_000 && chainDeep == 100_000 && chainMorris == 199_999;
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
| The nodes and the tree from arrivals | bst-insert | `BstInsert.treeOf` |
| The readings in their arrival order | bst-insert | `BstInsert.arrivals` |
| First try: a stack of waiting nodes | new | `MorrisTraversal.inorderWithStack` |
| Borrowed links in place of a stack | new | `MorrisTraversal.morrisInorder` |
| Two swapped keys put back | new | `MorrisTraversal.recoverTree` |
| Postorder by turning each right edge round | new | `MorrisTraversal.morrisPostorder` |


## What it costs

Each link is followed at most a few times, once to set a borrowed link and once to remove it, so time in step with the nodes, and only two or three pointers of space. The tree is changed during the walk and left as it was at the end.


## Where it came from

The threaded walk that borrows empty right links is due to Joseph Morris [label: documented] [src: J. M. Morris, Traversing binary trees simply and cheaply, Information Processing Letters 9(5), 1979].


## Unlocked

- LC 99 Recover Binary Search Tree · anchor
- LC 145 Binary Tree Postorder Traversal · anchor


## The hook

A student has a strand of 1,000 letters and a marker of 8 letters, and wants the number of ways the marker can be picked out of the strand in order, skipping any letters between. Listing every way takes far too long when the ways run into the trillions. Can a table over the two strings count them without listing a single one?
