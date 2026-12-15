---
stop: range-sum-of-bst
title: Range sum of BST
class: RangeSumOfBst
builds_on: bst-insert
ideas: I-A0215
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

Closing time at the lost-property tent. The 20,000 tickets sit in the clerk's sorted book, kept as a tree of cards: smaller ticket numbers to the left of each card, larger to the right. Each item has a value written on its ticket, from 2 to 50 pounds. The festival council wants the total value of the items with tickets from 5,000 to 9,000, which came in on the second day, and its insurer phones through a thousand more questions of the same kind, each about a run of a hundred tickets.


## In hand

- **BST insert** (`BstInsert`): the book as a tree of cards, built by walking down from the top card, left for smaller and right for larger; a search, the height, and a walk that reads the cards in order.
- Through it, **recursion**: a side of the tree is handled the same way as the whole tree.
- From the meeting stops, the habit of letting each part of a tree answer for itself.


## First try

Read the whole book in order, from the smallest ticket to the largest, and add the value of every ticket that falls between 5,000 and 9,000. It is simple and it cannot miss a ticket.


## The wall

It opens all 20,000 cards for a range that holds 4,001 of them. The insurer's thousand questions, each about only a hundred tickets, would open 20,000,000 cards, almost all of them far outside the range asked about. The book is sorted, and reading it all ignores that.


## The turn

Use the order the tree already has. Walk from the top card. If a card's ticket is below the range, everything on its left is smaller still, so skip that side and go right only. If it is above the range, go left only. If it is inside, add its value and look on both sides. Whole branches of the book are never opened; the walk only goes down the edges of the range and through the tickets inside it.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class RangeSumOfBst {
    public static long visits;                           // cards looked at

    // What the item behind each ticket is worth, in pounds: 2 to 50, fixed for each ticket.
    public static int[] worths(int n) {
        int[] w = new int[n + 1];
        for (int t = 1; t <= n; t++) w[t] = 2 + (int) ((long) t * 37 % 49);
        return w;
    }

    // The first try: read the whole book in order and add up the tickets in the range.
    public static long totalByReading(BstInsert.Node root, int lo, int hi, int[] worth) {
        List<Integer> all = new ArrayList<>();
        BstInsert.inorder(root, all);
        long total = 0;
        for (int t : all) { visits++; if (t >= lo && t <= hi) total += worth[t]; }
        return total;
    }

    // The turn: walk the tree, but a card below the range sends the walk right only, and a card above it sends
    // the walk left only, so whole sides of the book are never opened.
    public static long total(BstInsert.Node s, int lo, int hi, int[] worth) {
        if (s == null) return 0;
        visits++;
        if (s.key < lo) return total(s.right, lo, hi, worth);
        if (s.key > hi) return total(s.left, lo, hi, worth);
        return worth[s.key] + total(s.left, lo, hi, worth) + total(s.right, lo, hi, worth);
    }

    // How many tickets lie in the range, by the same walk.
    public static int count(BstInsert.Node s, int lo, int hi) {
        if (s == null) return 0;
        visits++;
        if (s.key < lo) return count(s.right, lo, hi);
        if (s.key > hi) return count(s.left, lo, hi);
        return 1 + count(s.left, lo, hi) + count(s.right, lo, hi);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 938: [10,5,15,3,7,null,18], range 7 to 15, sums 7 + 10 + 15 = 32.
        BstInsert.Node ex = BstInsert.treeOf(new int[] {10, 5, 15, 3, 7, 18});
        int[] same = new int[19];
        for (int i = 0; i < 19; i++) same[i] = i;
        assert total(ex, 7, 15, same) == 32 && totalByReading(ex, 7, 15, same) == 32 && count(ex, 6, 10) == 2;
        int n = 20_000;
        int[] worth = worths(n);
        BstInsert.Node book = BstInsert.treeOf(BstInsert.arrivals(n));
        assert BstInsert.search(book, 13_457) != null;
        visits = 0; long a = totalByReading(book, 5_000, 9_000, worth); long slow = visits;
        visits = 0; long b = total(book, 5_000, 9_000, worth); long fast = visits;
        assert a == b;
        long manyFast = 0, x = 2026;
        for (int q = 0; q < 1_000; q++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int lo = 1 + (int) ((x >>> 33) % (n - 100));
            visits = 0; long t = total(book, lo, lo + 99, worth); manyFast += visits;
            long check = 0;
            for (int k = lo; k <= lo + 99; k++) check += worth[k];
            assert t == check;
        }
        assert BstInsert.height(book) == 30 && a == 103_986 && slow == 20_000 && fast == 4_026 && manyFast == 119_214;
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
| The order tickets came in | bst-insert | `BstInsert.arrivals` |
| The book as a tree of cards | bst-insert | `BstInsert.treeOf` |
| Finding one ticket | bst-insert | `BstInsert.search` |
| How many cards deep the book goes | bst-insert | `BstInsert.height` |
| Reading every card in order | bst-insert | `BstInsert.inorder` |
| Each ticket's value | new | `RangeSumOfBst.worths` |
| Reading the whole book, for comparison | new | `RangeSumOfBst.totalByReading` |
| The total, skipping sides outside the range | new | `RangeSumOfBst.total` |
| How many tickets lie in a range | new | `RangeSumOfBst.count` |


## What it costs

The walk opens the cards inside the range and at most two paths down the tree at its edges. The book is 30 cards deep, so the second day's range opened 4,026 cards instead of 20,000, worth 103,986 pounds, and the thousand narrow questions opened 119,214 cards in all instead of 20,000,000. A tree grown lopsided would make the edge paths long.


## Where it came from

Answering a range question on a binary search tree by pruning the sides that lie outside the range is standard practice in textbooks and in programming exercises, without a known first source. [label: folklore]


## Unlocked

- LC 938 Range Sum of BST · anchor


## The hook

The tent's volunteers rest at the first-aid hut, which has its own tree: posts linked by paths back to the hut, and boxes of plasters stacked unevenly, some posts with several and some with none. Every post needs exactly one box, and carrying one box along one path is one trip. Trying out moves by hand gets lost quickly. Can each branch say how many boxes it has to send up or ask for?
