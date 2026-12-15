---
stop: convert-bst-to-greater-tree
title: Convert BST to greater tree
class: ConvertBstToGreaterTree
builds_on: bst-insert
ideas: I-A0220
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The insurer's range questions gave the lost-property clerk an idea. On every card in the sorted book of 20,000 tickets, write one more number: the total value of the item on that ticket and of every item on a higher ticket. Then the value of any run of tickets is the number on its first card less the number on the card just past its end, two lookups instead of a walk. Tomorrow's questions will come in faster than today's. The clerk has tonight to fill in the cards.


## In hand

- **BST insert** (`BstInsert`): the book as a tree of cards, smaller tickets to the left and larger to the right; finding a ticket, and reading the cards in order with recursion or a stack.
- Through it, the **accumulator**: a running total carried along a walk and added to at each step.
- From the range totals, a walk that skips every side below a given ticket.


## First try

Fill each card on its own. For ticket t, walk the book from the top card, skipping every side that holds only tickets below t, and add the value of every ticket from t upward. Write the total on card t, and move to the next card.


## The wall

Every card repeats most of the work of the card before it: the total for ticket 100 is the total for ticket 101 plus one item, yet the walk starts again from nothing. Filling all 20,000 cards took 200,155,027 cards looked at, about half the book for each card. A book twice as large would take four times as long.


## The turn

Walk the book backwards in order: the right side first, then the card, then the left side. That meets the tickets from the largest down. Carry a running total along the walk; at each card, add its item's value and write the total on the card. Each card's number is the one before it plus its own item, so nothing is added twice. One walk fills every card, and the clerk can then answer any range with two cards and a subtraction.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class ConvertBstToGreaterTree {
    public static long visits;                           // cards looked at

    // What the item behind each ticket is worth, in pounds: 2 to 50, fixed for each ticket.
    public static int[] worths(int n) {
        int[] w = new int[n + 1];
        for (int t = 1; t <= n; t++) w[t] = 2 + (int) ((long) t * 37 % 49);
        return w;
    }

    // The value of every ticket from 'from' upward, walking only the sides that can hold such tickets.
    public static long fromUpward(BstInsert.Node s, int from, int[] worth) {
        if (s == null) return 0;
        visits++;
        if (s.key < from) return fromUpward(s.right, from, worth);
        return worth[s.key] + fromUpward(s.left, from, worth) + fromUpward(s.right, from, worth);
    }

    // The first try: for every card, work out its total from scratch.
    public static long[] cardsFromScratch(BstInsert.Node root, int n, int[] worth) {
        long[] card = new long[n + 2];
        for (int t = 1; t <= n; t++) card[t] = fromUpward(root, t, worth);
        return card;
    }

    // The turn: walk the book backwards in order, largest ticket first (right side, the card, left side), carrying
    // the running total; each card gets the total so far, its own item included.
    public static long fill(BstInsert.Node s, int[] worth, long runningTotal, long[] card) {
        if (s == null) return runningTotal;
        runningTotal = fill(s.right, worth, runningTotal, card);
        visits++;
        runningTotal += worth[s.key];
        card[s.key] = runningTotal;
        return fill(s.left, worth, runningTotal, card);
    }

    // The same walk that rewrites each key as the sum of all keys not smaller than it.
    public static int greater(BstInsert.Node s, int runningTotal) {
        if (s == null) return runningTotal;
        runningTotal = greater(s.right, runningTotal);
        runningTotal += s.key;
        s.key = runningTotal;
        return greater(s.left, runningTotal);
    }

    // A range's total as the difference of two cards: tickets from lo upward, less tickets above hi.
    public static long between(long[] card, int lo, int hi) {
        return card[lo] - card[hi + 1];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1038: keys 0 to 8 become 36, 36, 35, 33, 30, 26, 21, 15, 8.
        BstInsert.Node ex = BstInsert.treeOf(new int[] {4, 1, 6, 0, 2, 5, 7, 3, 8});
        greater(ex, 0);
        List<Integer> got = new ArrayList<>();
        BstInsert.inorder(ex, got);
        assert got.toString().equals("[36, 36, 35, 33, 30, 26, 21, 15, 8]");
        int n = 20_000;
        int[] worth = worths(n);
        BstInsert.Node book = BstInsert.treeOf(BstInsert.arrivals(n));
        visits = 0; long[] slow = cardsFromScratch(book, n, worth); long slowVisits = visits;
        visits = 0; long[] card = new long[n + 2]; long all = fill(book, worth, 0, card); long fast = visits;
        for (int t = 1; t <= n; t++) assert slow[t] == card[t];
        assert all == card[1] && between(card, 5_000, 9_000) == 103_986;
        long x = 2026;
        for (int q = 0; q < 1_000; q++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int lo = 1 + (int) ((x >>> 33) % (n - 100));
            long check = 0;
            for (int k = lo; k <= lo + 99; k++) check += worth[k];
            assert between(card, lo, lo + 99) == check && BstInsert.search(book, lo) != null;
        }
        assert all == 519_964 && slowVisits == 200_155_027 && fast == 20_000;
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
| Reading every card in order | bst-insert | `BstInsert.inorder` |
| Each ticket's value | new | `ConvertBstToGreaterTree.worths` |
| One ticket's total, walking only the sides above it | new | `ConvertBstToGreaterTree.fromUpward` |
| Every card from scratch, for comparison | new | `ConvertBstToGreaterTree.cardsFromScratch` |
| Every card in one backward walk | new | `ConvertBstToGreaterTree.fill` |
| Each key rewritten as the sum of all keys not smaller | new | `ConvertBstToGreaterTree.greater` |
| A range's total from two cards | new | `ConvertBstToGreaterTree.between` |


## What it costs

One walk visits each card once: 20,000 cards instead of 200,155,027, and the whole book is worth 519,964 pounds. Each range question then costs two lookups and a subtraction, whatever its width. The cards must be filled again if a ticket is added, since every card below it changes.


## Where it came from

Walking a binary search tree in reverse order with a running total, so each node receives the sum of all keys not smaller than its own, is a common programming exercise; I do not know who first set it. [label: unknown]

Answering range totals as the difference of two running totals is the idea of prefix sums, which is standard practice without a known first source. [label: folklore]


## Unlocked

- LC 1038 Binary Search Tree to Greater Sum Tree · anchor


## The hook

The guides at the photo-tour booth have a game for children: each stop on the tree has points, and a child who walks from the gate down to the end of any trail scores the points along the way. A child asks whether some walk scores exactly 22. Writing out every walk and adding it up from the start is slow on a big tree. Can the score be carried down the trail as the walk goes?
