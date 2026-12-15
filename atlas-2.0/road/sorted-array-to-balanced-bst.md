---
stop: sorted-array-to-balanced-bst
title: Sorted array to balanced BST
class: SortedArrayToBalancedBst
builds_on: bst-insert
ideas: I-A0207
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

Next year's lost-property book arrives early: the office has typed up all 20,000 ticket numbers as one sorted list, ready to be turned into the tree of cards the clerk searches all day. This year's book, built as tickets came in, ended up 30 cards deep. The clerk would like next year's to be as shallow as it can be, so that no ticket takes more than a handful of looks to find, and would like this year's book redone the same way before it goes into storage.


## In hand

- **BST insert** (`BstInsert`): a tree of cards built by walking down from the top card, left for smaller and right for larger; a search that counts its steps, the height, and a walk that reads the cards in order.
- Through it, **index arithmetic**: the middle of a stretch of boxes from its two ends.
- Through it, **recursion**: a half of the row is handled the same way as the whole row.


## First try

Insert the tickets one by one, in the order of the list, as the tent did all summer. Each insert walks down from the top card to find its place. The list is sorted, so every new ticket is larger than all the ones before it.


## The wall

Every ticket goes to the right of the last one, and the book becomes a single chain. Even 4,000 tickets in order build a book 4,000 cards deep: 7,998,000 steps to build it, and 7,998,000 more to find each ticket once. The sorted list, which looked like a gift, is the worst order there is for inserting.


## The turn

Use the sorted list directly instead of inserting. The middle ticket goes on the top card, so half the tickets are smaller and half larger. The left half of the list becomes the left side of the book and the right half the right side, each built the same way from its own middle. Every card is made once, with no walking down, and each side has at most one card more than the other, so the book is as shallow as a book of that size can be. A lopsided book can be redone by reading it in order first.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class SortedArrayToBalancedBst {
    public static long made;                             // cards made

    // The turn: the middle ticket of the row goes on top, the left half becomes the left side and the right half
    // the right side, each built the same way.
    public static BstInsert.Node build(int[] sorted, int lo, int hi) {
        if (lo > hi) return null;
        int mid = lo + (hi - lo) / 2;
        BstInsert.Node top = new BstInsert.Node(sorted[mid]);
        made++;
        top.left = build(sorted, lo, mid - 1);
        top.right = build(sorted, mid + 1, hi);
        return top;
    }

    public static BstInsert.Node balanced(int[] sorted) {
        return build(sorted, 0, sorted.length - 1);
    }

    // An existing book made shallow: read it in order, then build again from the middle.
    public static BstInsert.Node rebalance(BstInsert.Node root) {
        List<Integer> keys = new ArrayList<>();
        BstInsert.inorder(root, keys);
        int[] sorted = new int[keys.size()];
        for (int i = 0; i < sorted.length; i++) sorted[i] = keys.get(i);
        return balanced(sorted);
    }

    public static int[] oneTo(int n) {
        int[] r = new int[n];
        for (int i = 0; i < n; i++) r[i] = i + 1;
        return r;
    }

    // Steps to find every ticket once.
    public static long findAll(BstInsert.Node root, int n) {
        long before = BstInsert.steps;
        for (int t = 1; t <= n; t++) BstInsert.search(root, t);
        return BstInsert.steps - before;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 108: [-10,-3,0,5,9] gives a tree of height 3 whose order is the row itself.
        BstInsert.Node ex = balanced(new int[] {-10, -3, 0, 5, 9});
        List<Integer> back = new ArrayList<>();
        BstInsert.inorder(ex, back);
        assert ex.key == 0 && BstInsert.height(ex) == 3 && back.toString().equals("[-10, -3, 0, 5, 9]");
        int small = 4_000;
        BstInsert.steps = 0; BstInsert.Node chain = BstInsert.treeOf(oneTo(small)); long chainBuild = BstInsert.steps;
        long chainFind = findAll(chain, small);
        assert BstInsert.height(chain) == 4_000 && chainBuild == 7_998_000 && chainFind == 7_998_000;
        int n = 20_000;
        made = 0; BstInsert.Node book = balanced(oneTo(n));
        long cards = made, find = findAll(book, n);
        BstInsert.Node old = BstInsert.treeOf(BstInsert.arrivals(n));
        long oldFind = findAll(old, n);
        BstInsert.Node fixed = rebalance(old);
        assert cards == 20_000 && BstInsert.height(book) == 15 && find == 247_248;
        assert BstInsert.height(old) == 30 && oldFind == 347_276 && BstInsert.height(fixed) == 15 && findAll(fixed, n) == 247_248;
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
| A book built by inserting, for comparison | bst-insert | `BstInsert.treeOf` |
| Tickets in this year's order | bst-insert | `BstInsert.arrivals` |
| Finding one ticket, counting its steps | bst-insert | `BstInsert.search` |
| How many cards deep a book goes | bst-insert | `BstInsert.height` |
| Reading a book in order | bst-insert | `BstInsert.inorder` |
| One stretch of the row, from its middle | new | `SortedArrayToBalancedBst.build` |
| The whole row as a shallow book | new | `SortedArrayToBalancedBst.balanced` |
| A lopsided book made shallow | new | `SortedArrayToBalancedBst.rebalance` |
| The tickets 1 to n in order | new | `SortedArrayToBalancedBst.oneTo` |
| Steps to find every ticket once | new | `SortedArrayToBalancedBst.findAll` |


## What it costs

One card made per ticket, 20,000 in all, and the book is 15 cards deep, the least possible for 20,000 tickets. Finding every ticket once took 247,248 steps, against 347,276 in this year's book, 30 deep. Redoing this year's book costs one read in order and one build, and gives the same 15.


## Where it came from

Building a balanced binary search tree from sorted keys by taking the middle key as the root and recursing on each half is standard textbook practice, without a known first source. [label: folklore]

Redistributing an unbalanced tree into a perfectly balanced one from its sorted order was analysed by Day, and refined by Stout and Warren, as a way to rebalance a tree in linear time. [label: documented] [src: Q. F. Stout and B. L. Warren, Tree rebalancing in optimal time and space, Communications of the ACM 29(9), 1986]


## Unlocked

- LC 108 Convert Sorted Array to Binary Search Tree · anchor
- LC 109 Convert Sorted List to Binary Search Tree · structure
- LC 1382 Balance a Binary Search Tree · combo


## The hook

The park's radio team worries about a different kind of tree. The relay masts are joined by links into one network, and if one mast fails, some parts of the park may lose touch with the rest. Taking each mast out in turn and checking the network again is slow. Can one search of the network find every mast whose loss would split it?
