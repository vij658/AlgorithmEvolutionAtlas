---
stop: validate-bst
title: Validate BST
class: ValidateBst
builds_on: bst-insert preorder-traversal
ideas: I-A0203 I-A0208 I-A0204
borrows: List ArrayList Arrays
status: draft
date: 2026-12-15
---

## The scene

The members' search tree holds 100,000 member numbers, put in as people joined, and it stands 39 cards tall; member 67,108 sits at the top. While testing, a volunteer edited it by hand and changed one card deep on the left, the largest number there, from 67,107 to 67,109. Is the tree still a search tree? The web team also has two jobs waiting on the same tree: find the tenth smallest member number, and rebuild the whole tree on a new server from two lists the old one can print, the cards top first and the cards in order.


## In hand

From BST insert: a search tree, where every card's smaller numbers hang to its left and larger ones to its right, and the in-order walk, left part then the card then the right part, which reads a search tree in sorted order. From Preorder traversal: the walk that writes a card before everything below it.


## First try

Check every card against its own two children: the left child must be smaller and the right child larger. That takes one look per card, 100,000 in all, and it says the volunteer's tree is fine.


## The wall

It is not fine. The edited card, 67,109, is larger than its parent, so it passes, but it sits on the left of the top card, 67,108, where every number must be smaller. A card answers to every card above it, not just its parent. Checking each card against every card below it does catch the edit, but on the good tree it costs 1,979,896 looks, and on a tall tree of 3,000 cards put in almost in order it costs 4,498,500.


## The turn

Walk down once and carry the range that the cards above allow. The top card may be anything. Going left from a card lowers the ceiling to that card's number; going right raises the floor to it. A card is fine when it lies strictly inside its range, and its own range already sums up every card above it, so each card is looked at once. The in-order walk gives the same verdict from the other side: a search tree read in order must rise strictly. Reading in order also finds the tenth smallest number by stopping at the tenth card. And the two printed lists rebuild the tree: the first card of the top-first list is the top, and its place in the in-order list, read from a table of places, splits the rest into the left part and the right part, each rebuilt the same way.


## The tool

```java
public class ValidateBst {
    public static long steps;                            // cards looked at

    // Member numbers 0..n-1 in a shuffled order, as they joined.
    public static int[] joinOrder(int n, long seed) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        long x = seed;
        for (int i = n - 1; i > 0; i--) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int k = (int) ((x >>> 33) % (i + 1));
            int t = a[i]; a[i] = a[k]; a[k] = t;
        }
        return a;
    }

    // The first try: every card checked against its own two children only.
    public static boolean childrenInOrder(BstInsert.Node t) {
        if (t == null) return true;
        steps++;
        if (t.left != null && t.left.key >= t.key) return false;
        if (t.right != null && t.right.key <= t.key) return false;
        return childrenInOrder(t.left) && childrenInOrder(t.right);
    }

    // A correct but slow check: every card against every card below it.
    public static boolean validByCheckingBelow(BstInsert.Node t) {
        if (t == null) return true;
        if (!allBelow(t.left, t.key, true) || !allBelow(t.right, t.key, false)) return false;
        return validByCheckingBelow(t.left) && validByCheckingBelow(t.right);
    }

    public static boolean allBelow(BstInsert.Node t, int key, boolean smaller) {
        if (t == null) return true;
        steps++;
        if (smaller ? t.key >= key : t.key <= key) return false;
        return allBelow(t.left, key, smaller) && allBelow(t.right, key, smaller);
    }

    // The turn: walk down carrying the range the cards above allow. Going left lowers the ceiling to this card,
    // going right raises the floor to it. Every card is checked once, against everything above it at once.
    public static boolean valid(BstInsert.Node t, long floor, long ceiling) {
        if (t == null) return true;
        steps++;
        if (t.key <= floor || t.key >= ceiling) return false;
        return valid(t.left, floor, t.key) && valid(t.right, t.key, ceiling);
    }

    public static boolean valid(BstInsert.Node t) { return valid(t, Long.MIN_VALUE, Long.MAX_VALUE); }

    // The same answer from the other side: a search tree read in order must rise strictly.
    public static boolean validInOrder(BstInsert.Node t) {
        java.util.List<Integer> keys = new java.util.ArrayList<>();
        BstInsert.inorder(t, keys);
        for (int i = 1; i < keys.size(); i++) if (keys.get(i) <= keys.get(i - 1)) return false;
        return true;
    }

    // The k-th smallest member number: walk in order and stop at the k-th card. done[0] counts cards met.
    public static int kthSmallest(BstInsert.Node t, int k, int[] done) {
        if (t == null) return -1;
        int left = kthSmallest(t.left, k, done);
        if (left >= 0) return left;
        steps++;
        if (++done[0] == k) return t.key;
        return kthSmallest(t.right, k, done);
    }

    // Write the cards top first, left side before right: the preorder.
    public static void preorder(BstInsert.Node t, int[] out, int[] done) {
        if (t == null) return;
        out[done[0]++] = t.key;
        preorder(t.left, out, done);
        preorder(t.right, out, done);
    }

    // Rebuild a tree from its preorder and its in-order list. The next preorder card is the top of the part being
    // built; its place in the in-order list, found in one step from a table of places, splits that part in two.
    public static BstInsert.Node rebuild(int[] pre, int[] place, int lo, int hi, int[] next) {
        if (lo > hi) return null;
        steps++;
        BstInsert.Node t = new BstInsert.Node(pre[next[0]++]);
        int at = place[t.key];
        t.left = rebuild(pre, place, lo, at - 1, next);
        t.right = rebuild(pre, place, at + 1, hi, next);
        return t;
    }

    public static BstInsert.Node fromOrders(int[] pre, int[] in, int largestKey) {
        int[] place = new int[largestKey + 1];
        for (int i = 0; i < in.length; i++) place[in[i]] = i;
        return rebuild(pre, place, 0, in.length - 1, new int[1]);
    }

    // ---- the checks (not part of the tool)
    public static BstInsert.Node node(int key, BstInsert.Node left, BstInsert.Node right) {
        BstInsert.Node t = new BstInsert.Node(key);
        t.left = left; t.right = right;
        return t;
    }

    public static void selfCheck() {
        int n = 100_000;
        BstInsert.Node members = BstInsert.treeOf(joinOrder(n, 98_2026L));
        int height = BstInsert.height(members);

        // The volunteer's edit: deep on the left, a card's number is changed to one larger than the top card's.
        BstInsert.Node deep = members.left;
        while (deep.right != null) deep = deep.right;
        int was = deep.key;
        deep.key = members.key + 1;
        steps = 0; boolean local = childrenInOrder(members); long localSteps = steps;
        steps = 0; boolean slow = validByCheckingBelow(members); long slowSteps = steps;
        steps = 0; boolean fast = valid(members); long fastSteps = steps;
        boolean inOrder = validInOrder(members);
        deep.key = was;
        steps = 0; boolean slowOk = validByCheckingBelow(members); long slowOkSteps = steps;
        steps = 0; boolean fastOk = valid(members); long fastOkSteps = steps;

        int[] almostSorted = new int[3_000];
        for (int i = 0; i < 3_000; i++) almostSorted[i] = i;
        BstInsert.Node tall = BstInsert.treeOf(almostSorted);
        steps = 0; boolean tallSlow = validByCheckingBelow(tall); long tallSlowSteps = steps;
        steps = 0; boolean tallFast = valid(tall); long tallFastSteps = steps;

        steps = 0; int tenth = kthSmallest(members, 10, new int[1]); long kthSteps = steps;
        int[] pre = new int[n], in = new int[n];
        preorder(members, pre, new int[1]);
        java.util.List<Integer> keys = new java.util.ArrayList<>();
        BstInsert.inorder(members, keys);
        for (int i = 0; i < n; i++) in[i] = keys.get(i);
        steps = 0; BstInsert.Node back = fromOrders(pre, in, n - 1); long rebuildSteps = steps;
        int[] pre2 = new int[n];
        preorder(back, pre2, new int[1]);

        assert height == 39 && members.key == 67_108 && was == 67_107;
        assert local && !slow && !fast && !inOrder && localSteps == 100_000 && slowSteps == 67_108 && fastSteps == 67_109;
        assert slowOk && fastOk && slowOkSteps == 1_979_896 && fastOkSteps == 100_000;
        assert tallSlow && tallFast && tallSlowSteps == 4_498_500 && tallFastSteps == 3_000;
        assert tenth == 9 && kthSteps == 10;
        assert rebuildSteps == 100_000 && java.util.Arrays.equals(pre, pre2) && BstInsert.height(back) == 39;

        BstInsert.Node a = node(2, node(1, null, null), node(3, null, null));
        BstInsert.Node b = node(5, node(1, null, null), node(4, node(3, null, null), node(6, null, null)));
        assert valid(a) && !valid(b) && validInOrder(a) && !validInOrder(b);
        BstInsert.Node c = node(3, node(1, null, node(2, null, null)), node(4, null, null));
        BstInsert.Node d = node(5, node(3, node(2, node(1, null, null), null), node(4, null, null)), node(6, null, null));
        assert kthSmallest(c, 1, new int[1]) == 1 && kthSmallest(d, 3, new int[1]) == 3;
        BstInsert.Node e = fromOrders(new int[] {3, 9, 20, 15, 7}, new int[] {9, 3, 15, 20, 7}, 20);
        assert e.key == 3 && e.left.key == 9 && e.right.key == 20 && e.right.left.key == 15 && e.right.right.key == 7;
        assert e.left.left == null && e.left.right == null;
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
| The members as they joined | new | `ValidateBst.joinOrder` |
| Build the tree and measure its height | bst-insert | `BstInsert.treeOf`, `BstInsert.height` |
| The first try: each card against its children | new | `ValidateBst.childrenInOrder` |
| Each card against every card below it | new | `ValidateBst.validByCheckingBelow`, `ValidateBst.allBelow` |
| Walk down carrying the allowed range | new | `ValidateBst.valid` |
| Read in order and check it rises | bst-insert | `BstInsert.inorder` |
| The in-order check | new | `ValidateBst.validInOrder` |
| The k-th smallest: stop the in-order walk at card k | new | `ValidateBst.kthSmallest` |
| The cards top first | new | `ValidateBst.preorder` |
| Rebuild from the two lists | new | `ValidateBst.fromOrders`, `ValidateBst.rebuild` |


## What it costs

Carrying the range looks at each card once: 100,000 looks to pass the good tree and 3,000 for the tall one, against 1,979,896 and 4,498,500 by checking below. On the edited tree it stops at the bad card after 67,109 looks. The tenth smallest number, 9, takes 10 looks, and the rebuild takes one step per card, 100,000, giving the same tree, 39 cards tall.


## Where it came from

Checking a binary search tree by passing down the range of keys its ancestors allow is a standard textbook exercise; I know of no first source. [label: unknown]

That a binary tree with distinct keys is fixed by its preorder and inorder lists together is a classical fact about tree traversals, set as an exercise in Knuth's treatment of trees. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 1: Fundamental Algorithms, Addison-Wesley, 1968, section 2.3.1]


## Unlocked

- LC 98 Validate Binary Search Tree · anchor
- LC 105 Construct Binary Tree from Preorder and Inorder Traversal · anchor
- LC 230 Kth Smallest Element in a BST · anchor
- LC 889 Construct Binary Tree from Preorder and Postorder Traversal · structure
- LC 1373 Maximum Sum BST in Binary Tree · combo
- LC 1932 Merge BSTs to Create Single BST · combo
- LC 333 Largest BST Subtree · combo


## The hook

The newsletter's puzzle corner asks for the numbers whose only prime factors are 2, 3 and 5, in order: 1, 2, 3, 4, 5, 6, 8, 9, 10, 12 and so on. What is the 1,500th? Testing every whole number in turn for those factors works, but the numbers thin out fast. Could the list be built from itself instead, each new number being 2, 3 or 5 times one already on it?
