---
stop: closest-value-in-bst
title: Closest value in BST
class: ClosestValueInBst
builds_on: bst-insert
ideas: I-A0218
borrows: ArrayList List Random
status: draft
date: 2026-12-16
---

## The scene

A customer at the parts window asks for part number 4,417,233, which is not in the catalogue: it was a misprint on an old invoice. The clerk wants the part number nearest to it, above or below, from the catalogue's search tree of about 99,500 numbers. Customers ask this many times a day, because invoices, labels and handwritten orders are full of near misses. The queue at the window grows longer every minute while the clerk searches by hand.


## In hand

From stop 72 (BST insert) the search tree of numbers, the walk down that goes left for a smaller number and right for a larger one, and the walk in order that lists every number from smallest to largest.


## First try

List every number in the catalogue in order, as the in order walk does, measure how far each is from the wanted number, and keep the nearest one seen so far.


## The wall

That reads every one of the 99,487 numbers to answer a single question, and the next customer's question starts again from scratch. Yet a plain search for the wanted number, which simply fails here, goes down only one path from the top, about two dozen entries.


## The turn

Walk down toward the wanted number as if searching for it, and keep the nearest entry passed on the way. Any entry off the path lies in a subtree the walk turned away from, on the far side of some entry on the path, so that path entry is nearer than everything in the subtree. So the nearest number is always on the path, and the walk ends where the search would fall off. Here it finds 4,417,333 after 23 looks.


## The tool

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ClosestValueInBst {

    public static long looks = 0;

    // First try: list every number in order and keep the nearest.
    public static int nearestByListing(BstInsert.Node root, long wanted) {
        List<Integer> all = new ArrayList<>();
        BstInsert.inorder(root, all);
        int best = all.get(0);
        for (int v : all) {
            looks++;
            if (closer(v, best, wanted)) best = v;
        }
        return best;
    }

    // The turn: walk down toward the wanted number, keeping the nearest entry passed.
    // Every entry off the path is farther than one on it.
    public static int nearest(BstInsert.Node root, long wanted) {
        int best = root.key;
        for (BstInsert.Node at = root; at != null; at = wanted < at.key ? at.left : at.right) {
            looks++;
            if (closer(at.key, best, wanted)) best = at.key;
            if (at.key == wanted) break;
        }
        return best;
    }

    // Nearer wins; on a tie the smaller number wins.
    private static boolean closer(int a, int b, long wanted) {
        long da = Math.abs(a - wanted), db = Math.abs(b - wanted);
        return da < db || (da == db && a < b);
    }

    // ---- the checks (not part of the tool)

    public static void selfCheck() {
        BstInsert.Node t = BstInsert.treeOf(new int[] {4, 2, 5, 1, 3});
        assert nearest(t, 4) == 4;
        assert nearest(t, 6) == 5;
        assert nearest(t, 0) == 1;
        assert nearest(t, 3) == 3;
        BstInsert.Node u = BstInsert.treeOf(new int[] {10, 20});
        assert nearest(u, 15) == 10;

        Random rng = new Random(270);
        for (int round = 0; round < 200; round++) {
            int n = 1 + round % 30;
            int[] keys = new int[n];
            for (int i = 0; i < n; i++) keys[i] = rng.nextInt(200) - 100;
            BstInsert.Node r = BstInsert.treeOf(keys);
            for (int q = 0; q < 20; q++) {
                long w = rng.nextInt(260) - 130;
                assert nearest(r, w) == nearestByListing(r, w);
            }
        }
    }

    public static void main(String[] args) {
        selfCheck();
        Random rng = new Random(2026);
        BstInsert.Node catalogue = null;
        for (int i = 0; i < 100_000; i++) catalogue = BstInsert.insert(catalogue, 1_000_000 + rng.nextInt(9_000_000));
        long wanted = 4_417_233;
        looks = 0;
        int slow = nearestByListing(catalogue, wanted);
        System.out.println("listing every number: " + slow + " after " + String.format("%,d", looks) + " looks");
        looks = 0;
        int fast = nearest(catalogue, wanted);
        System.out.println("walking down: " + fast + " after " + looks + " looks");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Build the catalogue | bst-insert | `BstInsert.insert` |
| Every number in order | bst-insert | `BstInsert.inorder` |
| First try: list them all | new | `ClosestValueInBst.nearestByListing` |
| Walk down, keep the nearest passed | new | `ClosestValueInBst.nearest` |


## What it costs

One walk down from the top, at most the height of the tree in looks, and one number kept along the way as the best seen.


## Where it came from

Keeping the best candidate on the search path of a binary search tree is a standard exercise on search trees with no single source [label: folklore].


## Unlocked

- LC 270 Closest Binary Search Tree Value · anchor
- LC 272 Closest Binary Search Tree Value II · combo


## The hook

Each junction on the district's route tree charges a toll, some of them refunds that count as negative. The auditor wants to know how many stretches of road, always running away from the gate and starting at any junction, have tolls that add up to exactly 20. Trying every starting junction and every ending junction works for small districts. Could one walk count them all?
