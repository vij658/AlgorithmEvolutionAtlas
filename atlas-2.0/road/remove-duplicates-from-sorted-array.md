---
stop: remove-duplicates-from-sorted-array
title: Remove duplicates from sorted array
class: RemoveDuplicatesFromSortedArray
builds_on: fast-and-slow-pointers
ideas: I-A0003
borrows:
status: draft
date: 2026-12-15
---

## The scene

The treasurer has the day's 20,000 order amounts sorted from smallest to largest, and most of them repeat: a flat white was ordered dozens of times at the same price. The new price board needs each amount once, in order, and the till has no room for a second list, so the amounts have to be written back into the same list. A second version of the job wants each amount kept at most twice, so the board can show the two most common sizes.

## In hand

From Fast and slow pointers you have two fingers walking the same way: the fast one reads every place, the slow one writes only the items worth keeping, and `keepAllBut` squeezes out every copy of one unwanted value. The list is sorted, so equal amounts sit side by side.

## First try

Walk the list with the fast finger, and for each amount look through everything kept so far; keep the amount only if none of the kept ones equals it. On a list of three amounts, 1 1 2, it keeps 1 and 2.

## The wall

The kept list grows as you go, and each new amount is checked against all of it. For 20,000 amounts with 300 different prices that is 3,009,600 comparisons, and the work keeps climbing with the number of different prices. The search also ignores the one thing we know: the list is sorted.

## The turn

In a sorted list a repeat can only equal the amount kept last, because every equal amount sits right next to it. So the fast finger compares each amount with just one other: the last amount the slow finger wrote. If it differs, write it at the slow finger and move the slow finger on; if it is the same, skip it. That is 19,999 comparisons for the day, one per amount after the first.

To keep at most two copies, compare with the amount two places back among those kept instead: if it equals that one, there are already two. The same test with k places back keeps at most k copies. You can also reach the same list in two walks, marking each repeat and then squeezing the marks out with `keepAllBut`.

## The tool

```java
public class RemoveDuplicatesFromSortedArray {
    public static long compares;

    // The first try: keep an amount if no kept amount equals it, looking through everything kept so far.
    public static int keepOnceBySearching(int[] sorted) {
        int kept = 0;
        for (int fast = 0; fast < sorted.length; fast++) {
            boolean seen = false;
            for (int j = 0; j < kept && !seen; j++) { compares++; if (sorted[j] == sorted[fast]) seen = true; }
            if (!seen) sorted[kept++] = sorted[fast];
        }
        return kept;
    }

    // In a sorted row equal amounts sit together, so a repeat can only equal the last amount kept.
    // The fast finger reads every amount; the slow one writes it only when it differs from the last kept.
    public static int keepOnce(int[] sorted) {
        int slow = 0;
        for (int fast = 0; fast < sorted.length; fast++) {
            if (slow > 0) compares++;
            if (slow == 0 || sorted[fast] != sorted[slow - 1]) sorted[slow++] = sorted[fast];
        }
        return slow;
    }

    // Keep at most k copies of each amount: write an amount unless it equals the one k places back among the kept.
    public static int keepAtMost(int[] sorted, int k) {
        int slow = 0;
        for (int fast = 0; fast < sorted.length; fast++)
            if (slow < k || sorted[fast] != sorted[slow - k]) sorted[slow++] = sorted[fast];
        return slow;
    }

    // The same result in two walks: mark every repeat, then squeeze the marks out with the two fingers.
    public static int markThenSqueeze(int[] sorted, int mark) {
        for (int i = sorted.length - 1; i > 0; i--) if (sorted[i] == sorted[i - 1]) sorted[i] = mark;
        return FastAndSlowPointers.keepAllBut(sorted, mark);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] a = {0, 0, 1, 1, 1, 2, 2, 3, 3, 4};
        assert keepOnce(a) == 5 && a[0] == 0 && a[1] == 1 && a[2] == 2 && a[3] == 3 && a[4] == 4;
        int[] b = {1, 1, 2};
        assert keepOnceBySearching(b) == 2 && b[0] == 1 && b[1] == 2;
        int[] c = {1, 1, 1, 2, 2, 3};
        assert keepAtMost(c, 2) == 5 && c[0] == 1 && c[1] == 1 && c[2] == 2 && c[3] == 2 && c[4] == 3;
        int[] d = {0, 0, 1, 1, 1, 1, 2, 3, 3};
        assert keepAtMost(d, 2) == 7 && d[4] == 2 && d[5] == 3 && d[6] == 3;
        int[] e = {1, 1, 1, 1};
        assert keepAtMost(e, 1) == 1 && keepAtMost(new int[]{}, 2) == 0;
        int[] f = {-3, -3, 0, 5, 5, 5};
        assert markThenSqueeze(f, Integer.MIN_VALUE) == 3 && f[0] == -3 && f[1] == 0 && f[2] == 5;
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 20_000;
        int[] day = new int[n], copy = new int[n];
        for (int i = 0; i < n; i++) day[i] = copy[i] = 150 + 25 * (i * 300 / n);   // 300 prices, each ordered many times
        compares = 0;
        int slowKept = keepOnceBySearching(day);
        long searching = compares;
        compares = 0;
        int kept = keepOnce(copy);
        System.out.println(n + " sorted amounts: " + kept + " different; searching the kept list " + searching + " compares, the last kept only " + compares);
        System.out.println("both kept " + slowKept + " amounts");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: search everything kept so far | new | `RemoveDuplicatesFromSortedArray.keepOnceBySearching` |
| Compare with the last amount kept | new | `RemoveDuplicatesFromSortedArray.keepOnce` |
| At most k copies, comparing k places back | new | `RemoveDuplicatesFromSortedArray.keepAtMost` |
| Mark the repeats | new | `RemoveDuplicatesFromSortedArray.markThenSqueeze` |
| Squeeze out one value in place | fast-and-slow-pointers | `FastAndSlowPointers.keepAllBut` |

## What it costs

One comparison per amount after the first, 19,999 for the day, and one write per amount kept; no second list. The first try made 3,009,600 comparisons for the same 300 prices. Keeping at most k copies costs the same single walk.

## Where it came from

Removing adjacent repeats from a sorted sequence is the job of the Unix `uniq` command, which works because the input was sorted first, and of the C++ library's `unique` algorithm, which uses a read position and a write position in the same array [label: documented] [src: Wikipedia, uniq; Wikipedia, Erase-remove idiom].

## Unlocked

- LC 26 Remove Duplicates from Sorted Array · anchor
- LC 80 Remove Duplicates from Sorted Array II · constraint
- LC 3940 Limit Occurrences in Sorted Array · constraint

## The hook

Twice now a job has started with "the list is sorted": merging, squeezing out repeats, pairing the smallest with the largest. At the Recursion stop we wrote merge sort by hand, but Java already comes with a sort that anyone can call in one line. When is it fine to sort first with the library and not think about how, and what does that one line cost you?
