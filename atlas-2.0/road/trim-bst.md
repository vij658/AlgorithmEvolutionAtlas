---
stop: trim-bst
title: Trim BST
class: TrimBst
builds_on: bst-insert
ideas: I-A0216
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

The parts depot is being split in two. Only part numbers from 2,000,000 to 5,000,000 stay here, and the rest move to the new depot across town. The clerk's catalogue is a search tree of 99,438 part numbers, and after the split it must hold only the 33,278 numbers in range and still answer searches the same way. The movers arrive tomorrow morning, and the catalogue has to be ready before the first customer comes to the window and asks for a part.


## In hand

From stop 72 (BST insert) the search tree of numbers, the walk down that goes left for smaller and right for larger, and the walk in order that lists every number from smallest to largest.


## First try

List every number in order, and for each number outside the range walk down from the top and delete it, as a clerk would take out one card at a time, mending the tree after each removal.


## The wall

Two thirds of the catalogue leaves, 66,160 numbers, and each deletion starts again from the top and walks about seventeen cards down. That is 1,144,853 cards stepped through, and the mending after each removal shuffles cards that are about to be deleted anyway.


## The turn

Look at one card. If its number is below the range, so is everything on its left side, so the whole card and its left side go at once, and the card is replaced by its right side, trimmed. A card above the range is replaced by its left side, trimmed. A card in range stays where it is and trims both its sides. Every card kept is looked at once, plus a few on the edges: 33,302 cards in all.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class TrimBst {
    public static long steps;                            // cards stepped through, so we can count the work

    // The clerk's catalogue: n part numbers from 1,000,000 to 9,999,999 hung in a search tree in arrival order.
    public static BstInsert.Node catalogue(int n, long seed) {
        BstInsert.Node root = null;
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            root = BstInsert.insert(root, 1_000_000 + (int) ((x >>> 33) % 9_000_000));
        }
        return root;
    }

    // Take one number out of a search tree: a card with two children gives way to the smallest card on its right.
    public static BstInsert.Node delete(BstInsert.Node n, int key) {
        if (n == null) return null;
        steps++;
        if (key < n.key) { n.left = delete(n.left, key); return n; }
        if (key > n.key) { n.right = delete(n.right, key); return n; }
        if (n.left == null) return n.right;
        if (n.right == null) return n.left;
        BstInsert.Node m = n.right;
        while (m.left != null) { m = m.left; steps++; }
        n.key = m.key;
        n.right = delete(n.right, m.key);
        return n;
    }

    // The first try: list the numbers in order and delete every one outside the range, one walk from the top each.
    public static BstInsert.Node trimByDeleting(BstInsert.Node root, int lo, int hi) {
        List<Integer> all = new ArrayList<>();
        BstInsert.inorder(root, all);
        for (int k : all) if (k < lo || k > hi) root = delete(root, k);
        return root;
    }

    // The turn: a card below the range takes its whole left side with it, so it is replaced by its trimmed right
    // side; a card above the range is replaced by its trimmed left side; a card in range keeps its place and
    // trims both sides.
    public static BstInsert.Node trim(BstInsert.Node n, int lo, int hi) {
        if (n == null) return null;
        steps++;
        if (n.key < lo) return trim(n.right, lo, hi);
        if (n.key > hi) return trim(n.left, lo, hi);
        n.left = trim(n.left, lo, hi);
        n.right = trim(n.right, lo, hi);
        return n;
    }

    // ---- the checks (not part of the tool)
    private static String shape(BstInsert.Node n) {
        return n == null ? "-" : "(" + n.key + " " + shape(n.left) + " " + shape(n.right) + ")";
    }

    private static boolean isSearchTree(BstInsert.Node n, long lo, long hi) {
        return n == null || (lo < n.key && n.key < hi && isSearchTree(n.left, lo, n.key) && isSearchTree(n.right, n.key, hi));
    }

    private static List<Integer> keys(BstInsert.Node n) { List<Integer> o = new ArrayList<>(); BstInsert.inorder(n, o); return o; }

    public static void selfCheck() {
        // LC 669: [1,0,2] cut to 1..2, and [3,0,4,null,2,null,null,1] cut to 1..3.
        assert shape(trim(BstInsert.treeOf(new int[] {1, 0, 2}), 1, 2)).equals("(1 - (2 - -))");
        assert shape(trim(BstInsert.treeOf(new int[] {3, 0, 4, 2, 1}), 1, 3)).equals("(3 (2 (1 - -) -) -)");
        assert trim(BstInsert.treeOf(new int[] {5, 3, 8}), 9, 12) == null;
        for (long seed = 1; seed <= 50; seed++) {
            int lo = 1_000_000 + (int) (seed * 97_331 % 4_000_000), hi = lo + (int) (seed * 51_787 % 5_000_000);
            List<Integer> want = new ArrayList<>();
            for (int k : keys(catalogue(400, seed))) if (lo <= k && k <= hi) want.add(k);
            BstInsert.Node a = trim(catalogue(400, seed), lo, hi), b = trimByDeleting(catalogue(400, seed), lo, hi);
            assert keys(a).equals(want) && keys(b).equals(want) && isSearchTree(a, Long.MIN_VALUE, Long.MAX_VALUE);
            assert isSearchTree(b, Long.MIN_VALUE, Long.MAX_VALUE);
        }
        BstInsert.Node c = catalogue(100_000, 2026L);
        int all = keys(c).size();
        steps = 0; BstInsert.Node d = trimByDeleting(c, 2_000_000, 5_000_000); long slow = steps;
        c = catalogue(100_000, 2026L);
        steps = 0; BstInsert.Node e = trim(c, 2_000_000, 5_000_000); long fast = steps;
        assert keys(d).equals(keys(e));
        assert all == 99_438 && keys(e).size() == 33_278 && slow == 1_144_853 && fast == 33_302;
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
| Hang a number in the tree | bst-insert | `BstInsert.insert` |
| Every number in order | bst-insert | `BstInsert.inorder` |
| Build the catalogue | new | `TrimBst.catalogue` |
| Delete one number | new | `TrimBst.delete` |
| First try: delete one by one | new | `TrimBst.trimByDeleting` |
| Cut whole sides at once | new | `TrimBst.trim` |


## What it costs

One look at each card that stays and at the cards on the path along each edge of the range, so time in step with what is kept, and a call stack as deep as the tree.


## Where it came from

Trimming a search tree to a range by replacing each card outside it with its trimmed child is a standard exercise on search trees with no single source [label: folklore].


## Unlocked

- LC 669 Trim a Binary Search Tree · anchor
- LC 776 Split BST · structure


## The hook

The village keeps a family tree where each person carries a house colour. The archivist wants the longest line of relatives, parent to child in either direction and passing through each person once, in which every person has the same colour. Checking every pair of people would take years. Can one walk find it?
