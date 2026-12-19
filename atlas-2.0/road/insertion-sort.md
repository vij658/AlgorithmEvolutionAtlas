---
stop: insertion-sort
title: Insertion sort
class: InsertionSort
builds_on: sort-the-row swap-two-boxes
ideas: I-A0082
borrows:
status: draft
date: 2026-12-16
---

## The scene

The library shelf of 20,000 books was in order this morning, by call number. During the day 200 returned books went back on the shelf a few places from where they belong, put away in a hurry by a volunteer. The shelver must put the shelf back in order before the library opens tomorrow at nine, moving books only by swapping two neighbours, because the shelf is packed tight and nothing can be lifted out and carried far without the whole row toppling.


## In hand

From stop 38 (sort the row) the sort by hand that picks the smallest of what is left, again and again, and the library's sort as a black box. From stop 17 (swap two boxes) the swap of two places with one book held in hand.


## First try

Sort by hand as before: find the smallest call number left on the shelf, swap it into the next place, and repeat for every place along the shelf until the end.


## The wall

Picking the smallest of what is left compares every remaining pair, whether the shelf is tidy or not: 199,990,000 compares for 20,000 books. Almost all of them confirm what was already true, since only 200 books were out of place.


## The turn

Grow a sorted front from the left. Take the next book and slide it left, swapping with its neighbour, while the book before it is larger; stop as soon as it is not. A book already in place costs one compare. The tidy shelf takes 21,507 compares. A fully jumbled shelf still costs about a quarter of the square of its length, 99,979,556 compares, so this sort is for shelves that are nearly in order. On a chain of cards, walk the sorted chain to the right place instead.


## The tool

```java
public class InsertionSort {
    public static long compares;                         // pairs compared, so we can count the work

    // The library shelf after a day of returns: n call numbers in order, then the given number of books each
    // put back a few places from where they belong.
    public static int[] shelf(int n, int misplaced, long seed) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = 1_000 + 3 * i;
        long x = seed;
        for (int k = 0; k < misplaced; k++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int i = (int) ((x >>> 33) % (n - 8)), j = i + 1 + (int) ((x >>> 20) % 7);
            SwapTwoBoxes.swap(a, i, j);
        }
        return a;
    }

    // The turn: grow a sorted front. Take the next book and slide it left, one swap at a time, past every larger
    // book, until the book before it is not larger. A book already in place costs one compare.
    public static int[] sort(int[] row) {
        int[] a = row.clone();
        for (int i = 1; i < a.length; i++)
            for (int j = i; j > 0; j--) {
                compares++;
                if (a[j - 1] <= a[j]) break;
                SwapTwoBoxes.swap(a, j - 1, j);
            }
        return a;
    }

    // A card in a chain of call numbers.
    public static class Card {
        public int number;
        public Card next;
        public Card(int number, Card next) { this.number = number; this.next = next; }
    }

    // The same idea on a chain, where cards cannot slide left: walk the sorted chain from its front to the
    // last card not larger, and hook the new card in after it.
    public static Card sortChain(Card head) {
        Card front = new Card(Integer.MIN_VALUE, null);
        while (head != null) {
            Card next = head.next, at = front;
            while (at.next != null && at.next.number <= head.number) { compares++; at = at.next; }
            head.next = at.next;
            at.next = head;
            head = next;
        }
        return front.next;
    }

    // ---- the checks (not part of the tool)
    private static Card chain(int... v) { Card h = null; for (int i = v.length - 1; i >= 0; i--) h = new Card(v[i], h); return h; }

    private static String spell(Card h) { StringBuilder b = new StringBuilder(); for (; h != null; h = h.next) b.append(h.number).append(' '); return b.toString().trim(); }

    public static void selfCheck() {
        // LC 147.
        assert spell(sortChain(chain(4, 2, 1, 3))).equals("1 2 3 4");
        assert spell(sortChain(chain(-1, 5, 3, 4, 0))).equals("-1 0 3 4 5");
        int[] mixed = {5, 2, 9, 1, 5, 6};
        int[] s = sort(mixed);
        for (int i = 0; i < s.length; i++) assert s[i] == SortTheRow.sorted(mixed)[i] && s[i] == SortTheRow.sortByHand(mixed)[i];
        int[] day = shelf(20_000, 200, 2026L);
        int[] want = SortTheRow.sorted(day);
        SortTheRow.compares = 0; int[] a = SortTheRow.sortByHand(day); long byHand = SortTheRow.compares;
        compares = 0; int[] b = sort(day); long slide = compares;
        for (int i = 0; i < want.length; i++) assert a[i] == want[i] && b[i] == want[i];
        int[] jumbled = shelf(20_000, 0, 1L);
        long y = 7;
        for (int i = jumbled.length - 1; i > 0; i--) { y = y * 6364136223846793005L + 1442695040888963407L; SwapTwoBoxes.swap(jumbled, i, (int) ((y >>> 33) % (i + 1))); }
        compares = 0; sort(jumbled); long worst = compares;
        assert byHand == 199_990_000 && slide == 21_507 && worst == 99_979_556;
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
| First try: pick the smallest left | sort-the-row | `SortTheRow.sortByHand` |
| The library's sort | sort-the-row | `SortTheRow.sorted` |
| Swap two neighbours | swap-two-boxes | `SwapTwoBoxes.swap` |
| The shelf after a day of returns | new | `InsertionSort.shelf` |
| Slide each book left until it fits | new | `InsertionSort.sort` |
| The same on a chain of cards | new | `InsertionSort.sortChain` |


## What it costs

One compare per book plus one per place a book slides, so time in step with the length plus the number of pairs out of order, and only the one book held in hand.


## Where it came from

Insertion sort is among the oldest sorting methods, analysed by Knuth as straight insertion [label: documented] [src: Knuth, The Art of Computer Programming, Volume 3, section 5.2.1].


## Unlocked

- LC 147 Insertion Sort List · anchor


## The hook

The bookkeeper must write each partner's share as a decimal: one part in 30,011 of the profit. The digits go on and on, and somewhere they start to repeat, but the repeating block could be thousands of digits long. How can the bookkeeper know exactly when the digits begin to repeat?
